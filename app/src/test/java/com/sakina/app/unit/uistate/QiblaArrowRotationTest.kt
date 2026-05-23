package com.sakina.app.unit.uistate

import com.sakina.app.presentation.screens.qibla.QiblaUIState
import org.junit.Assert.assertEquals
import org.junit.Test

class QiblaArrowRotationTest {
    @Test
    fun `qibla arrow rotation wraps around compass`() {
        // Checks that the Qibla arrow rotation handles crossing north correctly.
        val state = QiblaUIState(
            azimuthDegrees = 350f,
            qiblaBearing = 10f
        )

        assertEquals(20f, state.arrowRotation)
    }
}
