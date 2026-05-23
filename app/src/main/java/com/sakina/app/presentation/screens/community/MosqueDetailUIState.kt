package com.sakina.app.presentation.screens.community

import com.sakina.app.data.mosque.Announcement
import com.sakina.app.data.mosque.Mosque

data class MosqueDetailUIState(
    val mosque: Mosque? = null,
    val announcements: List<Announcement> = emptyList(),
    val isFollowing: Boolean = false,
    val isLoading: Boolean = true,
    val isFollowProcessing: Boolean = false,
    val errorMessage: String? = null,
    val statusMessage: String? = null
) {
    val canFollow: Boolean
        get() = mosque != null && !isFollowProcessing
}