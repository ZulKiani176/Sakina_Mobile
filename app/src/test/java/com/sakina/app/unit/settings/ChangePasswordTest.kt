package com.sakina.app.unit.settings

import com.google.firebase.auth.FirebaseUser
import com.sakina.app.MainDispatcherRule
import com.sakina.app.data.auth.AuthRepository
import com.sakina.app.data.auth.Response
import com.sakina.app.data.user.User
import com.sakina.app.data.user.UserRepository
import com.sakina.app.presentation.screens.settings.SettingsViewModel
import io.mockk.coEvery
import io.mockk.coVerify
import io.mockk.every
import io.mockk.mockk
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test

@OptIn(ExperimentalCoroutinesApi::class)
class ChangePasswordTest {
@get:Rule
    val mainDispatcherRule = MainDispatcherRule()

    private val testUid = "test-uid-123"

    private fun createViewModel(
        authRepository: AuthRepository = mockAuthRepository(),
        userRepository: UserRepository = mockUserRepository()
    ): SettingsViewModel {
        return SettingsViewModel(authRepository, userRepository)
    }

    private fun mockAuthRepository(): AuthRepository {
        val authRepository = mockk<AuthRepository>()
        every { authRepository.currentUser } returns mockFirebaseUser()
        return authRepository
    }

    private fun mockUserRepository(): UserRepository {
        val userRepository = mockk<UserRepository>(relaxed = true)
        coEvery { userRepository.getUserProfile(testUid) } returns Response.Success(
            User(uid = testUid, notificationsEnabled = true, highContrastEnabled = false)
        )
        return userRepository
    }

    private fun mockFirebaseUser(): FirebaseUser {
        val user = mockk<FirebaseUser>()
        every { user.uid } returns testUid
        return user
    }

    @Test
        fun `valid password change calls auth`() = runTest {
        // Checks that valid password change details call the auth repository.
            val authRepository = mockAuthRepository()
            val userRepository = mockUserRepository()
            coEvery { authRepository.changePassword("oldpass123", "newpass123") } returns Response.Success(Unit)
            val vm = SettingsViewModel(authRepository, userRepository)
    
            vm.onPasswordFieldsChange(
                currentPassword = "oldpass123",
                newPassword = "newpass123",
                confirmNewPassword = "newpass123"
            )
            vm.changePassword()
    
            coVerify { authRepository.changePassword("oldpass123", "newpass123") }
            assertEquals("Password changed successfully", vm.passwordSuccessMessage)
        }
}
