package com.bibliogames.app.ui.profile

import androidx.lifecycle.ViewModel
import com.bibliogames.app.data.repository.AuthRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import javax.inject.Inject

data class ProfileUiState(
    val userName: String? = null,
)

/**
 * PENDIENTE (persona encargada de perfil/ajustes): foto de perfil con cámara,
 * ajustes (tema, notificaciones...) y datos del usuario.
 */
@HiltViewModel
class ProfileViewModel @Inject constructor(
    private val authRepository: AuthRepository,
) : ViewModel() {

    private val _uiState = MutableStateFlow(ProfileUiState(userName = authRepository.currentUserName))
    val uiState: StateFlow<ProfileUiState> = _uiState.asStateFlow()

    fun logout() {
        authRepository.logout()
    }
}
