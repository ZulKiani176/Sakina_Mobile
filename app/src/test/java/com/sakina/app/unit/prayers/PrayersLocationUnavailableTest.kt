package com.sakina.app.unit.prayers

import com.sakina.app.MainDispatcherRule
import com.sakina.app.data.auth.AuthRepository
import com.sakina.app.data.prayer.PrayerRepository
import com.sakina.app.presentation.screens.prayers.PrayersViewModel
import io.mockk.every
import io.mockk.mockk
import kotlinx.coroutines.ExperimentalCoroutinesApi
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test

@OptIn(ExperimentalCoroutinesApi::class)
class PrayersLocationUnavailableTest {
    @get:Rule
    val mainDispatcherRule = MainDispatcherRule()

    @Test
    fun `prayers records location unavailable message`() {
        // Checks that the Prayers ViewModel surfaces fallback location messages.
        val authRepository = mockk<AuthRepository>()
        every { authRepository.currentUser } returns null
        val vm = PrayersViewModel(authRepository, mockk<PrayerRepository>(relaxed = true))

        vm.onLocationUnavailable("Using default London location")

        assertEquals("Using default London location", vm.uiState.locationMessage)
    }
}
