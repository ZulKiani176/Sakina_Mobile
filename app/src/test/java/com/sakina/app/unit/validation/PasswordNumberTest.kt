package com.sakina.app.unit.validation

import com.sakina.app.presentation.validation.InputValidators
import org.junit.Assert.assertEquals
import org.junit.Test

class PasswordNumberTest {
    @Test
        fun `password needs number`() {
        // Checks that signup password validation requires a number.
            assertEquals("Use at least one number", InputValidators.validateSignupPassword("abcdefgh"))
        }
}
