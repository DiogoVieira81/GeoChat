package pt.ipp.estg.chatgrupo5.ui.components.viewmodels

import androidx.lifecycle.LiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.liveData
import kotlinx.coroutines.Dispatchers
import pt.ipp.estg.chatgrupo5.databasa.data.User
import pt.ipp.estg.chatgrupo5.databasa.data.UserDao

class MembersViewModel(
    private val userDao: UserDao
) : ViewModel() {

    fun getMembersByPlace(placeId: String): LiveData<List<User>> = liveData(Dispatchers.IO) {
        emit(userDao.getUsersByPlace(placeId))
    }
}