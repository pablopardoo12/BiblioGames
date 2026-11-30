package com.bibliogames.app.ui.navigation

import kotlinx.serialization.Serializable

/*
 * Rutas de la app con navegación type-safe de Navigation Compose.
 * Cada destino es un objeto (sin parámetros) o una data class (con parámetros).
 * Para navegar: navController.navigate(Detail(gameId = 3498))
 */

@Serializable
data object Login

@Serializable
data object Register

@Serializable
data object Home

/** Paso de parámetros entre pantallas: el id del juego en RAWG. */
@Serializable
data class Detail(val gameId: Int)

@Serializable
data object Profile

@Serializable
data object Stats

@Serializable
data object Library

/** Configuración de la cuenta y de la app. Se abre desde el engranaje del perfil. */
@Serializable
data object Settings
