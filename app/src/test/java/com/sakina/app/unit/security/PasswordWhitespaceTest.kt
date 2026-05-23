package com.sakina.app.unit.security

import com.sakina.app.presentation.validation.InputValidators
import org.junit.Assert.assertEquals
import org.junit.Test

class PasswordWhitespaceTest {

    @Test
    fun `blank password rejected`() {
        // Checks that whitespace-only passwords are treated as missing.
        assertEquals("Password is required", InputValidators.validateSignupPassword("   "))
    }
}
