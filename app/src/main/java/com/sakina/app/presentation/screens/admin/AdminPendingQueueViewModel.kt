package com.sakina.app.presentation.screens.admin

import androidx.compose.runtime.mutableStateOf
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.sakina.app.data.auth.Response
import com.sakina.app.data.verification.VerificationRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.launch

import androidx.compose.runtime.getValue
import androidx.compose.runtime.setValue
@HiltViewModel
class AdminPendingQueueViewModel @Inject constructor(
    private val verificationRepository: VerificationRepository
) : ViewModel() {

    var uiState by mutableStateOf(AdminPendingQueueUIState())
        private set

    init {
        observePendingRequests()
    }

    private fun observePendingRequests() {
        viewModelScope.launch {
            verificationRepository.observePendingRequests().collectLatest { response ->
                uiState = when (response) {
                    Response.Loading -> uiState.copy(isLoading = true)
                    is Response.Success -> uiState.copy(
                        requests = response.data,
                        isLoading = false,
                        errorMessage = null
                    )
                    is Response.Failure -> uiState.copy(
                        isLoading = false,
                        errorMessage = "Could not load pending requests"
                    )
                }
            }
        }
    }
}
