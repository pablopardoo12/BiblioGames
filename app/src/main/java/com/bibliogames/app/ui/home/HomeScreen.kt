package com.bibliogames.app.ui.home

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalSoftwareKeyboardController
import androidx.compose.ui.platform.LocalUriHandler
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.unit.dp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.bibliogames.app.ui.components.GameCard
import com.bibliogames.app.ui.components.ScreenScaffold

@Composable
fun HomeScreen(
    onGameClick: (Int) -> Unit,
    onProfileClick: () -> Unit,
    onStatsClick: () -> Unit,
    onLibraryClick: () -> Unit,
    viewModel: HomeViewModel = hiltViewModel(),
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()

    // Sirve para abrir enlaces en el navegador del móvil
    val uriHandler = LocalUriHandler.current

    // Esconde el teclado y lanza la búsqueda (se usa en el botón y en la lupa del teclado)
    val keyboardController = LocalSoftwareKeyboardController.current
    val search: () -> Unit = {
        viewModel.loadGames()
        keyboardController?.hide()
    }

    ScreenScaffold(title = "BiblioGames") { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            // Botones de perfil y estadísticas
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedButton(onClick = onLibraryClick) { Text("Mi biblioteca") }
                OutlinedButton(onClick = onProfileClick) { Text("Perfil") }
                OutlinedButton(onClick = onStatsClick) { Text("Estadísticas") }
            }

            // Buscador: campo de texto (con ✕ para borrar) y botón
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                OutlinedTextField(
                    value = uiState.searchQuery,
                    onValueChange = viewModel::onSearchQueryChange,
                    label = { Text("Buscar juego") },
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(imeAction = ImeAction.Search),
                    keyboardActions = KeyboardActions(onSearch = { search() }),
                    trailingIcon = {
                        // La ✕ solo aparece si hay algo escrito
                        if (uiState.searchQuery.isNotEmpty()) {
                            TextButton(onClick = viewModel::clearSearch) {
                                Text("✕")
                            }
                        }
                    },
                    modifier = Modifier.weight(1f),
                )
                Button(onClick = search) {
                    Text("Buscar")
                }
            }

            // Según el estado: cargando, error, sin resultados o la cuadrícula
            val error = uiState.error
            when {
                uiState.isLoading -> CircularProgressIndicator(
                    modifier = Modifier.align(Alignment.CenterHorizontally)
                )
                // Si falla la red: mensaje comprensible y botón para volver a intentarlo
                error != null -> Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Text(
                        "No se han podido cargar los juegos. Comprueba tu conexión.",
                        color = MaterialTheme.colorScheme.error,
                    )
                    TextButton(onClick = viewModel::loadGames) {
                        Text("Reintentar")
                    }
                }
                uiState.games.isEmpty() -> Text("No se han encontrado juegos")
                else -> LazyVerticalGrid(
                    columns = GridCells.Adaptive(minSize = 150.dp),
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp),
                    // Ocupa el espacio que sobra, pero deja sitio al aviso de abajo
                    modifier = Modifier.weight(1f),
                ) {
                    items(uiState.games) { game ->
                        GameCard(game = game, onClick = { onGameClick(game.id) })
                    }
                }
            }

            // Atribución obligatoria del plan gratuito de la API de RAWG
            TextButton(
                onClick = { uriHandler.openUri("https://rawg.io") },
                modifier = Modifier.align(Alignment.CenterHorizontally),
            ) {
                Text("Datos proporcionados por RAWG")
            }
        }
    }
}