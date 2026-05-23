package com.sakina.app.presentation.screens.login

import androidx.compose.runtime.mutableStateOf
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.sakina.app.data.auth.AuthRepository
import com.sakina.app.data.auth.Response
import com.sakina.app.presentation.validation.InputValidators
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject
import kotlinx.coroutines.launch

import androidx.compose.runtime.getValue
import androidx.compose.runtime.setValue
@HiltViewModel
class LoginViewModel @Inject constructor(
    private val authRepository: AuthRepository
) : ViewModel() {

    var uiState by mutableStateOf(LoginUIState())
        private set

    fun onChange(email: String? = null, password: String? = null) {
        val nextEmail = email ?: uiState.email
        val nextPassword = password ?: uiState.password
        uiState = uiState.copy(
            email = nextEmail,
            password = nextPassword,
            emailError = if (email != null && nextEmail.isNotBlank()) InputValidators.validateEmail(nextEmail) else if (email != null) null else uiState.emailError,
            passwordError = if (password != null) InputValidators.validateLoginPassword(nextPassword) else uiState.passwordError,
            generalError = null,
            successMessage = null
        )
    }

    fun signIn(onSuccess: (isEmailVerified: Boolean) -> Unit) {
        val emailErr = InputValidators.validateEmail(uiState.email)
        val passwordErr = InputValidators.validateLoginPassword(uiState.password)
        if (emailErr != null || passwordErr != null) {
            uiState = uiState.copy(emailError = emailErr, passwordError = passwordErr)
            return
        }

        uiState = uiState.copy(isLoading = true, generalError = null)
        viewModelScope.launch {
            when (val response = authRepository.signIn(uiState.email.trim(), uiState.password)) {
                is Response.Success -> {
                    uiState = uiState.copy(isLoading = false)
                    onSuccess(response.data.isEmailVerified)
                }
                is Response.Failure -> {
                    uiState = uiState.copy(
                        isLoading = false,
                        generalError = friendlyError(response.e)
                    )
                }
                Response.Loading -> Unit
            }
        }
    }

    fun sendPasswordReset() {
        val emailErr = InputValidators.validateEmail(uiState.email)
        if (emailErr != null) {
            uiState = uiState.copy(emailError = emailErr, successMessage = null)
            return
        }

        uiState = uiState.copy(
            isResetSending = true,
            generalError = null,
            successMessage = null
        )
        viewModelScope.launch {
            uiState = when (val response = authRepository.sendPasswordReset(uiState.email.trim())) {
                is Response.Success -> uiState.copy(
                    isResetSending = false,
                    successMessage = "If an account exists, a reset email has been sent"
                )
                is Response.Failure -> uiState.copy(
                    isResetSending = false,
                    generalError = friendlyResetError(response.e)
                )
                Response.Loading -> uiState
            }
        }
    }

    private fun friendlyError(e: Throwable): String {
        return when {
            e.message?.contains("password is invalid", ignoreCase = true) == true ||
                    e.message?.contains("no user record", ignoreCase = true) == true ||
                    e.message?.contains("user-not-found", ignoreCase = true) == true ||
                    e.message?.contains("wrong-password", ignoreCase = true) == true ||
                    e.message?.contains("invalid-credential", ignoreCase = true) == true ->
                "Email or password is incorrect"
            e.message?.contains("badly formatted", ignoreCase = true) == true ||
                    e.message?.contains("invalid-email", ignoreCase = true) == true ->
                "Enter a valid email address"
            e.message?.contains("too many", ignoreCase = true) == true ||
                    e.message?.contains("too-many-requests", ignoreCase = true) == true ->
                "Too many attempts. Try again later"
            e.message?.contains("network", ignoreCase = true) == true ->
                "Network error, check your connection"
            else -> "Sign in failed. Please try again."
        }
    }

    private fun friendlyResetError(e: Throwable): String {
        return when {
            e.message?.contains("no user record", ignoreCase = true) == true ||
                    e.message?.contains("user-not-found", ignoreCase = true) == true ->
                "If an account exists, a reset email has been sent"
            e.message?.contains("badly formatted", ignoreCase = true) == true ||
                    e.message?.contains("invalid-email", ignoreCase = true) == true ->
                "Enter a valid email address"
            e.message?.contains("network", ignoreCase = true) == true ->
                "Network error, check your connection"
            else -> "Could not send password reset email"
        }
    }
}
