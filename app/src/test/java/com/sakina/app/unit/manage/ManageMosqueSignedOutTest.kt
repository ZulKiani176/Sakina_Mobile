package com.sakina.app.unit.manage

import com.sakina.app.MainDispatcherRule
import com.sakina.app.data.auth.AuthRepository
import com.sakina.app.data.mosque.MosqueRepository
import com.sakina.app.data.verification.VerificationRepository
import com.sakina.app.presentation.screens.manage.ManageMosqueViewModel
import io.mockk.every
import io.mockk.mockk
import kotlinx.coroutines.ExperimentalCoroutinesApi
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test

@OptIn(ExperimentalCoroutinesApi::class)
class ManageMosqueSignedOutTest {
    @get:Rule
    val mainDispatcherRule = MainDispatcherRule()

    @Test
    fun `manage mosque handles signed out user`() {
        // Checks that mosque management refuses to load when there is no signed-in Imam.
        val authRepository = mockk<AuthRepository>()
        every { authRepository.currentUser } returns null

        val vm = ManageMosqueViewModel(
            authRepository,
            mockk<MosqueRepository>(relaxed = true),
            mockk<VerificationRepository>(relaxed = true)
        )

        assertEquals("Not signed in", vm.uiState.errorMessage)
    }
}
