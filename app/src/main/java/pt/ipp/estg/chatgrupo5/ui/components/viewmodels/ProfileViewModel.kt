package pt.ipp.estg.chatgrupo5.ui.components.viewmodels

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.LiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.launch
import pt.ipp.estg.chatgrupo5.database.AppDatabase
import pt.ipp.estg.chatgrupo5.database.User
import pt.ipp.estg.chatgrupo5.repository.UserRepository

class ProfileViewModel(application: Application) : AndroidViewModel(application) {
    private val repository: UserRepository

    init {
        val db = AppDatabase.getDatabase(application)
        val userDao = db.getUserDao()
        repository = UserRepository(userDao)
    }

    fun getUser(userId: String): LiveData<User?> {
        return repository.getUser(userId)
    }

    fun updateUser(user: User) {
        viewModelScope.launch {
            repository.updateUser(user)
        }
    }
}