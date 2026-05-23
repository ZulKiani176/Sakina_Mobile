package com.sakina.app.presentation.screens.verify

import com.sakina.app.presentation.components.library.sakinaScreenBackground

import com.sakina.app.ui.theme.SakinaColors

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.ArrowBack
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import com.sakina.app.data.verification.VerificationStatus

@Composable
fun PendingVerificationScreen(
    onNavigateBack: () -> Unit,
    onNavigateHome: () -> Unit,
    vm: PendingVerificationViewModel = hiltViewModel()
) {
    val state = vm.uiState

    BoxWithConstraints(
        modifier = Modifier
            .fillMaxSize()
            .sakinaScreenBackground(),
        contentAlignment = Alignment.TopCenter
    ) {
        val contentModifier = if (maxWidth < 600.dp) {
            Modifier.fillMaxSize()
        } else {
            Modifier
                .fillMaxSize()
                .widthIn(max = 520.dp)
        }

        Column(modifier = contentModifier) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .statusBarsPadding()
                    .padding(horizontal = 8.dp, vertical = 8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                IconButton(onClick = onNavigateBack) {
                    Icon(
                        Icons.AutoMirrored.Outlined.ArrowBack,
                        contentDescription = "Back",
                        tint = SakinaColors.PrimaryGreen
                    )
                }
                Text(
                    text = "Verification",
                    color = SakinaColors.PrimaryGreen,
                    fontSize = 18.sp,
                    fontWeight = FontWeight.SemiBold
                )
            }

            when {
                state.isLoading -> {
                    Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                        CircularProgressIndicator(color = SakinaColors.AccentGold)
                    }
                }
                state.errorMessage != null -> {
                    StatusCard(
                        title = "Could not load request",
                        body = state.errorMessage,
                        actionLabel = "Try again",
                        onAction = { vm.refresh() }
                    )
                }
                state.request == null -> {
                    StatusCard(
                        title = "No application found",
                        body = "Submit an Imam application before checking verification status.",
                        actionLabel = "Back",
                        onAction = onNavigateBack
                    )
                }
                else -> {
                    val request = state.request
                    val (title, body, actionLabel) = when (request.status) {
                        VerificationStatus.PENDING -> Triple(
                            "Application pending",
                            "Your request for ${request.mosqueName} is waiting for admin review.",
                            "Refresh"
                        )
                        VerificationStatus.APPROVED -> Triple(
                            "Application approved",
                            "Your Imam role has been approved. You can now manage your mosque.",
                            "Go home"
                        )
                        VerificationStatus.REJECTED -> Triple(
                            "Application rejected",
                            request.rejectionReason ?: "The admin rejected this request.",
                            "Go home"
                        )
                    }
                    StatusCard(
                        title = title,
                        body = body,
                        actionLabel = actionLabel,
                        onAction = {
                            if (request.status == VerificationStatus.PENDING) {
                                vm.refresh()
                            } else {
                                onNavigateHome()
                            }
                        }
                    )
                }
            }
        }
    }
}

@Composable
private fun StatusCard(
    title: String,
    body: String,
    actionLabel: String,
    onAction: () -> Unit
) {
    Box(
        modifier = Modifier
            .fillMaxSize()
            .padding(24.dp),
        contentAlignment = Alignment.Center
    ) {
        Surface(
            color = SakinaColors.White,
            shape = RoundedCornerShape(20.dp),
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(
                modifier = Modifier.padding(24.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Text(
                    text = title,
                    color = SakinaColors.PrimaryGreen,
                    fontSize = 24.sp,
                    fontWeight = FontWeight.Bold,
                    textAlign = TextAlign.Center
                )
                Spacer(Modifier.height(8.dp))
                Text(
                    text = body,
                    color = SakinaColors.SecondaryText,
                    fontSize = 14.sp,
                    textAlign = TextAlign.Center
                )
                Spacer(Modifier.height(24.dp))
                Button(
                    onClick = onAction,
                    colors = ButtonDefaults.buttonColors(
                        containerColor = SakinaColors.PrimaryGreen,
                        contentColor = SakinaColors.Background
                    ),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(48.dp)
                ) {
                    Text(actionLabel, fontWeight = FontWeight.SemiBold)
                }
            }
        }
    }
}
