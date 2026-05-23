package com.sakina.app.unit.validation

import com.sakina.app.presentation.validation.InputValidators
import org.junit.Assert.assertEquals
import org.junit.Test

class EmailBlankTest {
    @Test
        fun `blank email rejected`() {
        // Checks that blank email input is rejected.
            assertEquals("Email is required", InputValidators.validateEmail(""))
        }
}
