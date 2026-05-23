package com.sakina.app.data.auth

import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.EmailAuthProvider
import com.google.firebase.auth.FirebaseUser
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.callbackFlow
import kotlinx.coroutines.tasks.await
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class AuthRepositoryImpl @Inject constructor(
    private val firebaseAuth: FirebaseAuth,
    private val logger: AppLogger
) : AuthRepository {

    companion object {
        private const val TAG = "AuthRepository"
    }

    override val currentUser: FirebaseUser?
        get() = firebaseAuth.currentUser

    override fun authStateFlow(): Flow<FirebaseUser?> = callbackFlow {
        val listener = FirebaseAuth.AuthStateListener { auth ->
            trySend(auth.currentUser)
        }
        firebaseAuth.addAuthStateListener(listener)
        awaitClose { firebaseAuth.removeAuthStateListener(listener) }
    }

    override suspend fun signUp(email: String, password: String): Response<FirebaseUser> {
        return try {
            val result = firebaseAuth.createUserWithEmailAndPassword(email, password).await()
            val user = result.user
                ?: return Response.Failure(IllegalStateException("Sign-up succeeded but user was null"))

            
            user.sendEmailVerification().await()

            logger.info(TAG, "Sign-up successful for uid=${user.uid}")
            Response.Success(user)
        } catch (e: Exception) {
            logger.error(TAG, "Sign-up failed for $email", e)
            Response.Failure(e)
        }
    }

    override suspend fun signIn(email: String, password: String): Response<FirebaseUser> {
        return try {
            val result = firebaseAuth.signInWithEmailAndPassword(email, password).await()
            val user = result.user
                ?: return Response.Failure(IllegalStateException("Sign-in succeeded but user was null"))

            logger.info(TAG, "Sign-in successful for uid=${user.uid}")
            Response.Success(user)
        } catch (e: Exception) {
            logger.error(TAG, "Sign-in failed for $email", e)
            Response.Failure(e)
        }
    }

    override suspend fun sendEmailVerification(): Response<Unit> {
        return try {
            val user = firebaseAuth.currentUser
                ?: return Response.Failure(IllegalStateException("No user signed in"))
            user.sendEmailVerification().await()
            logger.info(TAG, "Verification email re-sent to ${user.email}")
            Response.Success(Unit)
        } catch (e: Exception) {
            logger.error(TAG, "sendEmailVerification failed", e)
            Response.Failure(e)
        }
    }

    override suspend fun reloadCurrentUser(): Response<FirebaseUser> {
        return try {
            val user = firebaseAuth.currentUser
                ?: return Response.Failure(IllegalStateException("No user signed in"))
            user.reload().await()
            
            val refreshed = firebaseAuth.currentUser
                ?: return Response.Failure(IllegalStateException("User disappeared after reload"))
            Response.Success(refreshed)
        } catch (e: Exception) {
            logger.error(TAG, "reloadCurrentUser failed", e)
            Response.Failure(e)
        }
    }

    override fun signOut() {
        val uid = firebaseAuth.currentUser?.uid
        firebaseAuth.signOut()
        logger.info(TAG, "Signed out uid=$uid")
    }

    override suspend fun sendPasswordReset(email: String): Response<Unit> {
        return try {
            firebaseAuth.sendPasswordResetEmail(email).await()
            logger.info(TAG, "Password reset email sent to $email")
            Response.Success(Unit)
        } catch (e: Exception) {
            logger.error(TAG, "sendPasswordReset failed", e)
            Response.Failure(e)
        }
    }

    override suspend fun changePassword(currentPassword: String, newPassword: String): Response<Unit> {
        return try {
            val user = firebaseAuth.currentUser
                ?: return Response.Failure(IllegalStateException("No user signed in"))
            val email = user.email
                ?: return Response.Failure(IllegalStateException("Signed-in user has no email"))

            val credential = EmailAuthProvider.getCredential(email, currentPassword)
            user.reauthenticate(credential).await()
            user.updatePassword(newPassword).await()

            logger.info(TAG, "Password changed for uid=${user.uid}")
            Response.Success(Unit)
        } catch (e: Exception) {
            logger.error(TAG, "changePassword failed", e)
            Response.Failure(e)
        }
    }
}
