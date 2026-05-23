package com.sakina.app.unit.uistate

import com.sakina.app.presentation.screens.login.LoginUIState
import org.junit.Assert.assertFalse
import org.junit.Test

class LoginResetStateTest {
    @Test
        fun `reset disabled while sending`() {
        // Checks that the reset action is disabled during a reset request.
            val state = LoginUIState(email = "test@example.com", isResetSending = true)
    
            assertFalse(state.canSendPasswordReset())
        }
}
