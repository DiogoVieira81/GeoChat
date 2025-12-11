package pt.ipp.estg.chatgrupo5.database

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity
data class User(
    @PrimaryKey
    val user_Id: String,
    val email: String,
    val name: String,
    val bio: String,
    //val photoUri: Uri? = null
)
