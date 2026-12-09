package com.bibliogames.app.ui.components

import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.ime
import androidx.compose.foundation.layout.imePadding
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.style.TextOverflow
import com.bibliogames.app.R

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
    bottomBar: @Composable () -> Unit = {},
    content: @Composable (PaddingValues) -> Unit,
) {
    val keyboardVisible = WindowInsets.ime.getBottom(LocalDensity.current) > 0
    Scaffold(
        modifier = Modifier.imePadding(),
        topBar = {
            TopAppBar(
                title = { Text(title, maxLines = 1, overflow = TextOverflow.Ellipsis) },
                navigationIcon = {
                    if (onBack != null && backLabel == "Volver") {
                        IconButton(onClick = onBack) {
                            Icon(painterResource(R.drawable.ic_back), contentDescription = backLabel)
                        }
                    } else if (onBack != null) {
                        TextButton(onClick = onBack) { Text(backLabel) }
                    }
                },
                actions = actions,
            )
        },
        bottomBar = { if (!keyboardVisible) bottomBar() },
        content = content,
    )
}
