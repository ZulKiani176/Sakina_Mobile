package com.sakina.app.unit.validation

import com.sakina.app.presentation.validation.InputValidators
import org.junit.Assert.assertNull
import org.junit.Test

class PasswordValidTest {
    @Test
        fun `valid password passes`() {
        // Checks that a password meeting the rules is accepted.
            assertNull(InputValidators.validateSignupPassword("sakina123"))
        }
}
