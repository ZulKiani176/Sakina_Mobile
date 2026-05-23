package com.sakina.app.presentation.screens.verify

import com.sakina.app.data.verification.ImamVerificationRequest

data class PendingVerificationUIState(
    val request: ImamVerificationRequest? = null,
    val isLoading: Boolean = true,
    val errorMessage: String? = null
)
