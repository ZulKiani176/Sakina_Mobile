package com.sakina.app.presentation.screens.admin

import com.sakina.app.presentation.components.library.sakinaScreenBackground

import com.sakina.app.ui.theme.SakinaColors

import androidx.compose.foundation.clickable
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
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Menu
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import com.sakina.app.data.admin.AdminAuditLog
import com.sakina.app.data.verification.ImamVerificationRequest
import java.text.SimpleDateFormat
import java.util.Locale

@Composable
fun AdminHomeScreen(
    onOpenDrawer: () -> Unit,
    onNavigateToQueue: () -> Unit,
    onNavigateToUsers: () -> Unit,
    vm: AdminHomeViewModel = hiltViewModel()
) {
    val state = vm.uiState

    BoxWithConstraints(
        modifier = Modifier
            .fillMaxSize()
            .sakinaScreenBackground()
    ) {
        LazyColumn(
            contentPadding = PaddingValues(bottom = 24.dp),
            modifier = Modifier.fillMaxSize()
        ) {
            item { AdminTopBar(title = "Admin", onOpenDrawer = onOpenDrawer) }
            item {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = if (maxWidth < 600.dp) 16.dp else 32.dp, vertical = 8.dp),
                    horizontalArrangement = Arrangement.spacedBy(16.dp)
                ) {
                    KpiCard(
                        label = "Pending requests",
                        value = state.pendingCount.toString(),
                        modifier = Modifier.weight(1f)
                    )
                    KpiCard(
                        label = "Admin queue",
                        value = "Review",
                        modifier = Modifier
                            .weight(1f)
                            .clickable(onClick = onNavigateToQueue)
                    )
                }
            }
            item {
                Text(
                    text = state.lastUpdatedLabel,
                    color = SakinaColors.SecondaryText,
                    fontSize = 12.sp,
                    modifier = Modifier.padding(
                        horizontal = if (maxWidth < 600.dp) 24.dp else 40.dp,
                        vertical = 4.dp
                    )
                )
            }
            item {
                Surface(
                    color = SakinaColors.White,
                    shape = RoundedCornerShape(16.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = if (maxWidth < 600.dp) 16.dp else 32.dp, vertical = 8.dp)
                        .clickable(onClick = onNavigateToUsers)
                ) {
                    Column(modifier = Modifier.padding(18.dp)) {
                        Text(
                            text = "Manage users",
                            color = SakinaColors.PrimaryGreen,
                            fontSize = 18.sp,
                            fontWeight = FontWeight.Bold
                        )
                        Spacer(Modifier.height(4.dp))
                        Text(
                            text = "View members and update role assignments",
                            color = SakinaColors.SecondaryText,
                            fontSize = 13.sp
                        )
                    }
                }
            }

            item {
                Text(
                    text = "ADMIN AUDIT LOG",
                    color = SakinaColors.MutedText,
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier.padding(
                        start = if (maxWidth < 600.dp) 24.dp else 40.dp,
                        top = 20.dp,
                        bottom = 8.dp
                    )
                )
            }

            when {
                state.isAuditLoading -> item { LoadingBox() }
                state.auditErrorMessage != null -> item {
                    AuditInfoCard(
                        message = state.auditErrorMessage,
                        horizontalPadding = if (maxWidth < 600.dp) 16.dp else 32.dp
                    )
                }
                state.recentAuditLogs.isEmpty() -> item {
                    AuditInfoCard(
                        message = "No admin actions recorded yet",
                        horizontalPadding = if (maxWidth < 600.dp) 16.dp else 32.dp
                    )
                }
                else -> items(state.recentAuditLogs, key = { it.logId }) { log ->
                    AuditLogCard(
                        log = log,
                        horizontalPadding = if (maxWidth < 600.dp) 16.dp else 32.dp
                    )
                }
            }

            item {
                Text(
                    text = "RECENT REQUESTS",
                    color = SakinaColors.MutedText,
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier.padding(
                        start = if (maxWidth < 600.dp) 24.dp else 40.dp,
                        top = 20.dp,
                        bottom = 8.dp
                    )
                )
            }

            when {
                state.isLoading -> item { LoadingBox() }
                state.errorMessage != null -> item {
                    Text(
                        text = state.errorMessage,
                        color = SakinaColors.ErrorRed,
                        fontSize = 13.sp,
                        modifier = Modifier.padding(24.dp)
                    )
                }
                state.pendingRequests.isEmpty() -> item {
                    EmptyAdminMessage("No pending Imam requests")
                }
                else -> items(state.pendingRequests.take(5), key = { it.requestId }) { request ->
                    RequestSummaryCard(request = request, horizontalPadding = if (maxWidth < 600.dp) 16.dp else 32.dp)
                }
            }
        }
    }
}

@Composable
private fun AuditInfoCard(
    message: String,
    horizontalPadding: androidx.compose.ui.unit.Dp
) {
    Surface(
        color = SakinaColors.White,
        shape = RoundedCornerShape(16.dp),
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = horizontalPadding, vertical = 4.dp)
    ) {
        Text(
            text = message,
            color = SakinaColors.SecondaryText,
            fontSize = 13.sp,
            modifier = Modifier.padding(16.dp)
        )
    }
}

@Composable
private fun AuditLogCard(
    log: AdminAuditLog,
    horizontalPadding: androidx.compose.ui.unit.Dp
) {
    Surface(
        color = SakinaColors.White,
        shape = RoundedCornerShape(16.dp),
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = horizontalPadding, vertical = 4.dp)
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = log.action.displayActionName(),
                    color = SakinaColors.PrimaryGreen,
                    fontSize = 14.sp,
                    fontWeight = FontWeight.Bold
                )
                Text(
                    text = log.createdAt.toShortTime(),
                    color = SakinaColors.MutedText,
                    fontSize = 11.sp,
                    fontWeight = FontWeight.SemiBold
                )
            }
            Spacer(Modifier.height(4.dp))
            Text(
                text = log.detail,
                color = SakinaColors.BodyText,
                fontSize = 13.sp
            )
            val target = log.targetUid ?: log.targetId
            if (!target.isNullOrBlank()) {
                Spacer(Modifier.height(4.dp))
                Text(
                    text = "Target: $target",
                    color = SakinaColors.SecondaryText,
                    fontSize = 11.sp,
                    maxLines = 1
                )
            }
        }
    }
}

@Composable
internal fun AdminTopBar(
    title: String,
    onOpenDrawer: () -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .statusBarsPadding()
            .padding(horizontal = 16.dp, vertical = 12.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        IconButton(onClick = onOpenDrawer) {
            Icon(Icons.Outlined.Menu, contentDescription = "Open menu", tint = SakinaColors.PrimaryGreen)
        }
        Text(
            text = title,
            color = SakinaColors.PrimaryGreen,
            fontSize = 22.sp,
            fontWeight = FontWeight.Bold
        )
    }
}

@Composable
private fun KpiCard(
    label: String,
    value: String,
    modifier: Modifier = Modifier
) {
    Surface(
        color = SakinaColors.PrimaryGreen,
        shape = RoundedCornerShape(20.dp),
        modifier = modifier.height(132.dp)
    ) {
        Column(
            modifier = Modifier.padding(18.dp),
            verticalArrangement = Arrangement.SpaceBetween
        ) {
            Text(label, color = SakinaColors.AccentGold, fontSize = 11.sp, fontWeight = FontWeight.Bold)
            Text(value, color = SakinaColors.Background, fontSize = 30.sp, fontWeight = FontWeight.Bold)
        }
    }
}

@Composable
internal fun RequestSummaryCard(
    request: ImamVerificationRequest,
    horizontalPadding: androidx.compose.ui.unit.Dp,
    onClick: (() -> Unit)? = null,
    selected: Boolean = false
) {
    Surface(
        color = if (selected) SakinaColors.Sand else SakinaColors.White,
        shape = RoundedCornerShape(16.dp),
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = horizontalPadding, vertical = 4.dp)
            .then(if (onClick == null) Modifier else Modifier.clickable(onClick = onClick))
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Text(
                text = request.mosqueName,
                color = SakinaColors.BodyText,
                fontSize = 15.sp,
                fontWeight = FontWeight.Bold
            )
            Spacer(Modifier.height(4.dp))
            Text(request.mosqueAddress, color = SakinaColors.SecondaryText, fontSize = 13.sp)
            Spacer(Modifier.height(6.dp))
            Text("Applicant: ${request.userId}", color = SakinaColors.MutedText, fontSize = 11.sp)
        }
    }
}

@Composable
internal fun EmptyAdminMessage(message: String) {
    Box(modifier = Modifier.fillMaxSize().padding(24.dp), contentAlignment = Alignment.Center) {
        Text(message, color = SakinaColors.SecondaryText, fontSize = 14.sp)
    }
}

@Composable
internal fun LoadingBox() {
    Box(modifier = Modifier.fillMaxWidth().padding(32.dp), contentAlignment = Alignment.Center) {
        CircularProgressIndicator(color = SakinaColors.AccentGold)
    }
}

private fun String.displayActionName(): String {
    return lowercase()
        .split("_")
        .joinToString(" ") { word -> word.replaceFirstChar { it.titlecase(Locale.UK) } }
}

private fun com.google.firebase.Timestamp.toShortTime(): String {
    val formatter = SimpleDateFormat("HH:mm", Locale.UK)
    return formatter.format(toDate())
}
