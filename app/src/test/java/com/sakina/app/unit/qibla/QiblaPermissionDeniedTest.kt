package com.sakina.app.unit.qibla

import com.sakina.app.presentation.screens.qibla.QiblaViewModel
import org.junit.Assert.assertEquals
import org.junit.Test

class QiblaPermissionDeniedTest {
    @Test
    fun `qibla reports denied location permission`() {
        // Checks that Qibla exposes a clear error when location permission is denied.
        val vm = QiblaViewModel()

        vm.onLocationDenied()

        assertEquals("Location permission is required to find Qibla", vm.uiState.errorMessage)
    }
}
