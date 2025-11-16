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
            childColumns = ["senderId"],
            onDelete = ForeignKey.CASCADE
        ),
        ForeignKey(
            entity = User::class,
            parentColumns = ["user_Id"],
            childColumns = ["receiverId"],
            onDelete = ForeignKey.CASCADE
        )
    ],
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
    val isRead: Boolean = false
)