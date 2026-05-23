package com.sakina.app.unit.uistate

import com.sakina.app.data.mosque.Mosque
import com.sakina.app.presentation.screens.verify.ImamApplicationUIState
import org.junit.Assert.assertFalse
import org.junit.Test

class ImamApplicationStateTest {
    @Test
        fun `application disabled while submitting`() {
        // Checks that imam application submission cannot be repeated while loading.
            val state = ImamApplicationUIState(
                mosqueName = "Sakina Mosque",
                mosqueAddress = "London",
                contactPhone = "07123456789",
                isSubmitting = true
            )
    
            assertFalse(state.isValid())
        }
}
