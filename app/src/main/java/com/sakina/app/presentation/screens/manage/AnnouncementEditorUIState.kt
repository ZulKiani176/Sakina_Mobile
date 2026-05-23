package com.sakina.app.presentation.screens.manage

data class AnnouncementEditorUIState(
    val mosqueId: String = "",
    val announcementId: String? = null,
    val title: String = "",
    val body: String = "",
    val pinned: Boolean = false,
    val isLoading: Boolean = false,
    val isSaving: Boolean = false,
    val savedAndExit: Boolean = false,
    val errorMessage: String? = null
) {
    fun isValid(): Boolean {
        return mosqueId.isNotBlank() &&
                title.isNotBlank() &&
                body.isNotBlank() &&
                !isSaving &&
                !isLoading
    }
}
