package pt.ipp.estg.chatgrupo5.ui.components.navigation

object Routes {
    const val LOGIN = "login"
    const val HOME = "home"
    const val PLACES = "home/places"
    const val PEOPLE = "home/people"
    const val USERS = "home/users"
    const val PLACECHAT = "placechat/{placeId}"
    const val MEMBERS = "members/{placeId}"
    const val LEADERBOARD = "leaderboard"
    const val PROFILE = "profile"
    const val SETTINGS = "settings"
    const val PLACE_LEADERBOARD = "placeleaderboard/{placeId}"
    const val CONTACTS = "contacts"
    const val DIRECT_CHAT = "directchat/{contactId}/{contactName}"


    fun directChat(contactId: String, contactName: String) = "directchat/$contactId/$contactName"


    // Funções helper para criar as rotas com argumentos
    fun placeChat(placeId: String) = "placechat/$placeId"
    fun members(placeId: String) = "members/$placeId"
    fun placeLeaderboard(placeId: String) = "placeleaderboard/$placeId"

}

object Graphs {
    const val ROOT = "root_graph"
    const val HOME = "home_graph"
}