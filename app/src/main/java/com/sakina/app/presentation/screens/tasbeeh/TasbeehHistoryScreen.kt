package com.sakina.app.presentation.screens.tasbeeh

import com.sakina.app.presentation.components.library.sakinaScreenBackground

import com.sakina.app.ui.theme.SakinaColors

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
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.ArrowBack
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.OutlinedButton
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
import com.google.firebase.Timestamp
import com.sakina.app.data.tasbeeh.DhikrType
import com.sakina.app.data.tasbeeh.TasbeehSession
import java.text.SimpleDateFormat
import java.util.Locale

@Composable
fun TasbeehHistoryScreen(
    onNavigateBack: () -> Unit,
    vm: TasbeehHistoryViewModel = hiltViewModel()
) {
    val state = vm.uiState

    BoxWithConstraints(
        modifier = Modifier
            .fillMaxSize()
            .sakinaScreenBackground()
            .statusBarsPadding(),
        contentAlignment = Alignment.TopCenter
    ) {
        val contentModifier = if (maxWidth < 600.dp) {
            Modifier.fillMaxSize()
        } else {
            Modifier
                .fillMaxSize()
                .widthIn(max = 720.dp)
        }

        Column(modifier = contentModifier) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 8.dp, vertical = 8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                IconButton(onClick = onNavigateBack) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Outlined.ArrowBack,
                        contentDescription = "Back",
                        tint = SakinaColors.PrimaryGreen
                    )
                }
                Text(
                    text = "Tasbeeh history",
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
                state.sessions.isEmpty() -> {
                    EmptyHistory(message = state.errorMessage)
                }
                else -> {
                    LazyColumn(
                        modifier = Modifier.fillMaxSize(),
                        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 8.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        state.errorMessage?.let { error ->
                            item {
                                Text(
                                    text = error,
                                    color = SakinaColors.ErrorRed,
                                    fontSize = 13.sp,
                                    modifier = Modifier.padding(8.dp)
                                )
                            }
                        }
                        items(state.sessions, key = { it.sessionId }) { session ->
                            HistoryCard(
                                session = session,
                                isDeleting = state.deletingSessionId == session.sessionId,
                                onDelete = { vm.deleteSession(session.sessionId) }
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun EmptyHistory(message: String?) {
    Box(
        modifier = Modifier
            .fillMaxSize()
            .padding(24.dp),
        contentAlignment = Alignment.Center
    ) {
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Text(
                text = "No sessions yet",
                color = SakinaColors.PrimaryGreen,
                fontSize = 24.sp,
                fontWeight = FontWeight.Bold
            )
            Spacer(Modifier.height(8.dp))
            Text(
                text = message ?: "Complete a tasbeeh target to save your first session.",
                color = SakinaColors.SecondaryText,
                fontSize = 14.sp,
                textAlign = TextAlign.Center
            )
        }
    }
}

@Composable
private fun HistoryCard(
    session: TasbeehSession,
    isDeleting: Boolean,
    onDelete: () -> Unit
) {
    Surface(
        color = SakinaColors.White,
        shape = RoundedCornerShape(16.dp),
        modifier = Modifier.fillMaxWidth()
    ) {
        Row(
            modifier = Modifier.padding(16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = session.displayLabel(),
                    color = SakinaColors.BodyText,
                    fontSize = 16.sp,
                    fontWeight = FontWeight.Bold
                )
                Spacer(Modifier.height(4.dp))
                Text(
                    text = "${session.count} / ${session.targetCount} completed",
                    color = SakinaColors.PrimaryGreen,
                    fontSize = 13.sp,
                    fontWeight = FontWeight.SemiBold
                )
                Spacer(Modifier.height(4.dp))
                Text(
                    text = session.completedAt.formatDateTime(),
                    color = SakinaColors.SecondaryText,
                    fontSize = 12.sp
                )
            }
            OutlinedButton(
                onClick = onDelete,
                enabled = !isDeleting
            ) {
                Text(
                    text = if (isDeleting) "Deleting" else "Delete",
                    color = SakinaColors.ErrorRed,
                    fontSize = 12.sp
                )
            }
        }
    }
}

private fun TasbeehSession.displayLabel(): String {
    return when (dhikrType) {
        DhikrType.SUBHANALLAH -> "SubhanAllah"
        DhikrType.ALHAMDULILLAH -> "Alhamdulillah"
        DhikrType.ALLAHU_AKBAR -> "Allahu Akbar"
        DhikrType.CUSTOM -> customLabel ?: "Custom dhikr"
    }
}

private fun Timestamp?.formatDateTime(): String {
    if (this == null) return "Completion time unavailable"
    val formatter = SimpleDateFormat("dd MMM yyyy, HH:mm", Locale.UK)
    return formatter.format(toDate())
}
