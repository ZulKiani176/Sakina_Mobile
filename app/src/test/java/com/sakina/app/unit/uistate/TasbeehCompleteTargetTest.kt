package com.sakina.app.unit.uistate

import com.sakina.app.presentation.screens.tasbeeh.TasbeehUIState
import org.junit.Assert.assertFalse
import org.junit.Test

class TasbeehCompleteTargetTest {
    @Test
        fun `zero target not complete`() {
        // Checks that a zero target cannot mark a session complete.
            val state = TasbeehUIState(count = 1, targetCount = 0)
    
            assertFalse(state.isComplete)
        }
}
