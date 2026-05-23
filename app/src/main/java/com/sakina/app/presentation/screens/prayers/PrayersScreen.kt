package com.sakina.app.presentation.screens.prayers

import com.sakina.app.presentation.components.library.sakinaScreenBackground

import com.sakina.app.ui.theme.SakinaColors

import android.Manifest
import android.annotation.SuppressLint
import android.content.Context
import android.content.pm.PackageManager
import android.os.Build
import android.os.Looper
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.gestures.detectVerticalDragGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.LocationOn
import androidx.compose.material.icons.outlined.Menu
import androidx.compose.material.icons.outlined.Refresh
import androidx.compose.material.icons.outlined.Schedule
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.content.ContextCompat
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import com.google.android.gms.location.FusedLocationProviderClient
import com.google.android.gms.location.LocationCallback
import com.google.android.gms.location.LocationRequest
import com.google.android.gms.location.LocationResult
import com.google.android.gms.location.LocationServices
import com.google.android.gms.location.Priority
import com.sakina.app.data.prayer.Prayer
import com.sakina.app.data.prayer.PrayerStatus
import com.sakina.app.presentation.components.library.FeatureHeroCard
import com.sakina.app.presentation.components.library.PremiumCard
import com.sakina.app.presentation.components.library.QuietSectionHeader
import com.sakina.app.presentation.components.library.SakinaTopBar
import kotlinx.coroutines.suspendCancellableCoroutine
import kotlinx.coroutines.tasks.await
import kotlinx.coroutines.withTimeoutOrNull
import kotlin.coroutines.resume

import androidx.compose.runtime.getValue
import androidx.compose.runtime.setValue
@Composable
fun PrayersScreen(
    onOpenDrawer: () -> Unit,
    vm: PrayersViewModel = hiltViewModel()
) {
    val context = LocalContext.current
    val lifecycleOwner = LocalLifecycleOwner.current
    val state = vm.uiState
    var pullDistance by remember { mutableFloatStateOf(0f) }
    var permissionCheckTick by remember { mutableIntStateOf(0) }
    var hasLocationPermission by remember {
        mutableStateOf(context.hasLocationPermission())
    }

    val permissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestMultiplePermissions()
    ) { grants ->
        hasLocationPermission = grants[Manifest.permission.ACCESS_FINE_LOCATION] == true ||
                grants[Manifest.permission.ACCESS_COARSE_LOCATION] == true
        if (!hasLocationPermission) {
            vm.onLocationUnavailable("Location permission is needed for local prayer times")
        }
    }

    LaunchedEffect(Unit) {
        if (!hasLocationPermission) {
            permissionLauncher.launch(
                arrayOf(
                    Manifest.permission.ACCESS_FINE_LOCATION,
                    Manifest.permission.ACCESS_COARSE_LOCATION
                )
            )
        }
    }

    LaunchedEffect(hasLocationPermission, permissionCheckTick) {
        if (hasLocationPermission && !state.hasLocation) {
            loadDeviceLocation(context, vm)
        }
    }

    DisposableEffect(lifecycleOwner, state.hasLocation) {
        val observer = LifecycleEventObserver { _, event ->
            if (event == Lifecycle.Event.ON_RESUME) {
                val granted = context.hasLocationPermission()
                hasLocationPermission = granted
                if (granted && !state.hasLocation) {
                    permissionCheckTick += 1
                }
            }
        }
        lifecycleOwner.lifecycle.addObserver(observer)
        onDispose {
            lifecycleOwner.lifecycle.removeObserver(observer)
        }
    }

    BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
        if (maxWidth < 600.dp) {
            LazyColumn(
                modifier = Modifier
                    .fillMaxSize()
                    .sakinaScreenBackground()
                    .pointerInput(state.isRefreshing, state.hasLocation) {
                        detectVerticalDragGestures(
                            onVerticalDrag = { _, dragAmount ->
                                if (dragAmount > 0) pullDistance += dragAmount
                            },
                            onDragEnd = {
                                if (pullDistance > 90f && state.hasLocation && !state.isRefreshing) {
                                    vm.refresh()
                                }
                                pullDistance = 0f
                            }
                        )
                    },
                contentPadding = PaddingValues(bottom = 24.dp)
            ) {
        item {
            SakinaTopBar(
                title = "Prayers",
                onOpenDrawer = onOpenDrawer,
                action = {
                IconButton(
                    onClick = { vm.refresh() },
                    enabled = state.hasLocation && !state.isRefreshing
                ) {
                    Icon(
                        imageVector = Icons.Outlined.Refresh,
                        contentDescription = "Refresh prayer times",
                        tint = SakinaColors.PrimaryGreen
                    )
                }
                }
            )
        }

        if (state.isRefreshing) {
            item {
                Text(
                    text = "Refreshing...",
                    color = SakinaColors.SecondaryText,
                    fontSize = 12.sp,
                    modifier = Modifier.padding(horizontal = 24.dp, vertical = 4.dp)
                )
            }
        }

        if (!hasLocationPermission) {
            item {
                PermissionCard(
                    message = state.locationMessage ?: "Allow location to calculate prayer times for your area.",
                    onRequestPermission = {
                        permissionLauncher.launch(
                            arrayOf(
                                Manifest.permission.ACCESS_FINE_LOCATION,
                                Manifest.permission.ACCESS_COARSE_LOCATION
                            )
                        )
                    }
                )
            }
        }

        if (state.isLoadingTimes) {
            item {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(32.dp),
                    contentAlignment = Alignment.Center
                ) {
                    CircularProgressIndicator(color = SakinaColors.AccentGold)
                }
            }
        }

        state.prayerTimes?.let {
            item {
                NextPrayerCard(
                    name = state.nextPrayerName ?: "Next prayer",
                    time = state.nextPrayerTime ?: "--:--",
                    countdown = state.countdownToNextPrayer ?: "Calculating",
                    locationMessage = state.locationMessage
                )
            }

            item {
                QuietSectionHeader(
                    text = "TODAY",
                    modifier = Modifier.padding(start = 24.dp, top = 18.dp, bottom = 8.dp)
                )
            }

            items(vm.prayerRows()) { row ->
                PrayerTimeRow(
                    row = row,
                    isUpdating = row.prayer == state.updatingPrayer,
                    onToggle = {
                        row.prayer?.let { prayer -> vm.cyclePrayerStatus(prayer) }
                    }
                )
            }
        }

        if (state.prayerTimes == null && !state.isLoadingTimes && hasLocationPermission) {
            item {
                PermissionCard(
                    message = state.locationMessage ?: "Finding your location for prayer times...",
                    onRequestPermission = { vm.refresh() },
                    buttonText = "Try again"
                )
            }
        }

        state.errorMessage?.let { error ->
            item {
                Text(
                    text = error,
                    color = SakinaColors.ErrorRed,
                    fontSize = 13.sp,
                    modifier = Modifier.padding(horizontal = 24.dp, vertical = 12.dp)
                )
            }
        }
            }
        } else {
            PrayersTabletLayout(
                state = state,
                hasLocationPermission = hasLocationPermission,
                prayerRows = vm.prayerRows(),
                onOpenDrawer = onOpenDrawer,
                onRefresh = { vm.refresh() },
                onRequestPermission = {
                    permissionLauncher.launch(
                        arrayOf(
                            Manifest.permission.ACCESS_FINE_LOCATION,
                            Manifest.permission.ACCESS_COARSE_LOCATION
                        )
                    )
                },
                onTogglePrayer = { prayer -> vm.cyclePrayerStatus(prayer) }
            )
        }
    }
}

@Composable
private fun PrayersTabletLayout(
    state: PrayersUIState,
    hasLocationPermission: Boolean,
    prayerRows: List<PrayerRowUI>,
    onOpenDrawer: () -> Unit,
    onRefresh: () -> Unit,
    onRequestPermission: () -> Unit,
    onTogglePrayer: (Prayer) -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .sakinaScreenBackground()
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 24.dp, vertical = 16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            IconButton(onClick = onOpenDrawer) {
                Icon(
                    imageVector = Icons.Outlined.Menu,
                    contentDescription = "Open menu",
                    tint = SakinaColors.PrimaryGreen
                )
            }
            Text(
                text = "Prayers",
                color = SakinaColors.PrimaryGreen,
                fontSize = 22.sp,
                fontWeight = FontWeight.Bold,
                modifier = Modifier.weight(1f)
            )
            IconButton(
                onClick = onRefresh,
                enabled = state.hasLocation && !state.isRefreshing
            ) {
                Icon(
                    imageVector = Icons.Outlined.Refresh,
                    contentDescription = "Refresh prayer times",
                    tint = SakinaColors.PrimaryGreen
                )
            }
        }

        if (state.isRefreshing) {
            Text(
                text = "Refreshing...",
                color = SakinaColors.SecondaryText,
                fontSize = 12.sp,
                modifier = Modifier.padding(horizontal = 32.dp, vertical = 4.dp)
            )
        }

        if (!hasLocationPermission) {
            PermissionCard(
                message = state.locationMessage ?: "Allow location to calculate prayer times for your area.",
                onRequestPermission = onRequestPermission
            )
        }

        if (state.isLoadingTimes) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(32.dp),
                contentAlignment = Alignment.Center
            ) {
                CircularProgressIndicator(color = SakinaColors.AccentGold)
            }
        }

        if (state.prayerTimes == null && !state.isLoadingTimes && hasLocationPermission) {
            PermissionCard(
                message = state.locationMessage ?: "Finding your location for prayer times...",
                onRequestPermission = onRefresh,
                buttonText = "Try again"
            )
        }

        state.prayerTimes?.let {
            Row(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(horizontal = 24.dp, vertical = 8.dp),
                horizontalArrangement = Arrangement.spacedBy(24.dp)
            ) {
                LazyColumn(
                    modifier = Modifier.weight(0.45f),
                    contentPadding = PaddingValues(bottom = 24.dp)
                ) {
                    item {
                        NextPrayerCard(
                            name = state.nextPrayerName ?: "Next prayer",
                            time = state.nextPrayerTime ?: "--:--",
                            countdown = state.countdownToNextPrayer ?: "Calculating",
                            locationMessage = state.locationMessage
                        )
                    }

                    item {
                        Text(
                            text = "TODAY",
                            color = SakinaColors.MutedText,
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold,
                            modifier = Modifier.padding(start = 8.dp, top = 18.dp, bottom = 8.dp)
                        )
                    }

                    items(prayerRows) { row ->
                        PrayerTimeOnlyRow(row = row)
                    }
                }

                LazyColumn(
                    modifier = Modifier
                        .weight(0.55f)
                        .widthIn(max = 520.dp),
                    contentPadding = PaddingValues(bottom = 24.dp)
                ) {
                    item {
                        Text(
                            text = "PRAYER LOG",
                            color = SakinaColors.MutedText,
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold,
                            modifier = Modifier.padding(start = 8.dp, top = 8.dp, bottom = 8.dp)
                        )
                    }

                    items(prayerRows.filter { row -> row.prayer != null }) { row ->
                        PrayerTimeRow(
                            row = row,
                            isUpdating = row.prayer == state.updatingPrayer,
                            onToggle = {
                                row.prayer?.let { prayer -> onTogglePrayer(prayer) }
                            }
                        )
                    }
                }
            }
        }

        state.errorMessage?.let { error ->
            Text(
                text = error,
                color = SakinaColors.ErrorRed,
                fontSize = 13.sp,
                modifier = Modifier.padding(horizontal = 32.dp, vertical = 12.dp)
            )
        }
    }
}

@Composable
private fun PrayerTimeOnlyRow(row: PrayerRowUI) {
    Surface(
        color = SakinaColors.White,
        shape = RoundedCornerShape(16.dp),
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 0.dp, vertical = 4.dp)
    ) {
        Row(
            modifier = Modifier.padding(16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = row.name,
                    color = SakinaColors.BodyText,
                    fontSize = 16.sp,
                    fontWeight = FontWeight.Bold
                )
                Text(
                    text = row.time,
                    color = SakinaColors.SecondaryText,
                    fontSize = 13.sp
                )
            }
            if (row.prayer == null) {
                Text(
                    text = "Sunrise",
                    color = SakinaColors.MutedText,
                    fontSize = 12.sp,
                    fontWeight = FontWeight.SemiBold
                )
            }
        }
    }
}

@Composable
private fun PermissionCard(
    message: String,
    onRequestPermission: () -> Unit,
    buttonText: String = "Allow location"
) {
    PremiumCard(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 8.dp)
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Surface(
                color = SakinaColors.Sand,
                shape = CircleShape,
                modifier = Modifier.size(48.dp)
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Icon(
                        imageVector = Icons.Outlined.LocationOn,
                        contentDescription = null,
                        tint = SakinaColors.PrimaryGreen
                    )
                }
            }
            Spacer(Modifier.height(12.dp))
            Text(
                text = message,
                color = SakinaColors.BodyText,
                fontSize = 14.sp,
                textAlign = TextAlign.Center
            )
            Spacer(Modifier.height(16.dp))
            Button(
                onClick = onRequestPermission,
                colors = ButtonDefaults.buttonColors(
                    containerColor = SakinaColors.PrimaryGreen,
                    contentColor = SakinaColors.Background
                )
            ) {
                Text(text = buttonText, fontWeight = FontWeight.SemiBold)
            }
        }
    }
}

@Composable
private fun NextPrayerCard(
    name: String,
    time: String,
    countdown: String,
    locationMessage: String?
) {
    FeatureHeroCard(
        title = name,
        subtitle = buildString {
            append("In ")
            append(countdown)
            locationMessage?.let {
                append(" • ")
                append(it)
            }
        },
        icon = Icons.Outlined.Schedule,
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 8.dp)
    ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(
                    text = "NEXT PRAYER:",
                    color = SakinaColors.AccentGold,
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Bold
                )
                Spacer(Modifier.width(8.dp))
                Text(
                    text = time,
                    color = SakinaColors.AccentGold,
                    fontSize = 20.sp,
                    fontWeight = FontWeight.Bold
                )
            }
    }
}

@Composable
private fun PrayerTimeRow(
    row: PrayerRowUI,
    isUpdating: Boolean,
    onToggle: () -> Unit
) {
    Surface(
        color = SakinaColors.White,
        shape = RoundedCornerShape(16.dp),
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 4.dp)
    ) {
        Row(
            modifier = Modifier.padding(16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = row.name,
                    color = SakinaColors.BodyText,
                    fontSize = 16.sp,
                    fontWeight = FontWeight.Bold
                )
                Text(
                    text = row.time,
                    color = SakinaColors.SecondaryText,
                    fontSize = 13.sp
                )
            }
            if (row.prayer == null) {
                Text(
                    text = "Sunrise",
                    color = SakinaColors.MutedText,
                    fontSize = 12.sp,
                    fontWeight = FontWeight.SemiBold
                )
            } else if (isUpdating) {
                CircularProgressIndicator(
                    color = SakinaColors.AccentGold,
                    modifier = Modifier.size(24.dp),
                    strokeWidth = 2.dp
                )
            } else {
                OutlinedButton(onClick = onToggle) {
                    Text(
                        text = row.status.label(),
                        color = row.status.color(),
                        fontSize = 12.sp,
                        fontWeight = FontWeight.SemiBold
                    )
                }
            }
        }
    }
}

private fun Context.hasLocationPermission(): Boolean {
    val fine = ContextCompat.checkSelfPermission(this, Manifest.permission.ACCESS_FINE_LOCATION)
    val coarse = ContextCompat.checkSelfPermission(this, Manifest.permission.ACCESS_COARSE_LOCATION)
    return fine == PackageManager.PERMISSION_GRANTED || coarse == PackageManager.PERMISSION_GRANTED
}

@SuppressLint("MissingPermission")
private suspend fun loadDeviceLocation(
    context: Context,
    vm: PrayersViewModel
) {
    try {
        val client = LocationServices.getFusedLocationProviderClient(context)
        val lastLocation = client.lastLocation.await()

        if (lastLocation != null) {
            vm.loadForLocation(lastLocation.latitude, lastLocation.longitude)
        } else {
            val freshLocation = client.awaitSingleLocation()
            if (freshLocation == null) {
                if (isEmulator()) {
                    vm.loadForLocation(DEFAULT_LONDON_LAT, DEFAULT_LONDON_LNG)
                } else {
                    vm.onLocationUnavailable("Could not detect location. Check device location settings.")
                }
            } else {
                vm.loadForLocation(freshLocation.latitude, freshLocation.longitude)
            }
        }
    } catch (_: SecurityException) {
        vm.onLocationUnavailable("Location permission is needed for local prayer times")
    } catch (_: Exception) {
        if (isEmulator()) {
            vm.loadForLocation(DEFAULT_LONDON_LAT, DEFAULT_LONDON_LNG)
        } else {
            vm.onLocationUnavailable("Could not detect location. Try again.")
        }
    }
}

@SuppressLint("MissingPermission")
private suspend fun FusedLocationProviderClient.awaitSingleLocation(): android.location.Location? {
    return withTimeoutOrNull(LOCATION_UPDATE_TIMEOUT_MS) {
        suspendCancellableCoroutine { continuation ->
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
                    removeLocationUpdates(this)
                    if (continuation.isActive) {
                        continuation.resume(location)
                    }
                }
            }

            continuation.invokeOnCancellation {
                removeLocationUpdates(callback)
            }

            requestLocationUpdates(request, callback, Looper.getMainLooper())
                .addOnFailureListener {
                    removeLocationUpdates(callback)
                    if (continuation.isActive) {
                        continuation.resume(null)
                    }
                }
        }
    }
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

private fun PrayerStatus.label(): String {
    return when (this) {
        PrayerStatus.ON_TIME -> "On time"
        PrayerStatus.LATE -> "Late"
        PrayerStatus.MISSED -> "Missed"
        PrayerStatus.NOT_LOGGED -> "Log"
    }
}

private fun PrayerStatus.color(): Color {
    return when (this) {
        PrayerStatus.ON_TIME -> SakinaColors.SuccessGreen
        PrayerStatus.LATE -> SakinaColors.AccentGold
        PrayerStatus.MISSED -> SakinaColors.ErrorRed
        PrayerStatus.NOT_LOGGED -> SakinaColors.PrimaryGreen
    }
}

