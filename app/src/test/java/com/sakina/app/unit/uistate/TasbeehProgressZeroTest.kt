package com.sakina.app.unit.uistate

import com.sakina.app.presentation.screens.tasbeeh.TasbeehUIState
import org.junit.Assert.assertEquals
import org.junit.Test

class TasbeehProgressZeroTest {
    @Test
        fun `zero target gives zero progress`() {
        // Checks that zero target avoids divide-by-zero progress.
            val state = TasbeehUIState(count = 10, targetCount = 0)
    
            assertEquals(0f, state.progress)
        }
}
