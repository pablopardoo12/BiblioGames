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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilterChip
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import coil3.compose.AsyncImage
import com.bibliogames.app.data.model.Game
import com.bibliogames.app.data.model.PlayStatus
import com.bibliogames.app.ui.components.ScreenScaffold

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
                    CircularProgressIndicator()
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
                    Text(
                        text = uiState.error ?: "Error desconocido",
                        color = MaterialTheme.colorScheme.error
                    )

                    Button(
                        onClick = { viewModel.loadGame() }
                    ) {
                        Text("Reintentar")
                    }
                }
            }

            // Mostramos la información del videojuego.
            // Diseño adaptativo: medimos el ancho disponible con BoxWithConstraints.
            // - Menos de 600 dp (móvil en vertical): todo en una columna.
            // - 600 dp o más (móvil en horizontal o tablet): dos columnas.
            game != null -> {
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
                            GameInfo(game, uiState, viewModel::save)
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
                                GameInfo(game, uiState, viewModel::save)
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
                    Text("No hay información disponible")
                }
            }
        }
    }
}

/** Imagen, nombre y puntuación de RAWG del videojuego. */
@Composable
private fun GameHeader(game: Game) {
    // Imagen del videojuego.
    AsyncImage(
        model = game.imageUrl,
        contentDescription = game.name,
        contentScale = ContentScale.Crop,
        modifier = Modifier
            .fillMaxWidth()
            .aspectRatio(16f / 9f)
            .clip(RoundedCornerShape(12.dp))
    )

    // Nombre del videojuego.
    Text(
        text = game.name,
        style = MaterialTheme.typography.headlineMedium
    )

    // Puntuación de RAWG.
    Text(
        text = game.rating?.let { "RAWG · ★ $it / 5" }
            ?: "Sin puntuación",
        style = MaterialTheme.typography.titleLarge,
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
    LibraryEditor(state, save)
    HorizontalDivider()

    // Fecha de lanzamiento.
    Text(
        text = "Fecha de lanzamiento",
        style = MaterialTheme.typography.titleMedium
    )

    Text(
        text = game.released ?: "Desconocida",
        style = MaterialTheme.typography.bodyMedium
    )

    // Géneros.
    Text(
        text = "Géneros",
        style = MaterialTheme.typography.titleMedium
    )

    Text(
        text = game.genres.joinToString(", ")
            .ifBlank { "No disponibles" }
    )

    // Plataformas.
    Text(
        text = "Plataformas",
        style = MaterialTheme.typography.titleMedium
    )

    Text(
        text = game.platforms.joinToString(", ")
            .ifBlank { "No disponibles" }
    )

    HorizontalDivider()

    // Descripción del videojuego.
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
        listOf(PlayStatus.PLAYED to "Jugado", PlayStatus.PLAYING to "Jugando", PlayStatus.PENDING to "Pendiente")
            .forEach { (value, label) ->
                FilterChip(selected = status == value, onClick = { statusEdit = value },
                    enabled = !state.saving, label = { Text(label) })
            }
    }
    Text(rating?.let { "Mi nota · ${it.toString().removeSuffix(".0")}/5" } ?: "Mi nota · Sin puntuar")
    Row(Modifier.horizontalScroll(rememberScrollState())) {
        for (stars in 1..5) {
            TextButton(onClick = { ratingEdit = stars }, enabled = !state.saving) {
                Text(if (stars <= (rating ?: 0f)) "★" else "☆",
                    modifier = Modifier.semantics { contentDescription = "$stars de 5 estrellas" })
            }
        }
    }
    if (rating != null) TextButton(onClick = { ratingEdit = 0 }, enabled = !state.saving) { Text("Quitar nota") }
    OutlinedTextField(value = review, onValueChange = { reviewEdit = it },
        enabled = !state.saving, label = { Text("Mi reseña") }, modifier = Modifier.fillMaxWidth())
    Button(onClick = { save(status, rating, review) }, enabled = !state.saving) {
        Text(if (state.saving) "Guardando…" else if (entry == null) "Añadir a mi biblioteca" else "Guardar cambios")
    }
    state.libraryMessage?.let { Text(it) }
}