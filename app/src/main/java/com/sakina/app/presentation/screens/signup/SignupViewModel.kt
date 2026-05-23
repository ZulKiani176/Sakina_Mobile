package com.sakina.app.presentation.screens.signup

import androidx.compose.runtime.mutableStateOf
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.sakina.app.data.auth.AuthRepository
import com.sakina.app.data.auth.Response
import com.sakina.app.data.user.UserRepository
import com.sakina.app.presentation.validation.InputValidators
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject
import kotlinx.coroutines.launch

import androidx.compose.runtime.getValue
import androidx.compose.runtime.setValue
@HiltViewModel
class SignupViewModel @Inject constructor(
    private val authRepository: AuthRepository,
    private val userRepository: UserRepository
) : ViewModel() {

    var uiState by mutableStateOf(SignupUIState())
        private set

    fun onChange(
        displayName: String? = null,
        email: String? = null,
        password: String? = null,
        confirmPassword: String? = null,
        applyingAsImam: Boolean? = null
    ) {
        val nextDisplayName = displayName ?: uiState.displayName
        val nextEmail = email ?: uiState.email
        val nextPassword = password ?: uiState.password
        val nextConfirmPassword = confirmPassword ?: uiState.confirmPassword
        uiState = uiState.copy(
            displayName = nextDisplayName,
            email = nextEmail,
            password = nextPassword,
            confirmPassword = nextConfirmPassword,
            applyingAsImam = applyingAsImam ?: uiState.applyingAsImam,
            displayNameError = if (displayName != null && nextDisplayName.isBlank()) "Name is required" else if (displayName != null) null else uiState.displayNameError,
            emailError = if (email != null && nextEmail.isNotBlank()) InputValidators.validateEmail(nextEmail) else if (email != null) null else uiState.emailError,
            passwordError = if (password != null && nextPassword.isNotBlank()) InputValidators.validateSignupPassword(nextPassword) else if (password != null) null else uiState.passwordError,
            confirmPasswordError = when {
                confirmPassword != null && nextConfirmPassword.isBlank() -> null
                confirmPassword != null && nextPassword != nextConfirmPassword -> "Passwords do not match"
                password != null && nextConfirmPassword.isNotBlank() && nextPassword != nextConfirmPassword -> "Passwords do not match"
                password != null && nextConfirmPassword.isNotBlank() -> null
                confirmPassword != null -> null
                else -> uiState.confirmPasswordError
            },
            generalError = null
        )
    }

    fun signUp(onSuccess: () -> Unit) {
        if (!validateLocally()) return

        uiState = uiState.copy(isLoading = true, generalError = null)
        viewModelScope.launch {
            
            val authResponse = authRepository.signUp(
                email = uiState.email.trim(),
                password = uiState.password
            )
            if (authResponse is Response.Failure) {
                uiState = uiState.copy(isLoading = false, generalError = friendlyError(authResponse.e))
                return@launch
            }
            val firebaseUser = (authResponse as Response.Success).data

            
            val profileResponse = userRepository.createUserProfile(
                uid = firebaseUser.uid,
                email = firebaseUser.email ?: uiState.email.trim(),
                displayName = uiState.displayName.trim(),
                role = uiState.intendedRole
            )
            when (profileResponse) {
                is Response.Success -> {
                    uiState = uiState.copy(isLoading = false)
                    onSuccess()
                }
                is Response.Failure -> {
                    uiState = uiState.copy(
                        isLoading = false,
                        generalError = "Account created but profile setup failed. Please sign in to retry."
                    )
                }
                Response.Loading -> Unit
            }
        }
    }

    private fun validateLocally(): Boolean {
        val displayNameErr = if (uiState.displayName.isBlank()) "Name is required" else null
        val emailErr = InputValidators.validateEmail(uiState.email)
        val passwordErr = InputValidators.validateSignupPassword(uiState.password)
        val confirmErr = when {
            uiState.confirmPassword.isBlank() -> "Confirm your password"
            uiState.password != uiState.confirmPassword -> "Passwords do not match"
            else -> null
        }
        if (displayNameErr != null || emailErr != null || passwordErr != null || confirmErr != null) {
            uiState = uiState.copy(
                displayNameError = displayNameErr,
                emailError = emailErr,
                passwordError = passwordErr,
                confirmPasswordError = confirmErr
            )
            return false
        }
        return true
    }

    private fun friendlyError(e: Throwable): String {
        return when {
            e.message?.contains("email address is already in use", ignoreCase = true) == true ->
                "An account with this email already exists"
            e.message?.contains("badly formatted", ignoreCase = true) == true ->
                "Email address is not valid"
            e.message?.contains("weak", ignoreCase = true) == true ->
                "Password does not meet the security requirements"
            e.message?.contains("too many", ignoreCase = true) == true ||
                    e.message?.contains("too-many-requests", ignoreCase = true) == true ->
                "Too many attempts. Try again later"
            e.message?.contains("network", ignoreCase = true) == true ->
                "Network error, check your connection"
            else -> "Sign up failed. Please try again."
        }
    }
}
