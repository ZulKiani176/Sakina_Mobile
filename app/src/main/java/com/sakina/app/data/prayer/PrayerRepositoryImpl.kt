package com.sakina.app.data.prayer

import com.google.firebase.Timestamp
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.Query
import com.sakina.app.data.api.AlAdhanService
import com.sakina.app.data.auth.AppLogger
import com.sakina.app.data.auth.Response
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.callbackFlow
import kotlinx.coroutines.tasks.await
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class PrayerRepositoryImpl @Inject constructor(
    private val firestore: FirebaseFirestore,
    private val dao: PrayerTimesDao,
    private val alAdhanService: AlAdhanService,
    private val logger: AppLogger
) : PrayerRepository {

    companion object {
        private const val TAG = "PrayerRepository"
        private const val USERS = "users"
        private const val PRAYER_LOGS = "prayerLogs"
        
        
        
    }

    

    override suspend fun getPrayerTimes(
        date: String,
        latitude: Double,
        longitude: Double
    ): Response<CachedPrayerTimes> {
        val locationKey = "%.2f,%.2f".format(latitude, longitude)
        return try {
            
            dao.get(date, locationKey)?.let { cached ->
                return Response.Success(cached)
            }

            
            val apiDate = isoToAladhanDate(date) 
            val response = alAdhanService.getTimings(
                date = apiDate,
                latitude = latitude,
                longitude = longitude,
                method = AlAdhanService.METHOD_MWL
            )

            
            val timings = response.data.timings
            val cached = CachedPrayerTimes(
                date = date,
                locationKey = locationKey,
                fajr = stripTimeZone(timings.Fajr),
                sunrise = stripTimeZone(timings.Sunrise),
                dhuhr = stripTimeZone(timings.Dhuhr),
                asr = stripTimeZone(timings.Asr),
                maghrib = stripTimeZone(timings.Maghrib),
                isha = stripTimeZone(timings.Isha),
                fetchedAt = System.currentTimeMillis(),
                source = "AlAdhan"
            )
            dao.upsert(cached)
            logger.info(TAG, "Cached prayer times for $date @ $locationKey")
            Response.Success(cached)
        } catch (e: Exception) {
            logger.error(TAG, "getPrayerTimes failed for $date @ $locationKey", e)
            Response.Failure(e)
        }
    }

    private fun stripTimeZone(time: String): String =
        time.substringBefore(" ").trim()

    private fun isoToAladhanDate(iso: String): String {
        val parts = iso.split("-")
        require(parts.size == 3) { "Bad ISO date: $iso" }
        return "${parts[2]}-${parts[1]}-${parts[0]}"
    }

    

    override fun observePrayerLog(uid: String, date: String): Flow<Response<PrayerLog>> = callbackFlow {
        trySend(Response.Loading)
        val docRef = firestore.collection(USERS).document(uid)
            .collection(PRAYER_LOGS).document(date)
        val registration = docRef.addSnapshotListener { snapshot, error ->
            if (error != null) {
                trySend(Response.Failure(error))
                return@addSnapshotListener
            }
            val log = snapshot?.toObject(PrayerLog::class.java)?.copy(date = date)
                ?: PrayerLog(date = date) 
            trySend(Response.Success(log))
        }
        awaitClose { registration.remove() }
    }

    override suspend fun updatePrayerStatus(
        uid: String,
        date: String,
        prayer: Prayer,
        status: PrayerStatus
    ): Response<Unit> {
        return try {
            val docRef = firestore.collection(USERS).document(uid)
                .collection(PRAYER_LOGS).document(date)

            val field = when (prayer) {
                Prayer.FAJR -> "fajr"
                Prayer.DHUHR -> "dhuhr"
                Prayer.ASR -> "asr"
                Prayer.MAGHRIB -> "maghrib"
                Prayer.ISHA -> "isha"
            }
            
            val updates = mapOf(
                field to status,
                "date" to date,
                "updatedAt" to Timestamp.now()
            )
            docRef.set(updates, com.google.firebase.firestore.SetOptions.merge()).await()
            Response.Success(Unit)
        } catch (e: Exception) {
            logger.error(TAG, "updatePrayerStatus failed for $uid/$date/$prayer", e)
            Response.Failure(e)
        }
    }

    override suspend fun getRecentLogs(uid: String, count: Int): Response<List<PrayerLog>> {
        return try {
            val snapshot = firestore.collection(USERS).document(uid)
                .collection(PRAYER_LOGS)
                .orderBy("date", Query.Direction.DESCENDING)
                .limit(count.toLong())
                .get().await()
            val logs = snapshot.documents.mapNotNull { doc ->
                doc.toObject(PrayerLog::class.java)?.copy(date = doc.id)
            }
            Response.Success(logs)
        } catch (e: Exception) {
            logger.error(TAG, "getRecentLogs failed for $uid", e)
            Response.Failure(e)
        }
    }
}
