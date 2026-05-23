package com.sakina.app.data.mosque

import com.sakina.app.data.auth.Response
import kotlinx.coroutines.flow.Flow

interface MosqueRepository {

    

    fun observeAllMosques(): Flow<Response<List<Mosque>>>

    fun observeMosquesByImam(imamId: String): Flow<Response<List<Mosque>>>

    suspend fun getMosque(mosqueId: String): Response<Mosque>

    suspend fun getMosqueByImam(imamId: String): Response<Mosque?>

    suspend fun createMosque(
        imamId: String,
        name: String,
        address: String,
        location: com.google.firebase.firestore.GeoPoint?,
        jummahTime: String,
        description: String?
    ): Response<Mosque>

    suspend fun updateMosque(
        mosqueId: String,
        name: String? = null,
        address: String? = null,
        location: com.google.firebase.firestore.GeoPoint? = null,
        jummahTime: String? = null,
        description: String? = null
    ): Response<Unit>

    suspend fun adjustFollowerCount(mosqueId: String, delta: Int): Response<Unit>

    suspend fun deleteMosqueAsAdmin(mosque: Mosque): Response<Unit>

    

    fun observeAnnouncements(mosqueId: String): Flow<Response<List<Announcement>>>

    suspend fun postAnnouncement(
        mosqueId: String,
        postedBy: String,
        title: String,
        body: String,
        pinned: Boolean = false
    ): Response<Announcement>

    suspend fun updateAnnouncement(
        mosqueId: String,
        announcementId: String,
        title: String? = null,
        body: String? = null,
        pinned: Boolean? = null
    ): Response<Unit>

    suspend fun deleteAnnouncement(mosqueId: String, announcementId: String): Response<Unit>
}
