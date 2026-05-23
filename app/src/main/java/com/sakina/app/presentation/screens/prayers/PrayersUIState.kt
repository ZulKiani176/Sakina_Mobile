package com.sakina.app.presentation.screens.prayers

import com.sakina.app.data.prayer.CachedPrayerTimes
import com.sakina.app.data.prayer.Prayer
import com.sakina.app.data.prayer.PrayerLog
import com.sakina.app.data.prayer.PrayerStatus

data class PrayersUIState(
    val date: String = "",
    val prayerTimes: CachedPrayerTimes? = null,
    val prayerLog: PrayerLog? = null,
    val latitude: Double? = null,
    val longitude: Double? = null,
    val nextPrayerName: String? = null,
    val nextPrayerTime: String? = null,
    val countdownToNextPrayer: String? = null,
    val isLoadingTimes: Boolean = false,
    val isRefreshing: Boolean = false,
    val updatingPrayer: Prayer? = null,
    val errorMessage: String? = null,
    val locationMessage: String? = null
) {
    val hasLocation: Boolean
        get() = latitude != null && longitude != null

    fun isValid(): Boolean = true
}

data class PrayerRowUI(
    val prayer: Prayer?,
    val name: String,
    val time: String,
    val status: PrayerStatus = PrayerStatus.NOT_LOGGED
)
