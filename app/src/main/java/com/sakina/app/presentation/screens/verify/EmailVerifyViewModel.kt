package com.sakina.app.presentation.screens.verify

import androidx.compose.runtime.mutableStateOf
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.sakina.app.data.auth.AuthRepository
import com.sakina.app.data.auth.Response
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

import androidx.compose.runtime.getValue
import androidx.compose.runtime.setValue
@HiltViewModel
class EmailVerifyViewModel @Inject constructor(
    private val authRepository: AuthRepository
) : ViewModel() {

    var uiState by mutableStateOf(
        EmailVerifyUIState(email = authRepository.currentUser?.email.orEmpty())
    )
        private set

    fun startPolling(onVerified: () -> Unit) {
        viewModelScope.launch {
            while (!uiState.isVerified) {
                delay(4000)
                when (val response = authRepository.reloadCurrentUser()) {
                    is Response.Success -> {
                        if (response.data.isEmailVerified) {
                            uiState = uiState.copy(isVerified = true)
                            onVerified()
                            return@launch
                        }
                    }
                    is Response.Failure -> {
                        uiState = uiState.copy(errorMessage = "Could not check verification yet")
                    }
                    Response.Loading -> Unit
                }
            }
        }
    }

    fun resendVerificationEmail() {
        if (uiState.isResending) return
        uiState = uiState.copy(isResending = true, resendSuccessMessage = null, errorMessage = null)
        viewModelScope.launch {
            when (val response = authRepository.sendEmailVerification()) {
                is Response.Success ->
                    uiState = uiState.copy(
                        isResending = false,
                        resendSuccessMessage = "Verification email sent"
                    )
                is Response.Failure ->
                    uiState = uiState.copy(
                        isResending = false,
                        errorMessage = "Could not resend email. Try again."
                    )
                Response.Loading -> Unit
            }
        }
    }
}
