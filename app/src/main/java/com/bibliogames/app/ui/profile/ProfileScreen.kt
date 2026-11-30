package com.bibliogames.app.ui.profile

import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Spacer
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.OutlinedButton
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.text.style.TextOverflow
import coil3.compose.AsyncImage
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.Card
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.LifecycleResumeEffect
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import coil3.compose.SubcomposeAsyncImage
import com.bibliogames.app.R
import com.bibliogames.app.data.model.LibraryEntry
import com.bibliogames.app.data.model.PlayStatus
import com.bibliogames.app.data.repository.Pronouns
import com.bibliogames.app.ui.components.ScreenScaffold
import java.text.DateFormat
import java.util.Date

@Composable
fun ProfileScreen(
    onBack: () -> Unit,
    onSettingsClick: () -> Unit,
    onGameClick: (Int) -> Unit,
    viewModel: ProfileViewModel = hiltViewModel(),
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()

    // Al volver de Configuración (u otra pantalla) se recarga el perfil por si ha cambiado.
    LifecycleResumeEffect(Unit) {
        viewModel.refreshProfile()
        onPauseOrDispose { }
    }

    var photoMenu by rememberSaveable { mutableStateOf(false) }
    var reviewsOnly by rememberSaveable { mutableStateOf(false) }
    val profileList = rememberLazyListState()
    val camera = rememberLauncherForActivityResult(ActivityResultContracts.TakePicture()) { ok ->
        if (ok) viewModel.importPhoto(null) else viewModel.cancelCamera()
    }
    val gallery = rememberLauncherForActivityResult(ActivityResultContracts.PickVisualMedia()) { uri ->
        if (uri != null) viewModel.importPhoto(uri)
    }
    if (photoMenu) {
        BackHandler { photoMenu = false }
        ScreenScaffold(title = "Fotografía de perfil", onBack = { photoMenu = false }) { padding ->
            LazyColumn(
                modifier = Modifier.fillMaxSize().padding(padding),
                contentPadding = PaddingValues(16.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                item {
                    OutlinedButton(modifier = Modifier.fillMaxWidth(), onClick = {
                        photoMenu = false
                        try {
                            camera.launch(viewModel.prepareCamera())
                        } catch (e: Exception) {
                            viewModel.cancelCamera()
                            viewModel.photoUnavailable()
                        }
                    }) { Text("Tomar una foto") }
                }
                item {
                    OutlinedButton(modifier = Modifier.fillMaxWidth(), onClick = {
                        photoMenu = false
                        try {
                            gallery.launch(PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly))
                        } catch (e: Exception) {
                            viewModel.photoUnavailable()
                        }
                    }) { Text("Elegir de la galería") }
                }
                if (uiState.photo != null) item {
                    TextButton(onClick = {
                        photoMenu = false
                        viewModel.removePhoto()
                    }) { Text("Eliminar foto") }
                }
            }
        }
        return
    }
    if (uiState.editor != null) {
        BackHandler { viewModel.edit(null) }
        ProfileEditorScreen(uiState, viewModel)
        return
    }
    ScreenScaffold(
        title = "Perfil",
        onBack = onBack,
        actions = {
            IconButton(onClick = onSettingsClick) {
                Icon(painterResource(R.drawable.ic_settings), contentDescription = "Configuración")
            }
        },
    ) { padding ->
        Box(Modifier.fillMaxSize().padding(padding), contentAlignment = Alignment.TopCenter) {
            LazyColumn(
                state = profileList,
                modifier = Modifier.widthIn(max = 640.dp).fillMaxSize(),
                contentPadding = PaddingValues(16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                item {
                    ProfileHeader(uiState, onEdit = { viewModel.edit(ProfileEditor.IDENTITY) },
                        onPhoto = { photoMenu = true })
                }
                if (uiState.profileLoading) item { Text("Cargando perfil…") }
                if (uiState.saving && uiState.editor == null) item { Text("Esperando la confirmación de Firebase…") }
                if (uiState.editor == null && uiState.editError != null) item {
                    Text(uiState.editError.orEmpty(), color = MaterialTheme.colorScheme.error)
                }
                if (uiState.profileError) item {
                    Text("No se pudo cargar el perfil.", color = MaterialTheme.colorScheme.error)
                    TextButton(onClick = viewModel::retry) { Text("Reintentar") }
                }
                when {
                    uiState.isLoading -> item {
                        Row(
                            modifier = Modifier.padding(vertical = 16.dp),
                            horizontalArrangement = Arrangement.spacedBy(12.dp),
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            CircularProgressIndicator(Modifier.size(24.dp))
                            Text("Cargando biblioteca…")
                        }
                    }
                    uiState.error != null -> item {
                        Column {
                            Text(uiState.error.orEmpty(), color = MaterialTheme.colorScheme.error)
                            TextButton(onClick = viewModel::retry) { Text("Reintentar") }
                        }
                    }
                    else -> {
                        item { LibraryCounts(uiState) }
                        if (!uiState.profileError && !uiState.profileLoading) item {
                            FavoriteShelf(uiState, onGameClick, onEdit = { viewModel.edit(ProfileEditor.FAVORITES) })
                        }
                        item {
                            Text(
                                "Actividad reciente",
                                modifier = Modifier.padding(top = 8.dp),
                                style = MaterialTheme.typography.titleLarge,
                                fontWeight = FontWeight.SemiBold,
                            )
                        }
                        val activity = if (reviewsOnly) uiState.entries.filter { it.rating != null || it.review.isNotBlank() }
                            else uiState.recentGames
                        if (uiState.entries.isNotEmpty()) item {
                            FilterChip(selected = reviewsOnly, onClick = { reviewsOnly = !reviewsOnly },
                                label = { Text("Mis valoraciones y reseñas") })
                        }
                        if (activity.isEmpty()) {
                            item {
                                Text(
                                    if (reviewsOnly && uiState.entries.isNotEmpty()) "Todavía no has puntuado ni reseñado juegos."
                                    else "Cuando añadas tu primer juego a la biblioteca, aparecerá aquí.",
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                )
                            }
                        }
                        itemsIndexed(activity, key = { _, entry -> entry.gameId }) { index, entry ->
                            ActivityEntry(entry, featured = index == 0 && uiState.favorites.isEmpty(), onClick = { onGameClick(entry.gameId) })
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun ProfileHeader(state: ProfileUiState, onEdit: () -> Unit, onPhoto: () -> Unit) {
    val userName = state.profile.name
    val initials = userName.split(Regex("\\s+")).take(2).joinToString("") { word ->
        word.substring(0, word.offsetByCodePoints(0, 1)).uppercase()
    }
    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        Row(
            modifier = Modifier.fillMaxWidth().padding(vertical = 8.dp),
            horizontalArrangement = Arrangement.spacedBy(16.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Surface(
                modifier = Modifier.size(72.dp).clearAndSetSemantics {},
                shape = CircleShape,
                color = MaterialTheme.colorScheme.primaryContainer,
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Text(initials, style = MaterialTheme.typography.headlineSmall)
                    state.photo?.let { photo ->
                        AsyncImage(model = photo, contentDescription = null, modifier = Modifier.fillMaxSize(),
                            contentScale = ContentScale.Crop)
                    }
                }
            }
            Column {
                Text(userName, style = MaterialTheme.typography.headlineMedium, fontWeight = FontWeight.Bold)
                if (state.profile.pronouns != Pronouns.NONE) {
                    Text(state.profile.pronouns.label, style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
            }
        }
        if (state.profile.bio.isNotBlank()) Text(state.profile.bio, style = MaterialTheme.typography.bodyMedium)
        // Ubicación y web, si el usuario las ha rellenado en Configuración.
        val details = listOf(state.profile.location, state.profile.website).filter { it.isNotBlank() }
        if (details.isNotEmpty()) {
            Text(details.joinToString(" · "), style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant)
        }
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            OutlinedButton(onClick = onEdit, enabled = !state.profileLoading && !state.profileError && !state.saving) { Text("Editar perfil") }
            TextButton(onClick = onPhoto, enabled = !state.photoBusy) { Text(if (state.photoBusy) "Guardando…" else "Cambiar foto") }
        }
        state.photoError?.let { Text(it, color = MaterialTheme.colorScheme.error) }
    }
}

@Composable
private fun LibraryCounts(state: ProfileUiState) {
    Surface(
        shape = MaterialTheme.shapes.medium,
        color = MaterialTheme.colorScheme.surfaceContainer,
    ) {
        Row(Modifier.fillMaxWidth().padding(vertical = 14.dp)) {
            LibraryCount("Jugados", state.count(PlayStatus.PLAYED), Modifier.weight(1f))
            LibraryCount("Jugando", state.count(PlayStatus.PLAYING), Modifier.weight(1f))
            LibraryCount("Pendientes", state.count(PlayStatus.PENDING), Modifier.weight(1f))
        }
    }
}

@Composable
private fun LibraryCount(label: String, count: Int, modifier: Modifier) {
    Column(modifier.semantics(mergeDescendants = true) {}, horizontalAlignment = Alignment.CenterHorizontally) {
        Text(
            count.toString(),
            style = MaterialTheme.typography.headlineSmall,
            fontWeight = FontWeight.Bold,
            color = MaterialTheme.colorScheme.primary,
        )
        Text(label, style = MaterialTheme.typography.bodySmall, textAlign = TextAlign.Center)
    }
}

@Composable
private fun ActivityEntry(entry: LibraryEntry, featured: Boolean, onClick: () -> Unit) {
    Card(onClick = onClick, modifier = Modifier.fillMaxWidth()) {
        if (featured) {
            if (!entry.imageUrl.isNullOrBlank()) {
                GameArtwork(entry.imageUrl, Modifier.fillMaxWidth().aspectRatio(2.2f))
            }
            ActivityCaption(entry, Modifier.padding(16.dp))
        } else {
            Row(
                modifier = Modifier.padding(10.dp),
                horizontalArrangement = Arrangement.spacedBy(12.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                GameArtwork(entry.imageUrl, Modifier.size(80.dp, 56.dp).clip(MaterialTheme.shapes.small))
                ActivityCaption(entry, Modifier.weight(1f))
            }
        }
    }
}

@Composable
private fun GameArtwork(imageUrl: String?, modifier: Modifier) {
    SubcomposeAsyncImage(
        model = imageUrl,
        contentDescription = null,
        modifier = modifier,
        contentScale = ContentScale.Crop,
        error = {
            Surface(color = MaterialTheme.colorScheme.surfaceContainerHigh) {
                Box(contentAlignment = Alignment.Center) {
                    Text("Sin imagen", style = MaterialTheme.typography.labelSmall)
                }
            }
        },
    )
}

@Composable
private fun ActivityCaption(entry: LibraryEntry, modifier: Modifier) {
    val status = when (entry.status) {
        PlayStatus.PLAYED -> "Jugado"
        PlayStatus.PLAYING -> "Jugando"
        PlayStatus.PENDING -> "Pendiente"
    }
    Column(modifier, verticalArrangement = Arrangement.spacedBy(2.dp)) {
        Text(
            entry.gameName.ifBlank { "Juego sin título" },
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.SemiBold,
        )
        val date = if (entry.updatedAt > 0) DateFormat.getDateInstance().format(Date(entry.updatedAt)) else null
        Text(
            if (date == null) status else "$status · $date",
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
        entry.rating?.let { rating ->
            Text("★ ${rating.toString().removeSuffix(".0")}/5", style = MaterialTheme.typography.labelLarge,
                color = MaterialTheme.colorScheme.primary)
        }
        if (entry.review.isNotBlank()) Text(entry.review.trim(), maxLines = 3,
            overflow = TextOverflow.Ellipsis, style = MaterialTheme.typography.bodyMedium)
    }
}

@Composable
private fun FavoriteShelf(state: ProfileUiState, onGameClick: (Int) -> Unit, onEdit: () -> Unit) {
    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Text("Mis favoritos", Modifier.weight(1f), style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.SemiBold)
            TextButton(onClick = onEdit, enabled = !state.saving) { Text(if (state.favorites.isEmpty()) "Elegir" else "Editar") }
        }
        if (state.favorites.isEmpty()) {
            Text("Elige hasta cuatro juegos de tu biblioteca.", color = MaterialTheme.colorScheme.onSurfaceVariant)
        } else BoxWithConstraints(Modifier.fillMaxWidth()) {
            val columns = if (maxWidth < 380.dp) 2 else 4
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                state.favorites.chunked(columns).forEach { row ->
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        row.forEach { entry ->
                            Card(onClick = { onGameClick(entry.gameId) }, modifier = Modifier.weight(1f)) {
                                GameArtwork(entry.imageUrl, Modifier.fillMaxWidth().aspectRatio(0.85f))
                                Text(entry.gameName.ifBlank { "Juego sin título" }, Modifier.padding(8.dp),
                                    style = MaterialTheme.typography.titleSmall, maxLines = 2, overflow = TextOverflow.Ellipsis)
                            }
                        }
                        repeat(columns - row.size) { Spacer(Modifier.weight(1f)) }
                    }
                }
            }
        }
    }
}
