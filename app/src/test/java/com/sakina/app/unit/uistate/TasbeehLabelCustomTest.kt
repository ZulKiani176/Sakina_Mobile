package com.sakina.app.unit.uistate

import com.sakina.app.data.tasbeeh.DhikrType
import com.sakina.app.presentation.screens.tasbeeh.TasbeehUIState
import org.junit.Assert.assertEquals
import org.junit.Test

class TasbeehLabelCustomTest {
    @Test
        fun `custom label displays`() {
        // Checks that custom dhikr displays the user's custom label.
            val state = TasbeehUIState(
                selectedDhikrType = DhikrType.CUSTOM,
                customLabel = "Astaghfirullah"
            )
    
            assertEquals("Astaghfirullah", state.displayLabel)
        }
}
