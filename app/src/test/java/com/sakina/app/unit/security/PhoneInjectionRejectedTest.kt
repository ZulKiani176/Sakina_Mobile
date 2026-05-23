package com.sakina.app.unit.security

import com.sakina.app.presentation.validation.InputValidators
import org.junit.Assert.assertEquals
import org.junit.Test

class PhoneInjectionRejectedTest {

    @Test
    fun `phone injection rejected`() {
        // Checks that SQL-like phone input does not pass UK phone validation.
        assertEquals(
            "Enter a valid UK phone number",
            InputValidators.validateUkPhone("07123 OR 1=1")
        )
    }
}
