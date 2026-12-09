package com.bibliogames.app.ui.home

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.bibliogames.app.data.model.Game
import com.bibliogames.app.data.repository.GameRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.Job
import kotlinx.coroutines.ensureActive
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

data class HomeUiState(
    val games: List<Game> = emptyList(),
    val searchQuery: String = "",
    val isLoading: Boolean = false,
    val error: String? = null,
)

@HiltViewModel
class HomeViewModel @Inject constructor(
    private val gameRepository: GameRepository,
) : ViewModel() {

    private val _uiState = MutableStateFlow(HomeUiState())
    val uiState: StateFlow<HomeUiState> = _uiState.asStateFlow()
    private var searchJob: Job? = null

    init {
        loadGames()
    }

    // Carga los juegos de RAWG. Si hay texto en el buscador, filtra por nombre;
    // si está vacío, devuelve los juegos populares.
    fun loadGames() {
        searchJob?.cancel()
        val query = _uiState.value.searchQuery
        searchJob = viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, error = null) }
            val result = gameRepository.getGames(search = query)
            // El repositorio usa runCatching y puede devolver la cancelación como fallo.
            ensureActive()
            result.onSuccess { games ->
                _uiState.update { it.copy(isLoading = false, games = games) }
            }.onFailure { e ->
                _uiState.update { it.copy(isLoading = false, error = e.message ?: "Error al cargar los juegos") }
            }
        }
    }

    // Guarda en el estado lo que el usuario escribe en el buscador.
    fun onSearchQueryChange(value: String) {
        _uiState.update { it.copy(searchQuery = value) }
    }

    // Borra la búsqueda y vuelve a cargar los juegos populares.
    fun clearSearch() {
        _uiState.update { it.copy(searchQuery = "") }
        loadGames()
    }
}
