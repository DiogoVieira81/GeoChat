package pt.ipp.estg.chatgrupo5.ui.components.viewmodels

import androidx.lifecycle.LiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.liveData
import kotlinx.coroutines.Dispatchers
import pt.ipp.estg.chatgrupo5.databasa.data.UserDao
import pt.ipp.estg.chatgrupo5.databasa.data.UserWithMessageCount

class PlaceLeaderboardViewModel(
    private val userDao: UserDao
) : ViewModel() {

    fun getPlaceLeaderboard(placeId: String): LiveData<List<UserWithMessageCount>> = liveData(Dispatchers.IO) {
        emit(userDao.getUsersWithMessageCountByPlace(placeId))
    }
}