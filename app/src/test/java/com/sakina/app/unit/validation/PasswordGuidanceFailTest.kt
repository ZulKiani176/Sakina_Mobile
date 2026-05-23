package com.sakina.app.unit.validation

import com.sakina.app.presentation.validation.InputValidators
import org.junit.Assert.assertFalse
import org.junit.Test

class PasswordGuidanceFailTest {
    @Test
        fun `password guidance shows missing rules`() {
        // Checks that unmet password rules remain visible.
            val guidance = InputValidators.passwordGuidance("abc")
    
            assertFalse(guidance.all { it.passed })
        }
}
