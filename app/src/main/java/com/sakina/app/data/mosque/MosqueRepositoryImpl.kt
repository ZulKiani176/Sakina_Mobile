package com.sakina.app.data.mosque

import com.google.firebase.Timestamp
import com.google.firebase.firestore.FieldValue
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.GeoPoint
import com.sakina.app.data.auth.AppLogger
import com.sakina.app.data.auth.Response
import com.sakina.app.data.user.UserRole
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.callbackFlow
import kotlinx.coroutines.tasks.await
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class MosqueRepositoryImpl @Inject constructor(
    private val firestore: FirebaseFirestore,
    private val logger: AppLogger
) : MosqueRepository {

    companion object {
        private const val TAG = "MosqueRepository"
        private const val MOSQUES = "mosques"
        private const val ANNOUNCEMENTS = "announcements"
        private const val USERS = "users"
    }

    

    override fun observeAllMosques(): Flow<Response<List<Mosque>>> = callbackFlow {
        trySend(Response.Loading)
        val registration = firestore.collection(MOSQUES)
            .addSnapshotListener { snapshot, error ->
                if (error != null) {
                    trySend(Response.Failure(error))
                    return@addSnapshotListener
                }
                val mosques = snapshot?.documents
                    ?.mapNotNull { doc ->
                        doc.toObject(Mosque::class.java)?.copy(mosqueId = doc.id)
                    }
                    ?.sortedBy { it.name.lowercase() }
                    .orEmpty()
                logger.info(TAG, "observeAllMosques loaded ${mosques.size} mosques")
                trySend(Response.Success(mosques))
            }
        awaitClose { registration.remove() }
    }

    override fun observeMosquesByImam(imamId: String): Flow<Response<List<Mosque>>> = callbackFlow {
        trySend(Response.Loading)
        val registration = firestore.collection(MOSQUES)
            .whereEqualTo("imamId", imamId)
            .addSnapshotListener { snapshot, error ->
                if (error != null) {
                    trySend(Response.Failure(error))
                    return@addSnapshotListener
                }
                val mosques = snapshot?.documents
                    ?.mapNotNull { doc ->
                        doc.toObject(Mosque::class.java)?.copy(mosqueId = doc.id)
                    }
                    ?.sortedBy { it.name.lowercase() }
                    .orEmpty()
                logger.info(TAG, "observeMosquesByImam loaded ${mosques.size} mosques for imam $imamId")
                trySend(Response.Success(mosques))
            }
        awaitClose { registration.remove() }
    }

    override suspend fun getMosque(mosqueId: String): Response<Mosque> {
        return try {
            val snapshot = firestore.collection(MOSQUES).document(mosqueId).get().await()
            val mosque = snapshot.toObject(Mosque::class.java)?.copy(mosqueId = snapshot.id)
                ?: return Response.Failure(NoSuchElementException("Mosque not found: $mosqueId"))
            Response.Success(mosque)
        } catch (e: Exception) {
            logger.error(TAG, "getMosque failed for $mosqueId", e)
            Response.Failure(e)
        }
    }

    override suspend fun getMosqueByImam(imamId: String): Response<Mosque?> {
        return try {
            val snapshot = firestore.collection(MOSQUES)
                .whereEqualTo("imamId", imamId)
                .limit(1)
                .get()
                .await()
            val doc = snapshot.documents.firstOrNull()
            val mosque = doc?.toObject(Mosque::class.java)?.copy(mosqueId = doc.id)
            Response.Success(mosque)
        } catch (e: Exception) {
            logger.error(TAG, "getMosqueByImam failed for $imamId", e)
            Response.Failure(e)
        }
    }

    override suspend fun createMosque(
        imamId: String,
        name: String,
        address: String,
        location: GeoPoint?,
        jummahTime: String,
        description: String?
    ): Response<Mosque> {
        return try {
            val docRef = firestore.collection(MOSQUES).document()
            val mosque = Mosque(
                mosqueId = docRef.id,
                name = name,
                address = address,
                location = location,
                imamId = imamId,
                jummahTime = jummahTime,
                description = description,
                followerCount = 0,
                createdAt = Timestamp.now()
            )
            docRef.set(mosque).await()
            logger.info(TAG, "Created mosque ${docRef.id} for imam $imamId")
            Response.Success(mosque)
        } catch (e: Exception) {
            logger.error(TAG, "createMosque failed for imam $imamId", e)
            Response.Failure(e)
        }
    }

    override suspend fun updateMosque(
        mosqueId: String,
        name: String?,
        address: String?,
        location: GeoPoint?,
        jummahTime: String?,
        description: String?
    ): Response<Unit> {
        return try {
            val updates = mutableMapOf<String, Any?>()
            name?.let { updates["name"] = it }
            address?.let { updates["address"] = it }
            location?.let { updates["location"] = it }
            jummahTime?.let { updates["jummahTime"] = it }
            description?.let { updates["description"] = it }
            if (updates.isEmpty()) return Response.Success(Unit)

            firestore.collection(MOSQUES).document(mosqueId).update(updates).await()
            Response.Success(Unit)
        } catch (e: Exception) {
            logger.error(TAG, "updateMosque failed for $mosqueId", e)
            Response.Failure(e)
        }
    }

    override suspend fun adjustFollowerCount(mosqueId: String, delta: Int): Response<Unit> {
        return try {
            firestore.collection(MOSQUES).document(mosqueId)
                .update("followerCount", FieldValue.increment(delta.toLong()))
                .await()
            Response.Success(Unit)
        } catch (e: Exception) {
            logger.error(TAG, "adjustFollowerCount failed for $mosqueId by $delta", e)
            Response.Failure(e)
        }
    }

    override suspend fun deleteMosqueAsAdmin(mosque: Mosque): Response<Unit> {
        return try {
            val mosqueRef = firestore.collection(MOSQUES).document(mosque.mosqueId)
            val announcements = mosqueRef.collection(ANNOUNCEMENTS).get().await()
            val followers = firestore.collection(USERS)
                .whereEqualTo("followedMosqueId", mosque.mosqueId)
                .get()
                .await()

            val batch = firestore.batch()
            announcements.documents.forEach { doc ->
                batch.delete(doc.reference)
            }
            followers.documents.forEach { doc ->
                batch.update(doc.reference, "followedMosqueId", null)
            }
            if (mosque.imamId.isNotBlank()) {
                batch.update(
                    firestore.collection(USERS).document(mosque.imamId),
                    "role",
                    UserRole.MEMBER
                )
            }
            batch.delete(mosqueRef)
            batch.commit().await()

            logger.info(TAG, "Admin deleted mosque ${mosque.mosqueId} and demoted imam ${mosque.imamId}")
            Response.Success(Unit)
        } catch (e: Exception) {
            logger.error(TAG, "deleteMosqueAsAdmin failed for ${mosque.mosqueId}", e)
            Response.Failure(e)
        }
    }

    

    override fun observeAnnouncements(mosqueId: String): Flow<Response<List<Announcement>>> = callbackFlow {
        trySend(Response.Loading)
        val registration = firestore.collection(MOSQUES).document(mosqueId)
            .collection(ANNOUNCEMENTS)
            .addSnapshotListener { snapshot, error ->
                if (error != null) {
                    trySend(Response.Failure(error))
                    return@addSnapshotListener
                }
                val list = snapshot?.documents
                    ?.mapNotNull { doc ->
                        doc.toObject(Announcement::class.java)?.copy(announcementId = doc.id)
                    }
                    ?.sortedWith(
                        compareByDescending<Announcement> { it.pinned }
                            .thenByDescending { it.postedAt.seconds }
                    )
                    .orEmpty()
                trySend(Response.Success(list))
            }
        awaitClose { registration.remove() }
    }

    override suspend fun postAnnouncement(
        mosqueId: String,
        postedBy: String,
        title: String,
        body: String,
        pinned: Boolean
    ): Response<Announcement> {
        return try {
            val collection = firestore.collection(MOSQUES).document(mosqueId).collection(ANNOUNCEMENTS)
            val docRef = collection.document()
            val announcement = Announcement(
                announcementId = docRef.id,
                title = title,
                body = body,
                postedBy = postedBy,
                postedAt = Timestamp.now(),
                pinned = pinned
            )
            docRef.set(announcement).await()
            logger.info(TAG, "Posted announcement ${docRef.id} to mosque $mosqueId")
            Response.Success(announcement)
        } catch (e: Exception) {
            logger.error(TAG, "postAnnouncement failed for $mosqueId", e)
            Response.Failure(e)
        }
    }

    override suspend fun updateAnnouncement(
        mosqueId: String,
        announcementId: String,
        title: String?,
        body: String?,
        pinned: Boolean?
    ): Response<Unit> {
        return try {
            val updates = mutableMapOf<String, Any?>()
            title?.let { updates["title"] = it }
            body?.let { updates["body"] = it }
            pinned?.let { updates["pinned"] = it }
            if (updates.isEmpty()) return Response.Success(Unit)

            firestore.collection(MOSQUES).document(mosqueId)
                .collection(ANNOUNCEMENTS).document(announcementId)
                .update(updates).await()
            Response.Success(Unit)
        } catch (e: Exception) {
            logger.error(TAG, "updateAnnouncement failed for $mosqueId/$announcementId", e)
            Response.Failure(e)
        }
    }

    override suspend fun deleteAnnouncement(mosqueId: String, announcementId: String): Response<Unit> {
        return try {
            firestore.collection(MOSQUES).document(mosqueId)
                .collection(ANNOUNCEMENTS).document(announcementId)
                .delete().await()
            Response.Success(Unit)
        } catch (e: Exception) {
            logger.error(TAG, "deleteAnnouncement failed for $mosqueId/$announcementId", e)
            Response.Failure(e)
        }
    }
}
