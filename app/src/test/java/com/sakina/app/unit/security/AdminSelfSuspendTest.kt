package com.sakina.app.unit.security

import com.sakina.app.MainDispatcherRule
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test

class AdminSelfSuspendTest {

    @get:Rule
    val mainDispatcherRule = MainDispatcherRule()

    @Test
    fun `admin cannot suspend self`() {
        // Checks that admins cannot lock themselves out by suspension.
        val vm = createAdminUsersViewModel()

        vm.setSuspended("admin-uid", true)

        assertEquals("You cannot suspend your own admin account", vm.uiState.errorMessage)
    }
}
