package com.sakina.app.presentation.screens.admin

import com.sakina.app.presentation.components.library.sakinaScreenBackground

import com.sakina.app.ui.theme.SakinaColors

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel

import androidx.compose.runtime.getValue
import androidx.compose.runtime.setValue
@Composable
fun AdminPendingQueueScreen(
    onOpenDrawer: () -> Unit,
    onNavigateToReview: (requestId: String) -> Unit,
    vm: AdminPendingQueueViewModel = hiltViewModel()
) {
    val state = vm.uiState
    var selectedRequestId by remember { mutableStateOf<String?>(null) }

    BoxWithConstraints(
        modifier = Modifier
            .fillMaxSize()
            .sakinaScreenBackground()
    ) {
        if (maxWidth < 600.dp) {
            AdminPendingQueuePhoneLayout(
                state = state,
                onOpenDrawer = onOpenDrawer,
                onRequestClick = onNavigateToReview
            )
        } else {
            AdminPendingQueueTabletLayout(
                state = state,
                selectedRequestId = selectedRequestId,
                onOpenDrawer = onOpenDrawer,
                onRequestClick = { selectedRequestId = it },
                onCompleted = { selectedRequestId = null }
            )
        }
    }
}

@Composable
private fun AdminPendingQueuePhoneLayout(
    state: AdminPendingQueueUIState,
    onOpenDrawer: () -> Unit,
    onRequestClick: (String) -> Unit
) {
    Column(modifier = Modifier.fillMaxSize()) {
        AdminTopBar(title = "Pending queue", onOpenDrawer = onOpenDrawer)
        PendingQueueBody(
            state = state,
            selectedRequestId = null,
            onRequestClick = onRequestClick,
            horizontalPadding = 16.dp
        )
    }
}

@Composable
private fun AdminPendingQueueTabletLayout(
    state: AdminPendingQueueUIState,
    selectedRequestId: String?,
    onOpenDrawer: () -> Unit,
    onRequestClick: (String) -> Unit,
    onCompleted: () -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = 24.dp, vertical = 16.dp),
        horizontalArrangement = Arrangement.spacedBy(20.dp)
    ) {
        Column(
            modifier = Modifier
                .weight(0.35f)
                .fillMaxHeight()
        ) {
            AdminTopBar(title = "Pending queue", onOpenDrawer = onOpenDrawer)
            PendingQueueBody(
                state = state,
                selectedRequestId = selectedRequestId,
                onRequestClick = onRequestClick,
                horizontalPadding = 0.dp
            )
        }

        Surface(
            color = SakinaColors.White,
            shape = RoundedCornerShape(20.dp),
            modifier = Modifier
                .weight(0.65f)
                .fillMaxHeight()
        ) {
            if (selectedRequestId == null) {
                EmptyReviewPane()
            } else {
                val vm: AdminReviewDetailViewModel = hiltViewModel(key = "admin-review-$selectedRequestId")
                AdminReviewDetailScreen(
                    requestId = selectedRequestId,
                    showBackButton = false,
                    onNavigateBack = { onCompleted() },
                    onCompleted = onCompleted,
                    vm = vm
                )
            }
        }
    }
}

@Composable
private fun PendingQueueBody(
    state: AdminPendingQueueUIState,
    selectedRequestId: String?,
    onRequestClick: (String) -> Unit,
    horizontalPadding: androidx.compose.ui.unit.Dp
) {
    when {
        state.isLoading -> {
            Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                CircularProgressIndicator(color = SakinaColors.AccentGold)
            }
        }
        state.errorMessage != null -> {
            Text(
                text = state.errorMessage,
                color = SakinaColors.ErrorRed,
                fontSize = 13.sp,
                modifier = Modifier.padding(24.dp)
            )
        }
        state.requests.isEmpty() -> EmptyAdminMessage("No pending Imam requests")
        else -> {
            LazyColumn(
                contentPadding = PaddingValues(bottom = 24.dp),
                modifier = Modifier.fillMaxSize()
            ) {
                items(state.requests, key = { it.requestId }) { request ->
                    RequestSummaryCard(
                        request = request,
                        horizontalPadding = horizontalPadding,
                        selected = selectedRequestId == request.requestId,
                        onClick = { onRequestClick(request.requestId) }
                    )
                }
            }
        }
    }
}

@Composable
private fun EmptyReviewPane() {
    Box(
        modifier = Modifier.fillMaxSize().padding(32.dp),
        contentAlignment = Alignment.Center
    ) {
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Text(
                text = "Select a request",
                color = SakinaColors.PrimaryGreen,
                fontSize = 22.sp,
                fontWeight = FontWeight.Bold,
                textAlign = TextAlign.Center
            )
            Text(
                text = "Review details will appear here.",
                color = SakinaColors.SecondaryText,
                fontSize = 14.sp,
                textAlign = TextAlign.Center
            )
        }
    }
}
