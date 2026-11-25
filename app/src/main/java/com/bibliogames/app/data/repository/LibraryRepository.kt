package com.bibliogames.app.data.repository

import com.bibliogames.app.data.model.LibraryEntry
import com.google.firebase.auth.FirebaseAuth
import com.bibliogames.app.data.model.PlayStatus
import com.google.firebase.firestore.CollectionReference
import com.google.firebase.firestore.DocumentSnapshot
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.Query
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.callbackFlow
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.tasks.await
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
 * Implementación con Firestore. Cada usuario tiene su propia subcolección
 * users/{uid}/library y cada documento se llama como el id del juego en RAWG,
 * así guardar dos veces el mismo juego lo actualiza en vez de duplicarlo.
 *
 * Uso desde la pantalla de detalle (ejemplo):
 *   libraryRepository.saveEntry(
 *       LibraryEntry(gameId = game.id, gameName = game.name, imageUrl = game.imageUrl,
 *                    genres = game.genres, status = PlayStatus.PLAYED, rating = 4.5f)
 *   )
 */
class FirestoreLibraryRepository @Inject constructor(
    private val auth: FirebaseAuth,
    private val firestore: FirebaseFirestore,
) : LibraryRepository {

    /** Colección del usuario con sesión iniciada, o null si no hay sesión. */
    private fun libraryCollection(): CollectionReference? {
        val uid = auth.currentUser?.uid ?: return null
        return firestore.collection("users").document(uid).collection("library")
    }

    override fun observeLibrary(): Flow<List<LibraryEntry>> {
        val collection = libraryCollection() ?: return flowOf(emptyList())
        return callbackFlow {
            val registration = collection
                .orderBy("updatedAt", Query.Direction.DESCENDING)
                .addSnapshotListener { snapshot, error ->
                    if (error != null) {
                        close(error)
                        return@addSnapshotListener
                    }
                    val entries = snapshot?.documents
                        ?.mapNotNull { it.toLibraryEntry() }
                        .orEmpty()
                    trySend(entries)
                }
            awaitClose { registration.remove() }
        }
    }

    override fun observeEntry(gameId: Int): Flow<LibraryEntry?> {
        val collection = libraryCollection() ?: return flowOf(null)
        return callbackFlow {
            val registration = collection.document(gameId.toString())
                .addSnapshotListener { snapshot, error ->
                    if (error != null) {
                        close(error)
                        return@addSnapshotListener
                    }
                    trySend(snapshot?.takeIf { it.exists() }?.toLibraryEntry())
                }
            awaitClose { registration.remove() }
        }
    }

    override suspend fun saveEntry(entry: LibraryEntry): Result<Unit> = runCatching {
        val collection = libraryCollection() ?: error("No hay sesión iniciada")
        val toSave = entry.copy(updatedAt = System.currentTimeMillis())
        collection.document(entry.gameId.toString()).set(toSave, com.google.firebase.firestore.SetOptions.merge()).await()
        Unit
    }

    override suspend fun deleteEntry(gameId: Int): Result<Unit> = runCatching {
        val collection = libraryCollection() ?: error("No hay sesión iniciada")
        collection.document(gameId.toString()).delete().await()
        Unit
    }
}

/**
 * Convierte un documento de Firestore en LibraryEntry campo a campo.
 * (toObject() no puede rellenar propiedades "val" de Kotlin, por eso se hace a mano.)
 */
private fun DocumentSnapshot.toLibraryEntry(): LibraryEntry? {
    val gameId = getLong("gameId")?.toInt() ?: id.toIntOrNull() ?: return null
    @Suppress("UNCHECKED_CAST")
    return LibraryEntry(
        gameId = gameId,
        gameName = getString("gameName").orEmpty(),
        imageUrl = getString("imageUrl"),
        genres = (get("genres") as? List<String>).orEmpty(),
        status = getString("status")
            ?.let { runCatching { PlayStatus.valueOf(it) }.getOrNull() }
            ?: PlayStatus.PENDING,
        rating = getDouble("rating")?.toFloat(),
        review = getString("review").orEmpty(),
        updatedAt = getLong("updatedAt") ?: 0L,
    )
}
