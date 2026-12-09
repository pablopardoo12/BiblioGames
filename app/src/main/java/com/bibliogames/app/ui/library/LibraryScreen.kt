package com.bibliogames.app.ui.library

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.GridItemSpan
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Card
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.bibliogames.app.R
import com.bibliogames.app.data.model.LibraryEntry
import com.bibliogames.app.data.model.PlayStatus
import com.bibliogames.app.ui.components.CatalogMessage
import com.bibliogames.app.ui.components.GameCover
import com.bibliogames.app.ui.components.LoadingMessage
import com.bibliogames.app.ui.components.ScreenScaffold
import com.bibliogames.app.ui.components.StatusBadge
import com.bibliogames.app.ui.components.label
import java.util.Locale

@Composable
fun LibraryScreen(
    bottomBar: @Composable () -> Unit,
    onGameClick: (Int) -> Unit,
    viewModel: LibraryViewModel = hiltViewModel(),
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    var gameToRemove by remember { mutableStateOf<LibraryEntry?>(null) }

    ScreenScaffold(title = "Mi biblioteca", bottomBar = bottomBar) { padding ->
        LazyVerticalGrid(
            columns = GridCells.Adaptive(minSize = 360.dp),
            modifier = Modifier.fillMaxSize().padding(padding),
            contentPadding = PaddingValues(16.dp),
            horizontalArrangement = Arrangement.spacedBy(12.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            item(span = { GridItemSpan(maxLineSpan) }) {
                StatusFilters(uiState.filter, uiState::countFor, viewModel::onFilterChange)
            }
            uiState.error?.let { message ->
                item(span = { GridItemSpan(maxLineSpan) }) {
                    CatalogMessage(message, R.drawable.ic_library, error = true)
                }
            }
            when {
                uiState.isLoading -> item(span = { GridItemSpan(maxLineSpan) }) {
                    LoadingMessage("Cargando biblioteca…")
                }
                uiState.error != null && uiState.allEntries.isEmpty() -> Unit
                uiState.allEntries.isEmpty() -> item(span = { GridItemSpan(maxLineSpan) }) {
                    CatalogMessage("Tu biblioteca está vacía. Añade tu primer juego desde Inicio.", R.drawable.ic_library)
                }
                uiState.visibleEntries.isEmpty() -> item(span = { GridItemSpan(maxLineSpan) }) {
                    CatalogMessage("No tienes juegos en esta categoría. Prueba con otro filtro.", R.drawable.ic_library)
                }
                else -> items(uiState.visibleEntries, key = { it.gameId }) { entry ->
                    LibraryRow(entry, onClick = { onGameClick(entry.gameId) }, onRemove = { gameToRemove = entry })
                }
            }
        }
    }

    // Confirmación antes de quitar un juego de la biblioteca
    gameToRemove?.let { entry ->
        AlertDialog(
            onDismissRequest = { gameToRemove = null },
            title = { Text("Quitar de la biblioteca") },
            text = { Text("¿Seguro que quieres quitar \"${entry.gameName}\" de tu biblioteca?") },
            confirmButton = {
                TextButton(onClick = {
                    viewModel.removeGame(entry.gameId)
                    gameToRemove = null
                }) { Text("Quitar") }
            },
            dismissButton = {
                TextButton(onClick = { gameToRemove = null }) { Text("Cancelar") }
            },
        )
    }
}

@Composable
private fun StatusFilters(
    selected: PlayStatus?,
    countFor: (PlayStatus?) -> Int,
    onSelect: (PlayStatus?) -> Unit,
) {
    val options = listOf<PlayStatus?>(null, PlayStatus.PLAYING, PlayStatus.PLAYED, PlayStatus.PENDING)
    Column {
        Text("Filtrar por estado", Modifier.semantics { heading() }, style = MaterialTheme.typography.titleMedium)
        BoxWithConstraints(Modifier.fillMaxWidth()) {
            val gap = 8.dp
            val chipWidth = with(LocalDensity.current) { 88.sp.toDp() } + 32.dp
            val columns = when {
                maxWidth >= chipWidth * 4 + gap * 3 -> 4
                maxWidth >= chipWidth * 2 + gap -> 2
                else -> 1
            }
            Column {
                options.chunked(columns).forEach { row ->
                    Row(horizontalArrangement = Arrangement.spacedBy(gap)) {
                        row.forEach { status ->
                            FilterChip(
                                selected = selected == status,
                                onClick = { onSelect(status) },
                                modifier = Modifier.weight(1f),
                                label = { Text("${status?.label ?: "Todos"} · ${countFor(status)}") },
                                colors = FilterChipDefaults.filterChipColors(
                                    selectedContainerColor = MaterialTheme.colorScheme.primaryContainer,
                                    selectedLabelColor = MaterialTheme.colorScheme.onPrimaryContainer,
                                ),
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun LibraryRow(entry: LibraryEntry, onClick: () -> Unit, onRemove: () -> Unit) {
    Card(
        onClick = onClick,
        modifier = Modifier.fillMaxWidth(),
    ) {
        Row(
            modifier = Modifier.padding(10.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            GameCover(entry.imageUrl, Modifier.size(84.dp, 72.dp).clip(MaterialTheme.shapes.medium))
            Column(
                modifier = Modifier
                    .weight(1f)
                    .padding(horizontal = 12.dp),
                verticalArrangement = Arrangement.spacedBy(4.dp),
            ) {
                Text(
                    text = entry.gameName,
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.SemiBold,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis,
                )
                StatusBadge(entry.status)
                entry.rating?.let {
                    Text(
                        text = String.format(Locale.US, "%.1f ★", it),
                        style = MaterialTheme.typography.bodySmall,
                    )
                }
            }
            IconButton(onClick = onRemove) {
                Icon(painterResource(R.drawable.ic_delete), contentDescription = "Quitar ${entry.gameName} de la biblioteca")
            }
        }
    }
}
