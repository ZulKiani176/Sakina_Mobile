package com.sakina.app.unit.validation

import com.sakina.app.presentation.validation.InputValidators
import org.junit.Assert.assertEquals
import org.junit.Test

class PhoneSanitiseTest {
    @Test
        fun `phone input is sanitised`() {
        // Checks that phone input keeps only digits and a leading plus.
            assertEquals("+447123456789", InputValidators.sanitiseUkPhoneInput("+44 7123 456 789"))
        }
}
