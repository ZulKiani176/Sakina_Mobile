package com.sakina.app.presentation.screens.tasbeeh

import androidx.compose.runtime.mutableStateOf
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.google.firebase.Timestamp
import com.sakina.app.data.auth.AuthRepository
import com.sakina.app.data.auth.Response
import com.sakina.app.data.tasbeeh.DhikrType
import com.sakina.app.data.tasbeeh.TasbeehRepository
import com.sakina.app.data.tasbeeh.TasbeehSession
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject
import kotlinx.coroutines.launch

import androidx.compose.runtime.getValue
import androidx.compose.runtime.setValue
@HiltViewModel
class TasbeehViewModel @Inject constructor(
    private val authRepository: AuthRepository,
    private val tasbeehRepository: TasbeehRepository
) : ViewModel() {

    var uiState by mutableStateOf(TasbeehUIState())
        private set

    fun onChange(
        selectedDhikrType: DhikrType? = null,
        customLabel: String? = null,
        targetCount: Int? = null
    ) {
        val isChangingDhikr = selectedDhikrType != null && selectedDhikrType != uiState.selectedDhikrType
        uiState = if (isChangingDhikr) {
            TasbeehUIState(
                selectedDhikrType = selectedDhikrType,
                customLabel = customLabel ?: uiState.customLabel,
                targetCount = targetCount ?: uiState.targetCount,
                customTargetText = targetCount?.toString() ?: uiState.customTargetText,
                startedAt = Timestamp.now()
            )
        } else {
            uiState.copy(
                selectedDhikrType = selectedDhikrType ?: uiState.selectedDhikrType,
                customLabel = customLabel ?: uiState.customLabel,
                targetCount = targetCount ?: uiState.targetCount,
                customTargetText = targetCount?.toString() ?: uiState.customTargetText,
                savedMessage = null,
                errorMessage = null
            )
        }
    }

    fun onTargetTextChange(value: String) {
        val digitsOnly = value.filter { it.isDigit() }
        uiState = uiState.copy(
            targetCount = digitsOnly.toIntOrNull() ?: 0,
            customTargetText = digitsOnly,
            savedMessage = null,
            errorMessage = null
        )
    }

    fun increment() {
        if (uiState.isSaving) return
        if (uiState.targetCount <= 0) {
            uiState = uiState.copy(errorMessage = "Enter a target greater than 0")
            return
        }

        val nextCount = uiState.count + 1
        uiState = uiState.copy(
            count = nextCount,
            savedMessage = null,
            errorMessage = null
        )

        if (nextCount >= uiState.targetCount && !uiState.hasSavedCurrentSession) {
            saveCompletedSession()
        }
    }

    fun decrement() {
        if (uiState.count == 0 || uiState.isSaving) return
        uiState = uiState.copy(
            count = uiState.count - 1,
            savedMessage = null,
            errorMessage = null
        )
    }

    fun resetSession() {
        uiState = TasbeehUIState(
            selectedDhikrType = uiState.selectedDhikrType,
            customLabel = uiState.customLabel,
            targetCount = uiState.targetCount,
            customTargetText = uiState.customTargetText,
            startedAt = Timestamp.now()
        )
    }

    fun saveCompletedSession() {
        if (uiState.isSaving || uiState.hasSavedCurrentSession) return
        if (!uiState.canSave()) {
            uiState = uiState.copy(
                errorMessage = when {
                    uiState.targetCount <= 0 -> "Enter a target greater than 0"
                    uiState.selectedDhikrType == DhikrType.CUSTOM && uiState.customLabel.isBlank() ->
                        "Enter a custom dhikr name to save this session"
                    else -> "Complete at least one count before saving"
                }
            )
            return
        }

        val uid = authRepository.currentUser?.uid
        if (uid == null) {
            uiState = uiState.copy(errorMessage = "Not signed in")
            return
        }

        val session = TasbeehSession(
            dhikrType = uiState.selectedDhikrType,
            customLabel = uiState.customLabel.trim().ifBlank { null },
            count = uiState.count,
            targetCount = uiState.targetCount,
            startedAt = uiState.startedAt,
            completedAt = Timestamp.now()
        )

        uiState = uiState.copy(isSaving = true, errorMessage = null)
        viewModelScope.launch {
            when (val response = tasbeehRepository.saveSession(uid, session)) {
                is Response.Success -> {
                    uiState = uiState.copy(
                        isSaving = false,
                        hasSavedCurrentSession = true,
                        savedMessage = "Session saved"
                    )
                }
                is Response.Failure -> {
                    uiState = uiState.copy(
                        isSaving = false,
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
                "You do not have permission to save this session"
            else -> "Could not save session. Please try again."
        }
    }
}
