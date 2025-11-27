package pt.ipp.estg.chatgrupo5.auth

import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.FirebaseAuthInvalidCredentialsException
import kotlinx.coroutines.tasks.await

class AuthRepository {
    private val firebaseAuth: FirebaseAuth = FirebaseAuth.getInstance()

    suspend fun login(email: String, password: String): AuthResult {
        return try {
            val result = firebaseAuth.signInWithEmailAndPassword(email, password).await()
            result.user?.let { AuthResult.Success(it) }
                ?: AuthResult.Error("Login succeeded but user is null.")
        } catch (loginError: Exception) {
            val message = when (loginError) {
                is FirebaseAuthInvalidCredentialsException -> "Incorrect credentials."
                else -> loginError.message ?: "Login failed."
            }
            AuthResult.Error(message)
        }
    }

    suspend fun register(email: String, password: String): AuthResult {
        return try {
            val result = firebaseAuth.createUserWithEmailAndPassword(email, password).await()

            result.user?.let { AuthResult.Success(it) }
                ?: AuthResult.Error("Registration succeeded but user is null.")
        } catch (registerError: Exception) {
            AuthResult.Error("Registration failed.")
        }
    }
}