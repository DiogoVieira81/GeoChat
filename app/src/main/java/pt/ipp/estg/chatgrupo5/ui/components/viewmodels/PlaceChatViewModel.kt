package pt.ipp.estg.chatgrupo5.ui.components.viewmodels

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.viewModelScope
import com.google.firebase.firestore.FirebaseFirestore
import kotlinx.coroutines.launch
import pt.ipp.estg.chatgrupo5.database.AppDatabase
import pt.ipp.estg.chatgrupo5.database.DirectMessage
import pt.ipp.estg.chatgrupo5.database.Message
import pt.ipp.estg.chatgrupo5.database.MessageWithUserEmail
import pt.ipp.estg.chatgrupo5.repository.PlaceChatRepository

class PlaceChatViewModel(application: Application) : AndroidViewModel(application) {
    private val repository: PlaceChatRepository

    init {
        val db = AppDatabase.getDatabase(application)
        val firestore = FirebaseFirestore.getInstance()
        repository = PlaceChatRepository(db.getMessageDao(), db.getUserDao(), firestore)
    }


    fun getMessagesForPlace(placeId: String): LiveData<List<Message>> {
        // começa a escutar por mensagens para este lugar
        viewModelScope.launch {
            repository.observeMessages(placeId)
        }

        return repository.getMessagesByPlace(placeId)
    }

    fun getMessagesForPlaceWithUserEmail(placeId: String): LiveData<List<MessageWithUserEmail>> {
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