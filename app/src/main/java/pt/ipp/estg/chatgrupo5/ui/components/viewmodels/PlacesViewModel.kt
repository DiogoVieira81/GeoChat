package pt.ipp.estg.chatgrupo5.ui.components.viewmodels

import android.app.Application
import androidx.compose.runtime.mutableStateOf
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.LiveData
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import pt.ipp.estg.chatgrupo5.database.AppDatabase
import pt.ipp.estg.chatgrupo5.database.Place
import pt.ipp.estg.chatgrupo5.repository.PlaceRepository

import pt.ipp.estg.chatgrupo5.retrofit.PlacesAPI
import pt.ipp.estg.chatgrupo5.retrofit.RetrofitHelper

class PlacesViewModel(application: Application) : AndroidViewModel(application) {

    val repository: PlaceRepository

    var apiStatus = mutableStateOf("")

    init {
        val db = AppDatabase.getDatabase(application)
        val api = RetrofitHelper.getInstance().create(PlacesAPI::class.java)
        repository = PlaceRepository(db.getPlaceDao(), api)
    }

    fun getAllPlaces(): LiveData<List<Place>> {
        return repository.getPlaces()
    }

    fun getPlacesAround(lat: Double, lon: Double) {
        // pequisa pelos novos lugares
        updatePlacesOnline(
            category = "accommodation,activity,airport,commercial,catering,emergency,education,childcare,entertainment,healthcare,heritage,leisure,natural,office,parking",
            filter = "circle:$lon,$lat,100000"
        )
    }

    fun getOnePlace(id: String): LiveData<Place> {
        return repository.getPlace(id)
    }

    fun getCategories(): LiveData<List<String>> {
        return repository.getCategories()
    }

    fun insert(place: Place) {
        viewModelScope.launch(Dispatchers.IO) {
            repository.insert(place)
        }
    }

    fun update(place: Place) {
        viewModelScope.launch(Dispatchers.IO) {
            repository.update(place)
        }
    }

    fun delete(place: Place) {
        viewModelScope.launch(Dispatchers.IO) {
            repository.delete(place)
        }
    }

    fun updatePlacesOnline(
        category: String,
        name: String? = null,
        filter: String? = null,
        bias: String? = null
    ) {
        viewModelScope.launch(Dispatchers.IO) {
            apiStatus.value = "A carregar lugares…"

            val response = repository.updatePlacesOnline(category, name, filter, bias)

            if (response.isSuccessful) {
                // remove todos os lugares antes de atualizar
                // FIXME: isto está a fazer apagar todos os places e as suas mensagens, encontrar uma alternativa
                // repository.deleteAll()

                val data = response.body()
                var count = 0

                data?.features?.forEach { feature ->
                    val p = feature.properties

                    val place = Place(
                        place_Id = p.place_id,
                        name = p.name ?: "Unknown",
                        latitude = p.lat,
                        longitude = p.lon,
                        categoria = p.categories?.firstOrNull() ?: "other"
                    )

                    repository.insert(place)
                    count++
                }

                apiStatus.value = "Guardados $count lugares!"
            } else {
                apiStatus.value = "Erro API: ${response.code()}"
            }
        }
    }
}
