package com.bibliogames.app.di

import com.bibliogames.app.BuildConfig
import com.bibliogames.app.data.remote.RawgApi
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import kotlinx.serialization.json.Json
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.OkHttpClient
import retrofit2.Retrofit
import retrofit2.converter.kotlinx.serialization.asConverterFactory
import java.util.concurrent.TimeUnit
import javax.inject.Singleton

/** Configuración de red: Retrofit + OkHttp + kotlinx.serialization para la API de RAWG. */
@Module
@InstallIn(SingletonComponent::class)
object NetworkModule {

    private const val RAWG_BASE_URL = "https://api.rawg.io/api/"

    @Provides
    @Singleton
    fun provideJson(): Json = Json {
        ignoreUnknownKeys = true
        coerceInputValues = true
    }

    /**
     * Cliente HTTP:
     * - Espera hasta 30 segundos a RAWG (por defecto son 10, y RAWG a veces tarda más).
     * - Añade la API key (leída de local.properties a través de BuildConfig)
     *   como parámetro "key" a todas las peticiones.
     */
    @Provides
    @Singleton
    fun provideOkHttpClient(): OkHttpClient = OkHttpClient.Builder()
        .connectTimeout(30, TimeUnit.SECONDS)
        .readTimeout(30, TimeUnit.SECONDS)
        .addInterceptor { chain ->
            val original = chain.request()
            val urlWithKey = original.url.newBuilder()
                .addQueryParameter("key", BuildConfig.RAWG_API_KEY)
                .build()
            chain.proceed(original.newBuilder().url(urlWithKey).build())
        }
        .build()

    @Provides
    @Singleton
    fun provideRetrofit(client: OkHttpClient, json: Json): Retrofit = Retrofit.Builder()
        .baseUrl(RAWG_BASE_URL)
        .client(client)
        .addConverterFactory(json.asConverterFactory("application/json".toMediaType()))
        .build()

    @Provides
    @Singleton
    fun provideRawgApi(retrofit: Retrofit): RawgApi = retrofit.create(RawgApi::class.java)
}