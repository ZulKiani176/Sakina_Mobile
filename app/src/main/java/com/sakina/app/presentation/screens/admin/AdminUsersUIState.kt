package com.sakina.app.presentation.screens.admin

import com.sakina.app.data.mosque.Mosque
import com.sakina.app.data.user.User

data class AdminUsersUIState(
    val users: List<User> = emptyList(),
    val mosques: List<Mosque> = emptyList(),
    val currentUid: String? = null,
    val updatingUid: String? = null,
    val deletingMosqueId: String? = null,
    val isLoading: Boolean = true,
    val isMosquesLoading: Boolean = true,
    val errorMessage: String? = null,
    val mosqueErrorMessage: String? = null,
    val statusMessage: String? = null
)
