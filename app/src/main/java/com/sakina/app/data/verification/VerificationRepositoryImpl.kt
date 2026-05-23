package com.sakina.app.data.verification

import com.google.firebase.Timestamp
import com.google.firebase.firestore.FirebaseFirestore
import com.sakina.app.data.auth.AppLogger
import com.sakina.app.data.auth.Response
import com.sakina.app.data.user.UserRole
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.callbackFlow
import kotlinx.coroutines.tasks.await
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class VerificationRepositoryImpl @Inject constructor(
    private val firestore: FirebaseFirestore,
    private val logger: AppLogger
) : VerificationRepository {

    companion object {
        private const val TAG = "VerificationRepository"
        private const val REQUESTS = "imamVerificationRequests"
        private const val USERS = "users"
    }

    override suspend fun getMyRequest(userId: String): Response<ImamVerificationRequest?> {
        return try {
            val snapshot = firestore.collection(REQUESTS)
                .whereEqualTo("userId", userId)
                .get().await()
            val doc = snapshot.documents
                .maxByOrNull { it.getTimestamp("requestedAt")?.seconds ?: 0L }
            val request = doc?.toObject(ImamVerificationRequest::class.java)?.copy(requestId = doc.id)
            Response.Success(request)
        } catch (e: Exception) {
            logger.error(TAG, "getMyRequest failed for $userId", e)
            Response.Failure(e)
        }
    }

    override fun observePendingRequests(): Flow<Response<List<ImamVerificationRequest>>> =
        observeRequestsByStatus(VerificationStatus.PENDING)

    override fun observeRequestsByStatus(status: VerificationStatus): Flow<Response<List<ImamVerificationRequest>>> = callbackFlow {
        trySend(Response.Loading)
        val registration = firestore.collection(REQUESTS)
            .whereEqualTo("status", status.name)
            .addSnapshotListener { snapshot, error ->
                if (error != null) {
                    trySend(Response.Failure(error))
                    return@addSnapshotListener
                }
                val list = snapshot?.documents
                    ?.mapNotNull { doc ->
                        doc.toObject(ImamVerificationRequest::class.java)?.copy(requestId = doc.id)
                    }
                    ?.sortedBy { it.requestedAt.seconds }
                    .orEmpty()
                trySend(Response.Success(list))
            }
        awaitClose { registration.remove() }
    }

    override suspend fun submitRequest(
        userId: String,
        mosqueName: String,
        mosqueAddress: String,
        contactPhone: String,
        notes: String?
    ): Response<ImamVerificationRequest> {
        return try {
            val docRef = firestore.collection(REQUESTS).document()
            val request = ImamVerificationRequest(
                requestId = docRef.id,
                userId = userId,
                requestedAt = Timestamp.now(),
                status = VerificationStatus.PENDING,
                mosqueName = mosqueName,
                mosqueAddress = mosqueAddress,
                contactPhone = contactPhone,
                notes = notes
            )
            docRef.set(request).await()
            logger.info(TAG, "Submitted verification request ${docRef.id} for $userId")
            Response.Success(request)
        } catch (e: Exception) {
            logger.error(TAG, "submitRequest failed for $userId", e)
            Response.Failure(e)
        }
    }

    override suspend fun approveRequest(
        requestId: String,
        reviewerUid: String
    ): Response<Unit> {
        return try {
            val requestRef = firestore.collection(REQUESTS).document(requestId)
            val snapshot = requestRef.get().await()
            val request = snapshot.toObject(ImamVerificationRequest::class.java)
                ?: return Response.Failure(NoSuchElementException("Request not found: $requestId"))

            val batch = firestore.batch()
            val userRef = firestore.collection(USERS).document(request.userId)
            batch.update(userRef, "role", UserRole.IMAM)
            batch.update(
                requestRef,
                mapOf(
                    "status" to VerificationStatus.APPROVED.name,
                    "reviewedBy" to reviewerUid,
                    "reviewedAt" to Timestamp.now()
                )
            )
            batch.commit().await()
            logger.info(TAG, "Approved request $requestId by admin $reviewerUid")
            Response.Success(Unit)
        } catch (e: Exception) {
            logger.error(TAG, "approveRequest failed for $requestId", e)
            Response.Failure(e)
        }
    }

    override suspend fun rejectRequest(
        requestId: String,
        reviewerUid: String,
        reason: String
    ): Response<Unit> {
        return try {
            val requestRef = firestore.collection(REQUESTS).document(requestId)
            val snapshot = requestRef.get().await()
            val request = snapshot.toObject(ImamVerificationRequest::class.java)
                ?: return Response.Failure(NoSuchElementException("Request not found: $requestId"))

            val batch = firestore.batch()
            val userRef = firestore.collection(USERS).document(request.userId)
            batch.update(userRef, "role", UserRole.MEMBER)
            batch.update(
                requestRef,
                mapOf(
                    "status" to VerificationStatus.REJECTED.name,
                    "reviewedBy" to reviewerUid,
                    "reviewedAt" to Timestamp.now(),
                    "rejectionReason" to reason
                )
            )
            batch.commit().await()
            logger.info(TAG, "Rejected request $requestId by admin $reviewerUid")
            Response.Success(Unit)
        } catch (e: Exception) {
            logger.error(TAG, "rejectRequest failed for $requestId", e)
            Response.Failure(e)
        }
    }
}
