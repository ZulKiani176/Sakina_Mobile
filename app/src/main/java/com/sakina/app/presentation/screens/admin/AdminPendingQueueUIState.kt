package com.sakina.app.presentation.screens.admin

import com.sakina.app.data.verification.ImamVerificationRequest

data class AdminPendingQueueUIState(
    val requests: List<ImamVerificationRequest> = emptyList(),
    val isLoading: Boolean = true,
    val errorMessage: String? = null
)
