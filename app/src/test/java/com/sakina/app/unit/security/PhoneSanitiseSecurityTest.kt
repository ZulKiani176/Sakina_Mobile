package com.sakina.app.unit.security

import com.sakina.app.presentation.validation.InputValidators
import org.junit.Assert.assertEquals
import org.junit.Test

class PhoneSanitiseSecurityTest {

    @Test
    fun `phone input strips text payload`() {
        // Checks that non-phone characters are stripped before phone validation.
        assertEquals(
            "07123456789",
            InputValidators.sanitiseUkPhoneInput("07123<script>456789</script>")
        )
    }
}
