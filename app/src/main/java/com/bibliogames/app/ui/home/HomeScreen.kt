package com.bibliogames.app.ui.home

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.bibliogames.app.ui.components.ScreenScaffold

@Composable
fun HomeScreen(
    onGameClick: (Int) -> Unit,
    onProfileClick: () -> Unit,
    onStatsClick: () -> Unit,
    viewModel: HomeViewModel = hiltViewModel(),
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()

    ScreenScaffold(title = "BiblioGames") { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            // PENDIENTE: sustituir por un LazyVerticalGrid con las carátulas de los juegos.
            Text("Pantalla de inicio (pendiente). Juegos cargados: ${uiState.games.size}")
            uiState.error?.let { Text(it, color = MaterialTheme.colorScheme.error) }

            // Botón temporal para probar la navegación con parámetro.
            Button(onClick = { onGameClick(3498) }) {
                Text("Abrir detalle de prueba (id 3498)")
            }
            OutlinedButton(onClick = onProfileClick) { Text("Perfil y ajustes") }
            OutlinedButton(onClick = onStatsClick) { Text("Estadísticas") }
        }
    }
}
