package com.sakina.app.data.user

import com.google.firebase.Timestamp
import com.google.firebase.firestore.FirebaseFirestore
import com.sakina.app.data.auth.AppLogger
import com.sakina.app.data.auth.Response
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.callbackFlow
import kotlinx.coroutines.tasks.await
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class UserRepositoryImpl @Inject constructor(
    private val firestore: FirebaseFirestore,
    private val logger: AppLogger
) : UserRepository {

    companion object {
        private const val TAG = "UserRepository"
        private const val USERS_COLLECTION = "users"
    }

    override suspend fun createUserProfile(
        uid: String,
        email: String,
        displayName: String,
        role: UserRole
    ): Response<User> {
        return try {
            val user = User(
                uid = uid,
                email = email,
                displayName = displayName,
                role = role,
                createdAt = Timestamp.now(),
                notificationsEnabled = true,
                highContrastEnabled = false
            )
            firestore.collection(USERS_COLLECTION)
                .document(uid)
                .set(user)
                .await()
            logger.info(TAG, "Created profile for uid=$uid role=$role")
            Response.Success(user)
        } catch (e: Exception) {
            logger.error(TAG, "createUserProfile failed for uid=$uid", e)
            Response.Failure(e)
        }
    }

    override suspend fun getUserProfile(uid: String): Response<User> {
        return try {
            val snapshot = firestore.collection(USERS_COLLECTION)
                .document(uid)
                .get()
                .await()
            val user = snapshot.toObject(User::class.java)
                ?: return Response.Failure(NoSuchElementException("No user profile for uid=$uid"))
            Response.Success(user)
        } catch (e: Exception) {
            logger.error(TAG, "getUserProfile failed for uid=$uid", e)
            Response.Failure(e)
        }
    }

    override fun observeUserProfile(uid: String): Flow<Response<User>> = callbackFlow {
        trySend(Response.Loading)
        val registration = firestore.collection(USERS_COLLECTION)
            .document(uid)
            .addSnapshotListener { snapshot, error ->
                if (error != null) {
                    trySend(Response.Failure(error))
                    return@addSnapshotListener
                }

                val user = snapshot?.toObject(User::class.java)
                if (user == null) {
                    trySend(Response.Failure(NoSuchElementException("No user profile for uid=$uid")))
                } else {
                    trySend(Response.Success(user))
                }
            }
        awaitClose { registration.remove() }
    }

    override fun observeAllUsers(): Flow<Response<List<User>>> = callbackFlow {
        trySend(Response.Loading)
        val registration = firestore.collection(USERS_COLLECTION)
            .addSnapshotListener { snapshot, error ->
                if (error != null) {
                    trySend(Response.Failure(error))
                    return@addSnapshotListener
                }

                val users = snapshot?.documents
                    ?.mapNotNull { doc ->
                        doc.toObject(User::class.java)?.let { user ->
                            if (user.uid.isBlank()) user.copy(uid = doc.id) else user
                        }
                    }
                    ?.filterNot { user -> user.suspended && user.role == UserRole.UNKNOWN }
                    ?.sortedWith(compareBy<User> { it.role.name }.thenBy { it.displayName.lowercase() })
                    .orEmpty()
                trySend(Response.Success(users))
            }
        awaitClose { registration.remove() }
    }

    override suspend fun updateUserRole(uid: String, role: UserRole): Response<Unit> {
        return try {
            firestore.collection(USERS_COLLECTION)
                .document(uid)
                .update("role", role)
                .await()
            logger.info(TAG, "Updated role for uid=$uid to $role")
            Response.Success(Unit)
        } catch (e: Exception) {
            logger.error(TAG, "updateUserRole failed for uid=$uid", e)
            Response.Failure(e)
        }
    }

    override suspend fun updateUserSuspension(uid: String, suspended: Boolean): Response<Unit> {
        return try {
            firestore.collection(USERS_COLLECTION)
                .document(uid)
                .update("suspended", suspended)
                .await()
            logger.info(TAG, "Updated suspension for uid=$uid to $suspended")
            Response.Success(Unit)
        } catch (e: Exception) {
            logger.error(TAG, "updateUserSuspension failed for uid=$uid", e)
            Response.Failure(e)
        }
    }

    override suspend fun deleteUserProfile(uid: String): Response<Unit> {
        return try {
            val userRef = firestore.collection(USERS_COLLECTION).document(uid)
            userRef
                .update(
                    mapOf(
                        "suspended" to true,
                        "role" to UserRole.UNKNOWN,
                        "followedMosqueId" to null,
                        "notificationsEnabled" to false
                    )
                )
                .await()

            logger.info(TAG, "Marked profile for deletion uid=$uid")

            try {
                delay(1500)
                userRef.delete().await()
                logger.info(TAG, "Deleted profile document for uid=$uid")
            } catch (hardDeleteError: Exception) {
                logger.error(TAG, "Hard delete failed after deletion marker for uid=$uid", hardDeleteError)
            }

            Response.Success(Unit)
        } catch (e: Exception) {
            logger.error(TAG, "deleteUserProfile failed for uid=$uid", e)
            Response.Failure(e)
        }
    }

    override suspend fun updateUserProfile(
        uid: String,
        displayName: FieldUpdate<String>,
        followedMosqueId: FieldUpdate<String?>,
        notificationsEnabled: FieldUpdate<Boolean>,
        highContrastEnabled: FieldUpdate<Boolean>
    ): Response<Unit> {
        return try {
            val updates = mutableMapOf<String, Any?>()
            if (displayName is FieldUpdate.SetTo) updates["displayName"] = displayName.value
            if (followedMosqueId is FieldUpdate.SetTo) updates["followedMosqueId"] = followedMosqueId.value
            if (notificationsEnabled is FieldUpdate.SetTo) updates["notificationsEnabled"] = notificationsEnabled.value
            if (highContrastEnabled is FieldUpdate.SetTo) updates["highContrastEnabled"] = highContrastEnabled.value

            if (updates.isEmpty()) {
                return Response.Success(Unit)
            }

            firestore.collection(USERS_COLLECTION)
                .document(uid)
                .update(updates)
                .await()
            logger.info(TAG, "Updated profile for uid=$uid: ${updates.keys}")
            Response.Success(Unit)
        } catch (e: Exception) {
            logger.error(TAG, "updateUserProfile failed for uid=$uid", e)
            Response.Failure(e)
        }
    }
}
