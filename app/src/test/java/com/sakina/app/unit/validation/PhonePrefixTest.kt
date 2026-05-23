package com.sakina.app.unit.validation

import com.sakina.app.presentation.validation.InputValidators
import org.junit.Assert.assertEquals
import org.junit.Test

class PhonePrefixTest {
    @Test
        fun `phone needs UK prefix`() {
        // Checks that local UK numbers must start with zero or +44.
            assertEquals("UK numbers should start with 0 or +44", InputValidators.validateUkPhone("7123456789"))
        }
}
