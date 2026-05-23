package com.sakina.app.unit.validation

import com.sakina.app.presentation.validation.InputValidators
import org.junit.Assert.assertNull
import org.junit.Test

class PhoneValidTest {
    @Test
        fun `valid UK mobile passes`() {
        // Checks that a flexible UK mobile format is accepted.
            assertNull(InputValidators.validateUkPhone("07123 456 789"))
        }
}
