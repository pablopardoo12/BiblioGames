package com.bibliogames.app.ui.settings

import android.util.Patterns
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.bibliogames.app.data.repository.AppPreferences
import com.bibliogames.app.data.repository.AuthRepository
import com.bibliogames.app.data.repository.ProfileRepository
import com.bibliogames.app.data.repository.Pronouns
import com.bibliogames.app.data.repository.ThemeMode
import com.bibliogames.app.data.repository.UserProfile
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

/** Quita los espacios sobrantes de los campos de texto antes de comparar o guardar. */
internal fun UserProfile.trimmed() = copy(
    name = name.trim(),
    bio = bio.trim(),
    location = location.trim(),
    website = website.trim(),
)

/**
 * Estado de Configuración. "saved" es lo que hay guardado en Firestore y "form"
 * lo que el usuario está escribiendo: si son distintos, hay cambios sin guardar.
 */
data class SettingsUiState(
    val saved: UserProfile,
    val form: UserProfile = saved,
    val email: String = "",
    val loading: Boolean = true,
    val loadError: Boolean = false,
    val saving: Boolean = false,
    val sendingReset: Boolean = false,
    val message: String? = null,
) {
    val hasChanges get() = form.trimmed() != saved

    val nameError: String?
        get() = form.name.trim().let {
            when {
                it.isEmpty() -> "El nombre no puede estar vacío."
                it.length > 60 -> "Máximo 60 caracteres."
                it.any(Char::isISOControl) -> "El nombre contiene caracteres no válidos."
                else -> null
            }
        }
    val locationError get() = if (form.location.trim().length > 60) "Máximo 60 caracteres." else null
    val websiteError: String?
        get() = form.website.trim().let {
            when {
                it.length > 100 -> "Máximo 100 caracteres."
                it.isNotEmpty() && !Patterns.WEB_URL.matcher(it).matches() -> "Escribe una dirección web válida."
                else -> null
            }
        }
    val bioError get() = if (form.bio.trim().length > 280) "Máximo 280 caracteres." else null

    val isValid get() = listOf(nameError, locationError, websiteError, bioError).all { it == null }
    val canSave get() = !loading && !loadError && !saving && hasChanges && isValid
}

@HiltViewModel
class SettingsViewModel @Inject constructor(
    private val authRepository: AuthRepository,
    private val profiles: ProfileRepository,
    private val preferences: AppPreferences,
) : ViewModel() {
    private val uid = authRepository.currentUserId
    private val fallbackName = authRepository.currentUserName?.trim().orEmpty().ifBlank { "Jugador" }

    private val state = MutableStateFlow(
        SettingsUiState(saved = UserProfile(fallbackName), email = authRepository.currentUserEmail.orEmpty())
    )
    val uiState = state.asStateFlow()

    /** El tema es una preferencia del dispositivo y se aplica al momento, sin pulsar "Guardar". */
    val themeMode: StateFlow<ThemeMode> = preferences.themeMode

    init {
        load()
    }

    fun load() {
        if (uid == null) {
            state.update { it.copy(loading = false, loadError = true) }
            return
        }
        state.update { it.copy(loading = true, loadError = false) }
        viewModelScope.launch {
            try {
                val profile = profiles.load(uid, fallbackName)
                state.update { it.copy(saved = profile, form = profile, loading = false) }
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                state.update { it.copy(loading = false, loadError = true) }
            }
        }
    }

    fun onNameChange(value: String) = updateForm { it.copy(name = value) }
    fun onBioChange(value: String) = updateForm { it.copy(bio = value) }
    fun onLocationChange(value: String) = updateForm { it.copy(location = value) }
    fun onWebsiteChange(value: String) = updateForm { it.copy(website = value) }
    fun onPronounsChange(value: Pronouns) = updateForm { it.copy(pronouns = value) }

    private fun updateForm(change: (UserProfile) -> UserProfile) {
        if (!state.value.saving) state.update { it.copy(form = change(it.form)) }
    }

    fun save() {
        val current = state.value
        if (uid == null || !current.canSave) return
        val profile = current.form.trimmed()
        state.update { it.copy(saving = true) }
        viewModelScope.launch {
            try {
                profiles.saveSettings(uid, profile)
                state.update { it.copy(saved = profile, form = profile, saving = false, message = "Cambios guardados.") }
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                state.update {
                    it.copy(saving = false, message = "No se pudo guardar. Revisa la conexión y vuelve a intentarlo.")
                }
            }
        }
    }

    fun sendPasswordReset() {
        if (state.value.sendingReset) return
        state.update { it.copy(sendingReset = true) }
        viewModelScope.launch {
            val result = authRepository.sendPasswordReset()
            state.update {
                it.copy(
                    sendingReset = false,
                    message = if (result.isSuccess) "Te hemos enviado un correo a ${it.email} para cambiar la contraseña."
                    else "No se pudo enviar el correo. Inténtalo de nuevo más tarde.",
                )
            }
        }
    }

    fun setThemeMode(mode: ThemeMode) = preferences.setThemeMode(mode)

    fun messageShown() = state.update { it.copy(message = null) }

    fun logout() = authRepository.logout()
}
