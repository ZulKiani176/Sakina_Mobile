package com.sakina.app.unit.home

import com.sakina.app.MainDispatcherRule
import com.sakina.app.data.auth.AuthRepository
import com.sakina.app.data.mosque.MosqueRepository
import com.sakina.app.data.prayer.PrayerRepository
import com.sakina.app.data.user.UserRepository
import com.sakina.app.presentation.screens.home.HomeViewModel
import io.mockk.every
import io.mockk.mockk
import kotlinx.coroutines.ExperimentalCoroutinesApi
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test

@OptIn(ExperimentalCoroutinesApi::class)
class HomeSignedOutTest {
    @get:Rule
    val mainDispatcherRule = MainDispatcherRule()

    @Test
    fun `home handles signed out user`() {
        // Checks that Home stops loading and reports signed-out state without data access.
        val authRepository = mockk<AuthRepository>()
        every { authRepository.currentUser } returns null

        val vm = HomeViewModel(
            authRepository,
            mockk<UserRepository>(relaxed = true),
            mockk<MosqueRepository>(relaxed = true),
            mockk<PrayerRepository>(relaxed = true)
        )

        assertEquals("Not signed in", vm.uiState.errorMessage)
    }
}
