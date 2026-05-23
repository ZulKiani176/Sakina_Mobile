package com.sakina.app.data.admin

import com.sakina.app.data.auth.Response
import kotlinx.coroutines.flow.Flow

interface AdminAuditRepository {

    suspend fun recordAdminAction(
        adminUid: String,
        action: String,
        detail: String,
        targetUid: String? = null,
        targetId: String? = null
    ): Response<Unit>

    fun observeRecentLogs(limit: Long = 10): Flow<Response<List<AdminAuditLog>>>
}
