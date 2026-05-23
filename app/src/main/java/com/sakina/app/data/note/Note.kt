package com.sakina.app.data.note

import com.google.firebase.Timestamp
import com.sakina.app.data.tasbeeh.DhikrType

data class Note(
    val noteId: String = "",
    val title: String = "",
    val body: String = "",
    val tags: List<String> = emptyList(),
    val linkedDhikrType: DhikrType? = null,
    val createdAt: Timestamp = Timestamp.now(),
    val updatedAt: Timestamp = Timestamp.now()
)