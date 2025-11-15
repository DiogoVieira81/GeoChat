package pt.ipp.estg.chatgrupo5.ui.components.viewmodels

import androidx.lifecycle.LiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.launch
import pt.ipp.estg.chatgrupo5.databasa.data.Message
import pt.ipp.estg.chatgrupo5.repository.MessageRepository

class PlaceChatViewModel(
    private val repository: MessageRepository
) : ViewModel() {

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