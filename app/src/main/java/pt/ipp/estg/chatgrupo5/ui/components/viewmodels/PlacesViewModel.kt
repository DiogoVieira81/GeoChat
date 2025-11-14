package pt.ipp.estg.chatgrupo5.ui.components.viewmodels

import androidx.lifecycle.LiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.launch
import pt.ipp.estg.chatgrupo5.databasa.data.Place
import pt.ipp.estg.chatgrupo5.repository.PlaceRepository

class PlacesViewModel(
    private val repository: PlaceRepository
) : ViewModel() {

    fun getAllPlaces(): LiveData<List<Place>> {
        return repository.getAllPlaces()
    }

    fun getCategories(): LiveData<List<String>> {
        return repository.getCategories()
    }

    fun deletePlace(place: Place) {
        viewModelScope.launch {
            repository.deletePlace(place)
        }
    }
}