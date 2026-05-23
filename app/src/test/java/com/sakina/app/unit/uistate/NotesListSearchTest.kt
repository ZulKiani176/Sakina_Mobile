package com.sakina.app.unit.uistate

import com.sakina.app.data.note.Note
import com.sakina.app.presentation.screens.notes.NotesListUIState
import org.junit.Assert.assertEquals
import org.junit.Test

class NotesListSearchTest {
    @Test
    fun `notes search filters title and body`() {
        // Checks that the notes list filters by visible title and body text.
        val state = NotesListUIState(
            notes = listOf(
                Note(noteId = "1", title = "Morning reflection", body = "Calm start"),
                Note(noteId = "2", title = "Shopping", body = "Milk")
            ),
            searchQuery = "calm"
        )

        assertEquals(listOf("1"), state.filteredNotes.map { it.noteId })
    }
}
