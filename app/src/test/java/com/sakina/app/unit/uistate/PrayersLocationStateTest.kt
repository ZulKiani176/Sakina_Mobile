package com.sakina.app.unit.uistate

import com.sakina.app.presentation.screens.prayers.PrayersUIState
import org.junit.Assert.assertTrue
import org.junit.Test

class PrayersLocationStateTest {
    @Test
    fun `prayers has location when coordinates present`() {
        // Checks that the Prayers state recognises when both coordinates are available.
        val state = PrayersUIState(
            latitude = 51.5074,
            longitude = -0.1278
        )

        assertTrue(state.hasLocation)
    }
}
