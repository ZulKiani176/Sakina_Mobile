package com.sakina.app.unit.uistate

import com.sakina.app.presentation.screens.notes.NoteEditorUIState
import org.junit.Assert.assertTrue
import org.junit.Test

class NoteCanSaveTest {
    @Test
        fun `note can save with title`() {
        // Checks that a note with a title is saveable when idle.
            val state = NoteEditorUIState(title = "Reflection")
    
            assertTrue(state.canSave())
        }
}
