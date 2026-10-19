package com.bibliogames.app.data.repository

import com.bibliogames.app.data.model.Game
import com.bibliogames.app.data.remote.RawgApi
import com.bibliogames.app.data.remote.dto.toDomain
import javax.inject.Inject

/** Contrato para obtener juegos del catálogo (RAWG). */
interface GameRepository {
    suspend fun getGames(page: Int = 1, search: String? = null): Result<List<Game>>
    suspend fun getGameDetail(id: Int): Result<Game>
}

/** Implementación que consulta la API de RAWG mediante Retrofit. */
class RawgGameRepository @Inject constructor(
    private val api: RawgApi,
) : GameRepository {

    override suspend fun getGames(page: Int, search: String?): Result<List<Game>> = runCatching {
        api.getGames(page = page, search = search?.takeIf { it.isNotBlank() })
            .results
            .map { it.toDomain() }
    }

    override suspend fun getGameDetail(id: Int): Result<Game> = runCatching {
        api.getGameDetail(id).toDomain()
    }
}
