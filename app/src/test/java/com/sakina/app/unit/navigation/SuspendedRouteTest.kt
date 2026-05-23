package com.sakina.app.unit.navigation

import com.google.firebase.auth.FirebaseUser
import com.sakina.app.MainDispatcherRule
import com.sakina.app.data.auth.AppLogger
import com.sakina.app.data.auth.AuthRepository
import com.sakina.app.data.auth.Response
import com.sakina.app.data.user.User
import com.sakina.app.data.user.UserRepository
import com.sakina.app.data.user.UserRole
import com.sakina.app.data.verification.VerificationRepository
import com.sakina.app.navigation.NavScreen
import com.sakina.app.navigation.ShellViewModel
import io.mockk.coEvery
import io.mockk.every
import io.mockk.mockk
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.emptyFlow
import kotlinx.coroutines.test.advanceUntilIdle
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test

@OptIn(ExperimentalCoroutinesApi::class)
class SuspendedRouteTest {
    @get:Rule
    val mainDispatcherRule = MainDispatcherRule()

    @Test
    fun `suspended user routes to suspended screen`() = runTest {
        // Checks that a suspended account cannot enter the normal app shell.
        val firebaseUser = mockk<FirebaseUser>()
        val authRepository = mockk<AuthRepository>()
        val userRepository = mockk<UserRepository>()
        every { firebaseUser.uid } returns "suspended-uid"
        every { authRepository.currentUser } returns firebaseUser
        every { authRepository.authStateFlow() } returns emptyFlow()
        coEvery { userRepository.getUserProfile("suspended-uid") } returns Response.Success(
            User(uid = "suspended-uid", role = UserRole.MEMBER, suspended = true)
        )
        val vm = ShellViewModel(
            authRepository,
            userRepository,
            mockk<VerificationRepository>(relaxed = true),
            mockk<AppLogger>(relaxed = true)
        )

        var route = ""
        vm.resolveStartRoute { resolved -> route = resolved }
        advanceUntilIdle()

        assertEquals(NavScreen.Suspended.route, route)
    }
}
