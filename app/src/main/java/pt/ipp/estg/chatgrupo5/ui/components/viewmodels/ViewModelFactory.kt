package pt.ipp.estg.chatgrupo5.ui.components.viewmodels

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import pt.ipp.estg.chatgrupo5.databasa.data.UserDao
import pt.ipp.estg.chatgrupo5.repository.MessageRepository
import pt.ipp.estg.chatgrupo5.repository.PlaceRepository
import pt.ipp.estg.chatgrupo5.repository.UserRepository

class ViewModelFactory(
    private val userRepository: UserRepository,
    private val placeRepository: PlaceRepository,
    private val messageRepository: MessageRepository,
    private val userDao: UserDao
) : ViewModelProvider.Factory {

    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        return when {
            modelClass.isAssignableFrom(PlaceChatViewModel::class.java) -> {
                PlaceChatViewModel(messageRepository) as T
            }
            modelClass.isAssignableFrom(LeaderboardViewModel::class.java) -> {
                LeaderboardViewModel(userDao) as T
            }
            modelClass.isAssignableFrom(PlaceLeaderboardViewModel::class.java) -> { // 🔹 NOVO
                PlaceLeaderboardViewModel(userDao) as T
            }
            modelClass.isAssignableFrom(PlacesViewModel::class.java) -> {
                PlacesViewModel(placeRepository) as T
            }
            modelClass.isAssignableFrom(MembersViewModel::class.java) -> {
                MembersViewModel(userDao) as T
            }
            modelClass.isAssignableFrom(ProfileViewModel::class.java) -> {
                ProfileViewModel(userRepository) as T
            }
            else -> throw IllegalArgumentException("Unknown ViewModel class")
        }
    }
}