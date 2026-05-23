package com.sakina.app.presentation.screens.admin

import androidx.compose.runtime.mutableStateOf
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.sakina.app.data.admin.AdminAuditRepository
import com.sakina.app.data.auth.Response
import com.sakina.app.data.verification.VerificationRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import javax.inject.Inject
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.launch

import androidx.compose.runtime.getValue
import androidx.compose.runtime.setValue
@HiltViewModel
class AdminHomeViewModel @Inject constructor(
    private val verificationRepository: VerificationRepository,
    private val adminAuditRepository: AdminAuditRepository
) : ViewModel() {

    var uiState by mutableStateOf(AdminHomeUIState())
        private set

    init {
        observePendingRequests()
        observeAuditLogs()
    }

    private fun observePendingRequests() {
        viewModelScope.launch {
            verificationRepository.observePendingRequests().collectLatest { response ->
                uiState = when (response) {
                    Response.Loading -> uiState.copy(isLoading = true)
                    is Response.Success -> uiState.copy(
                        pendingRequests = response.data,
                        isLoading = false,
                        errorMessage = null,
                        lastUpdatedLabel = currentTimeLabel()
                    )
                    is Response.Failure -> uiState.copy(
                        isLoading = false,
                        errorMessage = "Could not load admin dashboard"
                    )
                }
            }
        }
    }

    private fun observeAuditLogs() {
        viewModelScope.launch {
            adminAuditRepository.observeRecentLogs(limit = 6).collectLatest { response ->
                uiState = when (response) {
                    Response.Loading -> uiState.copy(isAuditLoading = true)
                    is Response.Success -> uiState.copy(
                        recentAuditLogs = response.data,
                        isAuditLoading = false,
                        auditErrorMessage = null,
                        lastUpdatedLabel = currentTimeLabel()
                    )
                    is Response.Failure -> uiState.copy(
                        isAuditLoading = false,
                        auditErrorMessage = "Audit log unavailable. Check Firestore admin rules."
                    )
                }
            }
        }
    }

    private fun currentTimeLabel(): String {
        val formatter = SimpleDateFormat("HH:mm", Locale.UK)
        return "Last updated ${formatter.format(Date())}"
    }
}
