package pt.ipp.estg.chatgrupo5.repository

import androidx.lifecycle.LiveData
import pt.ipp.estg.chatgrupo5.database.Place
import pt.ipp.estg.chatgrupo5.database.PlaceDao
import pt.ipp.estg.chatgrupo5.retrofit.PlacesAPI
import pt.ipp.estg.chatgrupo5.retrofit.PlacesDataResponse
import retrofit2.Response

class PlaceRepository(val placeDao: PlaceDao, val restAPI: PlacesAPI) {

    fun getPlaces(): LiveData<List<Place>> {
        return placeDao.getPlaces()
    }

    fun getPlace(id: String): LiveData<Place> {
        return placeDao.getOnePlace(id)
    }

    fun getCategories(): LiveData<List<String>> {
        return placeDao.getDistinctCategories()
    }

    suspend fun insert(place: Place) {
        placeDao.insert(place)
    }

    suspend fun update(place: Place) {
        placeDao.update(place)
    }

    suspend fun delete(place: Place) {
        placeDao.delete(place)
    }

    suspend fun updatePlacesOnline(
        category: String,
        name: String? = null,
        filter: String? = null,
        bias: String? = null
    ): Response<PlacesDataResponse> {

        return restAPI.searchPlaces(
            category = category,
            name = name,
            filter = filter,
            bias = bias
        )
    }

    suspend fun deleteAll() {
        placeDao.deleteAll()
    }
}