package com.sakina.app.data.api

import retrofit2.http.GET
import retrofit2.http.Query

interface AlAdhanService {

    @GET("v1/timings/{date}")
    suspend fun getTimings(
        @retrofit2.http.Path("date") date: String,
        @Query("latitude") latitude: Double,
        @Query("longitude") longitude: Double,
        @Query("method") method: Int = 3
    ): AlAdhanResponse

    companion object {
        const val BASE_URL = "https://api.aladhan.com/"
        const val METHOD_MWL = 3 
    }
}