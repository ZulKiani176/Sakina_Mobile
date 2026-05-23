package com.sakina.app.presentation.screens.qibla

import com.sakina.app.presentation.components.library.sakinaScreenBackground

import com.sakina.app.ui.theme.SakinaColors

import android.Manifest
import android.annotation.SuppressLint
import android.content.Context
import android.content.pm.PackageManager
import android.hardware.GeomagneticField
import android.hardware.Sensor
import android.hardware.SensorEvent
import android.hardware.SensorEventListener
import android.hardware.SensorManager
import android.os.Build
import android.os.Handler
import android.os.Looper
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Warning
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.content.ContextCompat
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import com.google.android.gms.location.LocationCallback
import com.google.android.gms.location.LocationRequest
import com.google.android.gms.location.LocationResult
import com.google.android.gms.location.LocationServices
import com.google.android.gms.location.Priority
import com.sakina.app.presentation.components.library.PremiumCard
import com.sakina.app.presentation.components.library.SakinaTopBar
import kotlin.math.cos
import kotlin.math.sin

import androidx.compose.runtime.setValue
@Composable
fun QiblaScreen(
    onOpenDrawer: () -> Unit,
    vm: QiblaViewModel = hiltViewModel()
) {
    val state = vm.uiState
    val context = LocalContext.current
    val lifecycleOwner = LocalLifecycleOwner.current
    var permissionCheckTick by remember { mutableIntStateOf(0) }
    var hasLocationPermission by remember {
        mutableStateOf(context.hasLocationPermission())
    }

    

    val permissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestMultiplePermissions()
    ) { grants ->
        hasLocationPermission = grants[Manifest.permission.ACCESS_FINE_LOCATION] == true ||
                grants[Manifest.permission.ACCESS_COARSE_LOCATION] == true
        if (hasLocationPermission) {
            fetchLocation(context, vm)
        } else {
            vm.onLocationDenied()
        }
    }

    LaunchedEffect(hasLocationPermission, permissionCheckTick) {
        if (hasLocationPermission) {
            fetchLocation(context, vm)
        } else {
            permissionLauncher.launch(
                arrayOf(
                    Manifest.permission.ACCESS_FINE_LOCATION,
                    Manifest.permission.ACCESS_COARSE_LOCATION
                )
            )
        }
    }

    DisposableEffect(lifecycleOwner, state.locationGranted) {
        val observer = LifecycleEventObserver { _, event ->
            if (event == Lifecycle.Event.ON_RESUME) {
                val granted = context.hasLocationPermission()
                hasLocationPermission = granted
                if (granted && !state.locationGranted) {
                    permissionCheckTick += 1
                }
            }
        }
        lifecycleOwner.lifecycle.addObserver(observer)
        onDispose {
            lifecycleOwner.lifecycle.removeObserver(observer)
        }
    }

    

    DisposableEffect(state.currentLat, state.currentLng) {
        val sensorManager = context.getSystemService(Context.SENSOR_SERVICE) as SensorManager
        val rotationSensor = sensorManager.getDefaultSensor(Sensor.TYPE_ROTATION_VECTOR)

        
        val declination = if (state.currentLat != null && state.currentLng != null) {
            GeomagneticField(
                state.currentLat.toFloat(),
                state.currentLng.toFloat(),
                0f, 
                System.currentTimeMillis()
            ).declination
        } else 0f

        val listener = object : SensorEventListener {
            override fun onSensorChanged(event: SensorEvent?) {
                if (event?.sensor?.type == Sensor.TYPE_ROTATION_VECTOR) {
                    vm.onSensorChanged(event.values, declination)
                }
            }

            override fun onAccuracyChanged(sensor: Sensor?, accuracy: Int) {
                vm.onAccuracyChanged(accuracy)
            }
        }

        if (rotationSensor != null) {
            sensorManager.registerListener(
                listener,
                rotationSensor,
                SensorManager.SENSOR_DELAY_UI
            )
        }

        onDispose {
            sensorManager.unregisterListener(listener)
        }
    }

    

    Column(
        modifier = Modifier
            .fillMaxSize()
            .sakinaScreenBackground()
    ) {
        SakinaTopBar(title = "Qibla", onOpenDrawer = onOpenDrawer)

        when {
            !hasLocationPermission -> {
                PermissionRequired(onRequest = {
                    permissionLauncher.launch(
                        arrayOf(
                            Manifest.permission.ACCESS_FINE_LOCATION,
                            Manifest.permission.ACCESS_COARSE_LOCATION
                        )
                    )
                })
            }
            state.isLoading -> {
                Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                    CircularProgressIndicator(color = SakinaColors.AccentGold)
                }
            }
            state.errorMessage != null -> {
                ErrorState(message = state.errorMessage)
            }
            state.isReady -> {
                CompassUI(state = state)
            }
        }
    }
}

@Composable
private fun CompassUI(state: QiblaUIState) {
    BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
        if (maxWidth < 600.dp) {
            QiblaPhoneLayout(state = state)
        } else {
            QiblaTabletLayout(state = state)
        }
    }
}

@Composable
private fun QiblaPhoneLayout(state: QiblaUIState) {
    val animatedRotation by animateFloatAsState(
        targetValue = state.arrowRotation,
        animationSpec = tween(durationMillis = 250),
        label = "arrowRotation"
    )

    val isAligned = state.arrowRotation < 8f || state.arrowRotation > 352f

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(24.dp),
        verticalArrangement = Arrangement.SpaceBetween,
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        
        if (state.accuracyLow) {
            PremiumCard(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = 8.dp)
            ) {
                Row(
                    modifier = Modifier.padding(12.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        Icons.Outlined.Warning,
                        contentDescription = null,
                        tint = SakinaColors.WarningAmber
                    )
                    Spacer(Modifier.size(8.dp))
                    Column {
                        Text(
                            text = "Calibrate your compass",
                            color = SakinaColors.WarningAmber,
                            fontSize = 13.sp,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            text = "Move your phone in a figure-8 motion",
                            color = SakinaColors.WarningAmber,
                            fontSize = 12.sp
                        )
                    }
                }
            }
        }

        Spacer(Modifier.height(8.dp))

        
        Box(
            modifier = Modifier.size(280.dp),
            contentAlignment = Alignment.Center
        ) {
            
            Surface(
                color = SakinaColors.PrimaryGreen,
                shape = CircleShape,
                modifier = Modifier.fillMaxSize()
            ) {}

            Surface(
                color = SakinaColors.Sand,
                shape = CircleShape,
                modifier = Modifier.size(210.dp)
            ) {}

            CardinalLabels(azimuthDegrees = state.azimuthDegrees)

            
            Box(
                modifier = Modifier
                    .size(220.dp)
                    .rotate(animatedRotation),
                contentAlignment = Alignment.TopCenter
            ) {
                Surface(
                    color = if (isAligned) SakinaColors.SuccessGreen else SakinaColors.AccentGold,
                    shape = RoundedCornerShape(
                        topStart = 20.dp, topEnd = 20.dp,
                        bottomStart = 4.dp, bottomEnd = 4.dp
                    ),
                    modifier = Modifier
                        .padding(top = 12.dp)
                        .size(width = 24.dp, height = 80.dp)
                ) {}
            }

            
            Surface(
                color = SakinaColors.AccentGold,
                shape = CircleShape,
                modifier = Modifier.size(20.dp)
            ) {}

            
            
            Box(
                modifier = Modifier.fillMaxSize(),
                contentAlignment = Alignment.TopCenter
            ) {
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    modifier = Modifier.padding(top = 4.dp)
                ) {
                    Text(
                        text = "▼",
                        color = SakinaColors.AccentGold,
                        fontSize = 22.sp,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        text = "FACING",
                        color = SakinaColors.AccentGold,
                        fontSize = 9.sp,
                        fontWeight = FontWeight.Bold
                    )
                }
            }
        }

        
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Text(
                text = "QIBLA BEARING",
                color = SakinaColors.MutedText,
                fontSize = 11.sp,
                fontWeight = FontWeight.Bold
            )
            Text(
                text = "${state.qiblaBearing.toInt()}° from north",
                color = SakinaColors.PrimaryGreen,
                fontSize = 24.sp,
                fontWeight = FontWeight.Bold
            )
            Spacer(Modifier.height(4.dp))
            state.distanceKm?.let { distance ->
                Text(
                    text = "${"%,.1f".format(distance)} km from Mecca",
                    color = SakinaColors.SecondaryText,
                    fontSize = 13.sp
                )
            }
            Spacer(Modifier.height(12.dp))
            Text(
                text = if (isAligned) "✓ Facing Mecca" else "Rotate to align with the marker",
                color = if (isAligned) SakinaColors.SuccessGreen else SakinaColors.SecondaryText,
                fontSize = 14.sp,
                fontWeight = FontWeight.SemiBold,
                textAlign = TextAlign.Center
            )
        }

        Spacer(Modifier.height(8.dp))
    }
}

@Composable
private fun QiblaTabletLayout(state: QiblaUIState) {
    val isAligned = state.arrowRotation < 8f || state.arrowRotation > 352f

    Row(
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = 32.dp, vertical = 24.dp),
        horizontalArrangement = Arrangement.spacedBy(32.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(
            modifier = Modifier
                .weight(1f)
                .fillMaxSize(),
            contentAlignment = Alignment.Center
        ) {
            TabletCompassDial(state = state)
        }

        Column(
            modifier = Modifier
                .weight(1f)
                .widthIn(max = 420.dp),
            verticalArrangement = Arrangement.Center,
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            QiblaReadout(state = state, isAligned = isAligned)
            if (state.accuracyLow) {
                Spacer(Modifier.height(24.dp))
                CalibrationWarning(modifier = Modifier.fillMaxWidth())
            }
        }
    }
}

@Composable
private fun TabletCompassDial(state: QiblaUIState) {
    val animatedRotation by animateFloatAsState(
        targetValue = state.arrowRotation,
        animationSpec = tween(durationMillis = 250),
        label = "tabletArrowRotation"
    )

    val isAligned = state.arrowRotation < 8f || state.arrowRotation > 352f

    Box(
        modifier = Modifier.size(280.dp),
        contentAlignment = Alignment.Center
    ) {
        Surface(
            color = SakinaColors.PrimaryGreen,
            shape = CircleShape,
            modifier = Modifier.fillMaxSize()
        ) {}

        Surface(
            color = SakinaColors.Sand,
            shape = CircleShape,
            modifier = Modifier.size(210.dp)
        ) {}

        CardinalLabels(azimuthDegrees = state.azimuthDegrees)

        Box(
            modifier = Modifier
                .size(220.dp)
                .rotate(animatedRotation),
            contentAlignment = Alignment.TopCenter
        ) {
            Surface(
                color = if (isAligned) SakinaColors.SuccessGreen else SakinaColors.AccentGold,
                shape = RoundedCornerShape(
                    topStart = 20.dp, topEnd = 20.dp,
                    bottomStart = 4.dp, bottomEnd = 4.dp
                ),
                modifier = Modifier
                    .padding(top = 12.dp)
                    .size(width = 24.dp, height = 80.dp)
            ) {}
        }

        Surface(
            color = SakinaColors.AccentGold,
            shape = CircleShape,
            modifier = Modifier.size(20.dp)
        ) {}

        Box(
            modifier = Modifier.fillMaxSize(),
            contentAlignment = Alignment.TopCenter
        ) {
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                modifier = Modifier.padding(top = 4.dp)
            ) {
                Text(
                    text = "v",
                    color = SakinaColors.AccentGold,
                    fontSize = 22.sp,
                    fontWeight = FontWeight.Bold
                )
                Text(
                    text = "FACING",
                    color = SakinaColors.AccentGold,
                    fontSize = 9.sp,
                    fontWeight = FontWeight.Bold
                )
            }
        }
    }
}

@Composable
private fun QiblaReadout(
    state: QiblaUIState,
    isAligned: Boolean
) {
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Text(
            text = "QIBLA BEARING",
            color = SakinaColors.MutedText,
            fontSize = 11.sp,
            fontWeight = FontWeight.Bold
        )
        Text(
            text = "${state.qiblaBearing.toInt()} degrees from north",
            color = SakinaColors.PrimaryGreen,
            fontSize = 24.sp,
            fontWeight = FontWeight.Bold,
            textAlign = TextAlign.Center
        )
        Spacer(Modifier.height(4.dp))
        state.distanceKm?.let { distance ->
            Text(
                text = "${"%,.1f".format(distance)} km from Mecca",
                color = SakinaColors.SecondaryText,
                fontSize = 13.sp
            )
        }
        Spacer(Modifier.height(12.dp))
        Text(
            text = if (isAligned) "Facing Mecca" else "Rotate to align with the marker",
            color = if (isAligned) SakinaColors.SuccessGreen else SakinaColors.SecondaryText,
            fontSize = 14.sp,
            fontWeight = FontWeight.SemiBold,
            textAlign = TextAlign.Center
        )
    }
}

@Composable
private fun CalibrationWarning(modifier: Modifier = Modifier) {
    PremiumCard(
        modifier = modifier
    ) {
        Row(
            modifier = Modifier.padding(12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(
                Icons.Outlined.Warning,
                contentDescription = null,
                tint = SakinaColors.WarningAmber
            )
            Spacer(Modifier.size(8.dp))
            Column {
                Text(
                    text = "Calibrate your compass",
                    color = SakinaColors.WarningAmber,
                    fontSize = 13.sp,
                    fontWeight = FontWeight.Bold
                )
                Text(
                    text = "Move your phone in a figure-8 motion",
                    color = SakinaColors.WarningAmber,
                    fontSize = 12.sp
                )
            }
        }
    }
}

@Composable
private fun CardinalLabels(azimuthDegrees: Float) {
    val density = LocalDensity.current
    val radiusPx = with(density) { 122.dp.toPx() }
    val markers = listOf(
        "N" to 270f,
        "E" to 0f,
        "S" to 90f,
        "W" to 180f
    )

    Box(modifier = Modifier.fillMaxSize()) {
        markers.forEach { (label, baseAngle) ->
            val angleRadians = Math.toRadians((baseAngle - azimuthDegrees).toDouble())
            Text(
                text = label,
                color = SakinaColors.AccentGold,
                fontSize = 16.sp,
                fontWeight = FontWeight.Bold,
                textAlign = TextAlign.Center,
                modifier = Modifier
                    .align(Alignment.Center)
                    .size(24.dp)
                    .offset(
                        x = with(density) {
                            (cos(angleRadians) * radiusPx).toFloat().toDp()
                        },
                        y = with(density) {
                            (sin(angleRadians) * radiusPx).toFloat().toDp()
                        }
                    )
            )
        }
    }
}

@Composable
private fun PermissionRequired(onRequest: () -> Unit) {
    Box(modifier = Modifier.fillMaxSize().padding(24.dp), contentAlignment = Alignment.Center) {
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Text(
                text = "Location required",
                color = SakinaColors.PrimaryGreen,
                fontSize = 22.sp,
                fontWeight = FontWeight.Bold
            )
            Spacer(Modifier.height(8.dp))
            Text(
                text = "We need your location to compute the direction to Mecca.",
                color = SakinaColors.SecondaryText,
                fontSize = 14.sp,
                textAlign = TextAlign.Center
            )
            Spacer(Modifier.height(24.dp))
            Button(
                onClick = onRequest,
                colors = ButtonDefaults.buttonColors(
                    containerColor = SakinaColors.PrimaryGreen,
                    contentColor = SakinaColors.Background
                )
            ) {
                Text("Grant location access")
            }
        }
    }
}

@Composable
private fun ErrorState(message: String) {
    Box(modifier = Modifier.fillMaxSize().padding(24.dp), contentAlignment = Alignment.Center) {
        Text(
            text = message,
            color = SakinaColors.ErrorRed,
            fontSize = 14.sp,
            textAlign = TextAlign.Center
        )
    }
}

@SuppressLint("MissingPermission")
private fun fetchLocation(context: Context, vm: QiblaViewModel) {
    val client = LocationServices.getFusedLocationProviderClient(context)
    client.lastLocation
        .addOnSuccessListener { location ->
            if (location != null) {
                vm.onLocationUpdated(location.latitude, location.longitude)
            } else {
                requestSingleLocationUpdate(context, vm)
            }
        }
        .addOnFailureListener {
            requestSingleLocationUpdate(context, vm)
        }
}

@SuppressLint("MissingPermission")
private fun requestSingleLocationUpdate(context: Context, vm: QiblaViewModel) {
    val client = LocationServices.getFusedLocationProviderClient(context)
    val handler = Handler(Looper.getMainLooper())
    var completed = false

    val request = LocationRequest.Builder(
        Priority.PRIORITY_BALANCED_POWER_ACCURACY,
        LOCATION_UPDATE_INTERVAL_MS
    )
        .setMaxUpdates(1)
        .setDurationMillis(LOCATION_UPDATE_TIMEOUT_MS)
        .build()

    val callback = object : LocationCallback() {
        override fun onLocationResult(result: LocationResult) {
            val location = result.lastLocation ?: result.locations.lastOrNull()
            if (location != null && !completed) {
                completed = true
                handler.removeCallbacksAndMessages(null)
                client.removeLocationUpdates(this)
                vm.onLocationUpdated(location.latitude, location.longitude)
            }
        }
    }

    handler.postDelayed(
        {
            if (!completed) {
                completed = true
                client.removeLocationUpdates(callback)
                if (isEmulator()) {
                    vm.onLocationUpdated(DEFAULT_LONDON_LAT, DEFAULT_LONDON_LNG)
                } else {
                    vm.onLocationUnavailable()
                }
            }
        },
        LOCATION_UPDATE_TIMEOUT_MS
    )

    client.requestLocationUpdates(request, callback, Looper.getMainLooper())
        .addOnFailureListener {
            if (!completed) {
                completed = true
                handler.removeCallbacksAndMessages(null)
                if (isEmulator()) {
                    vm.onLocationUpdated(DEFAULT_LONDON_LAT, DEFAULT_LONDON_LNG)
                } else {
                    vm.onLocationUnavailable()
                }
            }
        }
}

private fun Context.hasLocationPermission(): Boolean {
    val fine = ContextCompat.checkSelfPermission(this, Manifest.permission.ACCESS_FINE_LOCATION)
    val coarse = ContextCompat.checkSelfPermission(this, Manifest.permission.ACCESS_COARSE_LOCATION)
    return fine == PackageManager.PERMISSION_GRANTED || coarse == PackageManager.PERMISSION_GRANTED
}

private fun isEmulator(): Boolean {
    return Build.FINGERPRINT.contains("generic", ignoreCase = true) ||
            Build.FINGERPRINT.contains("sdk", ignoreCase = true) ||
            Build.PRODUCT.contains("sdk", ignoreCase = true) ||
            Build.MODEL.contains("sdk", ignoreCase = true) ||
            Build.MODEL.contains("emulator", ignoreCase = true) ||
            Build.HARDWARE.contains("ranchu", ignoreCase = true) ||
            Build.HARDWARE.contains("goldfish", ignoreCase = true) ||
            Build.MANUFACTURER.contains("Genymotion", ignoreCase = true)
}

private const val DEFAULT_LONDON_LAT = 51.5074
private const val DEFAULT_LONDON_LNG = -0.1278
private const val LOCATION_UPDATE_INTERVAL_MS = 1_000L
private const val LOCATION_UPDATE_TIMEOUT_MS = 10_000L
