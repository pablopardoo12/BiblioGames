
package com.bibliogames.app.ui.detail

import com.bibliogames.app.data.model.PlayStatus
import kotlinx.coroutines.flow.catch
import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import androidx.navigation.toRoute
import com.bibliogames.app.data.model.Game
import com.bibliogames.app.data.model.LibraryEntry
import com.bibliogames.app.data.repository.GameRepository
import com.bibliogames.app.data.repository.LibraryRepository
import com.bibliogames.app.ui.navigation.Detail
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

// Estado de la pantalla de detalle.
data class DetailUiState(
    val gameId: Int,
    val game: Game? = null,
    val entryReady: Boolean = false,
    val saving: Boolean = false,
    val libraryMessage: String? = null,
    val libraryEntry: LibraryEntry? = null,
    val isLoading: Boolean = false,
    val error: String? = null,
)

@HiltViewModel
class DetailViewModel @Inject constructor(
    savedStateHandle: SavedStateHandle,
    private val gameRepository: GameRepository,
    private val libraryRepository: LibraryRepository,
) : ViewModel() {

    // Obtenemos el ID del videojuego seleccionado.
    private val gameId: Int = savedStateHandle.toRoute<Detail>().gameId

    // Estado interno modificable de la pantalla.
    private val _uiState = MutableStateFlow(DetailUiState(gameId = gameId))

    // Estado público que puede consultar la interfaz.
    val uiState: StateFlow<DetailUiState> = _uiState.asStateFlow()

    // Cargamos el videojuego al inicializar el ViewModel.
    init {
        loadGame()
        viewModelScope.launch {
            libraryRepository.observeEntry(gameId)
                .catch { _uiState.update { it.copy(entryReady = false, libraryMessage = "No se pudo leer tu biblioteca") } }
                .collect { entry -> _uiState.update { it.copy(libraryEntry = entry, entryReady = true) } }
        }
    }

    fun save(status: PlayStatus, rating: Float?, review: String) {
        val state = _uiState.value
        val game = state.game ?: return
        if (!state.entryReady || state.saving) return
        val entry = state.libraryEntry ?: LibraryEntry(gameId = gameId)
        val updated = entry.copy(
            gameName = game.name.ifBlank { entry.gameName },
            imageUrl = game.imageUrl ?: entry.imageUrl,
            genres = game.genres.ifEmpty { entry.genres },
            status = status, rating = rating, review = review,
        )
        _uiState.update { it.copy(saving = true, libraryMessage = null) }
        viewModelScope.launch {
            val result = libraryRepository.saveEntry(updated)
            _uiState.update { it.copy(saving = false, libraryMessage =
                if (result.isSuccess) "Cambios guardados" else "No se pudo guardar. Vuelve a intentarlo."
            ) }
        }
    }

    // Obtiene los datos del videojuego desde la API de RAWG.
    fun loadGame() {
        viewModelScope.launch {

            // Indicamos que estamos cargando los datos.
            _uiState.update {
                it.copy(
                    isLoading = true,
                    error = null
                )
            }

            // Solicitamos el videojuego al repositorio.
            gameRepository.getGameDetail(gameId)
                .onSuccess { game ->

                    // Guardamos los datos obtenidos.
                    _uiState.update {
                        it.copy(
                            game = game,
                            isLoading = false
                        )
                    }
                }
                .onFailure {

                    // Gestionamos los errores de carga.
                    _uiState.update {
                        it.copy(
                            isLoading = false,
                            error = "No se pudo cargar el videojuego"
                        )
                    }
                }
        }
    }
}
