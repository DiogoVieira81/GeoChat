package pt.ipp.estg.chatgrupo5.databasa.data

import android.net.Uri
import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity
data class User(
    @PrimaryKey
    val user_Id: String,
    val name: String,
    val bio: String,
    //val photoUri: Uri? = null
)
