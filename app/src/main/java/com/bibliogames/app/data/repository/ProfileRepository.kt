package com.bibliogames.app.data.repository

import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.SetOptions
import kotlinx.coroutines.tasks.await
import javax.inject.Inject

data class UserProfile(
    val name: String,
    val bio: String = "",
    val favoriteIds: List<Int> = emptyList(),
)

class ProfileRepository @Inject constructor(private val firestore: FirebaseFirestore) {
    private fun document(uid: String) = firestore.collection("users").document(uid)

    suspend fun load(uid: String, fallbackName: String): UserProfile {
        val snapshot = document(uid).get().await()
        val ids = (snapshot.get("favoriteIds") as? List<*>).orEmpty()
            .mapNotNull { (it as? Number)?.toInt() }.distinct().take(4)
        return UserProfile(snapshot.getString("name")?.trim().orEmpty().ifBlank { fallbackName },
            snapshot.getString("bio").orEmpty(), ids)
    }

    suspend fun saveIdentity(uid: String, name: String, bio: String) {
        document(uid).set(mapOf("name" to name, "bio" to bio), SetOptions.merge()).await()
    }

    suspend fun saveFavorites(uid: String, ids: List<Int>) {
        document(uid).set(mapOf("favoriteIds" to ids), SetOptions.merge()).await()
    }
}
