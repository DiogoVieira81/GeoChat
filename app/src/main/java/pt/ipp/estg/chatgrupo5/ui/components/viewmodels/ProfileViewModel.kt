package pt.ipp.estg.chatgrupo5.ui.components.viewmodels

import androidx.lifecycle.LiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.launch
import pt.ipp.estg.chatgrupo5.databasa.data.User
import pt.ipp.estg.chatgrupo5.repository.UserRepository

class ProfileViewModel(
    private val repository: UserRepository
) : ViewModel() {

    fun getUser(userId: String): LiveData<User?> {
        return repository.getUser(userId)
    }

    fun updateUser(user: User) {
        viewModelScope.launch {
            repository.updateUser(user)
        }
    }
}