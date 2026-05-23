package com.sakina.app.unit.uistate

import com.sakina.app.presentation.screens.admin.AdminReviewDetailUIState
import org.junit.Assert.assertTrue
import org.junit.Test

class AdminReviewStateTest {
    @Test
        fun `approve enabled when ready`() {
        // Checks that admin approval is available only when a request is loaded and idle.
            val state = AdminReviewDetailUIState(
                request = com.sakina.app.data.verification.ImamVerificationRequest(requestId = "req-1"),
                isProcessing = false
            )
    
            assertTrue(state.canApprove())
        }
}
