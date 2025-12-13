package pt.ipp.estg.chatgrupo5.retrofit

import retrofit2.Response
import retrofit2.http.GET
import retrofit2.http.Query

const val API_KEY = "c7cba4a5e01d4c2fbaca777581f72d27"

interface PlacesAPI {
    @GET("places")
    suspend fun searchPlaces(
        @Query("categories") category: String,
        @Query("name") name: String? = null,
        @Query("filter") filter: String?,
        @Query("bias") bias: String? = null,
        @Query("limit") limit: Int = 100,
        @Query("apiKey") apiKey: String = API_KEY
    ): Response<PlacesDataResponse>
}