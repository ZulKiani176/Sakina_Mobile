package com.sakina.app.data.prayer

import androidx.room.Database
import androidx.room.RoomDatabase

@Database(
    entities = [CachedPrayerTimes::class],
    version = 1,
    exportSchema = false
)
abstract class SakinaDatabase : RoomDatabase() {
    abstract fun prayerTimesDao(): PrayerTimesDao

    companion object {
        const val DATABASE_NAME = "sakina_db"
    }
}