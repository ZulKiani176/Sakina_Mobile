package com.sakina.app.unit.uistate

import com.sakina.app.data.user.UserRole
import com.sakina.app.presentation.screens.signup.SignupUIState
import org.junit.Assert.assertEquals
import org.junit.Test

class SignupRoleImamTest {
    @Test
        fun `imam signup role is pending`() {
        // Checks that imam signup requests use the pending imam role.
            val state = SignupUIState(applyingAsImam = true)
    
            assertEquals(UserRole.PENDING_IMAM, state.intendedRole)
        }
}
