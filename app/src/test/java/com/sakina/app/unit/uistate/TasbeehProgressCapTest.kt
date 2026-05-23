package com.sakina.app.unit.uistate

import com.sakina.app.presentation.screens.tasbeeh.TasbeehUIState
import org.junit.Assert.assertEquals
import org.junit.Test

class TasbeehProgressCapTest {
    @Test
        fun `progress capped at full`() {
        // Checks that progress never exceeds one hundred percent.
            val state = TasbeehUIState(count = 40, targetCount = 33)
    
            assertEquals(1f, state.progress)
        }
}
