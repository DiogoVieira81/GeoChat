package pt.ipp.estg.chatgrupo5.auth

import com.google.firebase.auth.FirebaseAuth

object UserSession {
    private val auth = FirebaseAuth.getInstance()

    val currentUserId: String
        get() = auth.currentUser?.uid ?: ""

    val isLoggedIn: Boolean
        get() = auth.currentUser != null

    val currentUserEmail: String?
        get() = auth.currentUser?.email
}