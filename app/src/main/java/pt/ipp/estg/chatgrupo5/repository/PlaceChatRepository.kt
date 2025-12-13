package pt.ipp.estg.chatgrupo5.repository

import android.R
import android.util.Log
import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.liveData
import com.google.firebase.firestore.FieldValue
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.ListenerRegistration
import com.google.firebase.firestore.Query
import com.google.firebase.firestore.SetOptions
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.tasks.await
import pt.ipp.estg.chatgrupo5.database.Message
import pt.ipp.estg.chatgrupo5.database.MessageDao
import pt.ipp.estg.chatgrupo5.database.MessageWithUserEmail
import pt.ipp.estg.chatgrupo5.database.User
import pt.ipp.estg.chatgrupo5.database.UserDao
import com.google.firebase.auth.FirebaseAuth

class PlaceChatRepository(
    private val messageDao: MessageDao,
    private val userDao: UserDao,
    private val firestore: FirebaseFirestore,
) {
    companion object {
        private const val TAG = "FirebasePlaceMessage"
        private const val COLLECTION_PLACE_CHATS = "placeChats"
        private const val COLLECTION_MESSAGES = "messages"
        private const val COLLECTION_MESSAGES_COUNT = "messagesCount"
    }

    // Lista de listeners ativos (para poder fazer cleanup)
    private val activeListeners = mutableMapOf<String, ListenerRegistration>()

    fun observeMessages(placeId: String) {
        Log.d(TAG, "🔍 A observar mensagens do place: $placeId")

        // Remover listener anterior se existir
        activeListeners[placeId]?.remove()

        // Criar novo listener do Firestore
        val listener = firestore
            .collection(COLLECTION_PLACE_CHATS)
            .document(placeId)
            .collection(COLLECTION_MESSAGES)
            .orderBy("date", Query.Direction.ASCENDING)
            .addSnapshotListener { snapshot, error ->
                if (error != null) {
                    Log.e(TAG, "❌ Erro ao observar mensagens", error)
                    return@addSnapshotListener
                }

                if (snapshot != null) {
                    val messages = snapshot.documents.mapNotNull { doc ->
                        try {
                            val userId = doc.getString("userId") ?: ""
                            val userEmail = doc.getString("userEmail") ?: userId

                            // Guardar/atualizar o utilizador na tabela User
                            CoroutineScope(Dispatchers.IO).launch {
                                try {
                                    val existingUser = userDao.getUserSync(userId)
                                    if (existingUser == null) {
                                        // Criar novo utilizador com o email do Firebase
                                        val newUser = User(
                                            user_Id = userId,
                                            email = userEmail,
                                            //name = userEmail.substringBefore("@"),
                                            name = userEmail,
                                            bio = ""
                                        )
                                        userDao.insert(newUser)
                                        Log.d(TAG, "👤 Utilizador criado: $userEmail")
                                    }
                                } catch (e: Exception) {
                                    Log.e(TAG, "⚠️ Erro ao criar utilizador", e)
                                }
                            }

                            Message(
                                messageId = doc.id.hashCode(),
                                placeId = doc.getString("placeId") ?: "",
                                userId = userId,
                                text = doc.getString("text") ?: "",
                                date = doc.getLong("date") ?: 0L,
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
                    Log.d(
                        TAG,
                        "📨 LiveData atualizado com ${messages.size} mensagens"
                    )
                }
            }

        // Guardar referência do listener para poder remover depois
        activeListeners[placeId] = listener
    }

    fun getMessagesByPlace(placeId: String): LiveData<List<Message>> {
        return messageDao.getMessagesByPlace(placeId)
    }

    fun getMessagesByPlaceWithUserEmail(placeId: String): LiveData<List<MessageWithUserEmail>> {
        return messageDao.getMessagesByPlaceWithUserEmail(placeId)
    }

    fun getMessagesByUser(userId: String): LiveData<List<Message>> = liveData(Dispatchers.IO) {
        emit(messageDao.getMessagesByUser(userId))
    }

    suspend fun incrementMessageCountForUser(placeId: String, userId: String): Result<Unit> {
        return try {
            val counterRef = firestore
                .collection(COLLECTION_PLACE_CHATS)
                .document(placeId)
                .collection(COLLECTION_MESSAGES_COUNT)
                .document(userId)

            counterRef.set(
                mapOf(
                    "userId" to userId,
                    "count" to FieldValue.increment(1)
                ),
                SetOptions.merge()
            ).await()

            return Result.success(Unit)
        } catch (e: Exception) {
            Log.e(TAG, "❌ Erro ao enviar mensagem", e)
            Result.failure(e)
        }
    }

    suspend fun sendMessage(message: Message): Result<String> {
        return try {
            // Obter o email do utilizador autenticado
            val userEmail = FirebaseAuth.getInstance().currentUser?.email ?: message.userId

            val messageData = hashMapOf(
                "placeId" to message.placeId,
                "userId" to message.userId,
                "userEmail" to userEmail,
                "text" to message.text,
                "date" to message.date,
            )

            // Adiciona a nova mensagem ao firebase
            val docRef = firestore
                .collection(COLLECTION_PLACE_CHATS)
                .document(message.placeId)
                .collection(COLLECTION_MESSAGES)
                .add(messageData)
                .await()

            // Guardar localmente com um ID baseado no Firebase ID
            val localMessage = message.copy(messageId = docRef.id.hashCode())
            messageDao.insertMessage(localMessage)

            // incrementa o contador de mensagens dos users
            incrementMessageCountForUser(placeId = message.placeId, userId = message.userId)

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