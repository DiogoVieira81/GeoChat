package pt.ipp.estg.chatgrupo5.repository

import android.util.Log
import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.liveData
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.ListenerRegistration
import com.google.firebase.firestore.Query
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.tasks.await
import pt.ipp.estg.chatgrupo5.database.Message
import pt.ipp.estg.chatgrupo5.database.MessageDao

class PlaceChatRepository(
    private val messageDao: MessageDao,
    private val firestore: FirebaseFirestore,
) {
    companion object {
        private const val TAG = "FirebasePlaceMessage"
        private const val COLLECTION_PLACE_CHATS = "placeChats"
        private const val COLLECTION_MESSAGES = "messages"
    }

    // Lista de listeners ativos (para poder fazer cleanup)
    private val activeListeners = mutableMapOf<String, ListenerRegistration>()

    private fun observeMessages(placeId: String): LiveData<List<Message>> {
        val messagesLiveData = MutableLiveData<List<Message>>()

        Log.d(TAG, "🔍 A observar mensagens do place: $placeId")

        // Remover listener anterior se existir
        activeListeners[placeId]?.remove()

        // Criar novo listener do Firestore
        val listener = firestore
            .collection(COLLECTION_PLACE_CHATS)
            .document(placeId)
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
                            Message(
                                messageId = doc.id.hashCode(),
                                placeId = doc.getString("placeId") ?: "",
                                userId = doc.getString("userId") ?: "",
                                text = doc.getString("text") ?: "",
                                date = doc.getLong("timestamp") ?: 0L,
                            )
                        } catch (e: Exception) {
                            Log.e(TAG, "⚠️ Erro ao parsear mensagem do documento ${doc.id}", e)
                            null
                        }
                    }

                    // Guardar mensagens localmente em background
                    CoroutineScope(Dispatchers.IO).launch {
                        try {
                            messages.forEach { messageDao.insertMessage(it) }
                            Log.d(
                                TAG,
                                "💾 ${messages.size} mensagens guardadas localmente"
                            )
                        } catch (e: Exception) {
                            Log.e(
                                TAG,
                                "⚠️ Erro ao guardar mensagens localmente",
                                e
                            )
                        }
                    }

                    // Atualizar LiveData
                    messagesLiveData.postValue(messages)
                    Log.d(
                        TAG,
                        "📨 LiveData atualizado com ${messages.size} mensagens"
                    )
                }
            }

        // Guardar referência do listener para poder remover depois
        activeListeners[placeId] = listener

        return messagesLiveData
    }

    fun getMessagesByPlace(placeId: String): LiveData<List<Message>> {
        // começa a escutar por mensagens para este lugar
        observeMessages(placeId)

        return messageDao.getMessagesByPlace(placeId)
    }

    fun getMessagesByUser(userId: String): LiveData<List<Message>> = liveData(Dispatchers.IO) {
        emit(messageDao.getMessagesByUser(userId))
    }

    suspend fun sendMessage(message: Message): Result<String> {
        return try {
            // 1. Preparar dados para o Firebase
            val messageData = hashMapOf(
                "placeId" to message.placeId,
                "userId" to message.userId,
                "text" to message.text,
                "date" to message.date,
            )

            // 2. Adicionar ao Firestore
            val docRef = firestore
                .collection(COLLECTION_PLACE_CHATS)
                .document(message.placeId)
                .collection(COLLECTION_MESSAGES)
                .add(messageData)
                .await()

            // 3. Guardar localmente com um ID baseado no Firebase ID
            val localMessage = message.copy(messageId = docRef.id.hashCode())
            messageDao.insertMessage(localMessage)

            Log.d(
                TAG,
                "✅ Mensagem enviada com sucesso. Firebase ID: ${docRef.id}"
            )
            Result.success(docRef.id)

        } catch (e: Exception) {
            Log.e(TAG, "❌ Erro ao enviar mensagem", e)
            Result.failure(e)
        }
    }

    suspend fun updateMessage(message: Message) {
        messageDao.updateMessage(message)
    }

    suspend fun deleteMessage(message: Message): Int {
        return messageDao.deleteMessage(message)
    }
}