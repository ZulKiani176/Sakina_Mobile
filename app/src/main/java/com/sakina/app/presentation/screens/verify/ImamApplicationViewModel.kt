package com.sakina.app.presentation.screens.verify

import androidx.compose.runtime.mutableStateOf
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.sakina.app.data.auth.AuthRepository
import com.sakina.app.data.auth.Response
import com.sakina.app.data.verification.VerificationRepository
import com.sakina.app.presentation.validation.InputValidators
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject
import kotlinx.coroutines.launch

import androidx.compose.runtime.getValue
import androidx.compose.runtime.setValue
@HiltViewModel
class ImamApplicationViewModel @Inject constructor(
    private val authRepository: AuthRepository,
    private val verificationRepository: VerificationRepository
) : ViewModel() {

    var uiState by mutableStateOf(ImamApplicationUIState())
        private set

    fun onChange(
        mosqueName: String? = null,
        mosqueAddress: String? = null,
        contactPhone: String? = null,
        notes: String? = null
    ) {
        val nextPhone = contactPhone?.let { InputValidators.sanitiseUkPhoneInput(it) } ?: uiState.contactPhone
        uiState = uiState.copy(
            mosqueName = mosqueName ?: uiState.mosqueName,
            mosqueAddress = mosqueAddress ?: uiState.mosqueAddress,
            contactPhone = nextPhone,
            notes = notes ?: uiState.notes,
            mosqueNameError = if (mosqueName != null && mosqueName.isBlank()) "Mosque name is required" else if (mosqueName != null) null else uiState.mosqueNameError,
            mosqueAddressError = if (mosqueAddress != null && mosqueAddress.isBlank()) "Mosque address is required" else if (mosqueAddress != null) null else uiState.mosqueAddressError,
            contactPhoneError = if (contactPhone != null && nextPhone.isNotBlank()) InputValidators.validateUkPhone(nextPhone) else if (contactPhone != null) null else uiState.contactPhoneError,
            errorMessage = null
        )
    }

    fun submitApplication() {
        val mosqueNameError = if (uiState.mosqueName.isBlank()) "Mosque name is required" else null
        val mosqueAddressError = if (uiState.mosqueAddress.isBlank()) "Mosque address is required" else null
        val contactPhoneError = InputValidators.validateUkPhone(uiState.contactPhone)
        if (mosqueNameError != null || mosqueAddressError != null || contactPhoneError != null) {
            uiState = uiState.copy(errorMessage = "Complete the required fields")
            uiState = uiState.copy(
                mosqueNameError = mosqueNameError,
                mosqueAddressError = mosqueAddressError,
                contactPhoneError = contactPhoneError,
                errorMessage = "Check the highlighted fields"
            )
            return
        }

        val uid = authRepository.currentUser?.uid
        if (uid == null) {
            uiState = uiState.copy(errorMessage = "Not signed in")
            return
        }

        uiState = uiState.copy(isSubmitting = true, errorMessage = null)
        viewModelScope.launch {
            val response = verificationRepository.submitRequest(
                userId = uid,
                mosqueName = uiState.mosqueName.trim(),
                mosqueAddress = uiState.mosqueAddress.trim(),
                contactPhone = uiState.contactPhone.trim(),
                notes = uiState.notes.trim().ifBlank { null }
            )

            uiState = when (response) {
                is Response.Success -> uiState.copy(
                    isSubmitting = false,
                    submitted = true
                )
                is Response.Failure -> uiState.copy(
                    isSubmitting = false,
                    errorMessage = friendlyError(response.e)
                )
                Response.Loading -> uiState
            }
        }
    }

    private fun friendlyError(e: Throwable): String {
        return when {
            e.message?.contains("permission", ignoreCase = true) == true ->
                "You do not have permission to submit this request"
            e.message?.contains("network", ignoreCase = true) == true ->
                "Network error, check your connection"
            else -> "Could not submit application"
        }
    }
}
