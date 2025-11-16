package pt.ipp.estg.chatgrupo5.repository

import androidx.lifecycle.LiveData
import androidx.lifecycle.liveData
import kotlinx.coroutines.Dispatchers
import pt.ipp.estg.chatgrupo5.databasa.data.User
import pt.ipp.estg.chatgrupo5.databasa.data.UserDao

class UserRepository(private val userDao: UserDao) {

    fun getAllUsers(): LiveData<List<User>> = liveData(Dispatchers.IO) {
        emit(userDao.getUsersList())
    }

    fun getUser(userId: String): LiveData<User?> = liveData(Dispatchers.IO) {
        emit(userDao.getOneUser(userId))
    }

    suspend fun insertUser(user: User): Long {
        return userDao.insert(user)
    }

    suspend fun updateUser(user: User) {
        userDao.update(user)
    }

    suspend fun deleteUser(user: User): Int {
        return userDao.delete(user)
    }
}