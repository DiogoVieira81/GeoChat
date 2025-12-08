package pt.ipp.estg.chatgrupo5.ui.components.viewmodels

import android.app.Application
import android.util.Log
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.LiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.google.firebase.Firebase
import com.google.firebase.firestore.firestore
import kotlinx.coroutines.launch
import kotlinx.coroutines.tasks.await
import pt.ipp.estg.chatgrupo5.database.AppDatabase
import pt.ipp.estg.chatgrupo5.database.User
import pt.ipp.estg.chatgrupo5.repository.UserRepository

class UserViewModel(application: Application) : AndroidViewModel(application) {
    private val repository: UserRepository

    init {
        val db = AppDatabase.getDatabase(application)
        val userDao = db.getUserDao()
        repository = UserRepository(userDao)
    }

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