package pt.ipp.estg.chatgrupo5.ui.components.viewmodels

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.LiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.liveData
import kotlinx.coroutines.Dispatchers
import pt.ipp.estg.chatgrupo5.database.AppDatabase
import pt.ipp.estg.chatgrupo5.database.UserDao
import pt.ipp.estg.chatgrupo5.database.UserWithMessageCount
import pt.ipp.estg.chatgrupo5.repository.UserRepository

class LeaderboardViewModel(application: Application) : AndroidViewModel(application) {
    private val userDao: UserDao

    init {
        val db = AppDatabase.getDatabase(application)
        userDao = db.getUserDao()
    }

    fun getLeaderboard(): LiveData<List<UserWithMessageCount>> = liveData(Dispatchers.IO) {
        emit(userDao.getUsersWithMessageCount())
    }
}