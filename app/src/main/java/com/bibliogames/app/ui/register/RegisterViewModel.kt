package com.bibliogames.app.ui.register

import android.util.Patterns
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.bibliogames.app.data.repository.AuthRepository
import com.google.firebase.auth.FirebaseAuthUserCollisionException
import com.google.firebase.auth.FirebaseAuthWeakPasswordException
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

data class RegisterUiState(
    val name: String = "",
    val email: String = "",
    val password: String = "",
    val repeatPassword: String = "",
    val isLoading: Boolean = false,
    val error: String? = null,
    val isRegistered: Boolean = false,
)

/**
 * ViewModel de la pantalla de registro. Sigue el mismo patrón que LoginViewModel:
 * valida los campos y llama a authRepository.register(...), que crea el usuario en
 * Firebase Auth y su documento en la colección "users" de Firestore.
 */
@HiltViewModel
class RegisterViewModel @Inject constructor(
    private val authRepository: AuthRepository,
) : ViewModel() {

    private val _uiState = MutableStateFlow(RegisterUiState())
    val uiState: StateFlow<RegisterUiState> = _uiState.asStateFlow()

    fun onNameChange(value: String) {
        _uiState.update { it.copy(name = value, error = null) }
    }

    fun onEmailChange(value: String) {
        _uiState.update { it.copy(email = value, error = null) }
    }

    fun onPasswordChange(value: String) {
        _uiState.update { it.copy(password = value, error = null) }
    }

    fun onRepeatPasswordChange(value: String) {
        _uiState.update { it.copy(repeatPassword = value, error = null) }
    }

    fun register() {
        val state = _uiState.value
        val error = validate(state)
        if (error != null) {
            _uiState.update { it.copy(error = error) }
            return
        }
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, error = null) }
            authRepository.register(state.name.trim(), state.email.trim(), state.password)
                .onSuccess {
                    _uiState.update { it.copy(isLoading = false, isRegistered = true) }
                }
                .onFailure { e ->
                    _uiState.update { it.copy(isLoading = false, error = friendlyError(e)) }
                }
        }
    }

    private fun validate(state: RegisterUiState): String? = when {
        state.name.isBlank() -> "Introduce un nombre de usuario"
        state.email.isBlank() -> "Introduce un email"
        !Patterns.EMAIL_ADDRESS.matcher(state.email.trim()).matches() -> "El email no es válido"
        state.password.length < 6 -> "La contraseña debe tener al menos 6 caracteres"
        state.password != state.repeatPassword -> "Las contraseñas no coinciden"
        else -> null
    }

    private fun friendlyError(e: Throwable): String = when (e) {
        is FirebaseAuthUserCollisionException -> "Ya existe una cuenta con ese email"
        is FirebaseAuthWeakPasswordException -> "La contraseña es demasiado débil"
        else -> e.message ?: "Error al crear la cuenta"
    }
}
