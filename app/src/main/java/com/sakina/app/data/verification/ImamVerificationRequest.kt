package com.sakina.app.data.verification

import com.google.firebase.Timestamp

data class ImamVerificationRequest(
    val requestId: String = "",
    val userId: String = "",
    val requestedAt: Timestamp = Timestamp.now(),
    val status: VerificationStatus = VerificationStatus.PENDING,
    val mosqueName: String = "",
    val mosqueAddress: String = "",
    val contactPhone: String = "",
    val notes: String? = null,
    val reviewedBy: String? = null,
    val reviewedAt: Timestamp? = null,
    val rejectionReason: String? = null
)