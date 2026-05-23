package com.sakina.app.unit.auth

import com.google.firebase.auth.FirebaseUser
import com.sakina.app.MainDispatcherRule
import com.sakina.app.data.auth.AuthRepository
import com.sakina.app.data.user.User
import com.sakina.app.data.user.UserRepository
import com.sakina.app.presentation.screens.signup.SignupViewModel
import io.mockk.every
import io.mockk.mockk
import kotlinx.coroutines.ExperimentalCoroutinesApi
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test

@OptIn(ExperimentalCoroutinesApi::class)
class SignupPasswordMatchTest {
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
        fun `signup rejects mismatched passwords`() {
        // Checks that signup requires matching password fields.
            val authRepository = mockk<AuthRepository>()
            val userRepository = mockk<UserRepository>()
            val vm = SignupViewModel(authRepository, userRepository)
    
            vm.onChange(
                displayName = "Test User",
                email = testEmail,
                password = validPassword,
                confirmPassword = "different123"
            )
            vm.signUp {}
    
            assertEquals("Passwords do not match", vm.uiState.confirmPasswordError)
        }
}
