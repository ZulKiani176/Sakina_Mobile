package com.sakina.app.unit.security

import com.sakina.app.presentation.validation.InputValidators
import org.junit.Assert.assertEquals
import org.junit.Test

class ScriptEmailTest {

    @Test
    fun `script email rejected`() {
        // Checks that script-like text is not accepted as an email address.
        assertEquals(
            "Enter a valid email address",
            InputValidators.validateEmail("<script>alert(1)</script>@example.com")
        )
    }
}
