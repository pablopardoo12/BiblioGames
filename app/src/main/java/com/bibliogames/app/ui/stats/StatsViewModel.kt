package com.bibliogames.app.ui.stats

import androidx.lifecycle.ViewModel
import com.bibliogames.app.data.repository.LibraryRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import javax.inject.Inject

data class StatsUiState(
    val totalGames: Int = 0,
    val gamesByGenre: Map<String, Int> = emptyMap(),
    val ratingDistribution: Map<Int, Int> = emptyMap(),
)

/**
 * PENDIENTE (persona encargada de funcionalidades avanzadas): calcular estadísticas
 * a partir de libraryRepository.observeLibrary() y pintarlas en gráficos.
 */
@HiltViewModel
class StatsViewModel @Inject constructor(
    private val libraryRepository: LibraryRepository,
) : ViewModel() {

    private val _uiState = MutableStateFlow(StatsUiState())
    val uiState: StateFlow<StatsUiState> = _uiState.asStateFlow()
}
