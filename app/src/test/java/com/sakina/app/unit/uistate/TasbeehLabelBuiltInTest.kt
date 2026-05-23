package com.sakina.app.unit.uistate

import com.sakina.app.data.tasbeeh.DhikrType
import com.sakina.app.presentation.screens.tasbeeh.TasbeehUIState
import org.junit.Assert.assertEquals
import org.junit.Test

class TasbeehLabelBuiltInTest {
    @Test
        fun `built in label displays`() {
        // Checks that built-in dhikr types display their standard label.
            val state = TasbeehUIState(selectedDhikrType = DhikrType.ALLAHU_AKBAR)
    
            assertEquals("Allahu Akbar", state.displayLabel)
        }
}
