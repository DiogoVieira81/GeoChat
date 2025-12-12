package pt.ipp.estg.chatgrupo5.database

data class UserWithMessageCount(
    val userId: String,
    val name: String,
    val messageCount: Int
)