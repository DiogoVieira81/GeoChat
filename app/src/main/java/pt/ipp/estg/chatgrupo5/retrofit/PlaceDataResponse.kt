package pt.ipp.estg.chatgrupo5.retrofit

data class PlaceDataProperties (
    var name: String?,
    var lat: Double,
    var lon: Double,
    var place_id: String,
    var categories: List<String>?,

)

data class PlaceDataResponse (
    var properties: PlaceDataProperties
)

