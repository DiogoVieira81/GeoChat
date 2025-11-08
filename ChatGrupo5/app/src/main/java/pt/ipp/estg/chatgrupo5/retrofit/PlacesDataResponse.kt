package pt.ipp.estg.chatgrupo5.retrofit

data class PlacesDataResponse (
    val type: String,
    val features: List<PlaceDataResponse>
)