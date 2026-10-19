package com.bibliogames.app.data.remote.dto

import com.bibliogames.app.data.model.Game
import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

/*
 * DTOs: reflejan el JSON tal como lo devuelve RAWG. Solo se declaran los campos
 * que usamos; el resto se ignora gracias a ignoreUnknownKeys en NetworkModule.
 */

@Serializable
data class GamesResponseDto(
    val count: Int = 0,
    val next: String? = null,
    val results: List<GameDto> = emptyList(),
)

@Serializable
data class GameDto(
    val id: Int,
    val name: String,
    @SerialName("background_image") val backgroundImage: String? = null,
    val rating: Double? = null,
    val released: String? = null,
    val genres: List<NamedDto> = emptyList(),
)

@Serializable
data class GameDetailDto(
    val id: Int,
    val name: String,
    @SerialName("description_raw") val descriptionRaw: String? = null,
    @SerialName("background_image") val backgroundImage: String? = null,
    val rating: Double? = null,
    val released: String? = null,
    val genres: List<NamedDto> = emptyList(),
    val platforms: List<PlatformWrapperDto> = emptyList(),
)

@Serializable
data class NamedDto(
    val id: Int,
    val name: String,
)

/** RAWG anida cada plataforma dentro de un objeto "platform". */
@Serializable
data class PlatformWrapperDto(
    val platform: NamedDto,
)

// ---------- Conversión DTO -> modelo de dominio ----------

fun GameDto.toDomain(): Game = Game(
    id = id,
    name = name,
    imageUrl = backgroundImage,
    rating = rating,
    released = released,
    genres = genres.map { it.name },
)

fun GameDetailDto.toDomain(): Game = Game(
    id = id,
    name = name,
    imageUrl = backgroundImage,
    rating = rating,
    released = released,
    genres = genres.map { it.name },
    platforms = platforms.map { it.platform.name },
    description = descriptionRaw,
)
