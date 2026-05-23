package com.sakina.app.unit.security

import com.sakina.app.MainDispatcherRule
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test

class SettingsSamePasswordTest {

    @get:Rule
    val mainDispatcherRule = MainDispatcherRule()

    @Test
    fun `same password rejected`() {
        // Checks that changing to the same password is blocked locally.
        val vm = createSettingsViewModel()

        vm.onPasswordFieldsChange(
            currentPassword = "sakina123",
            newPassword = "sakina123",
            confirmNewPassword = "sakina123"
        )
        vm.changePassword()

        assertEquals("Choose a password you have not used here", vm.passwordErrorMessage)
    }
}
