package pt.ipp.estg.chatgrupo5.ui.components.viewmodels

import androidx.lifecycle.LiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.launch
import pt.ipp.estg.chatgrupo5.databasa.data.DirectMessage
import pt.ipp.estg.chatgrupo5.repository.DirectMessageRepository

class DirectChatViewModel(
    private val repository: DirectMessageRepository
) : ViewModel() {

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