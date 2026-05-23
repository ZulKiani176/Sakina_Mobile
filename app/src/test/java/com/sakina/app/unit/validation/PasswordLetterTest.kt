package com.sakina.app.unit.validation

import com.sakina.app.presentation.validation.InputValidators
import org.junit.Assert.assertEquals
import org.junit.Test

class PasswordLetterTest {
    @Test
        fun `password needs letter`() {
        // Checks that signup password validation requires a letter.
            assertEquals("Use at least one letter", InputValidators.validateSignupPassword("12345678"))
        }
}
