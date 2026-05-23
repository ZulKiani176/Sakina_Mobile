package com.sakina.app.unit.profile

import com.google.firebase.auth.FirebaseUser
import com.sakina.app.MainDispatcherRule
import com.sakina.app.data.auth.AuthRepository
import com.sakina.app.data.auth.Response
import com.sakina.app.data.user.User
import com.sakina.app.data.user.UserRepository
import com.sakina.app.presentation.screens.profile.ProfileViewModel
import io.mockk.coEvery
import io.mockk.every
import io.mockk.mockk
import kotlinx.coroutines.ExperimentalCoroutinesApi
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test

@OptIn(ExperimentalCoroutinesApi::class)
class ProfileBlankNameTest {
    @get:Rule
    val mainDispatcherRule = MainDispatcherRule()

    @Test
    fun `profile rejects blank display name`() {
        // Checks that profile saving refuses a blank display name.
        val firebaseUser = mockk<FirebaseUser>()
        val authRepository = mockk<AuthRepository>()
        val userRepository = mockk<UserRepository>()
        every { firebaseUser.uid } returns "test-uid-123"
        every { authRepository.currentUser } returns firebaseUser
        coEvery { userRepository.getUserProfile("test-uid-123") } returns Response.Success(
            User(uid = "test-uid-123", displayName = "A. Yusuf")
        )
        val vm = ProfileViewModel(authRepository, userRepository)

        vm.onDisplayNameChange("   ")
        vm.saveProfile()

        assertEquals("Name cannot be empty", vm.errorMessage)
    }
}
