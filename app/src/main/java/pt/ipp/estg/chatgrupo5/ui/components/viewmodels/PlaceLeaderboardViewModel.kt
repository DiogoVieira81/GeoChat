package pt.ipp.estg.chatgrupo5.ui.components.viewmodels

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.liveData
import com.google.firebase.firestore.AggregateField
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.Query
import kotlinx.coroutines.Dispatchers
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
        private const val TAG = "FirebasePlaceMessage"
        private const val COLLECTION_PLACE_CHATS = "placeChats"
        private const val COLLECTION_MESSAGES_COUNT = "messagesCount"
    }

    private val placeRepository: PlaceRepository
    private var firestore: FirebaseFirestore

    private val _members: MutableLiveData<List<UserWithMessageCount>> = MutableLiveData()
    val members: LiveData<List<UserWithMessageCount>> = _members


    init {
        val db = AppDatabase.getDatabase(application)
        val api = RetrofitHelper.getInstance().create(PlacesAPI::class.java)
        placeRepository = PlaceRepository(db.getPlaceDao(), api)
        firestore = FirebaseFirestore.getInstance()
    }

    fun getPlace(placeId: String): LiveData<Place> {
        return placeRepository.getPlace(placeId)
    }

    suspend fun getPlaceLeaderboard(placeId: String, topN: Long = 10): List<UserWithMessageCount> {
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
            // TODO: obter o nome a partir do room ou então pedir ao firebase
            val name = doc.getString("name") ?: ""
            val count = doc.getLong("count") ?: 0L

            UserWithMessageCount(userId, name, count.toInt())
        }

        _members.postValue(members)

        return members;
    }
}