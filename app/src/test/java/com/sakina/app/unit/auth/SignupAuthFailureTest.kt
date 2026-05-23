package com.sakina.app.unit.auth

import com.google.firebase.auth.FirebaseUser
import com.sakina.app.MainDispatcherRule
import com.sakina.app.data.auth.AuthRepository
import com.sakina.app.data.auth.Response
import com.sakina.app.data.user.User
import com.sakina.app.data.user.UserRepository
import com.sakina.app.presentation.screens.signup.SignupViewModel
import io.mockk.coEvery
import io.mockk.coVerify
import io.mockk.every
import io.mockk.mockk
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertFalse
import org.junit.Rule
import org.junit.Test

@OptIn(ExperimentalCoroutinesApi::class)
class SignupAuthFailureTest {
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
        fun `failed signup stops profile creation`() = runTest {
        // Checks that profile creation is skipped if Firebase signup fails.
            val authRepository = mockk<AuthRepository>()
            val userRepository = mockk<UserRepository>(relaxed = true)
            coEvery { authRepository.signUp(testEmail, validPassword) } returns
                    Response.Failure(IllegalArgumentException("network unavailable"))
            val vm = SignupViewModel(authRepository, userRepository)
    
            vm.onChange(
                displayName = "Test User",
                email = testEmail,
                password = validPassword,
                confirmPassword = validPassword
            )
            vm.signUp {}
    
            coVerify(exactly = 0) { userRepository.createUserProfile(any(), any(), any(), any()) }
            assertFalse(vm.uiState.isLoading)
        }
}
