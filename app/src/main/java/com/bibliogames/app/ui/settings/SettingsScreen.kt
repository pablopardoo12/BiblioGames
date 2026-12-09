package com.bibliogames.app.ui.settings

import android.widget.Toast
import androidx.activity.compose.BackHandler
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.RadioButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalUriHandler
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.bibliogames.app.BuildConfig
import com.bibliogames.app.R
import com.bibliogames.app.data.repository.Pronouns
import com.bibliogames.app.data.repository.ThemeMode
import com.bibliogames.app.ui.components.CatalogMessage
import com.bibliogames.app.ui.components.LoadingMessage
import com.bibliogames.app.ui.components.ScreenScaffold

/** Diálogos que puede abrir la pantalla. Es un enum para poder guardarlo con rememberSaveable. */
private enum class SettingsDialog { PRONOUNS, THEME, PASSWORD, DISCARD }

/**
 * Configuración de la cuenta y de la app, inspirada en los ajustes de Letterboxd:
 * cuenta, datos del perfil, preferencias e información. Los cambios del perfil
 * se guardan con el botón "Guardar"; el tema se aplica al instante.
 */
@Composable
fun SettingsScreen(
    onBack: () -> Unit,
    onLogout: () -> Unit,
    viewModel: SettingsViewModel = hiltViewModel(),
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val themeMode by viewModel.themeMode.collectAsStateWithLifecycle()
    var dialog by rememberSaveable { mutableStateOf<SettingsDialog?>(null) }
    val context = LocalContext.current
    val uriHandler = LocalUriHandler.current

    // Los avisos (guardado, correo enviado, errores) se muestran una vez y se marcan como vistos.
    LaunchedEffect(uiState.message) {
        uiState.message?.let {
            Toast.makeText(context, it, Toast.LENGTH_LONG).show()
            viewModel.messageShown()
        }
    }

    // Como en Letterboxd, "Cancelar" con cambios sin guardar pide confirmación.
    val requestExit: () -> Unit = {
        if (uiState.hasChanges) {
            dialog = SettingsDialog.DISCARD
        } else {
            onBack()
        }
    }
    BackHandler(enabled = uiState.hasChanges) { dialog = SettingsDialog.DISCARD }

    ScreenScaffold(
        title = "Configuración",
        onBack = requestExit,
        backLabel = "Cancelar",
        actions = {
            TextButton(onClick = viewModel::save, enabled = uiState.canSave) {
                Text(if (uiState.saving) "Guardando…" else "Guardar", fontWeight = FontWeight.SemiBold)
            }
        },
    ) { padding ->
        Box(Modifier.fillMaxSize().padding(padding), contentAlignment = Alignment.TopCenter) {
            LazyColumn(
                // En tablets el contenido no se estira de lado a lado.
                modifier = Modifier.widthIn(max = 640.dp).fillMaxSize(),
                contentPadding = PaddingValues(bottom = 32.dp),
            ) {
                when {
                    uiState.loading -> item {
                        LoadingMessage("Cargando configuración…")
                    }

                    uiState.loadError -> item {
                        CatalogMessage("No se pudo cargar tu perfil.", R.drawable.ic_profile, onRetry = viewModel::load, error = true)
                    }

                    else -> {
                        // ---------- Cuenta ----------
                        item { SectionHeader("Cuenta", R.drawable.ic_profile) }
                        item { SignedInBanner(uiState.saved.name) }
                        item { SettingRow("Correo electrónico", value = uiState.email) }
                        item {
                            SettingRow(
                                title = "Cambiar contraseña",
                                subtitle = if (uiState.sendingReset) "Enviando correo…" else "Te enviaremos un enlace a tu correo",
                                onClick = { dialog = SettingsDialog.PASSWORD }.takeUnless { uiState.sendingReset },
                            )
                        }
                        item {
                            SettingRow(
                                title = "Cerrar sesión",
                                titleColor = MaterialTheme.colorScheme.error,
                                showChevron = false,
                                onClick = {
                                    viewModel.logout()
                                    onLogout()
                                },
                            )
                        }

                        // ---------- Perfil ----------
                        item { SectionHeader("Perfil", R.drawable.ic_profile) }
                        item {
                            ProfileField("Nombre", uiState.form.name, viewModel::onNameChange,
                                error = uiState.nameError, counter = "${uiState.form.name.trim().length}/60",
                                enabled = !uiState.saving)
                        }
                        item {
                            ProfileField("Ubicación", uiState.form.location, viewModel::onLocationChange,
                                error = uiState.locationError, enabled = !uiState.saving)
                        }
                        item {
                            ProfileField("Sitio web", uiState.form.website, viewModel::onWebsiteChange,
                                error = uiState.websiteError, enabled = !uiState.saving,
                                keyboard = KeyboardOptions(keyboardType = KeyboardType.Uri))
                        }
                        item {
                            ProfileField("Biografía", uiState.form.bio, viewModel::onBioChange,
                                error = uiState.bioError, counter = "${uiState.form.bio.trim().length}/280",
                                enabled = !uiState.saving, singleLine = false)
                        }
                        item {
                            SettingRow(
                                title = "Pronombres",
                                value = uiState.form.pronouns.label,
                                onClick = { dialog = SettingsDialog.PRONOUNS }.takeUnless { uiState.saving },
                            )
                        }

                        // ---------- Preferencias ----------
                        item { SectionHeader("Preferencias", R.drawable.ic_settings) }
                        item {
                            SettingRow("Tema", value = themeMode.label, onClick = { dialog = SettingsDialog.THEME })
                        }

                        // ---------- Acerca de ----------
                        item { SectionHeader("Acerca de", R.drawable.ic_book_game) }
                        item {
                            // Requisito del plan gratuito de RAWG: citar la fuente con un enlace a su web.
                            SettingRow(
                                title = "Datos de videojuegos",
                                subtitle = "Información y carátulas proporcionadas por RAWG",
                                value = "rawg.io",
                                onClick = { runCatching { uriHandler.openUri("https://rawg.io") } },
                            )
                        }
                        item { SettingRow("Versión", value = BuildConfig.VERSION_NAME) }
                    }
                }
            }
        }
    }

    when (dialog) {
        SettingsDialog.PRONOUNS -> ChoiceDialog(
            title = "Pronombres",
            options = Pronouns.entries,
            selected = uiState.form.pronouns,
            label = { it.label },
            onSelect = {
                viewModel.onPronounsChange(it)
                dialog = null
            },
            onDismiss = { dialog = null },
        )

        SettingsDialog.THEME -> ChoiceDialog(
            title = "Tema",
            options = ThemeMode.entries,
            selected = themeMode,
            label = { it.label },
            onSelect = {
                viewModel.setThemeMode(it)
                dialog = null
            },
            onDismiss = { dialog = null },
        )

        SettingsDialog.PASSWORD -> AlertDialog(
            onDismissRequest = { dialog = null },
            title = { Text("Cambiar contraseña") },
            text = { Text("Te enviaremos un enlace a ${uiState.email} para que elijas una contraseña nueva.") },
            confirmButton = {
                TextButton(onClick = {
                    viewModel.sendPasswordReset()
                    dialog = null
                }) { Text("Enviar") }
            },
            dismissButton = { TextButton(onClick = { dialog = null }) { Text("Cancelar") } },
        )

        SettingsDialog.DISCARD -> AlertDialog(
            onDismissRequest = { dialog = null },
            title = { Text("¿Descartar los cambios?") },
            text = { Text("Has modificado tu perfil y todavía no lo has guardado.") },
            confirmButton = {
                TextButton(onClick = {
                    dialog = null
                    onBack()
                }) { Text("Descartar") }
            },
            dismissButton = { TextButton(onClick = { dialog = null }) { Text("Seguir editando") } },
        )

        null -> Unit
    }
}

/** Cabecera tipo "Signed in as …" de Letterboxd. */
@Composable
private fun SignedInBanner(name: String) {
    Surface(color = MaterialTheme.colorScheme.surfaceContainer, modifier = Modifier.fillMaxWidth()) {
        Column(Modifier.padding(horizontal = 16.dp, vertical = 14.dp)) {
            Text("Sesión iniciada como", style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
            Text(name, fontWeight = FontWeight.Bold, maxLines = 1, overflow = TextOverflow.Ellipsis)
        }
    }
}

@Composable
private fun SectionHeader(title: String, icon: Int) {
    Row(
        Modifier.fillMaxWidth().padding(start = 16.dp, end = 16.dp, top = 24.dp, bottom = 8.dp)
            .semantics(mergeDescendants = true) { heading() },
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        Icon(painterResource(icon), contentDescription = null, modifier = Modifier.size(20.dp),
            tint = MaterialTheme.colorScheme.primary)
        Text(title, style = MaterialTheme.typography.titleMedium)
    }
}

/**
 * Fila de ajuste: título, descripción opcional y valor a la derecha.
 * Si onClick no es null, la fila se puede pulsar y muestra la flecha ›.
 */
@Composable
private fun SettingRow(
    title: String,
    value: String? = null,
    subtitle: String? = null,
    titleColor: Color = Color.Unspecified,
    showChevron: Boolean = true,
    onClick: (() -> Unit)? = null,
) {
    Column {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .heightIn(min = 48.dp)
                .then(if (onClick != null) Modifier.clickable(onClick = onClick) else Modifier)
                .padding(horizontal = 16.dp, vertical = 14.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Column(Modifier.weight(1f)) {
                Text(title, style = MaterialTheme.typography.bodyLarge, color = titleColor)
                subtitle?.let {
                    Text(it, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
            }
            value?.let {
                Text(
                    it,
                    modifier = Modifier.padding(start = 12.dp).widthIn(max = 200.dp),
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
            }
            if (onClick != null && showChevron) {
                Text(
                    "›",
                    modifier = Modifier.padding(start = 8.dp),
                    style = MaterialTheme.typography.titleLarge,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
        }
        HorizontalDivider(Modifier.padding(start = 16.dp))
    }
}

@Composable
private fun ProfileField(
    label: String,
    value: String,
    onValueChange: (String) -> Unit,
    error: String?,
    enabled: Boolean,
    counter: String? = null,
    singleLine: Boolean = true,
    keyboard: KeyboardOptions = KeyboardOptions(capitalization = KeyboardCapitalization.Sentences),
) {
    val supporting = error ?: counter
    OutlinedTextField(
        value = value,
        onValueChange = onValueChange,
        modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 4.dp),
        label = { Text(label) },
        enabled = enabled,
        singleLine = singleLine,
        minLines = if (singleLine) 1 else 3,
        maxLines = if (singleLine) 1 else 6,
        isError = error != null,
        keyboardOptions = keyboard,
        supportingText = if (supporting != null) { { Text(supporting) } } else null,
    )
}

/** Diálogo con una lista de opciones de las que solo se puede elegir una. */
@Composable
private fun <T> ChoiceDialog(
    title: String,
    options: List<T>,
    selected: T,
    label: (T) -> String,
    onSelect: (T) -> Unit,
    onDismiss: () -> Unit,
) {
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(title) },
        text = {
            Column(Modifier.selectableGroup()) {
                options.forEach { option ->
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .selectable(selected = option == selected, onClick = { onSelect(option) }, role = Role.RadioButton)
                            .padding(vertical = 12.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        RadioButton(selected = option == selected, onClick = null)
                        Text(label(option), Modifier.padding(start = 12.dp))
                    }
                }
            }
        },
        confirmButton = { TextButton(onClick = onDismiss) { Text("Cancelar") } },
    )
}
