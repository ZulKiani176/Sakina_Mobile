package com.sakina.app.data.prayer

import com.google.firebase.Timestamp

data class PrayerLog(
    val date: String = "",
    val fajr: PrayerStatus = PrayerStatus.NOT_LOGGED,
    val dhuhr: PrayerStatus = PrayerStatus.NOT_LOGGED,
    val asr: PrayerStatus = PrayerStatus.NOT_LOGGED,
    val maghrib: PrayerStatus = PrayerStatus.NOT_LOGGED,
    val isha: PrayerStatus = PrayerStatus.NOT_LOGGED,
    val updatedAt: Timestamp = Timestamp.now()
)