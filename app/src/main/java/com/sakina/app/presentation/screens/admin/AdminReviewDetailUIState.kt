package com.sakina.app.presentation.screens.admin

import com.sakina.app.data.verification.ImamVerificationRequest

data class AdminReviewDetailUIState(
    val requestId: String = "",
    val request: ImamVerificationRequest? = null,
    val rejectionReason: String = "",
    val isLoading: Boolean = true,
    val isProcessing: Boolean = false,
    val completed: Boolean = false,
    val errorMessage: String? = null
) {
    fun canReject(): Boolean {
        return rejectionReason.isNotBlank() && !isProcessing && request != null
    }

    fun canApprove(): Boolean {
        return !isProcessing && request != null
    }
}
