package com.bibliogames.app.ui.library

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.bibliogames.app.data.model.LibraryEntry
import com.bibliogames.app.data.model.PlayStatus
import com.bibliogames.app.data.repository.LibraryRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

data class LibraryUiState(
    val isLoading: Boolean = true,
    /** Todos los juegos guardados (sin filtrar). */
    val allEntries: List<LibraryEntry> = emptyList(),
    /** Filtro activo: null = todos. */
    val filter: PlayStatus? = null,
    val error: String? = null,
) {
    val visibleEntries: List<LibraryEntry>
        get() = if (filter == null) allEntries else allEntries.filter { it.status == filter }

    fun countFor(status: PlayStatus?): Int =
        if (status == null) allEntries.size else allEntries.count { it.status == status }
}

/** Lista en tiempo real de los juegos que el usuario ha guardado en su biblioteca. */
@HiltViewModel
class LibraryViewModel @Inject constructor(
    private val libraryRepository: LibraryRepository,
) : ViewModel() {

    private val filter = MutableStateFlow<PlayStatus?>(null)
    private val message = MutableStateFlow<String?>(null)

    private val library = libraryRepository.observeLibrary()
        .map { Result.success(it) }
        .catch { emit(Result.failure(it)) }

    val uiState: StateFlow<LibraryUiState> =
        combine(library, filter, message) { result, currentFilter, msg ->
            LibraryUiState(
                isLoading = false,
                allEntries = result.getOrDefault(emptyList()),
                filter = currentFilter,
                error = msg ?: result.exceptionOrNull()?.let { "No se pudo cargar la biblioteca" },
            )
        }.stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5_000),
            initialValue = LibraryUiState(isLoading = true),
        )

    fun onFilterChange(status: PlayStatus?) {
        filter.value = status
    }

    fun removeGame(gameId: Int) {
        viewModelScope.launch {
            libraryRepository.deleteEntry(gameId)
                .onFailure { message.update { "No se pudo quitar el juego" } }
        }
    }

    fun clearError() {
        message.value = null
    }
}
