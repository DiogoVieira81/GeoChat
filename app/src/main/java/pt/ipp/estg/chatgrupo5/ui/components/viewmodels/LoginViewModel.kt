package pt.ipp.estg.chatgrupo5.ui.components.viewmodels

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.google.firebase.firestore.FirebaseFirestore
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import pt.ipp.estg.chatgrupo5.auth.AuthRepository
import pt.ipp.estg.chatgrupo5.auth.AuthResult
import pt.ipp.estg.chatgrupo5.database.AppDatabase
import pt.ipp.estg.chatgrupo5.database.User
import pt.ipp.estg.chatgrupo5.repository.UserRepository

data class LoginState(
    val email: String = "",
    val password: String = "",
    val isPasswordVisible: Boolean = false,
    val isLoading: Boolean = false,
    val emailError: String? = null,
    val passwordError: String? = null,
    val loginError: String? = null
) {
    val isFormValid: Boolean
        get() = emailError == null && passwordError == null && email.isNotBlank() && password.isNotBlank()
}

class LoginViewModel(application: Application) : AndroidViewModel(application) {

    private val _state = MutableStateFlow(LoginState())
    val state: StateFlow<LoginState> = _state.asStateFlow()

    private val authRepository = AuthRepository()
    private val userRepository: UserRepository

    init {
        val db = AppDatabase.getDatabase(application)
        val firestore = FirebaseFirestore.getInstance()
        userRepository = UserRepository(db.getUserDao(), firestore)
    }

    fun onEmailChanged(email: String) {
        _state.update { it.copy(email = email, emailError = null) }
    }

    fun onPasswordChanged(password: String) {
        _state.update { it.copy(password = password, passwordError = null) }
    }

    fun onTogglePasswordVisibility() {
        _state.update { it.copy(isPasswordVisible = !it.isPasswordVisible) }
    }

    fun onLogin() {
        val current = _state.value

        if (current.email.isBlank()) {
            _state.update { it.copy(emailError = "Email cannot be empty") }
            return
        }

        if (current.password.length < 6) {
            _state.update { it.copy(passwordError = "Password must be at least 6 characters") }
            return
        }

        login()
    }

    fun onRegister() {
        val current = _state.value

        if (current.email.isBlank()) {
            _state.update { it.copy(emailError = "Email cannot be empty") }
            return
        }

        if (current.password.length < 6) {
            _state.update { it.copy(passwordError = "Password must be at least 6 characters") }
            return
        }

        register()
    }

    private fun login() = viewModelScope.launch {
        _state.update { it.copy(isLoading = true) }

        when (val result = authRepository.login(_state.value.email, _state.value.password)) {
            is AuthResult.Error -> {
                _state.update { it.copy(isLoading = false, loginError = result.message) }
            }

            is AuthResult.Success -> {
                val localUser = User(
                    user_Id = result.user.uid,
                    name = result.user.email ?: "",
                    email = result.user.email ?: "",
                    bio = ""
                )
                userRepository.insertUser(localUser)

                _state.update { it.copy(isLoading = false) }
            }
        }
    }

    private fun register() = viewModelScope.launch {
        _state.update { it.copy(isLoading = true) }

        when (val result = authRepository.register(_state.value.email, _state.value.password)) {
            is AuthResult.Error -> {
                _state.update { it.copy(isLoading = false, loginError = result.message) }
            }

            is AuthResult.Success -> {
                val localUser = User(
                    user_Id = result.user.uid,
                    name = result.user.email ?: "",
                    email = result.user.email ?: "",
                    bio = ""
                )
                userRepository.insertUser(localUser)

                _state.update { it.copy(isLoading = false) }
            }
        }
    }
}
