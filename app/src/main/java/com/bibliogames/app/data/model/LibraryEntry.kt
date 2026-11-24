package com.bibliogames.app.data.model

/** Estado de un juego dentro de la biblioteca del usuario. */
enum class PlayStatus { PLAYED, PLAYING, PENDING }

/**
 * Un juego guardado en la biblioteca del usuario, con su nota y su reseña.
 * Se guarda en Firestore en users/{uid}/library/{gameId}.
 * Todos los campos tienen valor por defecto para que Firestore pueda
 * reconstruir el objeto con toObject().
 */
data class LibraryEntry(
    val gameId: Int = 0,
    val gameName: String = "",
    val imageUrl: String? = null,
    /** Géneros del juego (de RAWG). Los usa la pantalla de estadísticas. */
    val genres: List<String> = emptyList(),
    val status: PlayStatus = PlayStatus.PENDING,
    val rating: Float? = null,
    val review: String = "",
    val updatedAt: Long = 0L,
)
