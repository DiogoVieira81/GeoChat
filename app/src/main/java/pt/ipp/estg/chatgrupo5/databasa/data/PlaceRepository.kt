package pt.ipp.estg.chatgrupo5.repository

import android.content.Context
import android.util.Log
import androidx.lifecycle.LiveData
import androidx.lifecycle.liveData
import kotlinx.coroutines.Dispatchers
import pt.ipp.estg.chatgrupo5.databasa.data.Place
import pt.ipp.estg.chatgrupo5.databasa.data.PlaceDao
import pt.ipp.estg.chatgrupo5.retrofit.PlacesAPI
import pt.ipp.estg.chatgrupo5.retrofit.RetrofitHelper
import pt.ipp.estg.chatgrupo5.ui.components.utils.LocationHelper

class PlaceRepository(
    private val placeDao: PlaceDao,
    private val context: Context
) {

    private val api = RetrofitHelper.getInstance().create(PlacesAPI::class.java)

    suspend fun fetchNearbyPlaces(radiusKm: Int = 20): List<Place> {
        Log.d("PlaceRepository", "🔍 Iniciando fetchNearbyPlaces...")

        val location = LocationHelper.getCurrentLocation(context)

        if (location == null) {
            Log.e("PlaceRepository", "❌ Localização é null, abortando")
            return emptyList()
        }

        Log.d("PlaceRepository", "📍 Localização: ${location.latitude}, ${location.longitude}")

        val radiusMeters = radiusKm * 1000
        val filter = "circle:${location.longitude},${location.latitude},$radiusMeters"

        Log.d("PlaceRepository", "🔍 Filter: $filter")

        return try {
            val response = api.searchPlaces(
                category = "tourism,catering,entertainment,leisure,natural",
                filter = filter
            )

            Log.d("PlaceRepository", "📡 Response code: ${response.code()}")

            if (response.isSuccessful) {
                val features = response.body()?.features
                Log.d("PlaceRepository", "✅ Recebeu ${features?.size ?: 0} lugares")

                val places = features?.map { feature ->
                    Log.d("PlaceRepository", "📍 Place: ${feature.properties.name}")
                    Place(
                        place_Id = feature.properties.place_id,
                        name = feature.properties.name ?: "Unknown",
                        latitude = feature.properties.lat,
                        longitude = feature.properties.lon,
                        categoria = feature.properties.categories?.firstOrNull() ?: "General",
                        photoUri = null
                    )
                } ?: emptyList()

                // Salva no Room
                places.forEach { placeDao.insert(it) }

                Log.d("PlaceRepository", "💾 Salvou ${places.size} lugares no Room")

                places
            } else {
                Log.e("PlaceRepository", "❌ API Error: ${response.code()} - ${response.errorBody()?.string()}")
                emptyList()
            }
        } catch (e: Exception) {
            Log.e("PlaceRepository", "❌ Exception ao buscar places", e)
            emptyList()
        }
    }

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