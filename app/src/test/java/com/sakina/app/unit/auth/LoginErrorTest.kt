package com.sakina.app.unit.auth

import com.google.firebase.auth.FirebaseUser
import com.sakina.app.MainDispatcherRule
import com.sakina.app.data.auth.AuthRepository
import com.sakina.app.data.auth.Response
import com.sakina.app.presentation.screens.login.LoginViewModel
import io.mockk.coEvery
import io.mockk.every
import io.mockk.mockk
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test

@OptIn(ExperimentalCoroutinesApi::class)
class LoginErrorTest {
@get:Rule
    val mainDispatcherRule = MainDispatcherRule()

    private val testUid = "test-uid-123"
    private val testEmail = "test@example.com"
    private val validPassword = "sakina123"

    private fun mockFirebaseUser(): FirebaseUser {
        val firebaseUser = mockk<FirebaseUser>()
        every { firebaseUser.uid } returns testUid
        every { firebaseUser.email } returns testEmail
        return firebaseUser
    }

    @Test
        fun `wrong login shows clear error`() = runTest {
        // Checks that failed login attempts show a realistic message.
            val authRepository = mockk<AuthRepository>()
            coEvery { authRepository.signIn(testEmail, validPassword) } returns
                    Response.Failure(IllegalArgumentException("invalid-credential"))
            val vm = LoginViewModel(authRepository)
    
            vm.onChange(email = testEmail, password = validPassword)
            vm.signIn {}
    
            assertEquals("Email or password is incorrect", vm.uiState.generalError)
        }
}
