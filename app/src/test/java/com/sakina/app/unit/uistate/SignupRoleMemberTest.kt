package com.sakina.app.unit.uistate

import com.sakina.app.data.user.UserRole
import com.sakina.app.presentation.screens.signup.SignupUIState
import org.junit.Assert.assertEquals
import org.junit.Test

class SignupRoleMemberTest {
    @Test
        fun `signup defaults to member`() {
        // Checks that normal signup defaults to the member role.
            val state = SignupUIState(applyingAsImam = false)
    
            assertEquals(UserRole.MEMBER, state.intendedRole)
        }
}
