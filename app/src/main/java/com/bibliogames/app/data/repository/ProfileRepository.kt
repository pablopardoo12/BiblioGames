package com.bibliogames.app.data.repository

import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.DocumentSnapshot
import com.google.firebase.firestore.FieldValue
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.SetOptions
import kotlinx.coroutines.tasks.await
import javax.inject.Inject

/** Pronombres que el usuario puede mostrar en su perfil. Se guardan en Firestore por su nombre. */
enum class Pronouns(val label: String) {
    NONE("Sin especificar"),
    HE("Él"),
    SHE("Ella"),
    THEY("Elle"),
}

data class UserProfile(
    val name: String,
    val bio: String = "",
    val favoriteIds: List<Int> = emptyList(),
    val location: String = "",
    val website: String = "",
    val pronouns: Pronouns = Pronouns.NONE,
)

class ProfileRepository @Inject constructor(
    private val firestore: FirebaseFirestore,
    private val auth: FirebaseAuth,
) {
    private fun document(uid: String) = firestore.collection("users").document(uid)

    suspend fun load(uid: String, fallbackName: String): UserProfile {
        val snapshot = document(uid).get().await()
        return if (snapshot.exists()) snapshot.toProfile(fallbackName) else createIfMissing(uid, fallbackName)
    }

    internal suspend fun createIfMissing(uid: String, name: String): UserProfile {
        val email = checkNotNull(auth.currentUser?.takeIf { it.uid == uid }?.email)
        val ref = document(uid)
        return firestore.runTransaction { transaction ->
            val existing = transaction.get(ref)
            if (existing.exists()) {
                existing.toProfile(name)
            } else {
                transaction.set(
                    ref,
                    mapOf("name" to name, "email" to email, "createdAt" to FieldValue.serverTimestamp()),
                )
                UserProfile(name)
            }
        }.await()
    }

    private fun DocumentSnapshot.toProfile(fallbackName: String): UserProfile {
        val ids = (get("favoriteIds") as? List<*>).orEmpty()
            .mapNotNull { (it as? Number)?.toInt() }.distinct().take(4)
        val pronouns = Pronouns.entries.find { it.name == getString("pronouns") } ?: Pronouns.NONE
        return UserProfile(
            name = getString("name")?.trim().orEmpty().ifBlank { fallbackName },
            bio = getString("bio").orEmpty(),
            favoriteIds = ids,
            location = getString("location").orEmpty(),
            website = getString("website").orEmpty(),
            pronouns = pronouns,
        )
    }

    suspend fun saveIdentity(uid: String, name: String, bio: String) {
        document(uid).set(mapOf("name" to name, "bio" to bio), SetOptions.merge()).await()
    }

    suspend fun saveFavorites(uid: String, ids: List<Int>) {
        document(uid).set(mapOf("favoriteIds" to ids), SetOptions.merge()).await()
    }

    /** Guarda los datos del perfil que se editan en Configuración. merge() no toca el resto de campos. */
    suspend fun saveSettings(uid: String, profile: UserProfile) {
        document(uid).set(
            mapOf(
                "name" to profile.name,
                "bio" to profile.bio,
                "location" to profile.location,
                "website" to profile.website,
                "pronouns" to profile.pronouns.name,
            ),
            SetOptions.merge(),
        ).await()
    }
}
