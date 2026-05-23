package com.sakina.app.presentation.screens.login

data class LoginUIState(
    val email: String = "",
    val password: String = "",
    val emailError: String? = null,
    val passwordError: String? = null,
    val generalError: String? = null,
    val successMessage: String? = null,
    val isLoading: Boolean = false,
    val isResetSending: Boolean = false
) {
    fun isValid(): Boolean =
        email.isNotBlank() && password.isNotBlank() &&
                emailError == null && passwordError == null

    fun canSendPasswordReset(): Boolean =
        email.isNotBlank() && emailError == null && !isLoading && !isResetSending
}
