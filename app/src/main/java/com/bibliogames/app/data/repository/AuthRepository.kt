package com.bibliogames.app.data.repository

import android.util.Log
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.UserProfileChangeRequest
import com.google.firebase.firestore.FirebaseFirestoreException
import kotlinx.coroutines.tasks.await
import javax.inject.Inject

/** Contrato de autenticación. Los ViewModels dependen de esta interfaz, no de Firebase. */
interface AuthRepository {
    val currentUserId: String?
    val currentUserName: String?
    val currentUserEmail: String?
    val isLoggedIn: Boolean get() = currentUserId != null

    suspend fun login(email: String, password: String): Result<Unit>
    suspend fun register(name: String, email: String, password: String): Result<Unit>

    /** Envía al correo del usuario un enlace de Firebase para elegir una contraseña nueva. */
    suspend fun sendPasswordReset(): Result<Unit>
    fun logout()
}

/** Implementación con Firebase Authentication + documento del usuario en Firestore. */
class FirebaseAuthRepository @Inject constructor(
    private val auth: FirebaseAuth,
    private val profiles: ProfileRepository,
) : AuthRepository {

    override val currentUserId: String?
        get() = auth.currentUser?.uid

    override val currentUserName: String?
        get() = auth.currentUser?.displayName

    override val currentUserEmail: String?
        get() = auth.currentUser?.email

    override suspend fun login(email: String, password: String): Result<Unit> = runCatching {
        auth.signInWithEmailAndPassword(email, password).await()
        Unit
    }

    override suspend fun register(name: String, email: String, password: String): Result<Unit> =
        runCatching {
            val result = auth.createUserWithEmailAndPassword(email, password).await()
            val user = result.user ?: error("No se ha podido crear el usuario")

            user.updateProfile(
                UserProfileChangeRequest.Builder().setDisplayName(name).build()
            ).await()

            try {
                profiles.createIfMissing(user.uid, name)
            } catch (e: FirebaseFirestoreException) {
                // Auth ya creó la cuenta. La próxima lectura del perfil reintentará su creación.
                Log.w("FirebaseAuthRepository", "Creación del perfil pendiente en Firestore (${e.code})")
            }
            Unit
        }

    override suspend fun sendPasswordReset(): Result<Unit> = runCatching {
        val email = auth.currentUser?.email ?: error("No hay ningún usuario con la sesión iniciada")
        auth.sendPasswordResetEmail(email).await()
        Unit
    }

    override fun logout() {
        auth.signOut()
    }
}
