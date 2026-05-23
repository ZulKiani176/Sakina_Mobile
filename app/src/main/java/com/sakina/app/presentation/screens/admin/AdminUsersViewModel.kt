package com.sakina.app.presentation.screens.admin

import androidx.compose.runtime.mutableStateOf
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.sakina.app.data.admin.AdminAuditRepository
import com.sakina.app.data.auth.AuthRepository
import com.sakina.app.data.auth.Response
import com.sakina.app.data.mosque.Mosque
import com.sakina.app.data.mosque.MosqueRepository
import com.sakina.app.data.user.UserRepository
import com.sakina.app.data.user.UserRole
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.launch

import androidx.compose.runtime.getValue
import androidx.compose.runtime.setValue
@HiltViewModel
class AdminUsersViewModel @Inject constructor(
    private val authRepository: AuthRepository,
    private val userRepository: UserRepository,
    private val mosqueRepository: MosqueRepository,
    private val adminAuditRepository: AdminAuditRepository
) : ViewModel() {

    var uiState by mutableStateOf(AdminUsersUIState(currentUid = authRepository.currentUser?.uid))
        private set

    init {
        observeUsers()
        observeMosques()
    }

    fun updateRole(uid: String, role: UserRole) {
        if (uid == uiState.currentUid && role != UserRole.ADMIN) {
            uiState = uiState.copy(errorMessage = "You cannot remove your own admin role")
            return
        }

        if (role == UserRole.IMAM || role == UserRole.PENDING_IMAM) {
            uiState = uiState.copy(
                errorMessage = "Imam roles must be handled through verification requests"
            )
            return
        }

        uiState = uiState.copy(
            updatingUid = uid,
            errorMessage = null,
            statusMessage = null
        )
        viewModelScope.launch {
            uiState = when (val response = userRepository.updateUserRole(uid, role)) {
                is Response.Success -> {
                    recordAudit(
                        action = "ROLE_UPDATED",
                        detail = "Changed user role to ${role.name}",
                        targetUid = uid
                    )
                    uiState.copy(
                        updatingUid = null,
                        statusMessage = "Role updated"
                    )
                }
                is Response.Failure -> uiState.copy(
                    updatingUid = null,
                    errorMessage = friendlyError(response.e)
                )
                Response.Loading -> uiState
            }
        }
    }

    fun setSuspended(uid: String, suspended: Boolean) {
        if (uid == uiState.currentUid && suspended) {
            uiState = uiState.copy(errorMessage = "You cannot suspend your own admin account")
            return
        }

        uiState = uiState.copy(
            updatingUid = uid,
            errorMessage = null,
            statusMessage = null
        )
        viewModelScope.launch {
            uiState = when (val response = userRepository.updateUserSuspension(uid, suspended)) {
                is Response.Success -> {
                    recordAudit(
                        action = if (suspended) "USER_SUSPENDED" else "USER_REACTIVATED",
                        detail = if (suspended) "Suspended a user account" else "Reactivated a user account",
                        targetUid = uid
                    )
                    uiState.copy(
                        updatingUid = null,
                        statusMessage = if (suspended) "User suspended" else "User reactivated"
                    )
                }
                is Response.Failure -> uiState.copy(
                    updatingUid = null,
                    errorMessage = friendlyError(response.e)
                )
                Response.Loading -> uiState
            }
        }
    }

    fun deleteProfile(uid: String) {
        if (uid == uiState.currentUid) {
            uiState = uiState.copy(errorMessage = "You cannot delete your own admin profile")
            return
        }

        uiState = uiState.copy(
            updatingUid = uid,
            errorMessage = null,
            statusMessage = null
        )
        viewModelScope.launch {
            uiState = when (val response = userRepository.deleteUserProfile(uid)) {
                is Response.Success -> {
                    recordAudit(
                        action = "USER_PROFILE_DELETED",
                        detail = "Deleted a Firestore user profile",
                        targetUid = uid
                    )
                    uiState.copy(
                        updatingUid = null,
                        statusMessage = "User profile deleted"
                    )
                }
                is Response.Failure -> uiState.copy(
                    updatingUid = null,
                    errorMessage = friendlyError(response.e)
                )
                Response.Loading -> uiState
            }
        }
    }

    fun deleteMosque(mosque: Mosque) {
        uiState = uiState.copy(
            deletingMosqueId = mosque.mosqueId,
            errorMessage = null,
            mosqueErrorMessage = null,
            statusMessage = null
        )
        viewModelScope.launch {
            uiState = when (val response = mosqueRepository.deleteMosqueAsAdmin(mosque)) {
                is Response.Success -> {
                    val adminUid = authRepository.currentUser?.uid
                    if (adminUid != null) {
                        adminAuditRepository.recordAdminAction(
                            adminUid = adminUid,
                            action = "MOSQUE_DELETED",
                            detail = "Deleted mosque ${mosque.name} and demoted owning Imam",
                            targetUid = mosque.imamId,
                            targetId = mosque.mosqueId
                        )
                    }
                    uiState.copy(
                        deletingMosqueId = null,
                        statusMessage = "Mosque deleted and Imam changed to Member"
                    )
                }
                is Response.Failure -> uiState.copy(
                    deletingMosqueId = null,
                    mosqueErrorMessage = friendlyError(response.e)
                )
                Response.Loading -> uiState
            }
        }
    }

    private suspend fun recordAudit(
        action: String,
        detail: String,
        targetUid: String
    ) {
        val adminUid = authRepository.currentUser?.uid ?: return
        adminAuditRepository.recordAdminAction(
            adminUid = adminUid,
            action = action,
            detail = detail,
            targetUid = targetUid
        )
    }

    private fun observeUsers() {
        viewModelScope.launch {
            userRepository.observeAllUsers().collectLatest { response ->
                uiState = when (response) {
                    Response.Loading -> uiState.copy(isLoading = true)
                    is Response.Success -> uiState.copy(
                        users = response.data,
                        isLoading = false,
                        errorMessage = null
                    )
                    is Response.Failure -> uiState.copy(
                        isLoading = false,
                        errorMessage = friendlyError(response.e)
                    )
                }
            }
        }
    }

    private fun observeMosques() {
        viewModelScope.launch {
            mosqueRepository.observeAllMosques().collectLatest { response ->
                uiState = when (response) {
                    Response.Loading -> uiState.copy(isMosquesLoading = true)
                    is Response.Success -> uiState.copy(
                        mosques = response.data,
                        isMosquesLoading = false,
                        mosqueErrorMessage = null
                    )
                    is Response.Failure -> uiState.copy(
                        isMosquesLoading = false,
                        mosqueErrorMessage = friendlyError(response.e)
                    )
                }
            }
        }
    }

    private fun friendlyError(e: Throwable): String {
        return when {
            e.message?.contains("permission", ignoreCase = true) == true ->
                "You do not have permission to manage users"
            e.message?.contains("network", ignoreCase = true) == true ->
                "Network error, check your connection"
            else -> "Could not update users"
        }
    }
}
