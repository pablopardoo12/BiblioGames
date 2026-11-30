package com.bibliogames.app.ui.components

import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.RowScope
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable

/**
 * Scaffold común con barra superior de Material 3 para que todas las pantallas
 * tengan el mismo aspecto. Si onBack es null no se muestra el botón de volver.
 * backLabel cambia el texto de ese botón (por ejemplo, "Cancelar") y actions
 * añade botones a la derecha de la barra (por ejemplo, el engranaje de ajustes).
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ScreenScaffold(
    title: String,
    onBack: (() -> Unit)? = null,
    backLabel: String = "Volver",
    actions: @Composable RowScope.() -> Unit = {},
    content: @Composable (PaddingValues) -> Unit,
) {
    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(title) },
                navigationIcon = {
                    if (onBack != null) {
                        TextButton(onClick = onBack) { Text(backLabel) }
                    }
                },
                actions = actions,
            )
        },
        content = content,
    )
}
