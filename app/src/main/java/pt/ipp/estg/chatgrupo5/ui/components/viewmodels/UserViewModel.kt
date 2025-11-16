package pt.ipp.estg.chatgrupo5.ui.components.viewmodels

import android.util.Log
import androidx.lifecycle.LiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.google.firebase.Firebase
import com.google.firebase.firestore.firestore
import kotlinx.coroutines.launch
import kotlinx.coroutines.tasks.await
import pt.ipp.estg.chatgrupo5.databasa.data.User
import pt.ipp.estg.chatgrupo5.repository.UserRepository

class UserViewModel(
    private val repository: UserRepository
) : ViewModel() {

    val users: LiveData<List<User>> = repository.getAllUsers()

    fun syncUsersFromFirebase() {
        viewModelScope.launch {
            try {
                val db = Firebase.firestore
                val snapshot = db.collection("users").get().await()

                snapshot.documents.forEach { doc ->
                    val userId = doc.id
                    val name = doc.getString("name") ?: "Unknown"
                    val bio = doc.getString("bio") ?: ""

                    val user = User(userId, name, bio)
                    repository.insertUser(user)
                }
            } catch (e: Exception) {
                Log.e("UserViewModel", "Erro ao sincronizar users", e)
            }
        }
    }
}