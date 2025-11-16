package pt.ipp.estg.chatgrupo5.ui.components.viewmodels

import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import pt.ipp.estg.chatgrupo5.database.Place
import pt.ipp.estg.chatgrupo5.repository.PlaceRepository

class PlacesViewModel(
    private val repository: PlaceRepository
) : ViewModel() {

    val places: LiveData<List<Place>> = repository.getAllPlaces()
    val categories: LiveData<List<String>> = repository.getCategories()

    private val _isLoading = MutableLiveData(false)
    val isLoading: LiveData<Boolean> = _isLoading

    fun fetchNearbyPlaces() {
        viewModelScope.launch(Dispatchers.IO) {
            _isLoading.postValue(true)
            repository.fetchNearbyPlaces(radiusKm = 20)
            _isLoading.postValue(false)
        }
    }

    fun getAllPlaces() {
        viewModelScope.launch {
            repository.getAllPlaces()
        }

    }
    fun deletePlace(place: Place) {
        viewModelScope.launch {
            repository.deletePlace(place)
        }
    }
}