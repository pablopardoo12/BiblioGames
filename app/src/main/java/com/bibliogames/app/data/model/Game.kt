package com.bibliogames.app.data.model

/**
 * Modelo de dominio de un videojuego. Es lo que usan los ViewModels y la UI;
 * nunca deben usar directamente los DTO de la API.
 */
data class Game(
    val id: Int,
    val name: String,
    val imageUrl: String? = null,
    val rating: Double? = null,
    val released: String? = null,
    val genres: List<String> = emptyList(),
    val platforms: List<String> = emptyList(),
    val description: String? = null,
)
