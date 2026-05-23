package com.sakina.app.data.admin

import com.google.firebase.Timestamp

data class AdminAuditLog(
    val logId: String = "",
    val adminUid: String = "",
    val action: String = "",
    val targetUid: String? = null,
    val targetId: String? = null,
    val detail: String = "",
    val createdAt: Timestamp = Timestamp.now()
)
