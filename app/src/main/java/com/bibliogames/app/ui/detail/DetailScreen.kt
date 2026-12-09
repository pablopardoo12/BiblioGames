package com.bibliogames.app.ui.detail

import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.FilterChip
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.saveable.rememberSaveableStateHolder
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.bibliogames.app.R
import com.bibliogames.app.data.model.Game
import com.bibliogames.app.data.model.PlayStatus
import com.bibliogames.app.ui.components.CatalogMessage
import com.bibliogames.app.ui.components.GameCover
import com.bibliogames.app.ui.components.LoadingMessage
import com.bibliogames.app.ui.components.ScreenScaffold
import com.bibliogames.app.ui.components.label

@Composable
fun DetailScreen(
    onBack: () -> Unit,
    viewModel: DetailViewModel = hiltViewModel(),
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()

    ScreenScaffold(
        title = "Detalle",
        onBack = onBack
    ) { padding ->

        val game = uiState.game

        when {

            // Mostramos un indicador mientras se cargan los datos.
            uiState.isLoading -> {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(padding),
                    contentAlignment = Alignment.Center
                ) {
                    LoadingMessage("Cargando ficha…")
                }
            }

            // Mostramos un mensaje si ocurre algún error.
            uiState.error != null -> {
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(padding)
                        .padding(16.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.Center
                ) {
                    CatalogMessage(uiState.error ?: "No se pudo cargar la ficha.",
                        R.drawable.ic_book_game, onRetry = viewModel::loadGame, error = true)
                }
            }

            // Mostramos la información del videojuego.
            // Diseño adaptativo: medimos el ancho disponible con BoxWithConstraints.
            // - Menos de 600 dp (móvil en vertical): todo en una columna.
            // - 600 dp o más (móvil en horizontal o tablet): dos columnas.
            game != null -> {
                // El borrador pertenece al juego aunque la ficha cambie de columna al girar.
                val infoState = rememberSaveableStateHolder()
                val info: @Composable () -> Unit = {
                    infoState.SaveableStateProvider(game.id) { GameInfo(game, uiState, viewModel::save) }
                }
                BoxWithConstraints(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(padding)
                ) {
                    if (maxWidth < 600.dp) {
                        // Pantalla estrecha: una sola columna con scroll.
                        Column(
                            modifier = Modifier
                                .fillMaxSize()
                                .verticalScroll(rememberScrollState())
                                .padding(16.dp),
                            verticalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            GameHeader(game)
                            HorizontalDivider()
                            info()
                        }
                    } else {
                        // Pantalla ancha: imagen a la izquierda, información a la derecha.
                        // Cada columna tiene su propio scroll.
                        Row(
                            modifier = Modifier
                                .fillMaxSize()
                                .padding(16.dp),
                            horizontalArrangement = Arrangement.spacedBy(24.dp)
                        ) {
                            Column(
                                modifier = Modifier
                                    .weight(1f)
                                    .verticalScroll(rememberScrollState()),
                                verticalArrangement = Arrangement.spacedBy(12.dp)
                            ) {
                                GameHeader(game)
                            }
                            Column(
                                modifier = Modifier
                                    .weight(1f)
                                    .verticalScroll(rememberScrollState()),
                                verticalArrangement = Arrangement.spacedBy(12.dp)
                            ) {
                                info()
                            }
                        }
                    }
                }
            }

            else -> {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(padding),
                    contentAlignment = Alignment.Center
                ) {
                    CatalogMessage("No hay información disponible para este juego.", R.drawable.ic_book_game)
                }
            }
        }
    }
}

/** Imagen, nombre y puntuación de RAWG del videojuego. */
@Composable
private fun GameHeader(game: Game) {
    GameCover(game.imageUrl, Modifier.fillMaxWidth().aspectRatio(16f / 9f).clip(MaterialTheme.shapes.large))

    Text(
        text = game.name,
        style = MaterialTheme.typography.headlineMedium
    )

    // Puntuación de RAWG.
    Text(
        text = game.rating?.let { "RAWG · ★ $it / 5" }
            ?: "Sin puntuación",
        style = MaterialTheme.typography.labelLarge,
        color = MaterialTheme.colorScheme.primary
    )
}

/** Biblioteca del usuario, datos del juego y descripción. */
@Composable
private fun GameInfo(
    game: Game,
    state: DetailUiState,
    save: (PlayStatus, Float?, String) -> Unit,
) {
    Surface(shape = MaterialTheme.shapes.large, color = MaterialTheme.colorScheme.surface) {
        Column(Modifier.fillMaxWidth().padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            LibraryEditor(state, save)
        }
    }
    Text("Ficha técnica", style = MaterialTheme.typography.titleLarge)
    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        GameFact("Lanzamiento", game.released ?: "Desconocido")
        GameFact("Géneros", game.genres.joinToString(", ").ifBlank { "No disponibles" })
        GameFact("Plataformas", game.platforms.joinToString(", ").ifBlank { "No disponibles" })
    }
    HorizontalDivider()

    Text(
        text = "Descripción",
        style = MaterialTheme.typography.titleLarge
    )

    Text(
        text = game.description
            ?: "No hay descripción disponible.",
        style = MaterialTheme.typography.bodyMedium
    )
}

@Composable
private fun GameFact(label: String, value: String) {
    Column {
        Text(label, style = MaterialTheme.typography.labelLarge, color = MaterialTheme.colorScheme.onSurfaceVariant)
        Text(value, style = MaterialTheme.typography.bodyLarge)
    }
}

@Composable
private fun LibraryEditor(state: DetailUiState, save: (PlayStatus, Float?, String) -> Unit) {
    Text("Mi biblioteca", style = MaterialTheme.typography.titleLarge)
    if (!state.entryReady) {
        Text(state.libraryMessage ?: "Cargando tu biblioteca…")
        return
    }
    val entry = state.libraryEntry
    var statusEdit by rememberSaveable(state.gameId, entry?.status) { mutableStateOf<PlayStatus?>(null) }
    var ratingEdit by rememberSaveable(state.gameId, entry?.rating) { mutableStateOf<Int?>(null) }
    var reviewEdit by rememberSaveable(state.gameId, entry?.review) { mutableStateOf<String?>(null) }
    val status = statusEdit ?: entry?.status ?: PlayStatus.PENDING
    // Cero permite quitar la nota; null conserva la nota anterior, incluso si era decimal.
    val rating = ratingEdit?.toFloat()?.takeIf { it > 0 } ?: entry?.rating?.takeIf { ratingEdit == null }
    val review = reviewEdit ?: entry?.review.orEmpty()
    Row(Modifier.horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        listOf(PlayStatus.PLAYED, PlayStatus.PLAYING, PlayStatus.PENDING).forEach { value ->
            FilterChip(selected = status == value, onClick = { statusEdit = value },
                enabled = !state.saving, label = { Text(value.label) })
        }
    }
    Text(rating?.let { "Mi nota · ${it.toString().removeSuffix(".0")}/5" } ?: "Mi nota · Sin puntuar")
    Row(Modifier.horizontalScroll(rememberScrollState())) {
        for (stars in 1..5) {
            IconButton(onClick = { ratingEdit = stars }, enabled = !state.saving) {
                Text(if (stars <= (rating ?: 0f)) "★" else "☆",
                    style = MaterialTheme.typography.titleLarge, color = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.semantics { contentDescription = "$stars de 5 estrellas" })
            }
        }
    }
    if (rating != null) TextButton(onClick = { ratingEdit = 0 }, enabled = !state.saving) { Text("Quitar nota") }
    OutlinedTextField(value = review, onValueChange = { reviewEdit = it },
        enabled = !state.saving, label = { Text("Mi reseña") }, minLines = 2, modifier = Modifier.fillMaxWidth())
    Button(onClick = { save(status, rating, review) }, enabled = !state.saving, modifier = Modifier.fillMaxWidth()) {
        Text(if (state.saving) "Guardando…" else if (entry == null) "Añadir a mi biblioteca" else "Guardar cambios")
    }
    state.libraryMessage?.let { Text(it) }
}
