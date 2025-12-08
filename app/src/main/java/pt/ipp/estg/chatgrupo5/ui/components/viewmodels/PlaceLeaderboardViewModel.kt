package pt.ipp.estg.chatgrupo5.ui.components.viewmodels

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.LiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.liveData
import kotlinx.coroutines.Dispatchers
import pt.ipp.estg.chatgrupo5.database.AppDatabase
import pt.ipp.estg.chatgrupo5.database.PlaceRepository
import pt.ipp.estg.chatgrupo5.database.User
import pt.ipp.estg.chatgrupo5.database.UserDao
import pt.ipp.estg.chatgrupo5.database.UserWithMessageCount
import pt.ipp.estg.chatgrupo5.retrofit.PlacesAPI
import pt.ipp.estg.chatgrupo5.retrofit.RetrofitHelper

class PlaceLeaderboardViewModel(application: Application) : AndroidViewModel(application) {
    private val userDao: UserDao

    init {
        val db = AppDatabase.getDatabase(application)
        userDao = db.getUserDao()
    }

    fun getPlaceLeaderboard(placeId: String): LiveData<List<UserWithMessageCount>> =
        liveData(Dispatchers.IO) {
            emit(userDao.getUsersWithMessageCountByPlace(placeId))
        }
}