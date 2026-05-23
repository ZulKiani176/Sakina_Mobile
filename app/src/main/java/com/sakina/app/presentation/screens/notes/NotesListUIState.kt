package com.sakina.app.presentation.screens.notes

import com.sakina.app.data.note.Note

data class NotesListUIState(
    val notes: List<Note> = emptyList(),
    val searchQuery: String = "",
    val selectedTag: String? = null,
    val availableTags: List<String> = emptyList(),
    val isLoading: Boolean = true,
    val errorMessage: String? = null,
    val deletingNoteId: String? = null
) {

    val filteredNotes: List<Note>
        get() {
            val q = searchQuery.trim().lowercase()
            return notes.filter { note ->
                val matchesQuery = q.isEmpty() ||
                        note.title.lowercase().contains(q) ||
                        note.body.lowercase().contains(q)
                val matchesTag = selectedTag == null || selectedTag in note.tags
                matchesQuery && matchesTag
            }
        }
}