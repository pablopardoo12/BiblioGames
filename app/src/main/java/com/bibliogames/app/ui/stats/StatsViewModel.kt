package com.bibliogames.app.ui.stats

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.bibliogames.app.data.model.LibraryEntry
import com.bibliogames.app.data.model.PlayStatus
import com.bibliogames.app.data.repository.LibraryRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import javax.inject.Inject
import kotlin.math.roundToInt

data class StatsUiState(
    val isLoading: Boolean = true,
    val error: String? = null,
    val totalGames: Int = 0,
    val playedCount: Int = 0,
    val playingCount: Int = 0,
    val pendingCount: Int = 0,
    val averageRating: Float? = null,
    /** Género -> número de juegos, ordenado de mayor a menor. */
    val gamesByGenre: Map<String, Int> = emptyMap(),
    /** Estrellas (1..5) -> número de juegos con esa nota. */
    val ratingDistribution: Map<Int, Int> = emptyMap(),
    val topRated: List<LibraryEntry> = emptyList(),
)

/**
 * Calcula las estadísticas a partir de libraryRepository.observeLibrary().
 * Se actualiza solo cada vez que cambia la biblioteca del usuario en Firestore.
 */
@HiltViewModel
class StatsViewModel @Inject constructor(
    libraryRepository: LibraryRepository,
) : ViewModel() {

    val uiState: StateFlow<StatsUiState> = libraryRepository.observeLibrary()
        .map { computeStats(it) }
        .catch { emit(StatsUiState(isLoading = false, error = "No se pudieron cargar las estadísticas")) }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5_000),
            initialValue = StatsUiState(isLoading = true),
        )

    private fun computeStats(library: List<LibraryEntry>): StatsUiState {
        val rated = library.filter { it.rating != null && it.rating > 0f }

        val byGenre = library
            .flatMap { entry -> entry.genres.ifEmpty { listOf("Sin género") } }
            .groupingBy { it }
            .eachCount()
            .entries
            .sortedByDescending { it.value }
            .associate { it.key to it.value }

        val distribution = (1..5).associateWith { stars ->
            rated.count { it.rating!!.roundToInt().coerceIn(1, 5) == stars }
        }

        return StatsUiState(
            isLoading = false,
            totalGames = library.size,
            playedCount = library.count { it.status == PlayStatus.PLAYED },
            playingCount = library.count { it.status == PlayStatus.PLAYING },
            pendingCount = library.count { it.status == PlayStatus.PENDING },
            averageRating = rated.map { it.rating!! }.average().toFloat().takeIf { rated.isNotEmpty() },
            gamesByGenre = byGenre,
            ratingDistribution = distribution,
            topRated = rated.sortedByDescending { it.rating }.take(3),
        )
    }
}
