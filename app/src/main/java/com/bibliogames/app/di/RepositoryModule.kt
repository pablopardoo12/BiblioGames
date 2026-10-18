package com.bibliogames.app.di

import com.bibliogames.app.data.repository.AuthRepository
import com.bibliogames.app.data.repository.FirebaseAuthRepository
import com.bibliogames.app.data.repository.FirestoreLibraryRepository
import com.bibliogames.app.data.repository.GameRepository
import com.bibliogames.app.data.repository.LibraryRepository
import com.bibliogames.app.data.repository.RawgGameRepository
import dagger.Binds
import dagger.Module
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

/**
 * Le dice a Hilt qué implementación usar para cada interfaz de repositorio.
 * Si mañana cambiamos Firestore por Room, solo se toca esta línea, no los ViewModels.
 */
@Module
@InstallIn(SingletonComponent::class)
abstract class RepositoryModule {

    @Binds
    @Singleton
    abstract fun bindAuthRepository(impl: FirebaseAuthRepository): AuthRepository

    @Binds
    @Singleton
    abstract fun bindGameRepository(impl: RawgGameRepository): GameRepository

    @Binds
    @Singleton
    abstract fun bindLibraryRepository(impl: FirestoreLibraryRepository): LibraryRepository
}
