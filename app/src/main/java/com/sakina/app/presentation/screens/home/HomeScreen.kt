package com.sakina.app.presentation.screens.home

import com.sakina.app.presentation.components.library.sakinaScreenBackground

import com.sakina.app.ui.theme.SakinaColors

import android.Manifest
import android.annotation.SuppressLint
import android.content.Context
import android.content.pm.PackageManager
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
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
import androidx.compose.material.icons.outlined.Campaign
import androidx.compose.material.icons.outlined.Explore
import androidx.compose.material.icons.outlined.Groups
import androidx.compose.material.icons.outlined.Menu
import androidx.compose.material.icons.outlined.Person
import androidx.compose.material.icons.outlined.Schedule
import androidx.compose.material.icons.outlined.SelfImprovement
import androidx.compose.material.icons.outlined.VerifiedUser
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.content.ContextCompat
import androidx.hilt.navigation.compose.hiltViewModel
import com.google.android.gms.location.LocationServices
import com.google.android.gms.location.Priority
import com.google.android.gms.tasks.CancellationTokenSource
import com.sakina.app.data.mosque.Announcement
import com.sakina.app.data.user.UserRole
import com.sakina.app.presentation.components.library.FeatureHeroCard
import com.sakina.app.presentation.components.library.PremiumCard
import com.sakina.app.presentation.components.library.QuietSectionHeader
import kotlinx.coroutines.tasks.await

@Composable
fun HomeScreen(
    onOpenDrawer: () -> Unit,
    onNavigateToTasbeeh: () -> Unit,
    onNavigateToQibla: () -> Unit,
    onNavigateToCommunity: () -> Unit,
    onNavigateToManage: () -> Unit,
    onNavigateToAdminHome: () -> Unit,
    onNavigateToAdminQueue: () -> Unit,
    onNavigateToAdminUsers: () -> Unit,
    vm: HomeViewModel = hiltViewModel()
) {
    val state = vm.uiState
    val context = LocalContext.current

    LaunchedEffect(Unit) {
        if (context.hasLocationPermission()) {
            loadHomePrayerLocation(context, vm)
        } else {
            vm.onPrayerLocationUnavailable("Open Prayers tab to enable times")
        }
    }

    BoxWithConstraints(
        modifier = Modifier
            .fillMaxSize()
            .sakinaScreenBackground()
    ) {
        if (maxWidth < 600.dp) {
            HomePhoneLayout(
                state = state,
                onOpenDrawer = onOpenDrawer,
                onNavigateToTasbeeh = onNavigateToTasbeeh,
                onNavigateToQibla = onNavigateToQibla,
                onNavigateToCommunity = onNavigateToCommunity,
                onNavigateToManage = onNavigateToManage,
                onNavigateToAdminHome = onNavigateToAdminHome,
                onNavigateToAdminQueue = onNavigateToAdminQueue,
                onNavigateToAdminUsers = onNavigateToAdminUsers
            )
        } else {
            HomeTabletLayout(
                state = state,
                onOpenDrawer = onOpenDrawer,
                onNavigateToTasbeeh = onNavigateToTasbeeh,
                onNavigateToQibla = onNavigateToQibla,
                onNavigateToCommunity = onNavigateToCommunity,
                onNavigateToManage = onNavigateToManage,
                onNavigateToAdminHome = onNavigateToAdminHome,
                onNavigateToAdminQueue = onNavigateToAdminQueue,
                onNavigateToAdminUsers = onNavigateToAdminUsers
            )
        }
    }
}

@Composable
private fun HomePhoneLayout(
    state: HomeUIState,
    onOpenDrawer: () -> Unit,
    onNavigateToTasbeeh: () -> Unit,
    onNavigateToQibla: () -> Unit,
    onNavigateToCommunity: () -> Unit,
    onNavigateToManage: () -> Unit,
    onNavigateToAdminHome: () -> Unit,
    onNavigateToAdminQueue: () -> Unit,
    onNavigateToAdminUsers: () -> Unit
) {
    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(bottom = 24.dp)
    ) {
        item { HomeTopBar(onOpenDrawer = onOpenDrawer) }
        item { GreetingSection(state = state) }

        when (state.user?.role) {
            UserRole.IMAM -> {
                item {
                    RoleHeroCard(
                        title = "Imam workspace",
                        body = "Manage your mosque profile and publish announcements for your community.",
                        icon = Icons.Outlined.Groups
                    )
                }
                item { QuickActionsTitle("IMAM ACTIONS") }
                item {
                    ImamActionsRow(
                        onNavigateToManage = onNavigateToManage,
                        onNavigateToQibla = onNavigateToQibla,
                        onNavigateToTasbeeh = onNavigateToTasbeeh
                    )
                }
            }
            UserRole.ADMIN -> {
                item {
                    RoleHeroCard(
                        title = "Admin workspace",
                        body = "Review Imam applications and keep role approvals server-authoritative.",
                        icon = Icons.Outlined.VerifiedUser
                    )
                }
                item { QuickActionsTitle("ADMIN ACTIONS") }
                item {
                    AdminActionsRow(
                        onNavigateToAdminHome = onNavigateToAdminHome,
                        onNavigateToAdminQueue = onNavigateToAdminQueue,
                        onNavigateToAdminUsers = onNavigateToAdminUsers
                    )
                }
            }
            else -> {
                item { NextPrayerCard(state = state) }
                item { QuickActionsTitle("QUICK ACTIONS") }
                item {
                    QuickActionsRow(
                        onNavigateToTasbeeh = onNavigateToTasbeeh,
                        onNavigateToQibla = onNavigateToQibla,
                        onNavigateToCommunity = onNavigateToCommunity
                    )
                }
                item { AnnouncementsTitle() }
                announcementItems(
                    state = state,
                    onNavigateToCommunity = onNavigateToCommunity
                )
            }
        }
        state.errorMessage?.let { err ->
            item {
                Text(
                    text = err,
                    color = SakinaColors.ErrorRed,
                    fontSize = 13.sp,
                    modifier = Modifier.padding(24.dp)
                )
            }
        }
    }
}

@Composable
private fun HomeTabletLayout(
    state: HomeUIState,
    onOpenDrawer: () -> Unit,
    onNavigateToTasbeeh: () -> Unit,
    onNavigateToQibla: () -> Unit,
    onNavigateToCommunity: () -> Unit,
    onNavigateToManage: () -> Unit,
    onNavigateToAdminHome: () -> Unit,
    onNavigateToAdminQueue: () -> Unit,
    onNavigateToAdminUsers: () -> Unit
) {
    Column(modifier = Modifier.fillMaxSize()) {
        HomeTopBar(onOpenDrawer = onOpenDrawer)
        Row(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 24.dp, vertical = 8.dp),
            horizontalArrangement = Arrangement.spacedBy(20.dp)
        ) {
            Column(
                modifier = Modifier
                    .weight(0.4f)
                    .widthIn(max = 360.dp)
                    .fillMaxHeight()
            ) {
                GreetingSection(state = state, horizontalPadding = 0.dp)
                when (state.user?.role) {
                    UserRole.IMAM -> {
                        RoleHeroCard(
                            title = "Imam workspace",
                            body = "Manage your mosque profile and publish announcements for your community.",
                            icon = Icons.Outlined.Groups,
                            horizontalPadding = 0.dp
                        )
                        QuickActionsTitle("IMAM ACTIONS", horizontalPadding = 0.dp)
                        ImamActionsGrid(
                            onNavigateToManage = onNavigateToManage,
                            onNavigateToQibla = onNavigateToQibla,
                            onNavigateToTasbeeh = onNavigateToTasbeeh
                        )
                    }
                    UserRole.ADMIN -> {
                        RoleHeroCard(
                            title = "Admin workspace",
                            body = "Review Imam applications and keep role approvals server-authoritative.",
                            icon = Icons.Outlined.VerifiedUser,
                            horizontalPadding = 0.dp
                        )
                        QuickActionsTitle("ADMIN ACTIONS", horizontalPadding = 0.dp)
                        AdminActionsGrid(
                            onNavigateToAdminHome = onNavigateToAdminHome,
                            onNavigateToAdminQueue = onNavigateToAdminQueue,
                            onNavigateToAdminUsers = onNavigateToAdminUsers
                        )
                    }
                    else -> {
                        NextPrayerCard(state = state, horizontalPadding = 0.dp)
                        QuickActionsTitle("QUICK ACTIONS", horizontalPadding = 0.dp)
                        QuickActionsGrid(
                            onNavigateToTasbeeh = onNavigateToTasbeeh,
                            onNavigateToQibla = onNavigateToQibla,
                            onNavigateToCommunity = onNavigateToCommunity
                        )
                    }
                }
            }
            LazyColumn(
                modifier = Modifier
                    .weight(0.6f)
                    .fillMaxHeight(),
                contentPadding = PaddingValues(bottom = 24.dp)
            ) {
                item { AnnouncementsTitle(horizontalPadding = 0.dp) }
                announcementItems(
                    state = state,
                    onNavigateToCommunity = onNavigateToCommunity,
                    horizontalPadding = 0.dp
                )
            }
        }
    }
}

@Composable
private fun HomeTopBar(onOpenDrawer: () -> Unit) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 12.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        IconButton(onClick = onOpenDrawer) {
            Icon(
                Icons.Outlined.Menu,
                contentDescription = "Open menu",
                tint = SakinaColors.PrimaryGreen
            )
        }
        Spacer(Modifier.size(4.dp))
        Text(
            text = "Sakina",
            color = SakinaColors.PrimaryGreen,
            fontSize = 22.sp,
            fontWeight = FontWeight.Bold
        )
    }
}

@Composable
private fun GreetingSection(
    state: HomeUIState,
    horizontalPadding: androidx.compose.ui.unit.Dp = 24.dp
) {
    Column(modifier = Modifier.padding(horizontal = horizontalPadding, vertical = 8.dp)) {
        Text(
            text = "Assalamu alaikum,",
            color = SakinaColors.SecondaryText,
            fontSize = 14.sp
        )
        Text(
            text = state.user?.displayName ?: "Welcome",
            color = SakinaColors.PrimaryGreen,
            fontSize = 28.sp,
            fontWeight = FontWeight.Bold
        )
    }
}

@Composable
private fun NextPrayerCard(
    state: HomeUIState,
    horizontalPadding: androidx.compose.ui.unit.Dp = 16.dp
) {
    FeatureHeroCard(
        title = state.nextPrayerName ?: "Prayer times",
        subtitle = when {
            state.isLoadingPrayerTimes -> "Loading today's prayer times..."
            state.nextPrayerTime != null && state.countdownToNextPrayer != null ->
                "${state.nextPrayerTime} • in ${state.countdownToNextPrayer}"
            else -> state.prayerMessage ?: "Open Prayers tab to load times"
        },
        icon = Icons.Outlined.Schedule,
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = horizontalPadding, vertical = 8.dp)
    ) {
        Text(
            text = "NEXT PRAYER",
            color = SakinaColors.AccentGold,
            fontSize = 11.sp,
            fontWeight = FontWeight.Bold
        )
    }
}

@Composable
private fun QuickActionsTitle(
    title: String,
    horizontalPadding: androidx.compose.ui.unit.Dp = 24.dp
) {
    Text(
        text = title,
        color = SakinaColors.MutedText,
        fontSize = 11.sp,
        fontWeight = FontWeight.Bold,
        modifier = Modifier.padding(start = horizontalPadding, top = 16.dp, bottom = 8.dp)
    )
}

@Composable
private fun RoleHeroCard(
    title: String,
    body: String,
    icon: ImageVector,
    horizontalPadding: androidx.compose.ui.unit.Dp = 16.dp
) {
    FeatureHeroCard(
        title = title,
        subtitle = body,
        icon = icon,
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = horizontalPadding, vertical = 8.dp)
    )
}

@Composable
private fun QuickActionsRow(
    onNavigateToTasbeeh: () -> Unit,
    onNavigateToQibla: () -> Unit,
    onNavigateToCommunity: () -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp),
        horizontalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        QuickActionCard(
            label = "Tasbeeh",
            icon = Icons.Outlined.SelfImprovement,
            onClick = onNavigateToTasbeeh,
            modifier = Modifier.weight(1f)
        )
        QuickActionCard(
            label = "Qibla",
            icon = Icons.Outlined.Explore,
            onClick = onNavigateToQibla,
            modifier = Modifier.weight(1f)
        )
        QuickActionCard(
            label = "Community",
            icon = Icons.Outlined.Campaign,
            onClick = onNavigateToCommunity,
            modifier = Modifier.weight(1f)
        )
    }
}

@Composable
private fun ImamActionsRow(
    onNavigateToManage: () -> Unit,
    onNavigateToQibla: () -> Unit,
    onNavigateToTasbeeh: () -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp),
        horizontalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        QuickActionCard(
            label = "Manage",
            icon = Icons.Outlined.Groups,
            onClick = onNavigateToManage,
            modifier = Modifier.weight(1f)
        )
        QuickActionCard(
            label = "Qibla",
            icon = Icons.Outlined.Explore,
            onClick = onNavigateToQibla,
            modifier = Modifier.weight(1f)
        )
        QuickActionCard(
            label = "Tasbeeh",
            icon = Icons.Outlined.SelfImprovement,
            onClick = onNavigateToTasbeeh,
            modifier = Modifier.weight(1f)
        )
    }
}

@Composable
private fun AdminActionsRow(
    onNavigateToAdminHome: () -> Unit,
    onNavigateToAdminQueue: () -> Unit,
    onNavigateToAdminUsers: () -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp),
        horizontalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        QuickActionCard(
            label = "Dashboard",
            icon = Icons.Outlined.VerifiedUser,
            onClick = onNavigateToAdminHome,
            modifier = Modifier.weight(1f)
        )
        QuickActionCard(
            label = "Queue",
            icon = Icons.Outlined.Campaign,
            onClick = onNavigateToAdminQueue,
            modifier = Modifier.weight(1f)
        )
        QuickActionCard(
            label = "Users",
            icon = Icons.Outlined.Person,
            onClick = onNavigateToAdminUsers,
            modifier = Modifier.weight(1f)
        )
    }
}

@Composable
private fun QuickActionsGrid(
    onNavigateToTasbeeh: () -> Unit,
    onNavigateToQibla: () -> Unit,
    onNavigateToCommunity: () -> Unit
) {
    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        QuickActionCard(
            label = "Tasbeeh",
            icon = Icons.Outlined.SelfImprovement,
            onClick = onNavigateToTasbeeh,
            modifier = Modifier.fillMaxWidth(),
            horizontal = true
        )
        QuickActionCard(
            label = "Qibla",
            icon = Icons.Outlined.Explore,
            onClick = onNavigateToQibla,
            modifier = Modifier.fillMaxWidth(),
            horizontal = true
        )
        QuickActionCard(
            label = "Community",
            icon = Icons.Outlined.Campaign,
            onClick = onNavigateToCommunity,
            modifier = Modifier.fillMaxWidth(),
            horizontal = true
        )
    }
}

@Composable
private fun ImamActionsGrid(
    onNavigateToManage: () -> Unit,
    onNavigateToQibla: () -> Unit,
    onNavigateToTasbeeh: () -> Unit
) {
    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        QuickActionCard(
            label = "Manage mosque",
            icon = Icons.Outlined.Groups,
            onClick = onNavigateToManage,
            modifier = Modifier.fillMaxWidth(),
            horizontal = true
        )
        QuickActionCard(
            label = "Qibla",
            icon = Icons.Outlined.Explore,
            onClick = onNavigateToQibla,
            modifier = Modifier.fillMaxWidth(),
            horizontal = true
        )
        QuickActionCard(
            label = "Tasbeeh",
            icon = Icons.Outlined.SelfImprovement,
            onClick = onNavigateToTasbeeh,
            modifier = Modifier.fillMaxWidth(),
            horizontal = true
        )
    }
}

@Composable
private fun AdminActionsGrid(
    onNavigateToAdminHome: () -> Unit,
    onNavigateToAdminQueue: () -> Unit,
    onNavigateToAdminUsers: () -> Unit
) {
    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        QuickActionCard(
            label = "Admin dashboard",
            icon = Icons.Outlined.VerifiedUser,
            onClick = onNavigateToAdminHome,
            modifier = Modifier.fillMaxWidth(),
            horizontal = true
        )
        QuickActionCard(
            label = "Pending queue",
            icon = Icons.Outlined.Campaign,
            onClick = onNavigateToAdminQueue,
            modifier = Modifier.fillMaxWidth(),
            horizontal = true
        )
        QuickActionCard(
            label = "Manage users",
            icon = Icons.Outlined.Person,
            onClick = onNavigateToAdminUsers,
            modifier = Modifier.fillMaxWidth(),
            horizontal = true
        )
    }
}

@Composable
private fun AnnouncementsTitle(horizontalPadding: androidx.compose.ui.unit.Dp = 24.dp) {
    QuietSectionHeader(
        text = "FROM YOUR MOSQUE",
        modifier = Modifier.padding(start = horizontalPadding, top = 24.dp, bottom = 8.dp)
    )
}

private fun androidx.compose.foundation.lazy.LazyListScope.announcementItems(
    state: HomeUIState,
    onNavigateToCommunity: () -> Unit,
    horizontalPadding: androidx.compose.ui.unit.Dp = 16.dp
) {
    if (state.user?.followedMosqueId == null) {
        item {
            PremiumCard(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = horizontalPadding)
                    .clickable(onClick = onNavigateToCommunity)
            ) {
                    Text(
                        text = "Follow a mosque to see announcements",
                        color = SakinaColors.BodyText,
                        fontSize = 14.sp,
                        fontWeight = FontWeight.SemiBold
                    )
                    Spacer(Modifier.height(4.dp))
                    Text(
                        text = "Tap to find local mosques",
                        color = SakinaColors.SecondaryText,
                        fontSize = 12.sp
                    )
            }
        }
    } else if (state.recentAnnouncements.isEmpty()) {
        item {
            PremiumCard(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = horizontalPadding)
            ) {
                Text(
                    text = "No announcements yet",
                    color = SakinaColors.SecondaryText,
                    fontSize = 13.sp
                )
            }
        }
    } else {
        items(state.recentAnnouncements) { ann ->
            AnnouncementCard(announcement = ann, horizontalPadding = horizontalPadding)
        }
    }
}

@Composable
private fun QuickActionCard(
    label: String,
    icon: ImageVector,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    horizontal: Boolean = false
) {
    Surface(
        color = SakinaColors.White.copy(alpha = 0.96f),
        shape = RoundedCornerShape(24.dp),
        modifier = modifier
            .height(if (horizontal) 88.dp else 112.dp)
            .clickable(onClick = onClick)
    ) {
        if (horizontal) {
            Row(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(horizontal = 18.dp, vertical = 16.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                QuickActionIcon(icon = icon, label = label)
                Spacer(Modifier.width(14.dp))
                Text(
                    text = label,
                    color = SakinaColors.BodyText,
                    fontSize = 14.sp,
                    fontWeight = FontWeight.SemiBold,
                    lineHeight = 18.sp
                )
            }
        } else {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(18.dp),
                verticalArrangement = Arrangement.SpaceBetween
            ) {
                QuickActionIcon(icon = icon, label = label)
                Text(
                    text = label,
                    color = SakinaColors.BodyText,
                    fontSize = 13.sp,
                    fontWeight = FontWeight.SemiBold,
                    lineHeight = 16.sp
                )
            }
        }
    }
}

@Composable
private fun QuickActionIcon(
    icon: ImageVector,
    label: String
) {
    Surface(
        color = SakinaColors.Sand,
        shape = CircleShape,
        modifier = Modifier.size(36.dp)
    ) {
        Box(contentAlignment = Alignment.Center) {
            Icon(
                imageVector = icon,
                contentDescription = label,
                tint = SakinaColors.PrimaryGreen,
                modifier = Modifier.size(20.dp)
            )
        }
    }
}

@Composable
private fun AnnouncementCard(
    announcement: Announcement,
    horizontalPadding: androidx.compose.ui.unit.Dp = 16.dp
) {
    PremiumCard(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = horizontalPadding, vertical = 4.dp)
    ) {
            if (announcement.pinned) {
                Text(
                    text = "PINNED",
                    color = SakinaColors.AccentGold,
                    fontSize = 10.sp,
                    fontWeight = FontWeight.Bold
                )
                Spacer(Modifier.height(4.dp))
            }
            Text(
                text = announcement.title,
                color = SakinaColors.BodyText,
                fontSize = 15.sp,
                fontWeight = FontWeight.Bold
            )
            Spacer(Modifier.height(4.dp))
            Text(
                text = announcement.body,
                color = SakinaColors.SecondaryText,
                fontSize = 13.sp,
                maxLines = 2
            )
    }
}

private fun Context.hasLocationPermission(): Boolean {
    val fine = ContextCompat.checkSelfPermission(this, Manifest.permission.ACCESS_FINE_LOCATION)
    val coarse = ContextCompat.checkSelfPermission(this, Manifest.permission.ACCESS_COARSE_LOCATION)
    return fine == PackageManager.PERMISSION_GRANTED || coarse == PackageManager.PERMISSION_GRANTED
}

@SuppressLint("MissingPermission")
private suspend fun loadHomePrayerLocation(
    context: Context,
    vm: HomeViewModel
) {
    try {
        val client = LocationServices.getFusedLocationProviderClient(context)
        val lastLocation = client.lastLocation.await()
        val location = lastLocation ?: client.getCurrentLocation(
            Priority.PRIORITY_BALANCED_POWER_ACCURACY,
            CancellationTokenSource().token
        ).await()

        if (location == null) {
            vm.onPrayerLocationUnavailable("Open Prayers to refresh times")
        } else {
            vm.loadPrayerSummary(location.latitude, location.longitude)
        }
    } catch (_: SecurityException) {
        vm.onPrayerLocationUnavailable("Open Prayers tab to enable times")
    } catch (_: Exception) {
        vm.onPrayerLocationUnavailable("Open Prayers to refresh times")
    }
}

