package com.sakina.app.unit.uistate

import com.sakina.app.data.note.Note
import com.sakina.app.presentation.screens.notes.NotesListUIState
import org.junit.Assert.assertEquals
import org.junit.Test

class NotesListTagFilterTest {
    @Test
    fun `notes tag filter returns matching notes`() {
        // Checks that selecting a tag hides notes without that tag.
        val state = NotesListUIState(
            notes = listOf(
                Note(noteId = "1", title = "Dhikr", tags = listOf("worship")),
                Note(noteId = "2", title = "Plan", tags = listOf("admin"))
            ),
            selectedTag = "worship"
        )

        assertEquals(listOf("1"), state.filteredNotes.map { it.noteId })
    }
}
