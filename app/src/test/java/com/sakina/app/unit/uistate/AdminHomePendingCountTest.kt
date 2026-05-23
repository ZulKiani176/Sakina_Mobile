package com.sakina.app.unit.uistate

import com.sakina.app.data.verification.ImamVerificationRequest
import com.sakina.app.presentation.screens.admin.AdminHomeUIState
import org.junit.Assert.assertEquals
import org.junit.Test

class AdminHomePendingCountTest {
    @Test
    fun `admin home counts pending requests`() {
        // Checks that the admin dashboard count follows the pending request list.
        val state = AdminHomeUIState(
            pendingRequests = listOf(
                ImamVerificationRequest(requestId = "request-1"),
                ImamVerificationRequest(requestId = "request-2")
            )
        )

        assertEquals(2, state.pendingCount)
    }
}
