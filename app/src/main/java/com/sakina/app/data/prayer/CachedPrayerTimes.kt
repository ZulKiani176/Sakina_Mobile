package com.sakina.app.data.prayer

import androidx.room.Entity

@Entity(tableName = "prayer_times_cache", primaryKeys = ["date", "locationKey"])
data class CachedPrayerTimes(
    val date: String,           
    val locationKey: String,    
    val fajr: String,           
    val sunrise: String,
    val dhuhr: String,
    val asr: String,
    val maghrib: String,
    val isha: String,
    val fetchedAt: Long,        
    val source: String          
)