package pt.ipp.estg.chatgrupo5.ui.components.viewmodels

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.LiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.launch
import pt.ipp.estg.chatgrupo5.database.AppDatabase
import pt.ipp.estg.chatgrupo5.database.Message
import pt.ipp.estg.chatgrupo5.repository.PlaceRepository
import pt.ipp.estg.chatgrupo5.repository.MessageRepository
import pt.ipp.estg.chatgrupo5.retrofit.PlacesAPI
import pt.ipp.estg.chatgrupo5.retrofit.RetrofitHelper

class PlaceChatViewModel(application: Application) : AndroidViewModel(application) {
    private val repository: MessageRepository

    init {
        val db = AppDatabase.getDatabase(application)
        repository = MessageRepository(db.getMessageDao())
    }


    fun getMessagesForPlace(placeId: String): LiveData<List<Message>> {
        return repository.getMessagesByPlace(placeId)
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