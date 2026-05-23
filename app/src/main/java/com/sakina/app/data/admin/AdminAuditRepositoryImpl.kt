package com.sakina.app.data.admin

import com.google.firebase.Timestamp
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.Query
import com.sakina.app.data.auth.AppLogger
import com.sakina.app.data.auth.Response
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.callbackFlow
import kotlinx.coroutines.tasks.await
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class AdminAuditRepositoryImpl @Inject constructor(
    private val firestore: FirebaseFirestore,
    private val logger: AppLogger
) : AdminAuditRepository {

    companion object {
        private const val TAG = "AdminAuditRepository"
        private const val AUDIT_LOGS = "adminAuditLogs"
    }

    override suspend fun recordAdminAction(
        adminUid: String,
        action: String,
        detail: String,
        targetUid: String?,
        targetId: String?
    ): Response<Unit> {
        return try {
            val docRef = firestore.collection(AUDIT_LOGS).document()
            val log = AdminAuditLog(
                logId = docRef.id,
                adminUid = adminUid,
                action = action,
                targetUid = targetUid,
                targetId = targetId,
                detail = detail,
                createdAt = Timestamp.now()
            )
            docRef.set(log).await()
            logger.info(TAG, "Recorded admin audit action=$action adminUid=$adminUid")
            Response.Success(Unit)
        } catch (e: Exception) {
            logger.error(TAG, "recordAdminAction failed action=$action adminUid=$adminUid", e)
            Response.Failure(e)
        }
    }

    override fun observeRecentLogs(limit: Long): Flow<Response<List<AdminAuditLog>>> = callbackFlow {
        trySend(Response.Loading)
        val registration = firestore.collection(AUDIT_LOGS)
            .orderBy("createdAt", Query.Direction.DESCENDING)
            .limit(limit)
            .addSnapshotListener { snapshot, error ->
                if (error != null) {
                    trySend(Response.Failure(error))
                    return@addSnapshotListener
                }

                val logs = snapshot?.documents
                    ?.mapNotNull { doc ->
                        doc.toObject(AdminAuditLog::class.java)?.copy(logId = doc.id)
                    }
                    .orEmpty()
                trySend(Response.Success(logs))
            }
        awaitClose { registration.remove() }
    }
}
