package com.bibliogames.app.ui.home

import androidx.lifecycle.ViewModel
import com.bibliogames.app.data.model.Game
import com.bibliogames.app.data.repository.GameRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import javax.inject.Inject

data class HomeUiState(
    val games: List<Game> = emptyList(),
    val searchQuery: String = "",
    val isLoading: Boolean = false,
    val error: String? = null,
)

/**
 * PENDIENTE (persona encargada del inicio): cargar juegos con
 * gameRepository.getGames() en el init y gestionar búsqueda y errores.
 */
@HiltViewModel
class HomeViewModel @Inject constructor(
    private val gameRepository: GameRepository,
) : ViewModel() {

    private val _uiState = MutableStateFlow(HomeUiState())
    val uiState: StateFlow<HomeUiState> = _uiState.asStateFlow()
}
