package com.sakina.app.presentation.screens.admin

import androidx.compose.runtime.mutableStateOf
import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.sakina.app.data.admin.AdminAuditRepository
import com.sakina.app.data.auth.AuthRepository
import com.sakina.app.data.auth.Response
import com.sakina.app.data.verification.VerificationRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.launch

import androidx.compose.runtime.getValue
import androidx.compose.runtime.setValue
@HiltViewModel
class AdminReviewDetailViewModel @Inject constructor(
    private val authRepository: AuthRepository,
    private val verificationRepository: VerificationRepository,
    private val adminAuditRepository: AdminAuditRepository,
    savedStateHandle: SavedStateHandle
) : ViewModel() {

    var uiState by mutableStateOf(AdminReviewDetailUIState())
        private set

    private var observeJob: Job? = null

    init {
        val requestId = savedStateHandle.get<String>("requestId")
        if (!requestId.isNullOrBlank()) {
            loadRequest(requestId)
        }
    }

    fun loadForInline(requestId: String?) {
        if (requestId.isNullOrBlank()) {
            observeJob?.cancel()
            uiState = AdminReviewDetailUIState(isLoading = false)
            return
        }
        if (uiState.requestId == requestId && !uiState.completed) return
        loadRequest(requestId)
    }

    fun onRejectionReasonChange(value: String) {
        uiState = uiState.copy(rejectionReason = value, errorMessage = null)
    }

    fun approve() {
        val requestId = uiState.requestId
        val reviewerUid = authRepository.currentUser?.uid
        if (requestId.isBlank() || reviewerUid == null || uiState.isProcessing) return

        uiState = uiState.copy(isProcessing = true, errorMessage = null)
        viewModelScope.launch {
            uiState = when (val response = verificationRepository.approveRequest(requestId, reviewerUid)) {
                is Response.Success -> {
                    recordAudit(
                        adminUid = reviewerUid,
                        action = "IMAM_REQUEST_APPROVED",
                        detail = "Approved Imam verification request",
                        targetUid = uiState.request?.userId,
                        targetId = requestId
                    )
                    uiState.copy(isProcessing = false, completed = true)
                }
                is Response.Failure -> uiState.copy(
                    isProcessing = false,
                    errorMessage = friendlyError(response.e)
                )
                Response.Loading -> uiState
            }
        }
    }

    fun reject() {
        val requestId = uiState.requestId
        val reviewerUid = authRepository.currentUser?.uid
        if (!uiState.canReject() || requestId.isBlank() || reviewerUid == null) return

        uiState = uiState.copy(isProcessing = true, errorMessage = null)
        viewModelScope.launch {
            uiState = when (
                val response = verificationRepository.rejectRequest(
                    requestId = requestId,
                    reviewerUid = reviewerUid,
                    reason = uiState.rejectionReason.trim()
                )
            ) {
                is Response.Success -> {
                    recordAudit(
                        adminUid = reviewerUid,
                        action = "IMAM_REQUEST_REJECTED",
                        detail = "Rejected Imam verification request",
                        targetUid = uiState.request?.userId,
                        targetId = requestId
                    )
                    uiState.copy(isProcessing = false, completed = true)
                }
                is Response.Failure -> uiState.copy(
                    isProcessing = false,
                    errorMessage = friendlyError(response.e)
                )
                Response.Loading -> uiState
            }
        }
    }

    private suspend fun recordAudit(
        adminUid: String,
        action: String,
        detail: String,
        targetUid: String?,
        targetId: String
    ) {
        adminAuditRepository.recordAdminAction(
            adminUid = adminUid,
            action = action,
            detail = detail,
            targetUid = targetUid,
            targetId = targetId
        )
    }

    private fun loadRequest(requestId: String) {
        observeJob?.cancel()
        uiState = AdminReviewDetailUIState(requestId = requestId)
        observeJob = viewModelScope.launch {
            verificationRepository.observePendingRequests().collectLatest { response ->
                if (uiState.completed) return@collectLatest
                uiState = when (response) {
                    Response.Loading -> uiState.copy(isLoading = true)
                    is Response.Success -> {
                        val request = response.data.firstOrNull { it.requestId == requestId }
                        uiState.copy(
                            request = request,
                            isLoading = false,
                            errorMessage = if (request == null) "Request no longer pending" else null
                        )
                    }
                    is Response.Failure -> uiState.copy(
                        isLoading = false,
                        errorMessage = "Could not load request"
                    )
                }
            }
        }
    }

    private fun friendlyError(e: Throwable): String {
        return when {
            e.message?.contains("permission", ignoreCase = true) == true ->
                "You do not have permission to review requests"
            e.message?.contains("network", ignoreCase = true) == true ->
                "Network error, check your connection"
            else -> "Could not update request"
        }
    }
}
