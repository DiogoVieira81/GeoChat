package pt.ipp.estg.chatgrupo5.database

data class MessageWithUserEmail(
    val messageId: Int,
    val placeId: String,
    val userId: String,
    val text: String,
    val date: Long,
    val userEmail: String
)