package pt.ipp.estg.chatgrupo5.repository

import androidx.lifecycle.LiveData
import androidx.lifecycle.liveData
import kotlinx.coroutines.Dispatchers
import pt.ipp.estg.chatgrupo5.databasa.data.Place
import pt.ipp.estg.chatgrupo5.databasa.data.PlaceDao

class PlaceRepository(private val placeDao: PlaceDao) {

    fun getAllPlaces(): LiveData<List<Place>> = liveData(Dispatchers.IO) {
        emit(placeDao.getPlaces())
    }

    fun getPlace(placeId: String): LiveData<Place?> = liveData(Dispatchers.IO) {
        emit(placeDao.getOnePlace(placeId))
    }

    fun getCategories(): LiveData<List<String>> = liveData(Dispatchers.IO) {
        emit(placeDao.getDistinctCategories())
    }

    suspend fun insertPlace(place: Place): Long {
        return placeDao.insert(place)
    }

    suspend fun updatePlace(place: Place) {
        placeDao.update(place)
    }

    suspend fun deletePlace(place: Place): Int {
        return placeDao.delete(place)
    }
}