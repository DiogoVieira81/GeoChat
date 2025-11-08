package pt.ipp.estg.chatgrupo5.databasa.data

import android.net.Uri
import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity
data class Place(
    @PrimaryKey
    val place_Id: String,
    val name: String,
    val latitude: Double,
    val longitude: Double,
    val categoria: String,
    val photoUri: Uri? = null
)

