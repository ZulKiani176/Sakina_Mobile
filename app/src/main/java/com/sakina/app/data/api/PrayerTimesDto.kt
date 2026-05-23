package com.sakina.app.data.api

data class AlAdhanResponse(
    val code: Int,
    val data: AlAdhanData
)

data class AlAdhanData(
    val timings: AlAdhanTimings
)

data class AlAdhanTimings(
    val Fajr: String,
    val Sunrise: String,
    val Dhuhr: String,
    val Asr: String,
    val Maghrib: String,
    val Isha: String
)