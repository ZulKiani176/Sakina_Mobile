package com.sakina.app.data.note

import com.sakina.app.data.auth.Response
import kotlinx.coroutines.flow.Flow

interface NoteRepository {
    fun observeNotes(uid: String): Flow<Response<List<Note>>>

    fun observeNotesByTag(uid: String, tag: String): Flow<Response<List<Note>>>

    suspend fun getNote(uid: String, noteId: String): Response<Note>

    suspend fun createNote(
        uid: String,
        title: String,
        body: String,
        tags: List<String> = emptyList(),
        linkedDhikrType: com.sakina.app.data.tasbeeh.DhikrType? = null
    ): Response<Note>

    suspend fun updateNote(
        uid: String,
        noteId: String,
        title: String? = null,
        body: String? = null,
        tags: List<String>? = null,
        linkedDhikrType: com.sakina.app.data.tasbeeh.DhikrType? = null
    ): Response<Unit>

    suspend fun deleteNote(uid: String, noteId: String): Response<Unit>
}