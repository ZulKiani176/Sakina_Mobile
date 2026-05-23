package com.sakina.app.presentation.screens.signup

import com.sakina.app.data.user.UserRole

data class SignupUIState(
    val displayName: String = "",
    val email: String = "",
    val password: String = "",
    val confirmPassword: String = "",
    val applyingAsImam: Boolean = false,

    val displayNameError: String? = null,
    val emailError: String? = null,
    val passwordError: String? = null,
    val confirmPasswordError: String? = null,
    val generalError: String? = null,

    val isLoading: Boolean = false
) {
    val intendedRole: UserRole
        get() = if (applyingAsImam) UserRole.PENDING_IMAM else UserRole.MEMBER

    fun isValid(): Boolean =
        displayName.isNotBlank() &&
                email.isNotBlank() &&
                password.isNotBlank() &&
                confirmPassword.isNotBlank() &&
                displayNameError == null &&
                emailError == null &&
                passwordError == null &&
                confirmPasswordError == null
}