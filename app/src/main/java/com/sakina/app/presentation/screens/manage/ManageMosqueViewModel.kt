package com.sakina.app.presentation.screens.manage

import androidx.compose.runtime.mutableStateOf
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.sakina.app.data.auth.AuthRepository
import com.sakina.app.data.auth.Response
import com.sakina.app.data.mosque.Mosque
import com.sakina.app.data.mosque.MosqueRepository
import com.sakina.app.data.verification.VerificationRepository
import com.sakina.app.data.verification.VerificationStatus
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.launch
import kotlinx.coroutines.withTimeout

import androidx.compose.runtime.getValue
import androidx.compose.runtime.setValue
@HiltViewModel
class ManageMosqueViewModel @Inject constructor(
    private val authRepository: AuthRepository,
    private val mosqueRepository: MosqueRepository,
    private val verificationRepository: VerificationRepository
) : ViewModel() {

    var uiState by mutableStateOf(ManageMosqueUIState())
        private set

    private var announcementsJob: Job? = null

    init {
        observeAssignedMosques()
    }

    @Suppress("unused")
    fun refresh() = observeAssignedMosques()

    fun selectMosque(mosqueId: String) {
        val mosque = uiState.assignedMosques.firstOrNull { it.mosqueId == mosqueId } ?: return
        setSelectedMosque(mosque)
    }

    fun onChange(
        name: String? = null,
        address: String? = null,
        jummahTime: String? = null,
        description: String? = null
    ) {
        uiState = uiState.copy(
            name = name ?: uiState.name,
            address = address ?: uiState.address,
            jummahTime = jummahTime ?: uiState.jummahTime,
            description = description ?: uiState.description,
            statusMessage = null,
            errorMessage = null
        )
    }

    fun saveMosque() {
        if (!uiState.isValid()) {
            uiState = uiState.copy(errorMessage = "Complete the required fields")
            return
        }

        val uid = authRepository.currentUser?.uid
        if (uid == null) {
            uiState = uiState.copy(errorMessage = "Not signed in")
            return
        }

        uiState = uiState.copy(isSaving = true, errorMessage = null, statusMessage = null)
        viewModelScope.launch {
            val response = mosqueRepository.updateMosque(
                mosqueId = uiState.mosqueId!!,
                name = uiState.name.trim(),
                address = uiState.address.trim(),
                jummahTime = uiState.jummahTime.trim(),
                description = uiState.description.trim().ifBlank { null }
            )

            when (response) {
                is Response.Success -> {
                    uiState = uiState.copy(
                        isSaving = false,
                        statusMessage = "Mosque updated"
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

    private fun observeAssignedMosques() {
        val uid = authRepository.currentUser?.uid
        if (uid == null) {
            uiState = uiState.copy(isLoading = false, errorMessage = "Not signed in")
            return
        }

        uiState = uiState.copy(isLoading = true, errorMessage = null)
        viewModelScope.launch {
            mosqueRepository.observeMosquesByImam(uid).collectLatest { response ->
                when (response) {
                    is Response.Success -> {
                        val mosques = response.data
                        val selected = mosques.firstOrNull { it.mosqueId == uiState.mosqueId }
                            ?: mosques.firstOrNull()
                        if (selected == null) {
                            uiState = uiState.copy(
                                assignedMosques = emptyList(),
                                mosqueId = null,
                                name = "",
                                address = "",
                                jummahTime = "",
                                description = "",
                                announcements = emptyList(),
                                isLoading = false,
                                errorMessage = null
                            )
                            registerApprovedMosqueIfNeeded(uid)
                        } else {
                            uiState = uiState.copy(
                                assignedMosques = mosques,
                                mosqueId = selected.mosqueId,
                                name = selected.name,
                                address = selected.address,
                                jummahTime = selected.jummahTime,
                                description = selected.description.orEmpty(),
                                isLoading = false,
                                errorMessage = null
                            )
                            observeAnnouncements(selected.mosqueId)
                        }
                    }
                    is Response.Failure -> {
                        uiState = uiState.copy(
                            isLoading = false,
                            errorMessage = "Could not load your assigned mosques"
                        )
                    }
                    Response.Loading -> uiState = uiState.copy(isLoading = true)
                }
            }
        }
    }

    private fun registerApprovedMosqueIfNeeded(uid: String) {
        viewModelScope.launch {
            when (val requestResponse = verificationRepository.getMyRequest(uid)) {
                is Response.Success -> {
                    val request = requestResponse.data
                    if (request?.status != VerificationStatus.APPROVED) return@launch

                    uiState = uiState.copy(isSaving = true, errorMessage = null)
                    val createResponse = try {
                        withTimeout(15000) {
                            mosqueRepository.createMosque(
                                imamId = uid,
                                name = request.mosqueName,
                                address = request.mosqueAddress,
                                location = null,
                                jummahTime = "",
                                description = request.notes
                            )
                        }
                    } catch (e: Exception) {
                        Response.Failure(e)
                    }

                    uiState = when (createResponse) {
                        is Response.Success -> uiState.copy(
                            isSaving = false,
                            statusMessage = "Assigned mosque registered"
                        )
                        is Response.Failure -> uiState.copy(
                            isSaving = false,
                            errorMessage = friendlyError(createResponse.e)
                        )
                        Response.Loading -> uiState
                    }
                }
                is Response.Failure -> {
                    uiState = uiState.copy(errorMessage = "Could not check your approved mosque")
                }
                Response.Loading -> Unit
            }
        }
    }

    private fun setSelectedMosque(mosque: Mosque) {
        uiState = uiState.copy(
            mosqueId = mosque.mosqueId,
            name = mosque.name,
            address = mosque.address,
            jummahTime = mosque.jummahTime,
            description = mosque.description.orEmpty(),
            announcements = emptyList(),
            statusMessage = null,
            errorMessage = null
        )
        observeAnnouncements(mosque.mosqueId)
    }

    private fun observeAnnouncements(mosqueId: String) {
        announcementsJob?.cancel()
        announcementsJob = viewModelScope.launch {
            mosqueRepository.observeAnnouncements(mosqueId).collectLatest { response ->
                if (response is Response.Success) {
                    uiState = uiState.copy(announcements = response.data)
                }
            }
        }
    }

    private fun friendlyError(e: Throwable): String {
        return when {
            e.message?.contains("permission", ignoreCase = true) == true ->
                "You do not have permission to manage this mosque"
            e.message?.contains("network", ignoreCase = true) == true ->
                "Network error, check your connection"
            else -> "Could not save mosque"
        }
    }
}
