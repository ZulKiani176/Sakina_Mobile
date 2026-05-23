package com.sakina.app.presentation.screens.qibla

data class QiblaUIState(
    val locationGranted: Boolean = false,
    val currentLat: Double? = null,
    val currentLng: Double? = null,

    val azimuthDegrees: Float = 0f,         
    val qiblaBearing: Float = 0f,           
    val distanceKm: Double? = null,

    val accuracyLow: Boolean = false,       
    val isLoading: Boolean = true,
    val errorMessage: String? = null
) {
    val arrowRotation: Float
        get() = (qiblaBearing - azimuthDegrees + 360f) % 360f

    val isReady: Boolean
        get() = locationGranted && currentLat != null && currentLng != null && !isLoading
}