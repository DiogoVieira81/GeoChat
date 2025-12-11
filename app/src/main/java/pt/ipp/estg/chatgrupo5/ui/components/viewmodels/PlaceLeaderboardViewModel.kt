package pt.ipp.estg.chatgrupo5.ui.components.viewmodels

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.LiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.liveData
import kotlinx.coroutines.Dispatchers
import pt.ipp.estg.chatgrupo5.database.AppDatabase
import pt.ipp.estg.chatgrupo5.database.Place
import pt.ipp.estg.chatgrupo5.repository.PlaceRepository
import pt.ipp.estg.chatgrupo5.database.User
import pt.ipp.estg.chatgrupo5.database.UserDao
import pt.ipp.estg.chatgrupo5.database.UserWithMessageCount
import pt.ipp.estg.chatgrupo5.retrofit.PlacesAPI
import pt.ipp.estg.chatgrupo5.retrofit.RetrofitHelper

class PlaceLeaderboardViewModel(application: Application) : AndroidViewModel(application) {
    private val placeRepository: PlaceRepository
    private val userDao: UserDao

    init {
        val db = AppDatabase.getDatabase(application)
        userDao = db.getUserDao()
        val api = RetrofitHelper.getInstance().create(PlacesAPI::class.java)
        placeRepository = PlaceRepository(db.getPlaceDao(), api)
    }

    fun getPlace(placeId: String): LiveData<Place> {
        return placeRepository.getPlace(placeId)
    }

    fun getPlaceLeaderboard(placeId: String): LiveData<List<UserWithMessageCount>> =
        liveData(Dispatchers.IO) {
            emit(userDao.getUsersWithMessageCountByPlace(placeId))
        }
}