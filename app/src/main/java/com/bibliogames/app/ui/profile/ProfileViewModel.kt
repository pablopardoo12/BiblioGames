package com.bibliogames.app.ui.profile

import android.net.Uri
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.bibliogames.app.data.model.LibraryEntry
import com.bibliogames.app.data.model.PlayStatus
import com.bibliogames.app.data.repository.AuthRepository
import com.bibliogames.app.data.repository.LibraryRepository
import com.bibliogames.app.data.repository.ProfilePhotoStore
import com.bibliogames.app.data.repository.ProfileRepository
import com.bibliogames.app.data.repository.UserProfile
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.io.File
import javax.inject.Inject

enum class ProfileEditor { IDENTITY, FAVORITES }

data class ProfileUiState(
    val profile: UserProfile,
    val profileLoading: Boolean = true,
    val profileError: Boolean = false,
    val entries: List<LibraryEntry> = emptyList(),
    val isLoading: Boolean = true,
    val error: String? = null,
    val editor: ProfileEditor? = null,
    val saving: Boolean = false,
    val editError: String? = null,
    val photo: File? = null,
    val photoBusy: Boolean = false,
    val photoError: String? = null,
) {
    val favorites get() = profile.favoriteIds.mapNotNull { id -> entries.find { it.gameId == id } }
    val recentGames get() = entries.take(5)
    fun count(status: PlayStatus) = entries.count { it.status == status }
}

@HiltViewModel
class ProfileViewModel @Inject constructor(
    private val authRepository: AuthRepository,
    private val libraryRepository: LibraryRepository,
    private val profiles: ProfileRepository,
    private val photos: ProfilePhotoStore,
) : ViewModel() {
    private val uid = authRepository.currentUserId
    private val fallbackName = authRepository.currentUserName?.trim().orEmpty().ifBlank { "Jugador" }
    private val state = MutableStateFlow(ProfileUiState(UserProfile(fallbackName), photo = uid?.let(photos::current)))
    val uiState = state.asStateFlow()

    init {
        loadProfile()
        observeLibrary()
    }

    fun retry() {
        if (state.value.profileError) loadProfile()
        if (state.value.error != null) observeLibrary()
    }

    private fun loadProfile() {
        if (uid == null) {
            state.update { it.copy(profileLoading = false, profileError = true) }
            return
        }
        state.update { it.copy(profileLoading = true, profileError = false) }
        viewModelScope.launch {
            try {
                val profile = profiles.load(uid, fallbackName)
                state.update { it.copy(profile = profile, profileLoading = false) }
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                state.update { it.copy(profileLoading = false, profileError = true) }
            }
        }
    }

    /** Recarga el perfil sin mostrar "Cargando" (por ejemplo, al volver de Configuración). */
    fun refreshProfile() {
        val id = uid ?: return
        if (state.value.profileLoading || state.value.saving) return
        viewModelScope.launch {
            try {
                val profile = profiles.load(id, fallbackName)
                state.update { it.copy(profile = profile, profileError = false) }
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                // Si falla, se mantiene el perfil que ya se estaba mostrando.
            }
        }
    }

    private fun observeLibrary() {
        state.update { it.copy(isLoading = true, error = null) }
        viewModelScope.launch {
            libraryRepository.observeLibrary()
                .catch { state.update { it.copy(isLoading = false, error = "No se pudo cargar tu biblioteca.") } }
                .collect { entries -> state.update { it.copy(entries = entries, isLoading = false) } }
        }
    }

    fun edit(editor: ProfileEditor?) {
        if (editor == null || !state.value.saving) state.update { it.copy(editor = editor, editError = null) }
    }

    fun saveIdentity(name: String, bio: String) {
        if (uid == null) return
        val cleanName = name.trim()
        val cleanBio = bio.trim()
        if (cleanName.length !in 1..60 || cleanBio.length > 280 || cleanName.any { it.isISOControl() }) {
            state.update { it.copy(editError = "Usa un nombre de 1 a 60 caracteres y una biografía de hasta 280.") }
            return
        }
        save {
            profiles.saveIdentity(uid, cleanName, cleanBio)
            state.update { it.copy(profile = it.profile.copy(name = cleanName, bio = cleanBio)) }
        }
    }

    fun saveFavorites(ids: List<Int>) {
        if (uid == null) return
        val available = state.value.entries.map { it.gameId }.toSet()
        if (ids.size > 4 || ids.distinct() != ids || !available.containsAll(ids)) {
            state.update { it.copy(editError = "Selecciona hasta cuatro juegos que sigan en tu biblioteca.") }
            return
        }
        save {
            profiles.saveFavorites(uid, ids)
            state.update { it.copy(profile = it.profile.copy(favoriteIds = ids)) }
        }
    }

    private fun save(action: suspend () -> Unit) {
        if (state.value.saving) return
        state.update { it.copy(saving = true, editError = null) }
        viewModelScope.launch {
            try {
                action()
                state.update { it.copy(editor = null, saving = false) }
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                state.update { it.copy(saving = false, editError = "No se pudo guardar. Revisa la conexión y vuelve a intentarlo.") }
            }
        }
    }

    fun prepareCamera() = photos.prepareCamera(checkNotNull(uid))
    fun cancelCamera() { uid?.let(photos::discardCapture) }
    fun photoUnavailable() {
        state.update { it.copy(photoError = "No se pudo abrir la cámara o el selector de fotos.") }
    }

    fun importPhoto(uri: Uri?) = changePhoto { photos.importPhoto(checkNotNull(uid), uri) }
    fun removePhoto() = changePhoto {
        photos.remove(checkNotNull(uid))
        null
    }

    private fun changePhoto(action: () -> File?) {
        if (state.value.photoBusy) return
        state.update { it.copy(photoBusy = true, photoError = null) }
        viewModelScope.launch {
            try {
                val file = withContext(Dispatchers.IO) { action() }
                state.update { it.copy(photo = file, photoBusy = false) }
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                state.update { it.copy(photoBusy = false, photoError = "No se pudo cambiar la foto. Usa una imagen válida de hasta 32 MB.") }
            }
        }
    }

}
