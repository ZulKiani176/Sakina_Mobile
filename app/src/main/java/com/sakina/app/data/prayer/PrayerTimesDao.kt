package com.sakina.app.data.prayer

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query

@Dao
interface PrayerTimesDao {

    @Query("SELECT * FROM prayer_times_cache WHERE date = :date AND locationKey = :locationKey LIMIT 1")
    suspend fun get(date: String, locationKey: String): CachedPrayerTimes?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsert(times: CachedPrayerTimes)

    @Query("DELETE FROM prayer_times_cache WHERE date < :cutoffDate")
    suspend fun deleteOlderThan(cutoffDate: String)
}