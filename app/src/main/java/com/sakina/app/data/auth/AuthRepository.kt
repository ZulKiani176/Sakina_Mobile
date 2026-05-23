package com.sakina.app.data.auth

import com.google.firebase.auth.FirebaseUser
import kotlinx.coroutines.flow.Flow

interface AuthRepository {

    val currentUser: FirebaseUser?

    fun authStateFlow(): Flow<FirebaseUser?>

    suspend fun signUp(email: String, password: String): Response<FirebaseUser>

    suspend fun signIn(email: String, password: String): Response<FirebaseUser>

    suspend fun sendEmailVerification(): Response<Unit>

    suspend fun reloadCurrentUser(): Response<FirebaseUser>

    fun signOut()

    suspend fun sendPasswordReset(email: String): Response<Unit>

    suspend fun changePassword(currentPassword: String, newPassword: String): Response<Unit>
}
