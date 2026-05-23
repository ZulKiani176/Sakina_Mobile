package com.sakina.app.presentation.screens.home

import com.sakina.app.data.mosque.Announcement
import com.sakina.app.data.user.User

data class HomeUIState(
    val user: User? = null,
    val recentAnnouncements: List<Announcement> = emptyList(),
    val nextPrayerName: String? = null,
    val nextPrayerTime: String? = null,
    val countdownToNextPrayer: String? = null,
    val latitude: Double? = null,
    val longitude: Double? = null,
    val isLoadingPrayerTimes: Boolean = false,
    val prayerMessage: String? = null,
    val isLoading: Boolean = true,
    val errorMessage: String? = null
)
