package com.sakina.app.unit.admin

import com.sakina.app.MainDispatcherRule
import com.sakina.app.data.auth.Response
import com.sakina.app.data.verification.ImamVerificationRequest
import com.sakina.app.data.verification.VerificationRepository
import com.sakina.app.presentation.screens.admin.AdminPendingQueueViewModel
import io.mockk.every
import io.mockk.mockk
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.flowOf
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test

@OptIn(ExperimentalCoroutinesApi::class)
class AdminPendingQueueLoadTest {
    @get:Rule
    val mainDispatcherRule = MainDispatcherRule()

    @Test
    fun `pending queue loads requests`() {
        // Checks that the admin queue displays pending Imam verification requests.
        val verificationRepository = mockk<VerificationRepository>()
        every { verificationRepository.observePendingRequests() } returns flowOf(
            Response.Success(listOf(ImamVerificationRequest(requestId = "request-1")))
        )

        val vm = AdminPendingQueueViewModel(verificationRepository)

        assertEquals(1, vm.uiState.requests.size)
    }
}
