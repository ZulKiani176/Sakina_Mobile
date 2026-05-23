package com.sakina.app.data.user

import com.google.firebase.firestore.GeoPoint
import com.google.firebase.Timestamp

data class User(
    val uid: String = "",
    val email: String = "",
    val displayName: String = "",
    val role: UserRole = UserRole.UNKNOWN,
    val followedMosqueId: String? = null,
    val homeLocation: GeoPoint? = null,
    val locationCity: String? = null,
    val createdAt: Timestamp = Timestamp.now(),
    val notificationsEnabled: Boolean = true,
    val highContrastEnabled: Boolean = false,
    val suspended: Boolean = false
)
