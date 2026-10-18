package com.bibliogames.app.data.repository

import com.bibliogames.app.data.model.LibraryEntry
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flowOf
import javax.inject.Inject

/**
 * Contrato de la biblioteca personal del usuario (juegos guardados, nota y reseña).
 * Ruta en Firestore: users/{uid}/library/{gameId}
 */
interface LibraryRepository {
    /** Todos los juegos de la biblioteca, actualizándose en tiempo real. */
    fun observeLibrary(): Flow<List<LibraryEntry>>

    /** La entrada de un juego concreto, o null si no está en la biblioteca. */
    fun observeEntry(gameId: Int): Flow<LibraryEntry?>

    suspend fun saveEntry(entry: LibraryEntry): Result<Unit>
    suspend fun deleteEntry(gameId: Int): Result<Unit>
}

/**
 * Implementación con Firestore. PENDIENTE: la completa quien se encargue de la
 * pantalla de detalle (puntuación y reseña). De momento devuelve valores vacíos
 * para que la app compile y no se cierre al usarla.
 *
 * Pista: para observar en tiempo real se puede usar snapshots() de Firestore
 * (devuelve un Flow) y toObject(LibraryEntry::class.java) para convertir cada documento.
 */
class FirestoreLibraryRepository @Inject constructor(
    private val auth: FirebaseAuth,
    private val firestore: FirebaseFirestore,
) : LibraryRepository {

    override fun observeLibrary(): Flow<List<LibraryEntry>> = flowOf(emptyList())

    override fun observeEntry(gameId: Int): Flow<LibraryEntry?> = flowOf(null)

    override suspend fun saveEntry(entry: LibraryEntry): Result<Unit> =
        Result.failure(NotImplementedError("saveEntry pendiente de implementar"))

    override suspend fun deleteEntry(gameId: Int): Result<Unit> =
        Result.failure(NotImplementedError("deleteEntry pendiente de implementar"))
}
