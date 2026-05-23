package com.sakina.app.unit.security

import com.sakina.app.presentation.validation.InputValidators
import org.junit.Assert.assertEquals
import org.junit.Test

class EmailInjectionTest {

    @Test
    fun `newline email rejected`() {
        // Checks that header-injection style email input is rejected.
        assertEquals(
            "Enter a valid email address",
            InputValidators.validateEmail("user@example.com\nBcc:attacker@example.com")
        )
    }
}
