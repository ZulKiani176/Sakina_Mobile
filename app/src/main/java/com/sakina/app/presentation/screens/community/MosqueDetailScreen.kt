package com.sakina.app.presentation.screens.community

import com.sakina.app.presentation.components.library.sakinaScreenBackground

import com.sakina.app.ui.theme.SakinaColors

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
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.ArrowBack
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import com.sakina.app.data.mosque.Announcement
import com.sakina.app.data.mosque.Mosque

@Composable
fun MosqueDetailScreen(
    onNavigateBack: () -> Unit,
    mosqueId: String? = null,
    showBackButton: Boolean = true,
    onFollowChanged: () -> Unit = {},
    vm: MosqueDetailViewModel = hiltViewModel()
) {
    val state = vm.uiState

    LaunchedEffect(mosqueId) {
        if (mosqueId != null) {
            vm.loadForInline(mosqueId)
        }
    }

    BoxWithConstraints(
        modifier = Modifier
            .fillMaxSize()
            .sakinaScreenBackground()
    ) {
        if (maxWidth < 600.dp) {
            MosqueDetailPhoneLayout(
                state = state,
                showBackButton = showBackButton,
                onNavigateBack = onNavigateBack,
                onToggleFollow = {
                    vm.toggleFollow()
                    onFollowChanged()
                }
            )
        } else {
            MosqueDetailTabletLayout(
                state = state,
                showBackButton = showBackButton,
                onNavigateBack = onNavigateBack,
                onToggleFollow = {
                    vm.toggleFollow()
                    onFollowChanged()
                }
            )
        }
    }
}

@Composable
private fun MosqueDetailPhoneLayout(
    state: MosqueDetailUIState,
    showBackButton: Boolean,
    onNavigateBack: () -> Unit,
    onToggleFollow: () -> Unit
) {
    Column(modifier = Modifier.fillMaxSize()) {
        MosqueDetailTopBar(
            mosqueName = state.mosque?.name,
            showBackButton = showBackButton,
            onNavigateBack = onNavigateBack
        )

        when {
            state.isLoading -> {
                Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                    CircularProgressIndicator(color = SakinaColors.AccentGold)
                }
            }
            state.errorMessage != null && state.mosque == null -> {
                ErrorState(message = state.errorMessage)
            }
            state.mosque != null -> {
                LazyColumn(
                    modifier = Modifier.fillMaxSize(),
                    contentPadding = PaddingValues(bottom = 24.dp)
                ) {
                    item { MosqueHeader(state = state, onToggleFollow = onToggleFollow) }
                    item { AnnouncementsHeader(horizontalPadding = 16.dp) }
                    announcementItems(announcements = state.announcements, horizontalPadding = 16.dp)
                }
            }
        }
    }
}

@Composable
private fun MosqueDetailTabletLayout(
    state: MosqueDetailUIState,
    showBackButton: Boolean,
    onNavigateBack: () -> Unit,
    onToggleFollow: () -> Unit
) {
    Column(modifier = Modifier.fillMaxSize()) {
        MosqueDetailTopBar(
            mosqueName = state.mosque?.name,
            showBackButton = showBackButton,
            onNavigateBack = onNavigateBack
        )

        when {
            state.isLoading -> {
                Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                    CircularProgressIndicator(color = SakinaColors.AccentGold)
                }
            }
            state.errorMessage != null && state.mosque == null -> {
                ErrorState(message = state.errorMessage)
            }
            state.mosque != null -> {
                Row(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(horizontal = 24.dp, vertical = 8.dp),
                    horizontalArrangement = Arrangement.spacedBy(20.dp)
                ) {
                    Column(
                        modifier = Modifier
                            .weight(0.4f)
                            .fillMaxHeight()
                    ) {
                        MosqueHeader(
                            state = state,
                            onToggleFollow = onToggleFollow,
                            horizontalPadding = 0.dp
                        )
                    }

                    Column(
                        modifier = Modifier
                            .weight(0.6f)
                            .fillMaxHeight()
                    ) {
                        AnnouncementsHeader(horizontalPadding = 0.dp)
                        LazyColumn(
                            modifier = Modifier.fillMaxSize(),
                            contentPadding = PaddingValues(bottom = 24.dp)
                        ) {
                            announcementItems(
                                announcements = state.announcements,
                                horizontalPadding = 0.dp
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun MosqueDetailTopBar(
    mosqueName: String?,
    showBackButton: Boolean,
    onNavigateBack: () -> Unit
) {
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
            text = mosqueName ?: "Mosque",
            color = SakinaColors.PrimaryGreen,
            fontSize = 18.sp,
            fontWeight = FontWeight.SemiBold
        )
    }
}

@Composable
private fun MosqueHeader(
    state: MosqueDetailUIState,
    onToggleFollow: () -> Unit,
    horizontalPadding: Dp = 16.dp
) {
    val mosque = state.mosque ?: return
    Surface(
        color = SakinaColors.White,
        shape = RoundedCornerShape(20.dp),
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = horizontalPadding, vertical = 8.dp)
    ) {
        Column(modifier = Modifier.padding(20.dp)) {
            Text(
                text = mosque.name,
                color = SakinaColors.PrimaryGreen,
                fontSize = 22.sp,
                fontWeight = FontWeight.Bold
            )
            Spacer(Modifier.height(4.dp))
            Text(
                text = mosque.address,
                color = SakinaColors.SecondaryText,
                fontSize = 13.sp
            )

            if (mosque.jummahTime.isNotBlank()) {
                Spacer(Modifier.height(12.dp))
                Text(
                    text = "JUMMAH",
                    color = SakinaColors.MutedText,
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Bold
                )
                Text(
                    text = mosque.jummahTime,
                    color = SakinaColors.BodyText,
                    fontSize = 16.sp,
                    fontWeight = FontWeight.SemiBold
                )
            }

            mosque.description?.takeIf { it.isNotBlank() }?.let { desc ->
                Spacer(Modifier.height(12.dp))
                Text(
                    text = "ABOUT",
                    color = SakinaColors.MutedText,
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Bold
                )
                Spacer(Modifier.height(4.dp))
                Text(
                    text = desc,
                    color = SakinaColors.BodyText,
                    fontSize = 13.sp
                )
            }

            Spacer(Modifier.height(12.dp))
            Text(
                text = "${mosque.followerCount} ${if (mosque.followerCount == 1) "follower" else "followers"}",
                color = SakinaColors.MutedText,
                fontSize = 12.sp
            )

            Spacer(Modifier.height(16.dp))
            FollowButton(
                isFollowing = state.isFollowing,
                isProcessing = state.isFollowProcessing,
                onClick = onToggleFollow
            )

            state.statusMessage?.let { msg ->
                Spacer(Modifier.height(8.dp))
                Text(text = msg, color = SakinaColors.SuccessGreen, fontSize = 12.sp)
            }
            state.errorMessage?.let { err ->
                Spacer(Modifier.height(8.dp))
                Text(text = err, color = SakinaColors.ErrorRed, fontSize = 12.sp)
            }
        }
    }
}

@Composable
private fun FollowButton(
    isFollowing: Boolean,
    isProcessing: Boolean,
    onClick: () -> Unit
) {
    if (isFollowing) {
        OutlinedButton(
            onClick = onClick,
            enabled = !isProcessing,
            modifier = Modifier
                .fillMaxWidth()
                .height(48.dp)
        ) {
            if (isProcessing) {
                CircularProgressIndicator(
                    color = SakinaColors.PrimaryGreen,
                    modifier = Modifier.size(18.dp),
                    strokeWidth = 2.dp
                )
            } else {
                Text(
                    text = "Unfollow",
                    color = SakinaColors.PrimaryGreen,
                    fontSize = 14.sp,
                    fontWeight = FontWeight.SemiBold
                )
            }
        }
    } else {
        Button(
            onClick = onClick,
            enabled = !isProcessing,
            colors = ButtonDefaults.buttonColors(
                containerColor = SakinaColors.PrimaryGreen,
                contentColor = SakinaColors.Background
            ),
            modifier = Modifier
                .fillMaxWidth()
                .height(48.dp)
        ) {
            if (isProcessing) {
                CircularProgressIndicator(
                    color = SakinaColors.Background,
                    modifier = Modifier.size(18.dp),
                    strokeWidth = 2.dp
                )
            } else {
                Text(
                    text = "Follow",
                    fontSize = 14.sp,
                    fontWeight = FontWeight.SemiBold
                )
            }
        }
    }
}

@Composable
private fun AnnouncementsHeader(horizontalPadding: Dp) {
    Text(
        text = "ANNOUNCEMENTS",
        color = SakinaColors.MutedText,
        fontSize = 11.sp,
        fontWeight = FontWeight.Bold,
        modifier = Modifier.padding(start = horizontalPadding, top = 16.dp, bottom = 8.dp)
    )
}

private fun androidx.compose.foundation.lazy.LazyListScope.announcementItems(
    announcements: List<Announcement>,
    horizontalPadding: Dp
) {
    if (announcements.isEmpty()) {
        item {
            Surface(
                color = SakinaColors.White,
                shape = RoundedCornerShape(16.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = horizontalPadding)
            ) {
                Text(
                    text = "No announcements yet",
                    color = SakinaColors.SecondaryText,
                    fontSize = 13.sp,
                    modifier = Modifier.padding(20.dp)
                )
            }
        }
    } else {
        items(announcements, key = { it.announcementId }) { ann ->
            AnnouncementCard(announcement = ann, horizontalPadding = horizontalPadding)
        }
    }
}

@Composable
private fun AnnouncementCard(
    announcement: Announcement,
    horizontalPadding: Dp
) {
    Surface(
        color = SakinaColors.White,
        shape = RoundedCornerShape(16.dp),
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = horizontalPadding, vertical = 4.dp)
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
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
                fontSize = 13.sp
            )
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
