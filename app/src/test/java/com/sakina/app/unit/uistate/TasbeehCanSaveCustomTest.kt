package com.sakina.app.unit.uistate

import com.sakina.app.data.tasbeeh.DhikrType
import com.sakina.app.presentation.screens.tasbeeh.TasbeehUIState
import org.junit.Assert.assertFalse
import org.junit.Test

class TasbeehCanSaveCustomTest {
    @Test
        fun `custom save needs label`() {
        // Checks that custom dhikr save validation requires a label.
            val state = TasbeehUIState(
                selectedDhikrType = DhikrType.CUSTOM,
                customLabel = "",
                count = 5,
                targetCount = 33
            )
    
            assertFalse(state.canSave())
        }
}
