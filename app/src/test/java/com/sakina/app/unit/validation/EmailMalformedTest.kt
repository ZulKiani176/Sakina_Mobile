package com.sakina.app.unit.validation

import com.sakina.app.presentation.validation.InputValidators
import org.junit.Assert.assertEquals
import org.junit.Test

class EmailMalformedTest {
    @Test
        fun `malformed email rejected`() {
        // Checks that malformed email input is rejected.
            assertEquals("Enter a valid email address", InputValidators.validateEmail("not-an-email"))
        }
}
