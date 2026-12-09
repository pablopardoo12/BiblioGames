package com.bibliogames.app.ui.library

import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Card
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilterChip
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
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import coil3.compose.AsyncImage
import com.bibliogames.app.data.model.LibraryEntry
import com.bibliogames.app.data.model.PlayStatus
import com.bibliogames.app.ui.components.ScreenScaffold
import java.util.Locale

@Composable
fun LibraryScreen(
    onBack: () -> Unit,
    onGameClick: (Int) -> Unit,
    viewModel: LibraryViewModel = hiltViewModel(),
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    var gameToRemove by remember { mutableStateOf<LibraryEntry?>(null) }

    ScreenScaffold(title = "Mi biblioteca", onBack = onBack) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .padding(horizontal = 16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            StatusFilters(
                selected = uiState.filter,
                countFor = uiState::countFor,
                onSelect = viewModel::onFilterChange,
            )

            uiState.error?.let { Text(it, color = MaterialTheme.colorScheme.error) }

            when {
                uiState.isLoading -> CenteredBox { CircularProgressIndicator() }

                uiState.allEntries.isEmpty() -> CenteredBox {
                    EmptyMessage(
                        "Tu biblioteca está vacía.\nEntra en un juego desde el inicio y añádelo para verlo aquí.",
                    )
                }

                uiState.visibleEntries.isEmpty() -> CenteredBox {
                    EmptyMessage("No tienes juegos en esta categoría.")
                }

                // Diseño adaptativo: cada fila mide al menos 360 dp.
                // En un móvil en vertical cabe 1 columna (igual que una lista);
                // en horizontal o en tablet caben 2 o más, y las filas no se estiran.
                else -> LazyVerticalGrid(
                    columns = GridCells.Adaptive(minSize = 360.dp),
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp),
                    modifier = Modifier.fillMaxSize(),
                ) {
                    items(uiState.visibleEntries, key = { it.gameId }) { entry ->
                        LibraryRow(
                            entry = entry,
                            onClick = { onGameClick(entry.gameId) },
                            onRemove = { gameToRemove = entry },
                        )
                    }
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
    Row(
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        modifier = Modifier.horizontalScroll(rememberScrollState()),
    ) {
        options.forEach { status ->
            FilterChip(
                selected = selected == status,
                onClick = { onSelect(status) },
                label = { Text("${status.label()} (${countFor(status)})") },
            )
        }
    }
}

@Composable
private fun LibraryRow(entry: LibraryEntry, onClick: () -> Unit, onRemove: () -> Unit) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick),
    ) {
        Row(
            modifier = Modifier.padding(10.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            AsyncImage(
                model = entry.imageUrl,
                contentDescription = entry.gameName,
                contentScale = ContentScale.Crop,
                modifier = Modifier
                    .size(width = 88.dp, height = 56.dp)
                    .clip(RoundedCornerShape(8.dp)),
            )
            Column(
                modifier = Modifier
                    .weight(1f)
                    .padding(horizontal = 12.dp),
            ) {
                Text(
                    text = entry.gameName,
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.SemiBold,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
                Text(
                    text = entry.status.label(),
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.primary,
                )
                entry.rating?.let {
                    Text(
                        text = String.format(Locale.US, "%.1f ★", it),
                        style = MaterialTheme.typography.bodySmall,
                    )
                }
            }
            TextButton(onClick = onRemove) { Text("Quitar") }
        }
    }
}

@Composable
private fun CenteredBox(content: @Composable () -> Unit) {
    Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) { content() }
}

@Composable
private fun EmptyMessage(text: String) {
    Text(
        text = text,
        style = MaterialTheme.typography.bodyMedium,
        color = MaterialTheme.colorScheme.onSurfaceVariant,
        textAlign = TextAlign.Center,
    )
}

/** Texto en español de cada estado (null = todos). */
private fun PlayStatus?.label(): String = when (this) {
    null -> "Todos"
    PlayStatus.PLAYING -> "Jugando"
    PlayStatus.PLAYED -> "Jugado"
    PlayStatus.PENDING -> "Pendiente"
}