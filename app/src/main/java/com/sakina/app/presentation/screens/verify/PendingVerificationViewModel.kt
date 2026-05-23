package com.sakina.app.presentation.screens.verify

import androidx.compose.runtime.mutableStateOf
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.sakina.app.data.auth.AuthRepository
import com.sakina.app.data.auth.Response
import com.sakina.app.data.verification.VerificationRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject
import kotlinx.coroutines.launch

import androidx.compose.runtime.getValue
import androidx.compose.runtime.setValue
@HiltViewModel
class PendingVerificationViewModel @Inject constructor(
    private val authRepository: AuthRepository,
    private val verificationRepository: VerificationRepository
) : ViewModel() {

    var uiState by mutableStateOf(PendingVerificationUIState())
        private set

    init {
        loadRequest()
    }

    fun refresh() = loadRequest()

    private fun loadRequest() {
        val uid = authRepository.currentUser?.uid
        if (uid == null) {
            uiState = uiState.copy(isLoading = false, errorMessage = "Not signed in")
            return
        }

        uiState = uiState.copy(isLoading = true, errorMessage = null)
        viewModelScope.launch {
            uiState = when (val response = verificationRepository.getMyRequest(uid)) {
                is Response.Success -> uiState.copy(
                    request = response.data,
                    isLoading = false,
                    errorMessage = null
                )
                is Response.Failure -> uiState.copy(
                    isLoading = false,
                    errorMessage = "Could not load verification request"
                )
                Response.Loading -> uiState
            }
        }
    }
}
