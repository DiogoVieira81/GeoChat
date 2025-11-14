package pt.ipp.estg.chatgrupo5.databasa.data

data class UserWithMessageCount(
    val user_Id: String,
    val name: String,
    val bio: String,
    val messageCount: Int
)