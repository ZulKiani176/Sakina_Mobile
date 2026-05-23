package com.sakina.app.di

import android.content.Context
import androidx.room.Room
import com.sakina.app.data.api.AlAdhanService
import com.sakina.app.data.prayer.PrayerRepository
import com.sakina.app.data.prayer.PrayerRepositoryImpl
import com.sakina.app.data.prayer.PrayerTimesDao
import com.sakina.app.data.prayer.SakinaDatabase
import dagger.Binds
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
abstract class DatabaseModule {

    @Binds
    @Singleton
    abstract fun bindPrayerRepository(impl: PrayerRepositoryImpl): PrayerRepository

    companion object {
        @Provides
        @Singleton
        fun provideSakinaDatabase(
            @ApplicationContext context: Context
        ): SakinaDatabase {
            return Room.databaseBuilder(
                context,
                SakinaDatabase::class.java,
                SakinaDatabase.DATABASE_NAME
            ).build()
        }

        @Provides
        @Singleton
        fun providePrayerTimesDao(database: SakinaDatabase): PrayerTimesDao {
            return database.prayerTimesDao()
        }

        @Provides
        @Singleton
        fun provideAlAdhanService(): AlAdhanService {
            return Retrofit.Builder()
                .baseUrl(AlAdhanService.BASE_URL)
                .addConverterFactory(GsonConverterFactory.create())
                .build()
                .create(AlAdhanService::class.java)
        }
    }
}
