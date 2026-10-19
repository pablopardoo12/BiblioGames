package com.bibliogames.app.data.remote

import com.bibliogames.app.data.remote.dto.GameDetailDto
import com.bibliogames.app.data.remote.dto.GamesResponseDto
import retrofit2.http.GET
import retrofit2.http.Path
import retrofit2.http.Query

/**
 * Endpoints de la API de RAWG (https://api.rawg.io/api/).
 * La API key no se pone aquí: la añade automáticamente el interceptor
 * de OkHttp definido en di/NetworkModule.
 */
interface RawgApi {

    @GET("games")
    suspend fun getGames(
        @Query("page") page: Int = 1,
        @Query("page_size") pageSize: Int = 20,
        @Query("search") search: String? = null,
    ): GamesResponseDto

    @GET("games/{id}")
    suspend fun getGameDetail(@Path("id") id: Int): GameDetailDto
}
