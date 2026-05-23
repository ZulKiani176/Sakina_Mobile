package com.sakina.app.data.note

import com.google.firebase.Timestamp
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.Query
import com.sakina.app.data.auth.AppLogger
import com.sakina.app.data.auth.Response
import com.sakina.app.data.tasbeeh.DhikrType
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.callbackFlow
import kotlinx.coroutines.tasks.await
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class NoteRepositoryImpl @Inject constructor(
    private val firestore: FirebaseFirestore,
    private val logger: AppLogger
) : NoteRepository {

    companion object {
        private const val TAG = "NoteRepository"
        private const val USERS = "users"
        private const val NOTES = "notes"
    }

    override fun observeNotes(uid: String): Flow<Response<List<Note>>> = callbackFlow {
        trySend(Response.Loading)
        val registration = firestore.collection(USERS).document(uid)
            .collection(NOTES)
            .orderBy("updatedAt", Query.Direction.DESCENDING)
            .addSnapshotListener { snapshot, error ->
                if (error != null) {
                    trySend(Response.Failure(error))
                    return@addSnapshotListener
                }
                val list = snapshot?.documents
                    ?.mapNotNull { doc -> doc.toObject(Note::class.java)?.copy(noteId = doc.id) }
                    .orEmpty()
                trySend(Response.Success(list))
            }
        awaitClose { registration.remove() }
    }

    override fun observeNotesByTag(uid: String, tag: String): Flow<Response<List<Note>>> = callbackFlow {
        trySend(Response.Loading)
        val registration = firestore.collection(USERS).document(uid)
            .collection(NOTES)
            .whereArrayContains("tags", tag)
            .orderBy("updatedAt", Query.Direction.DESCENDING)
            .addSnapshotListener { snapshot, error ->
                if (error != null) {
                    trySend(Response.Failure(error))
                    return@addSnapshotListener
                }
                val list = snapshot?.documents
                    ?.mapNotNull { doc -> doc.toObject(Note::class.java)?.copy(noteId = doc.id) }
                    .orEmpty()
                trySend(Response.Success(list))
            }
        awaitClose { registration.remove() }
    }

    override suspend fun getNote(uid: String, noteId: String): Response<Note> {
        return try {
            val snapshot = firestore.collection(USERS).document(uid)
                .collection(NOTES).document(noteId)
                .get().await()
            val note = snapshot.toObject(Note::class.java)?.copy(noteId = snapshot.id)
                ?: return Response.Failure(NoSuchElementException("Note not found: $noteId"))
            Response.Success(note)
        } catch (e: Exception) {
            logger.error(TAG, "getNote failed for $uid/$noteId", e)
            Response.Failure(e)
        }
    }

    override suspend fun createNote(
        uid: String,
        title: String,
        body: String,
        tags: List<String>,
        linkedDhikrType: DhikrType?
    ): Response<Note> {
        return try {
            val collection = firestore.collection(USERS).document(uid).collection(NOTES)
            val docRef = collection.document()
            val now = Timestamp.now()
            val note = Note(
                noteId = docRef.id,
                title = title,
                body = body,
                tags = tags,
                linkedDhikrType = linkedDhikrType,
                createdAt = now,
                updatedAt = now
            )
            docRef.set(note).await()
            logger.info(TAG, "Created note ${docRef.id} for $uid")
            Response.Success(note)
        } catch (e: Exception) {
            logger.error(TAG, "createNote failed for $uid", e)
            Response.Failure(e)
        }
    }

    override suspend fun updateNote(
        uid: String,
        noteId: String,
        title: String?,
        body: String?,
        tags: List<String>?,
        linkedDhikrType: DhikrType?
    ): Response<Unit> {
        return try {
            val updates = mutableMapOf<String, Any?>()
            title?.let { updates["title"] = it }
            body?.let { updates["body"] = it }
            tags?.let { updates["tags"] = it }
            linkedDhikrType?.let { updates["linkedDhikrType"] = it }
            updates["updatedAt"] = Timestamp.now()

            firestore.collection(USERS).document(uid)
                .collection(NOTES).document(noteId)
                .update(updates).await()
            Response.Success(Unit)
        } catch (e: Exception) {
            logger.error(TAG, "updateNote failed for $uid/$noteId", e)
            Response.Failure(e)
        }
    }

    override suspend fun deleteNote(uid: String, noteId: String): Response<Unit> {
        return try {
            firestore.collection(USERS).document(uid)
                .collection(NOTES).document(noteId)
                .delete().await()
            Response.Success(Unit)
        } catch (e: Exception) {
            logger.error(TAG, "deleteNote failed for $uid/$noteId", e)
            Response.Failure(e)
        }
    }
}