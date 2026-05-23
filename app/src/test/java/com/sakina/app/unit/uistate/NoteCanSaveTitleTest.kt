package com.sakina.app.unit.uistate

import com.sakina.app.presentation.screens.notes.NoteEditorUIState
import org.junit.Assert.assertFalse
import org.junit.Test

class NoteCanSaveTitleTest {
    @Test
        fun `note needs title to save`() {
        // Checks that note save validation requires a non-blank title.
            val state = NoteEditorUIState(title = "   ", body = "Body")
    
            assertFalse(state.canSave())
        }
}
