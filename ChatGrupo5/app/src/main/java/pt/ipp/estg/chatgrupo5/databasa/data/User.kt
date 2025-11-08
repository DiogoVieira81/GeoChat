package pt.ipp.estg.chatgrupo5.databasa.data

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity
data class User(
    @PrimaryKey
    val user_Id: String,
    val name: String,
    val bio: String
)
