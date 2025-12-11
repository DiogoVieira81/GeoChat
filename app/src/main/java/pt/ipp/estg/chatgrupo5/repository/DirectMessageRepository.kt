package pt.ipp.estg.chatgrupo5.repository

import androidx.lifecycle.LiveData
import androidx.lifecycle.liveData
import kotlinx.coroutines.Dispatchers
import pt.ipp.estg.chatgrupo5.database.DirectMessage
import pt.ipp.estg.chatgrupo5.database.DirectMessageDao

class DirectMessageRepository(private val directMessageDao: DirectMessageDao) {

    fun getConversation(userId1: String, userId2: String): LiveData<List<DirectMessage>> =
        liveData(Dispatchers.IO) {
            emit(directMessageDao.getConversation(userId1, userId2))
        }

    fun getConversationList(currentUserId: String): LiveData<List<DirectMessage>> =
        liveData(Dispatchers.IO) {
            emit(directMessageDao.getConversationList(currentUserId))
        }

    suspend fun sendMessage(message: DirectMessage): Long {
        return directMessageDao.insertMessage(message)
    }

    suspend fun updateMessage(message: DirectMessage) {
        directMessageDao.updateMessage(message)
    }

    suspend fun deleteMessage(message: DirectMessage): Int {
        return directMessageDao.deleteMessage(message)
    }
}