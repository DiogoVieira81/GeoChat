package pt.ipp.estg.chatgrupo5.repository

import androidx.lifecycle.LiveData
import androidx.lifecycle.liveData
import kotlinx.coroutines.Dispatchers
import pt.ipp.estg.chatgrupo5.database.User
import pt.ipp.estg.chatgrupo5.database.UserDao

class UserRepository(private val userDao: UserDao) {

    fun getAllUsers(): LiveData<List<User>> { // 🔹 ADICIONA
        return userDao.getUsers()
    }

    fun getUser(userId: String): LiveData<User?> = liveData(Dispatchers.IO) {
        emit(userDao.getOneUser(userId))
    }

    suspend fun getUserSync(userId: String): User? {
        return userDao.getUserSync(userId)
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