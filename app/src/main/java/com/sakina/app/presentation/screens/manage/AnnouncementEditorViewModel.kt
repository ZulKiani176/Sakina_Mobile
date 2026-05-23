package com.sakina.app.presentation.screens.manage

import androidx.compose.runtime.mutableStateOf
import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.sakina.app.data.auth.AuthRepository
import com.sakina.app.data.auth.Response
import com.sakina.app.data.mosque.MosqueRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject
import kotlinx.coroutines.launch
import kotlinx.coroutines.withTimeout

import androidx.compose.runtime.getValue
import androidx.compose.runtime.setValue
@HiltViewModel
class AnnouncementEditorViewModel @Inject constructor(
    private val authRepository: AuthRepository,
    private val mosqueRepository: MosqueRepository,
    savedStateHandle: SavedStateHandle
) : ViewModel() {

    var uiState by mutableStateOf(AnnouncementEditorUIState())
        private set

    init {
        val mosqueId = savedStateHandle.get<String>("mosqueId").orEmpty()
        val announcementId = savedStateHandle.get<String>("announcementId")
        uiState = uiState.copy(mosqueId = mosqueId, announcementId = announcementId)
        if (mosqueId.isNotBlank() && !announcementId.isNullOrBlank()) {
            loadAnnouncement(mosqueId, announcementId)
        }
    }

    fun onChange(
        title: String? = null,
        body: String? = null,
        pinned: Boolean? = null
    ) {
        uiState = uiState.copy(
            title = title ?: uiState.title,
            body = body ?: uiState.body,
            pinned = pinned ?: uiState.pinned,
            errorMessage = null
        )
    }

    fun saveAnnouncement() {
        if (!uiState.isValid()) {
            uiState = uiState.copy(errorMessage = "Title and body are required")
            return
        }

        val uid = authRepository.currentUser?.uid
        if (uid == null) {
            uiState = uiState.copy(errorMessage = "Not signed in")
            return
        }

        uiState = uiState.copy(isSaving = true, errorMessage = null)
        viewModelScope.launch {
            val response = try {
                withTimeout(15000) {
                    if (uiState.announcementId == null) {
                        mosqueRepository.postAnnouncement(
                            mosqueId = uiState.mosqueId,
                            postedBy = uid,
                            title = uiState.title.trim(),
                            body = uiState.body.trim(),
                            pinned = uiState.pinned
                        )
                    } else {
                        mosqueRepository.updateAnnouncement(
                            mosqueId = uiState.mosqueId,
                            announcementId = uiState.announcementId!!,
                            title = uiState.title.trim(),
                            body = uiState.body.trim(),
                            pinned = uiState.pinned
                        )
                    }
                }
            } catch (e: Exception) {
                Response.Failure(e)
            }

            uiState = when (response) {
                is Response.Success<*> -> uiState.copy(isSaving = false, savedAndExit = true)
                is Response.Failure -> uiState.copy(
                    isSaving = false,
                    errorMessage = friendlyError(response.e)
                )
                Response.Loading -> uiState
            }
        }
    }

    fun deleteAnnouncement() {
        val announcementId = uiState.announcementId ?: return
        if (uiState.isSaving) return

        uiState = uiState.copy(isSaving = true, errorMessage = null)
        viewModelScope.launch {
            uiState = when (val response = try {
                withTimeout(15000) {
                    mosqueRepository.deleteAnnouncement(uiState.mosqueId, announcementId)
                }
            } catch (e: Exception) {
                Response.Failure(e)
            }) {
                is Response.Success -> uiState.copy(isSaving = false, savedAndExit = true)
                is Response.Failure -> uiState.copy(
                    isSaving = false,
                    errorMessage = friendlyError(response.e)
                )
                Response.Loading -> uiState
            }
        }
    }

    private fun loadAnnouncement(mosqueId: String, announcementId: String) {
        uiState = uiState.copy(isLoading = true, errorMessage = null)
        viewModelScope.launch {
            mosqueRepository.observeAnnouncements(mosqueId).collect { response ->
                when (response) {
                    is Response.Success -> {
                        val announcement = response.data.firstOrNull { it.announcementId == announcementId }
                        if (announcement != null) {
                            uiState = uiState.copy(
                                title = announcement.title,
                                body = announcement.body,
                                pinned = announcement.pinned,
                                isLoading = false
                            )
                            return@collect
                        }
                    }
                    is Response.Failure -> {
                        uiState = uiState.copy(
                            isLoading = false,
                            errorMessage = "Could not load announcement"
                        )
                    }
                    Response.Loading -> Unit
                }
            }
        }
    }

    private fun friendlyError(e: Throwable): String {
        return when {
            e.message?.contains("permission", ignoreCase = true) == true ->
                "You do not have permission to manage announcements"
            e.message?.contains("network", ignoreCase = true) == true ||
                    e.message?.contains("timed out", ignoreCase = true) == true ->
                "Network error, check your connection"
            else -> "Could not save announcement"
        }
    }
}
