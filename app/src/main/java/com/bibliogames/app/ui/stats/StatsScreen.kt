package com.bibliogames.app.ui.stats

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Card
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import coil3.compose.AsyncImage
import com.bibliogames.app.data.model.LibraryEntry
import com.bibliogames.app.ui.components.ScreenScaffold
import java.util.Locale

@Composable
fun StatsScreen(
    onBack: () -> Unit,
    viewModel: StatsViewModel = hiltViewModel(),
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()

    ScreenScaffold(title = "Estadísticas", onBack = onBack) { padding ->
        if (uiState.isLoading) {
            Box(Modifier.fillMaxSize().padding(padding), contentAlignment = Alignment.Center) {
                CircularProgressIndicator()
            }
            return@ScreenScaffold
        }

        // Diseño adaptativo: el Box centra el contenido y la Column no pasa de 640 dp,
        // así en horizontal o en tablet las tarjetas no se estiran de lado a lado.
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding),
            contentAlignment = Alignment.TopCenter,
        ) {
            Column(
                modifier = Modifier
                    .widthIn(max = 640.dp)
                    .fillMaxSize()
                    .verticalScroll(rememberScrollState())
                    .padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp),
            ) {
                uiState.error?.let {
                    Text(it, color = MaterialTheme.colorScheme.error)
                    return@Column
                }

                SummaryRow(uiState)

                SectionCard(title = "Juegos por género") {
                    if (uiState.gamesByGenre.isEmpty()) {
                        EmptyText("Todavía no hay géneros que mostrar")
                    } else {
                        GenreBarChart(uiState.gamesByGenre)
                    }
                }

                SectionCard(title = "Distribución de notas") {
                    if (uiState.ratingDistribution.values.all { it == 0 }) {
                        EmptyText("Puntúa algún juego para ver tus notas")
                    } else {
                        RatingBarChart(uiState.ratingDistribution)
                    }
                }

                if (uiState.topRated.isNotEmpty()) {
                    SectionCard(title = "Tus mejor valorados") {
                        Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                            uiState.topRated.forEachIndexed { index, entry ->
                                TopRatedRow(position = index + 1, entry = entry)
                            }
                        }
                    }
                }
            } // fin de la Column
        } // fin del Box
    }
}

@Composable
private fun SummaryRow(state: StatsUiState) {
    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            StatTile("Juegos", state.totalGames.toString(), Modifier.weight(1f))
            StatTile(
                label = "Nota media",
                value = state.averageRating?.let { String.format(Locale.US, "%.1f ★", it) } ?: "–",
                modifier = Modifier.weight(1f),
            )
        }
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            StatTile("Jugados", state.playedCount.toString(), Modifier.weight(1f))
            StatTile("Jugando", state.playingCount.toString(), Modifier.weight(1f))
            StatTile("Pendientes", state.pendingCount.toString(), Modifier.weight(1f))
        }
    }
}

@Composable
private fun StatTile(label: String, value: String, modifier: Modifier = Modifier) {
    Card(modifier = modifier) {
        Column(Modifier.padding(12.dp)) {
            Text(
                text = value,
                style = MaterialTheme.typography.headlineSmall,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.primary,
            )
            Text(
                text = label,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
    }
}

@Composable
private fun SectionCard(title: String, content: @Composable () -> Unit) {
    Card(modifier = Modifier.fillMaxWidth()) {
        Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
            Text(title, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.SemiBold)
            content()
        }
    }
}

@Composable
private fun EmptyText(text: String) {
    Text(text, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
}

/** Gráfico de barras horizontales dibujado con Canvas: una barra por género. */
@Composable
private fun GenreBarChart(data: Map<String, Int>) {
    val max = data.values.maxOrNull()?.coerceAtLeast(1) ?: 1
    val barColor = MaterialTheme.colorScheme.primary
    val trackColor = MaterialTheme.colorScheme.surfaceVariant

    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        data.forEach { (genre, count) ->
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(
                    text = genre,
                    style = MaterialTheme.typography.bodySmall,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.width(88.dp),
                )
                Canvas(
                    modifier = Modifier
                        .weight(1f)
                        .height(18.dp),
                ) {
                    val radius = CornerRadius(size.height / 2, size.height / 2)
                    drawRoundRect(color = trackColor, size = size, cornerRadius = radius)
                    drawRoundRect(
                        color = barColor,
                        size = Size(size.width * count / max, size.height),
                        cornerRadius = radius,
                    )
                }
                Text(
                    text = count.toString(),
                    style = MaterialTheme.typography.bodySmall,
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier.padding(start = 8.dp).width(20.dp),
                )
            }
        }
    }
}

/** Gráfico de columnas dibujado con Canvas: cuántos juegos tienen 1, 2, 3, 4 y 5 estrellas. */
@Composable
private fun RatingBarChart(data: Map<Int, Int>) {
    val max = data.values.maxOrNull()?.coerceAtLeast(1) ?: 1
    val barColor = MaterialTheme.colorScheme.tertiary
    val baseColor = MaterialTheme.colorScheme.outlineVariant

    Column {
        Row(Modifier.fillMaxWidth()) {
            (1..5).forEach { stars ->
                Text(
                    text = (data[stars] ?: 0).toString(),
                    style = MaterialTheme.typography.bodySmall,
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier.weight(1f),
                    textAlign = TextAlign.Center,
                )
            }
        }
        Spacer(Modifier.height(4.dp))
        Canvas(
            modifier = Modifier
                .fillMaxWidth()
                .height(120.dp),
        ) {
            val slot = size.width / 5
            val barWidth = slot * 0.55f
            (1..5).forEachIndexed { i, stars ->
                val value = data[stars] ?: 0
                val barHeight = size.height * value / max
                drawRoundRect(
                    color = barColor,
                    topLeft = Offset(slot * i + (slot - barWidth) / 2, size.height - barHeight),
                    size = Size(barWidth, barHeight),
                    cornerRadius = CornerRadius(8f, 8f),
                )
            }
            drawLine(
                color = baseColor,
                start = Offset(0f, size.height),
                end = Offset(size.width, size.height),
                strokeWidth = 2f,
            )
        }
        Spacer(Modifier.height(4.dp))
        Row(Modifier.fillMaxWidth()) {
            (1..5).forEach { stars ->
                Text(
                    text = "$stars★",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.weight(1f),
                    textAlign = TextAlign.Center,
                )
            }
        }
    }
}

@Composable
private fun TopRatedRow(position: Int, entry: LibraryEntry) {
    Row(verticalAlignment = Alignment.CenterVertically) {
        Text(
            text = "$position",
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.Bold,
            color = MaterialTheme.colorScheme.primary,
            modifier = Modifier.width(24.dp),
        )
        AsyncImage(
            model = entry.imageUrl,
            contentDescription = entry.gameName,
            contentScale = ContentScale.Crop,
            modifier = Modifier
                .size(width = 64.dp, height = 40.dp)
                .clip(RoundedCornerShape(6.dp)),
        )
        Text(
            text = entry.gameName,
            style = MaterialTheme.typography.bodyMedium,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
            modifier = Modifier
                .weight(1f)
                .padding(horizontal = 12.dp),
        )
        Text(
            text = String.format(Locale.US, "%.1f ★", entry.rating ?: 0f),
            style = MaterialTheme.typography.bodyMedium,
            fontWeight = FontWeight.SemiBold,
        )
    }
}