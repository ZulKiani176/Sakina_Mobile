package com.sakina.app.data.mosque

import com.google.firebase.Timestamp

data class Announcement(
    val announcementId: String = "",
    val title: String = "",
    val body: String = "",
    val postedBy: String = "",
    val postedAt: Timestamp = Timestamp.now(),
    val pinned: Boolean = false
)