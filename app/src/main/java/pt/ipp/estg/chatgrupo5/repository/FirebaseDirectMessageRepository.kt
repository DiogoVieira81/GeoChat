package pt.ipp.estg.chatgrupo5.repository

import android.util.Log
import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.ListenerRegistration
import com.google.firebase.firestore.Query
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.tasks.await
import pt.ipp.estg.chatgrupo5.database.DirectMessage
import pt.ipp.estg.chatgrupo5.database.DirectMessageDao

/**
 * Repositório híbrido Firebase + Room usando LiveData (conforme pedido pelo professor).
 * Sincroniza mensagens diretas entre Firebase Firestore e Room Database local.
 */
class FirebaseDirectMessageRepository(
    private val firestore: FirebaseFirestore,
    private val localDao: DirectMessageDao
) {

    companion object {
        private const val TAG = "FirebaseDirectMessage"
        private const val COLLECTION_CHATS = "chats"
        private const val COLLECTION_MESSAGES = "messages"
    }

    // Lista de listeners ativos (para poder fazer cleanup)
    private val activeListeners = mutableMapOf<String, ListenerRegistration>()

    /**
     * Gera ID único do chat baseado nos dois userId (ordenado alfabeticamente).
     */
    private fun getChatId(userId1: String, userId2: String): String {
        return if (userId1 < userId2) {
            "${userId1}_${userId2}"
        } else {
            "${userId2}_${userId1}"
        }
    }

    /**
     * Envia mensagem para Firebase Firestore E guarda localmente no Room.
     *
     * @param message Mensagem a enviar
     * @return Result com o ID da mensagem no Firebase ou erro
     */
    suspend fun sendMessage(message: DirectMessage): Result<String> {
        return try {
            val chatId = getChatId(message.senderId, message.receiverId)

            // 1. Preparar dados para o Firebase
            val messageData = hashMapOf(
                "senderId" to message.senderId,
                "receiverId" to message.receiverId,
                "text" to message.text,
                "timestamp" to message.date,
                "isRead" to message.isRead,
                "latitude" to message.latitude,   // 🆕 Adicionar latitude
                "longitude" to message.longitude  // 🆕 Adicionar longitude
            )

            // 2. Adicionar ao Firestore
            val docRef = firestore
                .collection(COLLECTION_CHATS)
                .document(chatId)
                .collection(COLLECTION_MESSAGES)
                .add(messageData)
                .await()

            // 3. Guardar localmente com um ID baseado no Firebase ID
            val localMessage = message.copy(messageId = docRef.id.hashCode())
            localDao.insertMessage(localMessage)

            Log.d(TAG, "✅ Mensagem enviada com sucesso. Firebase ID: ${docRef.id}")
            Result.success(docRef.id)

        } catch (e: Exception) {
            Log.e(TAG, "❌ Erro ao enviar mensagem", e)
            Result.failure(e)
        }
    }

    /**
     * Observa mensagens em tempo real do Firebase usando LiveData.
     * Sempre que houver mudanças no Firestore, atualiza o LiveData.
     *
     * @param userId1 ID do primeiro utilizador
     * @param userId2 ID do segundo utilizador
     * @return LiveData que emite listas de mensagens atualizadas
     */
    fun observeMessages(userId1: String, userId2: String): LiveData<List<DirectMessage>> {
        val chatId = getChatId(userId1, userId2)
        val messagesLiveData = MutableLiveData<List<DirectMessage>>()

        Log.d(TAG, "🔍 A observar mensagens do chat: $chatId")

        // Remover listener anterior se existir
        activeListeners[chatId]?.remove()

        // Criar novo listener do Firestore
        val listener = firestore
            .collection(COLLECTION_CHATS)
            .document(chatId)
            .collection(COLLECTION_MESSAGES)
            .orderBy("timestamp", Query.Direction.ASCENDING)
            .addSnapshotListener { snapshot, error ->
                if (error != null) {
                    Log.e(TAG, "❌ Erro ao observar mensagens", error)
                    messagesLiveData.postValue(emptyList())
                    return@addSnapshotListener
                }

                if (snapshot != null) {
                    val messages = snapshot.documents.mapNotNull { doc ->
                        try {
                            DirectMessage(
                                messageId = doc.id.hashCode(),
                                senderId = doc.getString("senderId") ?: "",
                                receiverId = doc.getString("receiverId") ?: "",
                                text = doc.getString("text") ?: "",
                                date = doc.getLong("timestamp") ?: 0L,
                                isRead = doc.getBoolean("isRead") ?: false,
                                latitude = doc.getDouble("latitude"),   // 🆕 Ler latitude
                                longitude = doc.getDouble("longitude")  // 🆕 Ler longitude
                            )
                        } catch (e: Exception) {
                            Log.e(TAG, "⚠️ Erro ao parsear mensagem do documento ${doc.id}", e)
                            null
                        }
                    }

                    // Guardar mensagens localmente em background
                    CoroutineScope(Dispatchers.IO).launch {
                        try {
                            messages.forEach { localDao.insertMessage(it) }
                            Log.d(TAG, "💾 ${messages.size} mensagens guardadas localmente")
                        } catch (e: Exception) {
                            Log.e(TAG, "⚠️ Erro ao guardar mensagens localmente", e)
                        }
                    }

                    // Atualizar LiveData
                    messagesLiveData.postValue(messages)
                    Log.d(TAG, "📨 LiveData atualizado com ${messages.size} mensagens")
                }
            }

        // Guardar referência do listener para poder remover depois
        activeListeners[chatId] = listener

        return messagesLiveData
    }

    /**
     * Remove listener ativo para um chat específico.
     * Deve ser chamado quando sair da tela de chat para evitar memory leaks.
     */
    fun removeListener(userId1: String, userId2: String) {
        val chatId = getChatId(userId1, userId2)
        activeListeners[chatId]?.remove()
        activeListeners.remove(chatId)
        Log.d(TAG, "🛑 Listener removido para chat: $chatId")
    }

    /**
     * Marca mensagem como lida no Firebase.
     */
    suspend fun markAsRead(userId1: String, userId2: String, messageId: String) {
        try {
            val chatId = getChatId(userId1, userId2)

            firestore
                .collection(COLLECTION_CHATS)
                .document(chatId)
                .collection(COLLECTION_MESSAGES)
                .document(messageId)
                .update("isRead", true)
                .await()

            Log.d(TAG, "✅ Mensagem $messageId marcada como lida")

        } catch (e: Exception) {
            Log.e(TAG, "❌ Erro ao marcar mensagem como lida", e)
        }
    }

    /**
     * Apaga uma mensagem do Firebase e localmente.
     */
    suspend fun deleteMessage(userId1: String, userId2: String, messageId: String): Result<Unit> {
        return try {
            val chatId = getChatId(userId1, userId2)

            // 1. Apagar do Firebase
            firestore
                .collection(COLLECTION_CHATS)
                .document(chatId)
                .collection(COLLECTION_MESSAGES)
                .document(messageId)
                .delete()
                .await()

            // 2. Apagar localmente
            val localMessage = DirectMessage(
                messageId = messageId.hashCode(),
                senderId = "",
                receiverId = "",
                text = "",
                date = 0L
            )
            localDao.deleteMessage(localMessage)

            Log.d(TAG, "🗑️ Mensagem $messageId apagada com sucesso")
            Result.success(Unit)

        } catch (e: Exception) {
            Log.e(TAG, "❌ Erro ao apagar mensagem", e)
            Result.failure(e)
        }
    }
}