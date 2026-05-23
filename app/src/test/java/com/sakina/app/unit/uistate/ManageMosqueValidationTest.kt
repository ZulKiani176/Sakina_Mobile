package com.sakina.app.unit.uistate

import com.sakina.app.presentation.screens.manage.ManageMosqueUIState
import org.junit.Assert.assertTrue
import org.junit.Test

class ManageMosqueValidationTest {
    @Test
    fun `manage mosque valid when required fields present`() {
        // Checks that mosque management can only save a selected mosque with required fields.
        val state = ManageMosqueUIState(
            mosqueId = "mosque-1",
            name = "Thames View Mosque",
            address = "London",
            jummahTime = "13:30"
        )

        assertTrue(state.isValid())
    }
}
