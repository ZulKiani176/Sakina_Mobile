package com.sakina.app.unit.security

import com.sakina.app.MainDispatcherRule
import com.sakina.app.data.auth.AuthRepository
import com.sakina.app.data.auth.Response
import com.sakina.app.presentation.screens.login.LoginViewModel
import io.mockk.coEvery
import io.mockk.mockk
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test

class PasswordResetEnumerationTest {

    @get:Rule
    val mainDispatcherRule = MainDispatcherRule()

    @Test
    fun `reset does not reveal account existence`() = runTest {
        // Checks that password reset uses neutral wording for unknown emails.
        val authRepository = mockk<AuthRepository>()
        coEvery { authRepository.sendPasswordReset("missing@example.com") } returns
                Response.Failure(IllegalArgumentException("user-not-found"))
        val vm = LoginViewModel(authRepository)

        vm.onChange(email = "missing@example.com")
        vm.sendPasswordReset()

        assertEquals("If an account exists, a reset email has been sent", vm.uiState.generalError)
    }
}
