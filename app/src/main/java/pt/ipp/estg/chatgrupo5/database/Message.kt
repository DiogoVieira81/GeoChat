package pt.ipp.estg.chatgrupo5.database

import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey

@Entity(
    foreignKeys = [
        ForeignKey(
            entity = User::class,
            parentColumns = ["user_Id"],
            childColumns = ["userId"],
            onDelete = ForeignKey.CASCADE
        ),

        ForeignKey(
            entity = Place::class,
            parentColumns = ["place_Id"],
            childColumns = ["placeId"],
            onDelete = ForeignKey.CASCADE
        )
    ],
    indices = [
        Index(value = ["userId"]),
        Index(value = ["placeId"])
    ],
    )
data class Message(
    @PrimaryKey(autoGenerate = true)
    val messageId: Int = 0,
    val placeId: String,
    val userId: String,
    val text: String,
    val date: Long
)
