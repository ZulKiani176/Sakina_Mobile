package com.sakina.app.presentation.screens.verify

data class EmailVerifyUIState(
    val email: String = "",
    val isVerified: Boolean = false,
    val isResending: Boolean = false,
    val resendSuccessMessage: String? = null,
    val errorMessage: String? = null
)