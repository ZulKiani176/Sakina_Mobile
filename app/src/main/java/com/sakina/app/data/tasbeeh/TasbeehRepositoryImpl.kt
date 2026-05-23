package com.sakina.app.data.tasbeeh

import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.Query
import com.sakina.app.data.auth.AppLogger
import com.sakina.app.data.auth.Response
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.callbackFlow
import kotlinx.coroutines.tasks.await
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class TasbeehRepositoryImpl @Inject constructor(
    private val firestore: FirebaseFirestore,
    private val logger: AppLogger
) : TasbeehRepository {

    companion object {
        private const val TAG = "TasbeehRepository"
        private const val USERS = "users"
        private const val SESSIONS = "tasbeehSessions"
    }

    override fun observeSessions(uid: String): Flow<Response<List<TasbeehSession>>> = callbackFlow {
        trySend(Response.Loading)
        val registration = firestore.collection(USERS).document(uid)
            .collection(SESSIONS)
            .orderBy("startedAt", Query.Direction.DESCENDING)
            .addSnapshotListener { snapshot, error ->
                if (error != null) {
                    trySend(Response.Failure(error))
                    return@addSnapshotListener
                }
                val list = snapshot?.documents
                    ?.mapNotNull { doc ->
                        doc.toObject(TasbeehSession::class.java)?.copy(sessionId = doc.id)
                    }
                    .orEmpty()
                trySend(Response.Success(list))
            }
        awaitClose { registration.remove() }
    }

    override suspend fun saveSession(uid: String, session: TasbeehSession): Response<TasbeehSession> {
        return try {
            val collection = firestore.collection(USERS).document(uid).collection(SESSIONS)
            val docRef = if (session.sessionId.isBlank()) collection.document() else collection.document(session.sessionId)
            val toSave = session.copy(sessionId = docRef.id)
            docRef.set(toSave).await()
            logger.info(TAG, "Saved tasbeeh session ${docRef.id} for $uid")
            Response.Success(toSave)
        } catch (e: Exception) {
            logger.error(TAG, "saveSession failed for $uid", e)
            Response.Failure(e)
        }
    }

    override suspend fun deleteSession(uid: String, sessionId: String): Response<Unit> {
        return try {
            firestore.collection(USERS).document(uid)
                .collection(SESSIONS).document(sessionId)
                .delete().await()
            Response.Success(Unit)
        } catch (e: Exception) {
            logger.error(TAG, "deleteSession failed for $uid/$sessionId", e)
            Response.Failure(e)
        }
    }
}