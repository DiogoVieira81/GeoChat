package pt.ipp.estg.chatgrupo5.database

import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey

@Entity(
    indices = [
        Index(value = ["senderId"]),
        Index(value = ["receiverId"])
    ]
)
data class DirectMessage(
    @PrimaryKey(autoGenerate = true)
    val messageId: Int = 0,
    val senderId: String,
    val receiverId: String,
    val text: String,
    val date: Long,
    val isRead: Boolean = false,
    val latitude: Double? = null,  // 🆕 Adicionar latitude
    val longitude: Double? = null  // 🆕 Adicionar longitude
)