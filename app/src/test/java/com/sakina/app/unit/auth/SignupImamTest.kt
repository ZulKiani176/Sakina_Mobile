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
import org.junit.Rule
import org.junit.Test

@OptIn(ExperimentalCoroutinesApi::class)
class SignupImamTest {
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
        fun `imam signup is pending`() = runTest {
        // Checks that imam applicants are created with the pending imam role.
            val firebaseUser = mockFirebaseUser()
            val authRepository = mockk<AuthRepository>()
            val userRepository = mockk<UserRepository>()
            coEvery { authRepository.signUp(testEmail, validPassword) } returns Response.Success(firebaseUser)
            coEvery {
                userRepository.createUserProfile(testUid, testEmail, "Imam User", UserRole.PENDING_IMAM)
            } returns Response.Success(User(uid = testUid, email = testEmail, displayName = "Imam User"))
            val vm = SignupViewModel(authRepository, userRepository)
    
            vm.onChange(
                displayName = "Imam User",
                email = testEmail,
                password = validPassword,
                confirmPassword = validPassword,
                applyingAsImam = true
            )
            vm.signUp {}
    
            coVerify { userRepository.createUserProfile(testUid, testEmail, "Imam User", UserRole.PENDING_IMAM) }
        }
}
