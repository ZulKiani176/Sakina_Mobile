package com.sakina.app.unit.security

import com.sakina.app.data.auth.AuthRepository
import com.sakina.app.data.user.UserRepository
import com.sakina.app.presentation.screens.signup.SignupViewModel
import io.mockk.coVerify
import io.mockk.mockk
import org.junit.Assert.assertEquals
import org.junit.Test

class SignupWeakPasswordStopsAuthTest {

    @Test
    fun `weak signup password blocks auth call`() {
        // Checks that weak passwords are stopped before Firebase signup is called.
        val authRepository = mockk<AuthRepository>(relaxed = true)
        val userRepository = mockk<UserRepository>(relaxed = true)
        val vm = SignupViewModel(authRepository, userRepository)

        vm.onChange(
            displayName = "Test User",
            email = "test@example.com",
            password = "short1",
            confirmPassword = "short1"
        )
        vm.signUp {}

        coVerify(exactly = 0) { authRepository.signUp(any(), any()) }
        assertEquals("Use at least 8 characters", vm.uiState.passwordError)
    }
}
