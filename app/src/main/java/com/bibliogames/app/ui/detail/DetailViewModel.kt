package com.bibliogames.app.ui.detail

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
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
import javax.inject.Inject

data class DetailUiState(
    val gameId: Int,
    val game: Game? = null,
    val libraryEntry: LibraryEntry? = null,
    val isLoading: Boolean = false,
    val error: String? = null,
)

/**
 * Recibe el parámetro de navegación (gameId) a través del SavedStateHandle.
 * PENDIENTE (persona encargada del detalle): cargar el juego con
 * gameRepository.getGameDetail(gameId) y la nota/reseña con libraryRepository.
 */
@HiltViewModel
class DetailViewModel @Inject constructor(
    savedStateHandle: SavedStateHandle,
    private val gameRepository: GameRepository,
    private val libraryRepository: LibraryRepository,
) : ViewModel() {

    private val gameId: Int = savedStateHandle.toRoute<Detail>().gameId

    private val _uiState = MutableStateFlow(DetailUiState(gameId = gameId))
    val uiState: StateFlow<DetailUiState> = _uiState.asStateFlow()
}
