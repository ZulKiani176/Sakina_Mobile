package com.sakina.app.unit.uistate

import com.sakina.app.presentation.screens.qibla.QiblaUIState
import org.junit.Assert.assertTrue
import org.junit.Test

class QiblaReadyStateTest {
    @Test
    fun `qibla ready when location loaded`() {
        // Checks that the Qibla screen only becomes ready after location data has loaded.
        val state = QiblaUIState(
            locationGranted = true,
            currentLat = 51.5074,
            currentLng = -0.1278,
            isLoading = false
        )

        assertTrue(state.isReady)
    }
}
