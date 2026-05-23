package com.sakina.app.presentation.screens.manage

import com.sakina.app.data.mosque.Announcement
import com.sakina.app.data.mosque.Mosque

data class ManageMosqueUIState(
    val mosqueId: String? = null,
    val assignedMosques: List<Mosque> = emptyList(),
    val name: String = "",
    val address: String = "",
    val jummahTime: String = "",
    val description: String = "",
    val announcements: List<Announcement> = emptyList(),
    val isLoading: Boolean = true,
    val isSaving: Boolean = false,
    val statusMessage: String? = null,
    val errorMessage: String? = null
) {
    val hasMosque: Boolean
        get() = mosqueId != null

    fun isValid(): Boolean {
        return hasMosque &&
                name.isNotBlank() &&
                address.isNotBlank() &&
                jummahTime.isNotBlank() &&
                !isSaving
    }
}
