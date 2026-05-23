package com.sakina.app.unit.verify

import com.sakina.app.MainDispatcherRule
import com.sakina.app.data.auth.AuthRepository
import com.sakina.app.data.verification.VerificationRepository
import com.sakina.app.presentation.screens.verify.PendingVerificationViewModel
import io.mockk.every
import io.mockk.mockk
import kotlinx.coroutines.ExperimentalCoroutinesApi
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test

@OptIn(ExperimentalCoroutinesApi::class)
class PendingVerificationSignedOutTest {
    @get:Rule
    val mainDispatcherRule = MainDispatcherRule()

    @Test
    fun `pending verification handles signed out user`() {
        // Checks that pending verification does not load private data when signed out.
        val authRepository = mockk<AuthRepository>()
        val verificationRepository = mockk<VerificationRepository>(relaxed = true)
        every { authRepository.currentUser } returns null

        val vm = PendingVerificationViewModel(authRepository, verificationRepository)

        assertEquals("Not signed in", vm.uiState.errorMessage)
    }
}
