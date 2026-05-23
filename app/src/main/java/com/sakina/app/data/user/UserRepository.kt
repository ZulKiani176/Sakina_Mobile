package com.sakina.app.data.user

import com.sakina.app.data.auth.Response
import kotlinx.coroutines.flow.Flow

interface UserRepository {

    

    suspend fun createUserProfile(
        uid: String,
        email: String,
        displayName: String,
        role: UserRole
    ): Response<User>

    

    suspend fun getUserProfile(uid: String): Response<User>

    fun observeUserProfile(uid: String): Flow<Response<User>>

    fun observeAllUsers(): Flow<Response<List<User>>>

    suspend fun updateUserRole(uid: String, role: UserRole): Response<Unit>

    suspend fun updateUserSuspension(uid: String, suspended: Boolean): Response<Unit>

    suspend fun deleteUserProfile(uid: String): Response<Unit>

    

    suspend fun updateUserProfile(
        uid: String,
        displayName: FieldUpdate<String> = FieldUpdate.Skip,
        followedMosqueId: FieldUpdate<String?> = FieldUpdate.Skip,
        notificationsEnabled: FieldUpdate<Boolean> = FieldUpdate.Skip,
        highContrastEnabled: FieldUpdate<Boolean> = FieldUpdate.Skip
    ): Response<Unit>
}

sealed class FieldUpdate<out T> {
    object Skip : FieldUpdate<Nothing>()
    data class SetTo<T>(val value: T) : FieldUpdate<T>()
}
