package com.sakina.app.data.prayer

import com.sakina.app.data.auth.Response
import kotlinx.coroutines.flow.Flow

interface PrayerRepository {

    suspend fun getPrayerTimes(
        date: String,
        latitude: Double,
        longitude: Double
    ): Response<CachedPrayerTimes>

    fun observePrayerLog(uid: String, date: String): Flow<Response<PrayerLog>>

    suspend fun updatePrayerStatus(
        uid: String,
        date: String,
        prayer: Prayer,
        status: PrayerStatus
    ): Response<Unit>

    suspend fun getRecentLogs(uid: String, count: Int): Response<List<PrayerLog>>
}

enum class Prayer { FAJR, DHUHR, ASR, MAGHRIB, ISHA }