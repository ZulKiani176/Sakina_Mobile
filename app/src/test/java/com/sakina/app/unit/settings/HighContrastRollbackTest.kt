package com.sakina.app.unit.settings

import com.google.firebase.auth.FirebaseUser
import com.sakina.app.MainDispatcherRule
import com.sakina.app.data.auth.AuthRepository
import com.sakina.app.data.auth.Response
import com.sakina.app.data.user.FieldUpdate
import com.sakina.app.data.user.User
import com.sakina.app.data.user.UserRepository
import com.sakina.app.presentation.screens.settings.SettingsViewModel
import io.mockk.coEvery
import io.mockk.every
import io.mockk.mockk
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Rule
import org.junit.Test

@OptIn(ExperimentalCoroutinesApi::class)
class HighContrastRollbackTest {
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
        fun `contrast rollback on failure`() = runTest {
        // Checks that high contrast reverts locally if Firestore update fails.
            val userRepository = mockUserRepository()
            coEvery {
                userRepository.updateUserProfile(uid = testUid, highContrastEnabled = FieldUpdate.SetTo(true))
            } returns Response.Failure(IllegalStateException("permission"))
            val vm = createViewModel(userRepository = userRepository)
    
            vm.toggleHighContrast(true)
    
            assertFalse(vm.highContrastEnabled)
            assertEquals("Could not update high contrast setting. Try again.", vm.securityMessage)
        }
}
