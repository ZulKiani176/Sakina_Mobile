package com.sakina.app.unit.auth

import com.google.firebase.auth.FirebaseUser
import com.sakina.app.MainDispatcherRule
import com.sakina.app.data.auth.AuthRepository
import com.sakina.app.data.auth.Response
import com.sakina.app.data.user.User
import com.sakina.app.data.user.UserRepository
import com.sakina.app.data.user.UserRole
import com.sakina.app.presentation.screens.signup.SignupViewModel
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
class SignupMemberTest {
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
        fun `member signup creates profile`() = runTest {
        // Checks that normal signup creates a member profile.
            val firebaseUser = mockFirebaseUser()
            val authRepository = mockk<AuthRepository>()
            val userRepository = mockk<UserRepository>()
            coEvery { authRepository.signUp(testEmail, validPassword) } returns Response.Success(firebaseUser)
            coEvery {
                userRepository.createUserProfile(testUid, testEmail, "Test User", UserRole.MEMBER)
            } returns Response.Success(User(uid = testUid, email = testEmail, displayName = "Test User"))
            val vm = SignupViewModel(authRepository, userRepository)
            var success = false
    
            vm.onChange(
                displayName = "Test User",
                email = testEmail,
                password = validPassword,
                confirmPassword = validPassword,
                applyingAsImam = false
            )
            vm.signUp { success = true }
    
            coVerify { userRepository.createUserProfile(testUid, testEmail, "Test User", UserRole.MEMBER) }
            assertTrue(success)
        }
}
