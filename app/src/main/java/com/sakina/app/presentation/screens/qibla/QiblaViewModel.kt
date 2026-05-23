package com.sakina.app.presentation.screens.qibla

import android.hardware.SensorManager
import android.location.Location
import androidx.compose.runtime.mutableStateOf
import androidx.lifecycle.ViewModel
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject
import kotlin.math.roundToInt

import androidx.compose.runtime.getValue
import androidx.compose.runtime.setValue
@HiltViewModel
class QiblaViewModel @Inject constructor() : ViewModel() {

    var uiState by mutableStateOf(QiblaUIState())
        private set

    fun onLocationUpdated(latitude: Double, longitude: Double) {
        val (bearing, distance) = computeBearingAndDistance(latitude, longitude)
        uiState = uiState.copy(
            locationGranted = true,
            currentLat = latitude,
            currentLng = longitude,
            qiblaBearing = bearing,
            distanceKm = distance,
            isLoading = false,
            errorMessage = null
        )
    }

    fun onLocationDenied() {
        uiState = uiState.copy(
            locationGranted = false,
            isLoading = false,
            errorMessage = "Location permission is required to find Qibla"
        )
    }

    fun onLocationUnavailable() {
        uiState = uiState.copy(
            isLoading = false,
            errorMessage = "Could not determine your location. Try moving outside."
        )
    }

    fun onSensorChanged(values: FloatArray, magneticDeclinationDegrees: Float) {
        if (values.isEmpty()) return

        
        val rotationMatrix = FloatArray(9)
        SensorManager.getRotationMatrixFromVector(rotationMatrix, values)

        
        val orientation = FloatArray(3)
        SensorManager.getOrientation(rotationMatrix, orientation)

        
        val azimuthMagnetic = Math.toDegrees(orientation[0].toDouble()).toFloat()
        val azimuthTrue = (azimuthMagnetic + magneticDeclinationDegrees + 360f) % 360f

        uiState = uiState.copy(azimuthDegrees = azimuthTrue)
    }

    fun onAccuracyChanged(accuracy: Int) {
        val low = accuracy == SensorManager.SENSOR_STATUS_UNRELIABLE ||
                accuracy == SensorManager.SENSOR_STATUS_ACCURACY_LOW
        if (uiState.accuracyLow != low) {
            uiState = uiState.copy(accuracyLow = low)
        }
    }

    private fun computeBearingAndDistance(lat: Double, lng: Double): Pair<Float, Double> {
        val from = Location("user").apply {
            latitude = lat
            longitude = lng
        }
        val kaaba = Location("kaaba").apply {
            latitude = KAABA_LAT
            longitude = KAABA_LNG
        }
        val bearing = from.bearingTo(kaaba)
        
        val bearingNormalised = (bearing + 360f) % 360f
        val distanceMetres = from.distanceTo(kaaba)
        val distanceKm = (distanceMetres / 1000.0 * 10).roundToInt() / 10.0 
        return bearingNormalised to distanceKm
    }

    companion object {
        const val KAABA_LAT = 21.4225
        const val KAABA_LNG = 39.8262
    }
}