package com.sakina.app.unit.auth

import com.google.firebase.auth.FirebaseUser
import com.sakina.app.MainDispatcherRule
import com.sakina.app.data.auth.AuthRepository
import com.sakina.app.data.auth.Response
import com.sakina.app.presentation.screens.login.LoginViewModel
import io.mockk.coEvery
import io.mockk.coVerify
import io.mockk.every
import io.mockk.mockk
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test

@OptIn(ExperimentalCoroutinesApi::class)
class LoginSuccessTest {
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
        fun `valid login calls repository`() = runTest {
        // Checks that valid credentials call signIn and return email verification state.
            val user = mockk<FirebaseUser>()
            every { user.isEmailVerified } returns true
            val authRepository = mockk<AuthRepository>()
            coEvery { authRepository.signIn(testEmail, validPassword) } returns Response.Success(user)
            val vm = LoginViewModel(authRepository)
            var verified = false
    
            vm.onChange(email = testEmail, password = validPassword)
            vm.signIn { verified = it }
    
            coVerify { authRepository.signIn(testEmail, validPassword) }
            assertTrue(verified)
        }
}
