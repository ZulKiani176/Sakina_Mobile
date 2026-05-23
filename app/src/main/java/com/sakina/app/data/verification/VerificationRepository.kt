package com.sakina.app.data.verification

import com.sakina.app.data.auth.Response
import kotlinx.coroutines.flow.Flow

interface VerificationRepository {

    suspend fun getMyRequest(userId: String): Response<ImamVerificationRequest?>

    fun observePendingRequests(): Flow<Response<List<ImamVerificationRequest>>>

    fun observeRequestsByStatus(status: VerificationStatus): Flow<Response<List<ImamVerificationRequest>>>

    suspend fun submitRequest(
        userId: String,
        mosqueName: String,
        mosqueAddress: String,
        contactPhone: String,
        notes: String?
    ): Response<ImamVerificationRequest>

    suspend fun approveRequest(
        requestId: String,
        reviewerUid: String
    ): Response<Unit>

    suspend fun rejectRequest(
        requestId: String,
        reviewerUid: String,
        reason: String
    ): Response<Unit>
}