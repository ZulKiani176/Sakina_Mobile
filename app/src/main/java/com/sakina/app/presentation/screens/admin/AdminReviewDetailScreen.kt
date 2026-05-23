package com.sakina.app.presentation.screens.admin

import com.sakina.app.presentation.components.library.sakinaScreenBackground

import com.sakina.app.ui.theme.SakinaColors

import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.ArrowBack
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel

@Composable
fun AdminReviewDetailScreen(
    onNavigateBack: () -> Unit,
    requestId: String? = null,
    showBackButton: Boolean = true,
    onCompleted: () -> Unit = onNavigateBack,
    vm: AdminReviewDetailViewModel = hiltViewModel()
) {
    val state = vm.uiState

    LaunchedEffect(requestId) {
        if (requestId != null) vm.loadForInline(requestId)
    }

    LaunchedEffect(state.completed) {
        if (state.completed) onCompleted()
    }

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
                .widthIn(max = 620.dp)
        }

        Column(modifier = contentModifier) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .statusBarsPadding()
                    .padding(horizontal = 8.dp, vertical = 8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                if (showBackButton) {
                    IconButton(onClick = onNavigateBack) {
                        Icon(
                            Icons.AutoMirrored.Outlined.ArrowBack,
                            contentDescription = "Back",
                            tint = SakinaColors.PrimaryGreen
                        )
                    }
                } else {
                    Spacer(Modifier.size(16.dp))
                }
                Text(
                    text = "Review request",
                    color = SakinaColors.PrimaryGreen,
                    fontSize = 18.sp,
                    fontWeight = FontWeight.SemiBold
                )
            }

            when {
                state.isLoading -> LoadingBox()
                state.request == null -> EmptyAdminMessage(state.errorMessage ?: "Select a request")
                else -> ReviewContent(state = state, vm = vm)
            }
        }
    }
}

@Composable
private fun ReviewContent(
    state: AdminReviewDetailUIState,
    vm: AdminReviewDetailViewModel
) {
    val request = state.request ?: return
    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(24.dp)
    ) {
        Surface(
            color = SakinaColors.White,
            shape = RoundedCornerShape(20.dp),
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(modifier = Modifier.padding(20.dp)) {
                Text(
                    text = request.mosqueName,
                    color = SakinaColors.PrimaryGreen,
                    fontSize = 24.sp,
                    fontWeight = FontWeight.Bold
                )
                Spacer(Modifier.height(8.dp))
                DetailLabel("ADDRESS")
                Text(request.mosqueAddress, color = SakinaColors.BodyText, fontSize = 14.sp)
                Spacer(Modifier.height(12.dp))
                DetailLabel("CONTACT")
                Text(request.contactPhone, color = SakinaColors.BodyText, fontSize = 14.sp)
                Spacer(Modifier.height(12.dp))
                DetailLabel("APPLICANT UID")
                Text(request.userId, color = SakinaColors.SecondaryText, fontSize = 12.sp)
                request.notes?.takeIf { it.isNotBlank() }?.let {
                    Spacer(Modifier.height(12.dp))
                    DetailLabel("NOTES")
                    Text(it, color = SakinaColors.BodyText, fontSize = 14.sp)
                }
            }
        }

        Spacer(Modifier.height(16.dp))
        OutlinedTextField(
            value = state.rejectionReason,
            onValueChange = { vm.onRejectionReasonChange(it) },
            label = { Text("Rejection reason") },
            modifier = Modifier
                .fillMaxWidth()
                .height(120.dp)
        )

        state.errorMessage?.let {
            Spacer(Modifier.height(12.dp))
            Text(it, color = SakinaColors.ErrorRed, fontSize = 13.sp, textAlign = TextAlign.Center)
        }

        Spacer(Modifier.height(24.dp))
        Button(
            onClick = { vm.approve() },
            enabled = state.canApprove(),
            colors = ButtonDefaults.buttonColors(
                containerColor = SakinaColors.PrimaryGreen,
                contentColor = SakinaColors.Background
            ),
            modifier = Modifier
                .fillMaxWidth()
                .height(52.dp)
        ) {
            if (state.isProcessing) {
                CircularProgressIndicator(
                    color = SakinaColors.Background,
                    modifier = Modifier.size(20.dp),
                    strokeWidth = 2.dp
                )
            } else {
                Text("Approve Imam", fontWeight = FontWeight.SemiBold)
            }
        }
        Spacer(Modifier.height(10.dp))
        OutlinedButton(
            onClick = { vm.reject() },
            enabled = state.canReject(),
            modifier = Modifier
                .fillMaxWidth()
                .height(52.dp)
        ) {
            Text("Reject request", color = SakinaColors.ErrorRed, fontWeight = FontWeight.SemiBold)
        }
    }
}

@Composable
private fun DetailLabel(text: String) {
    Text(
        text = text,
        color = SakinaColors.MutedText,
        fontSize = 11.sp,
        fontWeight = FontWeight.Bold
    )
}
