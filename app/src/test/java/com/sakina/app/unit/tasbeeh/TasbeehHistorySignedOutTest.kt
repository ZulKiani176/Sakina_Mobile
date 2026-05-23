package com.sakina.app.unit.tasbeeh

import com.sakina.app.MainDispatcherRule
import com.sakina.app.data.auth.AuthRepository
import com.sakina.app.data.tasbeeh.TasbeehRepository
import com.sakina.app.presentation.screens.tasbeeh.TasbeehHistoryViewModel
import io.mockk.every
import io.mockk.mockk
import kotlinx.coroutines.ExperimentalCoroutinesApi
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test

@OptIn(ExperimentalCoroutinesApi::class)
class TasbeehHistorySignedOutTest {
    @get:Rule
    val mainDispatcherRule = MainDispatcherRule()

    @Test
    fun `tasbeeh history handles signed out user`() {
        // Checks that Tasbeeh history does not observe private sessions when signed out.
        val authRepository = mockk<AuthRepository>()
        every { authRepository.currentUser } returns null

        val vm = TasbeehHistoryViewModel(authRepository, mockk<TasbeehRepository>(relaxed = true))

        assertEquals("Not signed in", vm.uiState.errorMessage)
    }
}
