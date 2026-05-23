package com.sakina.app.unit.admin

import com.sakina.app.MainDispatcherRule
import com.sakina.app.data.admin.AdminAuditLog
import com.sakina.app.data.admin.AdminAuditRepository
import com.sakina.app.data.auth.Response
import com.sakina.app.data.verification.ImamVerificationRequest
import com.sakina.app.data.verification.VerificationRepository
import com.sakina.app.presentation.screens.admin.AdminHomeViewModel
import io.mockk.every
import io.mockk.mockk
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.flowOf
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test

@OptIn(ExperimentalCoroutinesApi::class)
class AdminHomeDashboardLoadTest {
    @get:Rule
    val mainDispatcherRule = MainDispatcherRule()

    @Test
    fun `admin home loads dashboard data`() {
        // Checks that Admin Home combines pending requests and recent audit logs.
        val verificationRepository = mockk<VerificationRepository>()
        val auditRepository = mockk<AdminAuditRepository>()
        every { verificationRepository.observePendingRequests() } returns flowOf(
            Response.Success(listOf(ImamVerificationRequest(requestId = "request-1")))
        )
        every { auditRepository.observeRecentLogs(limit = 6) } returns flowOf(
            Response.Success(listOf(AdminAuditLog(logId = "log-1")))
        )

        val vm = AdminHomeViewModel(verificationRepository, auditRepository)

        assertEquals(1, vm.uiState.pendingCount)
    }
}
