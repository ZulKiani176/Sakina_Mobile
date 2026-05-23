package com.sakina.app.unit.validation

import com.sakina.app.presentation.validation.InputValidators
import org.junit.Assert.assertEquals
import org.junit.Test

class PhoneCountryTest {
    @Test
        fun `non UK phone rejected`() {
        // Checks that non-UK phone numbers are rejected.
            assertEquals("Use a UK phone number", InputValidators.validateUkPhone("+33123456789"))
        }
}
