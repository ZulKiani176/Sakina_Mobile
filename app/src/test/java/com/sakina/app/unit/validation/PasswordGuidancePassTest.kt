package com.sakina.app.unit.validation

import com.sakina.app.presentation.validation.InputValidators
import org.junit.Assert.assertTrue
import org.junit.Test

class PasswordGuidancePassTest {
    @Test
        fun `password guidance passes`() {
        // Checks that password guidance marks all completed rules.
            val guidance = InputValidators.passwordGuidance("sakina123")
    
            assertTrue(guidance.all { it.passed })
        }
}
