package com.sakina.app.presentation.screens.tasbeeh

import androidx.compose.runtime.mutableStateOf
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.sakina.app.data.auth.AuthRepository
import com.sakina.app.data.auth.Response
import com.sakina.app.data.tasbeeh.TasbeehRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.launch

import androidx.compose.runtime.getValue
import androidx.compose.runtime.setValue
@HiltViewModel
class TasbeehHistoryViewModel @Inject constructor(
    private val authRepository: AuthRepository,
    private val tasbeehRepository: TasbeehRepository
) : ViewModel() {

    var uiState by mutableStateOf(TasbeehHistoryUIState())
        private set

    init {
        observeHistory()
    }

    private fun observeHistory() {
        val uid = authRepository.currentUser?.uid
        if (uid == null) {
            uiState = uiState.copy(isLoading = false, errorMessage = "Not signed in")
            return
        }

        viewModelScope.launch {
            tasbeehRepository.observeSessions(uid).collectLatest { response ->
                when (response) {
                    Response.Loading -> {
                        uiState = uiState.copy(isLoading = true, errorMessage = null)
                    }
                    is Response.Success -> {
                        uiState = uiState.copy(
                            sessions = response.data,
                            isLoading = false,
                            errorMessage = null
                        )
                    }
                    is Response.Failure -> {
                        uiState = uiState.copy(
                            isLoading = false,
                            errorMessage = friendlyError(response.e)
                        )
                    }
                }
            }
        }
    }

    fun deleteSession(sessionId: String) {
        val uid = authRepository.currentUser?.uid
        if (uid == null || sessionId.isBlank()) return

        uiState = uiState.copy(deletingSessionId = sessionId, errorMessage = null)
        viewModelScope.launch {
            when (val response = tasbeehRepository.deleteSession(uid, sessionId)) {
                is Response.Success -> {
                    uiState = uiState.copy(deletingSessionId = null)
                }
                is Response.Failure -> {
                    uiState = uiState.copy(
                        deletingSessionId = null,
                        errorMessage = friendlyError(response.e)
                    )
                }
                Response.Loading -> Unit
            }
        }
    }

    private fun friendlyError(e: Throwable): String {
        return when {
            e.message?.contains("network", ignoreCase = true) == true ->
                "Network error, check your connection"
            e.message?.contains("permission", ignoreCase = true) == true ->
                "You do not have permission to update this history"
            else -> "Could not load tasbeeh history"
        }
    }
}
