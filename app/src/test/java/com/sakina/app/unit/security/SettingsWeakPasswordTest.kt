package com.sakina.app.unit.security

import com.sakina.app.MainDispatcherRule
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test

class SettingsWeakPasswordTest {

    @get:Rule
    val mainDispatcherRule = MainDispatcherRule()

    @Test
    fun `weak new password rejected`() {
        // Checks that account password changes reuse the app password rules.
        val vm = createSettingsViewModel()

        vm.onPasswordFieldsChange(
            currentPassword = "oldpass123",
            newPassword = "short1",
            confirmNewPassword = "short1"
        )
        vm.changePassword()

        assertEquals("Use at least 8 characters", vm.passwordErrorMessage)
    }
}
