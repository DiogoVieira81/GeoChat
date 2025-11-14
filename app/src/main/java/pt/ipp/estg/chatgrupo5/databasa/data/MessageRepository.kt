package pt.ipp.estg.chatgrupo5.repository

import androidx.lifecycle.LiveData
import androidx.lifecycle.liveData
import kotlinx.coroutines.Dispatchers
import pt.ipp.estg.chatgrupo5.databasa.data.Message
import pt.ipp.estg.chatgrupo5.databasa.data.MessageDao

class MessageRepository(private val messageDao: MessageDao) {

    fun getAllMessages(): LiveData<List<Message>> = liveData(Dispatchers.IO) {
        emit(messageDao.getAllMessages())
    }

    fun getMessagesByPlace(placeId: String): LiveData<List<Message>> = liveData(Dispatchers.IO) {
        emit(messageDao.getMessagesByPlace(placeId))
    }

    fun getMessagesByUser(userId: String): LiveData<List<Message>> = liveData(Dispatchers.IO) {
        emit(messageDao.getMessagesByUser(userId))
    }

    suspend fun sendMessage(message: Message): Long {
        return messageDao.insertMessage(message)
    }

    suspend fun updateMessage(message: Message) {
        messageDao.updateMessage(message)
    }

    suspend fun deleteMessage(message: Message): Int {
        return messageDao.deleteMessage(message)
    }
}