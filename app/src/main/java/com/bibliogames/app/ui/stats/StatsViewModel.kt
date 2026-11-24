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
    /** true cuando la biblioteca está vacía y se muestran datos de ejemplo. */
    val isDemo: Boolean = false,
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
        .map { library ->
            if (library.isEmpty()) computeStats(DEMO_LIBRARY, isDemo = true)
            else computeStats(library, isDemo = false)
        }
        .catch { emit(computeStats(DEMO_LIBRARY, isDemo = true)) }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5_000),
            initialValue = StatsUiState(isLoading = true),
        )

    private fun computeStats(library: List<LibraryEntry>, isDemo: Boolean): StatsUiState {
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
            isDemo = isDemo,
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

    private companion object {
        /** Biblioteca de ejemplo para ver la pantalla mientras el usuario no tenga juegos. */
        val DEMO_LIBRARY = listOf(
            LibraryEntry(3498, "Grand Theft Auto V", "https://media.rawg.io/media/games/20a/20aa03a10cda45239fe22d035c0ebe64.jpg", listOf("Action", "Adventure"), PlayStatus.PLAYED, 4.5f),
            LibraryEntry(3328, "The Witcher 3: Wild Hunt", "https://media.rawg.io/media/games/618/618c2031a07bbff6b4f611f10b6bcdbc.jpg", listOf("Action", "RPG"), PlayStatus.PLAYED, 5f),
            LibraryEntry(4200, "Portal 2", "https://media.rawg.io/media/games/2ba/2bac0e87cf45e5b508f227d281c9252a.jpg", listOf("Shooter", "Puzzle"), PlayStatus.PLAYED, 5f),
            LibraryEntry(4291, "Counter-Strike: Global Offensive", "https://media.rawg.io/media/games/736/73619bd336c894d6941d926bfd563946.jpg", listOf("Action", "Shooter"), PlayStatus.PLAYING, 3.5f),
            LibraryEntry(5286, "Tomb Raider", "https://media.rawg.io/media/games/021/021c4e21a1824d2526f925eff6324653.jpg", listOf("Action", "Adventure"), PlayStatus.PLAYED, 4f),
            LibraryEntry(12020, "Left 4 Dead 2", "https://media.rawg.io/media/games/d58/d588947d4286e7b5e0e12e1bea7d9844.jpg", listOf("Action", "Shooter"), PlayStatus.PLAYING, 4f),
            LibraryEntry(5679, "The Elder Scrolls V: Skyrim", "https://media.rawg.io/media/games/7cf/7cfc9220b401b7a300e409e539c9afd5.jpg", listOf("Action", "RPG"), PlayStatus.PENDING, null),
            LibraryEntry(28, "Red Dead Redemption 2", "https://media.rawg.io/media/games/511/5118aff5091cb3efec399c808f8c598f.jpg", listOf("Action", "Adventure"), PlayStatus.PENDING, null),
            LibraryEntry(13536, "Portal", "https://media.rawg.io/media/games/7fa/7fa0b586293c5861ee32490e953a4996.jpg", listOf("Puzzle", "Adventure"), PlayStatus.PLAYED, 3f),
        )
    }
}
