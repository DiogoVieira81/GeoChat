package pt.ipp.estg.chatgrupo5.repository

import android.util.Log
import androidx.lifecycle.LiveData
import androidx.lifecycle.liveData
import androidx.lifecycle.viewModelScope
import com.google.firebase.Firebase
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.firestore
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.tasks.await
import pt.ipp.estg.chatgrupo5.database.User
import pt.ipp.estg.chatgrupo5.database.UserDao
import kotlin.String

class UserRepository(private val userDao: UserDao, private val firestore: FirebaseFirestore) {
    companion object {
        private const val TAG = "FirebaseProfile"
        private const val COLLECTION_PROFILES = "profiles"
    }

    fun getAllUsers(): LiveData<List<User>> { // 🔹 ADICIONA
        return userDao.getUsers()
    }

    fun getUser(userId: String): LiveData<User?> = liveData(Dispatchers.IO) {
        emit(userDao.getOneUser(userId))
    }

    suspend fun getUserSync(userId: String): User? {
        return userDao.getUserSync(userId)
    }

    suspend fun insertUser(user: User): Long {
        firestore.collection(COLLECTION_PROFILES)
            .document(user.user_Id)
            .set(
                hashMapOf(
                    "user_Id" to user.user_Id,
                    "name" to (user.name ?: "User"),
                    "email" to (user.email ?: ""),
                    "bio" to (user.bio ?: ""),
                )
            ).await()

        return userDao.insert(user)
    }

    suspend fun updateUser(user: User) {
        userDao.update(user)
    }

    suspend fun deleteUser(user: User): Int {
        return userDao.delete(user)
    }

//    fun syncUsersFromFirebase() {
//        viewModelScope.launch {
//            try {
//                val db = Firebase.firestore
//                val snapshot = db.collection("users").get().await()
//
//                snapshot.documents.forEach { doc ->
//                    val userId = doc.id
//                    val name = doc.getString("name") ?: "Unknown"
//                    val bio = doc.getString("bio") ?: ""
//
//                    val user = User(userId, email, name, bio)
//                    repository.insertUser(user)
//                }
//            } catch (e: Exception) {
//                Log.e("UserViewModel", "Erro ao sincronizar users", e)
//            }
//        }
//    }
}