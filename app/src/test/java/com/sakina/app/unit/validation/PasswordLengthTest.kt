package com.sakina.app.unit.validation

import com.sakina.app.presentation.validation.InputValidators
import org.junit.Assert.assertEquals
import org.junit.Test

class PasswordLengthTest {
    @Test
        fun `password needs length`() {
        // Checks that signup password validation requires eight characters.
            assertEquals("Use at least 8 characters", InputValidators.validateSignupPassword("abc12"))
        }
}
