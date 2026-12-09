package com.bibliogames.app.ui.home

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.GridItemSpan
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalSoftwareKeyboardController
import androidx.compose.ui.platform.LocalUriHandler
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.unit.dp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.bibliogames.app.R
import com.bibliogames.app.ui.components.CatalogMessage
import com.bibliogames.app.ui.components.GameCard
import com.bibliogames.app.ui.components.LoadingMessage
import com.bibliogames.app.ui.components.ScreenScaffold

@Composable
fun HomeScreen(
    onGameClick: (Int) -> Unit,
    bottomBar: @Composable () -> Unit,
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

    ScreenScaffold(
        title = "BiblioGames",
        bottomBar = bottomBar,
        actions = {
            TextButton(onClick = { uriHandler.openUri("https://rawg.io") }) { Text("Datos de RAWG") }
        },
    ) { padding ->
        LazyVerticalGrid(
            columns = GridCells.Adaptive(minSize = 150.dp),
            modifier = Modifier.fillMaxSize().padding(padding),
            contentPadding = PaddingValues(16.dp),
            horizontalArrangement = Arrangement.spacedBy(12.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            item(span = { GridItemSpan(maxLineSpan) }) {
                Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    Text("Explorar juegos", style = MaterialTheme.typography.headlineMedium)
                    OutlinedTextField(
                        value = uiState.searchQuery,
                        onValueChange = viewModel::onSearchQueryChange,
                        label = { Text("Buscar por título") },
                        singleLine = true,
                        shape = MaterialTheme.shapes.large,
                        keyboardOptions = KeyboardOptions(imeAction = ImeAction.Search),
                        keyboardActions = KeyboardActions(onSearch = { search() }),
                        leadingIcon = {
                            IconButton(onClick = search) {
                                Icon(painterResource(R.drawable.ic_search), contentDescription = "Buscar")
                            }
                        },
                        trailingIcon = {
                            if (uiState.searchQuery.isNotEmpty()) {
                                IconButton(onClick = viewModel::clearSearch) {
                                    Icon(painterResource(R.drawable.ic_close), contentDescription = "Borrar búsqueda")
                                }
                            }
                        },
                        modifier = Modifier.fillMaxWidth(),
                    )
                }
            }
            when {
                uiState.isLoading -> item(span = { GridItemSpan(maxLineSpan) }) {
                    LoadingMessage("Cargando juegos…")
                }
                uiState.error != null -> item(span = { GridItemSpan(maxLineSpan) }) {
                    CatalogMessage("No se pudieron cargar los juegos. Comprueba tu conexión.",
                        R.drawable.ic_search, onRetry = viewModel::loadGames, error = true)
                }
                uiState.games.isEmpty() -> item(span = { GridItemSpan(maxLineSpan) }) {
                    CatalogMessage("Sin resultados. Prueba con otro título.", R.drawable.ic_search)
                }
                else -> items(uiState.games, key = { it.id }) { game ->
                    GameCard(game = game, onClick = { onGameClick(game.id) })
                }
            }
        }
    }
}
