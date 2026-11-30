package com.bibliogames.app.ui.profile

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.selection.toggleable
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Button
import androidx.compose.material3.Checkbox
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
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.unit.dp
import com.bibliogames.app.ui.components.ScreenScaffold

@Composable
internal fun ProfileEditorScreen(state: ProfileUiState, viewModel: ProfileViewModel) {
    val editor = state.editor ?: return
    val identity = editor == ProfileEditor.IDENTITY
    var name by rememberSaveable { mutableStateOf(state.profile.name) }
    var bio by rememberSaveable { mutableStateOf(state.profile.bio) }
    var selection by rememberSaveable { mutableStateOf(ArrayList(state.favorites.map { it.gameId })) }
    // Si se elimina un juego mientras el selector está abierto, deja de ocupar una plaza.
    val available = state.entries.map { it.gameId }.toSet()
    val ids = selection.filter { it in available }
    val title = if (identity) "Editar perfil" else "Elegir favoritos"
    ScreenScaffold(title = title, onBack = { viewModel.edit(null) }) { padding ->
        Column(
            modifier = Modifier.fillMaxSize().padding(padding).padding(horizontal = 16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            LazyColumn(
                modifier = Modifier.weight(1f).fillMaxWidth(),
                verticalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                if (identity) {
                    item {
                        OutlinedTextField(name, { name = it }, modifier = Modifier.fillMaxWidth(),
                            singleLine = true, enabled = !state.saving,
                            label = { Text("Nombre visible") }, supportingText = { Text("${name.trim().length}/60") })
                    }
                    item {
                        OutlinedTextField(bio, { bio = it }, modifier = Modifier.fillMaxWidth(),
                            minLines = 3, maxLines = 5, enabled = !state.saving,
                            label = { Text("Biografía") }, supportingText = { Text("${bio.trim().length}/280") })
                    }
                } else {
                    item { Text("${ids.size} de 4 · En orden de selección") }
                    if (state.entries.isEmpty()) item { Text("Añade juegos a tu biblioteca para elegir favoritos.") }
                    items(state.entries, key = { it.gameId }) { entry ->
                        val selected = entry.gameId in ids
                        val enabled = !state.saving && (selected || ids.size < 4)
                        Row(
                            modifier = Modifier.fillMaxWidth().heightIn(min = 48.dp).toggleable(
                                value = selected, enabled = enabled, role = Role.Checkbox,
                                onValueChange = { checked ->
                                    selection = ArrayList(if (checked) ids + entry.gameId else ids - entry.gameId)
                                },
                            ),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                        ) {
                            Checkbox(selected, onCheckedChange = null, enabled = enabled)
                            Text(entry.gameName.ifBlank { "Juego sin título" }, Modifier.weight(1f))
                            if (selected) Text((ids.indexOf(entry.gameId) + 1).toString())
                        }
                    }
                }
            }
            state.editError?.let { Text(it, color = MaterialTheme.colorScheme.error) }
            Row(
                modifier = Modifier.fillMaxWidth().padding(bottom = 12.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp, Alignment.End),
            ) {
                TextButton(onClick = { viewModel.edit(null) }) { Text(if (state.saving) "Cerrar" else "Cancelar") }
                Button(enabled = !state.saving, onClick = {
                    if (identity) viewModel.saveIdentity(name, bio) else viewModel.saveFavorites(ids)
                }) { Text(if (state.saving) "Guardando…" else "Guardar") }
            }
        }
    }
}
