package pt.ipp.estg.chatgrupo5.ui.components.viewmodels

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.LiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.launch
import pt.ipp.estg.chatgrupo5.database.AppDatabase
import pt.ipp.estg.chatgrupo5.database.DirectMessage
import pt.ipp.estg.chatgrupo5.database.PlaceRepository
import pt.ipp.estg.chatgrupo5.repository.DirectMessageRepository
import pt.ipp.estg.chatgrupo5.retrofit.PlacesAPI
import pt.ipp.estg.chatgrupo5.retrofit.RetrofitHelper

class DirectChatViewModel(application: Application) : AndroidViewModel(application) {
    private val repository: DirectMessageRepository

    init {
        val db = AppDatabase.getDatabase(application)
        repository = DirectMessageRepository(db.getDirectMessageDao())
    }

    fun getConversation(userId1: String, userId2: String): LiveData<List<DirectMessage>> {
        return repository.getConversation(userId1, userId2)
    }

    fun sendMessage(message: DirectMessage) {
        viewModelScope.launch {
            repository.sendMessage(message)
        }
    }

    fun deleteMessage(message: DirectMessage) {
        viewModelScope.launch {
            repository.deleteMessage(message)
        }
    }
}