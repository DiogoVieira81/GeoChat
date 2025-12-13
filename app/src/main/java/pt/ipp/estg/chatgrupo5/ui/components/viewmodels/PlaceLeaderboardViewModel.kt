package pt.ipp.estg.chatgrupo5.ui.components.viewmodels

import android.app.Application
import android.util.Log
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.liveData
import androidx.lifecycle.viewModelScope
import com.google.firebase.firestore.AggregateField
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.Query
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.tasks.await
import pt.ipp.estg.chatgrupo5.database.AppDatabase
import pt.ipp.estg.chatgrupo5.database.Place
import pt.ipp.estg.chatgrupo5.repository.PlaceRepository
import pt.ipp.estg.chatgrupo5.database.User
import pt.ipp.estg.chatgrupo5.database.UserDao
import pt.ipp.estg.chatgrupo5.database.UserWithMessageCount
import pt.ipp.estg.chatgrupo5.repository.PlaceChatRepository
import pt.ipp.estg.chatgrupo5.retrofit.PlacesAPI
import pt.ipp.estg.chatgrupo5.retrofit.RetrofitHelper

class PlaceLeaderboardViewModel(application: Application) : AndroidViewModel(application) {
    companion object {
        private const val TAG = "FirebasePlaceLeaderboard"
        private const val COLLECTION_PLACE_CHATS = "placeChats"
        private const val COLLECTION_MESSAGES = "messages"
        private const val COLLECTION_MESSAGES_COUNT = "messagesCount"
    }

    private val placeRepository: PlaceRepository
    private val userDao: UserDao
    private var firestore: FirebaseFirestore

    private val _members: MutableLiveData<List<UserWithMessageCount>> = MutableLiveData()
    val members: LiveData<List<UserWithMessageCount>> = _members


    init {
        val db = AppDatabase.getDatabase(application)
        val api = RetrofitHelper.getInstance().create(PlacesAPI::class.java)
        placeRepository = PlaceRepository(db.getPlaceDao(), api)
        userDao = db.getUserDao()
        firestore = FirebaseFirestore.getInstance()
    }

    fun getPlace(placeId: String): LiveData<Place> {
        return placeRepository.getPlace(placeId)
    }

    fun getPlaceLeaderboard(placeId: String, topN: Long = 10) {
        viewModelScope.launch(Dispatchers.IO) {
            try {
                // Primeiro, sincronizar utilizadores das mensagens
                syncUsersFromMessages(placeId)

                // Depois buscar o leaderboard
                val snap = firestore
                    .collection(COLLECTION_PLACE_CHATS)
                    .document(placeId)
                    .collection(COLLECTION_MESSAGES_COUNT)
                    .orderBy("count", Query.Direction.DESCENDING)
                    .limit(topN)
                    .get()
                    .await()

                val members = snap.documents.mapNotNull { doc ->
                    val userId = doc.getString("userId") ?: doc.id
                    val count = doc.getLong("count") ?: 0L

                    // Buscar o utilizador na base de dados local
                    val user = userDao.getUserSync(userId)
                    val name = user?.email ?: userId

                    Log.d(TAG, "📊 Leaderboard - userId: $userId, email: ${user?.email}, nome: $name")

                    UserWithMessageCount(userId, name, count.toInt())
                }

                _members.postValue(members)
            } catch (e: Exception) {
                Log.e(TAG, "❌ Erro ao obter leaderboard", e)
            }
        }
    }

    private suspend fun syncUsersFromMessages(placeId: String) {
        try {
            // Buscar todas as mensagens deste place para obter userEmail
            val messagesSnap = firestore
                .collection(COLLECTION_PLACE_CHATS)
                .document(placeId)
                .collection(COLLECTION_MESSAGES)
                .get()
                .await()

            messagesSnap.documents.forEach { doc ->
                val userId = doc.getString("userId") ?: return@forEach
                val userEmail = doc.getString("userEmail") ?: userId

                // Verificar se o utilizador já existe
                val existingUser = userDao.getUserSync(userId)
                if (existingUser == null) {
                    // Criar utilizador
                    val newUser = User(
                        user_Id = userId,
                        email = userEmail,
                        name = userEmail,
                        bio = ""
                    )
                    userDao.insert(newUser)
                    Log.d(TAG, "👤 Utilizador criado no leaderboard: $userEmail")
                }
            }
        } catch (e: Exception) {
            Log.e(TAG, "⚠️ Erro ao sincronizar utilizadores", e)
        }
    }
}