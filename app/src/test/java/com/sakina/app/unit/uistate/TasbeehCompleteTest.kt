package com.sakina.app.unit.uistate

import com.sakina.app.presentation.screens.tasbeeh.TasbeehUIState
import org.junit.Assert.assertTrue
import org.junit.Test

class TasbeehCompleteTest {
    @Test
        fun `complete at target`() {
        // Checks that tasbeeh is complete once the count reaches target.
            val state = TasbeehUIState(count = 33, targetCount = 33)
    
            assertTrue(state.isComplete)
        }
}
