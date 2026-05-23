package com.sakina.app.unit.validation

import com.sakina.app.presentation.validation.InputValidators
import org.junit.Assert.assertNull
import org.junit.Test

class EmailValidTest {
    @Test
        fun `valid email passes`() {
        // Checks that a well-formed email is accepted.
            assertNull(InputValidators.validateEmail("student@example.com"))
        }
}
