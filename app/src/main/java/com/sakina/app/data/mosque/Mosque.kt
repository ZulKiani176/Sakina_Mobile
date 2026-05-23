package com.sakina.app.data.mosque

import com.google.firebase.Timestamp
import com.google.firebase.firestore.GeoPoint

data class Mosque(
    val mosqueId: String = "",
    val name: String = "",
    val address: String = "",
    val location: GeoPoint? = null,
    val imamId: String = "",
    val jummahTime: String = "",
    val description: String? = null,
    val followerCount: Int = 0,
    val createdAt: Timestamp = Timestamp.now()
)