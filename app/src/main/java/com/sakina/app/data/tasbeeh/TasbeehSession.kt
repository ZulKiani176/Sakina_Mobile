package com.sakina.app.data.tasbeeh

import com.google.firebase.Timestamp

data class TasbeehSession(
    val sessionId: String = "",
    val dhikrType: DhikrType = DhikrType.SUBHANALLAH,
    val customLabel: String? = null,
    val count: Int = 0,
    val targetCount: Int = 33,
    val startedAt: Timestamp = Timestamp.now(),
    val completedAt: Timestamp? = null
)