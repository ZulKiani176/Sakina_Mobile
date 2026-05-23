package com.sakina.app.presentation.screens.admin

import com.sakina.app.data.admin.AdminAuditLog
import com.sakina.app.data.verification.ImamVerificationRequest

data class AdminHomeUIState(
    val pendingRequests: List<ImamVerificationRequest> = emptyList(),
    val recentAuditLogs: List<AdminAuditLog> = emptyList(),
    val isLoading: Boolean = true,
    val isAuditLoading: Boolean = true,
    val errorMessage: String? = null,
    val auditErrorMessage: String? = null,
    val lastUpdatedLabel: String = "Not refreshed yet"
) {
    val pendingCount: Int
        get() = pendingRequests.size
}
