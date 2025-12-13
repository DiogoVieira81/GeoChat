package pt.ipp.estg.chatgrupo5.ui.components.viewmodels

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.LiveData
import androidx.lifecycle.viewModelScope
import com.google.firebase.firestore.FirebaseFirestore
import kotlinx.coroutines.launch
import pt.ipp.estg.chatgrupo5.database.AppDatabase
import pt.ipp.estg.chatgrupo5.database.Message
import pt.ipp.estg.chatgrupo5.database.MessageWithUserEmail
import pt.ipp.estg.chatgrupo5.database.Place
import pt.ipp.estg.chatgrupo5.repository.PlaceChatRepository
import pt.ipp.estg.chatgrupo5.repository.PlaceRepository
import pt.ipp.estg.chatgrupo5.retrofit.PlacesAPI
import pt.ipp.estg.chatgrupo5.retrofit.RetrofitHelper

class PlaceChatViewModel(application: Application) : AndroidViewModel(application) {
    private val repository: PlaceChatRepository
    private val placeRepository: PlaceRepository

    init {
        val db = AppDatabase.getDatabase(application)
        val firestore = FirebaseFirestore.getInstance()
        val api = RetrofitHelper.getInstance().create(PlacesAPI::class.java)

        repository = PlaceChatRepository(db.getMessageDao(), db.getUserDao(), firestore)
        placeRepository = PlaceRepository(db.getPlaceDao(), api)
    }

    fun getPlace(placeId: String): LiveData<Place> {
        return placeRepository.getPlace(placeId)
    }

    fun getMessages(placeId: String): LiveData<List<MessageWithUserEmail>> {
        // começa a escutar por mensagens para este lugar
        viewModelScope.launch {
            repository.observeMessages(placeId)
        }

        return repository.getMessagesByPlaceWithUserEmail(placeId)
    }

    fun sendMessage(message: Message) {
        viewModelScope.launch {
            repository.sendMessage(message)
        }
    }

    fun deleteMessage(message: Message) {
        viewModelScope.launch {
            repository.deleteMessage(message)
        }
    }
}