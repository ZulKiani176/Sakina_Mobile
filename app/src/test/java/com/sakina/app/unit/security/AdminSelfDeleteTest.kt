package com.sakina.app.unit.security

import com.sakina.app.MainDispatcherRule
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test

class AdminSelfDeleteTest {

    @get:Rule
    val mainDispatcherRule = MainDispatcherRule()

    @Test
    fun `admin cannot delete self`() {
        // Checks that admins cannot delete their own profile document.
        val vm = createAdminUsersViewModel()

        vm.deleteProfile("admin-uid")

        assertEquals("You cannot delete your own admin profile", vm.uiState.errorMessage)
    }
}
