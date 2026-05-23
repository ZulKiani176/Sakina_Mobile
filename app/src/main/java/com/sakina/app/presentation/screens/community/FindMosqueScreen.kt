package com.sakina.app.presentation.screens.community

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
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Search
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import com.sakina.app.data.mosque.Mosque
import com.sakina.app.presentation.components.library.PremiumCard
import com.sakina.app.presentation.components.library.PremiumEmptyState
import com.sakina.app.presentation.components.library.SakinaTopBar

import androidx.compose.runtime.getValue
import androidx.compose.runtime.setValue
@Composable
fun FindMosqueScreen(
    onOpenDrawer: () -> Unit,
    onNavigateToDetail: (mosqueId: String) -> Unit,
    vm: FindMosqueViewModel = hiltViewModel()
) {
    val state = vm.uiState
    var selectedMosqueId by remember { mutableStateOf<String?>(null) }

    BoxWithConstraints(
        modifier = Modifier
            .fillMaxSize()
            .sakinaScreenBackground()
    ) {
        if (maxWidth < 600.dp) {
            FindMosquePhoneLayout(
                state = state,
                onOpenDrawer = onOpenDrawer,
                onSearchQueryChange = { vm.onSearchQueryChange(it) },
                onMosqueClick = onNavigateToDetail
            )
        } else {
            FindMosqueTabletLayout(
                state = state,
                selectedMosqueId = selectedMosqueId,
                onOpenDrawer = onOpenDrawer,
                onSearchQueryChange = { vm.onSearchQueryChange(it) },
                onMosqueClick = { mosqueId ->
                    selectedMosqueId = mosqueId
                },
                onFollowChanged = {
                    vm.refreshFollowedMosque()
                }
            )
        }
    }
}

@Composable
private fun FindMosquePhoneLayout(
    state: FindMosqueUIState,
    onOpenDrawer: () -> Unit,
    onSearchQueryChange: (String) -> Unit,
    onMosqueClick: (String) -> Unit
) {
    Column(modifier = Modifier.fillMaxSize()) {
        FindMosqueTopBar(onOpenDrawer = onOpenDrawer)
        FindMosqueSearchField(
            query = state.searchQuery,
            onQueryChange = onSearchQueryChange,
            horizontalPadding = 16.dp
        )
        FindMosqueListBody(
            state = state,
            selectedMosqueId = null,
            onMosqueClick = onMosqueClick,
            horizontalPadding = 16.dp
        )
    }
}

@Composable
private fun FindMosqueTabletLayout(
    state: FindMosqueUIState,
    selectedMosqueId: String?,
    onOpenDrawer: () -> Unit,
    onSearchQueryChange: (String) -> Unit,
    onMosqueClick: (String) -> Unit,
    onFollowChanged: () -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = 24.dp, vertical = 16.dp),
        horizontalArrangement = Arrangement.spacedBy(20.dp)
    ) {
        
        Column(
            modifier = Modifier
                .weight(0.4f)
                .fillMaxHeight()
        ) {
            FindMosqueTopBar(onOpenDrawer = onOpenDrawer, horizontalPadding = 0.dp)
            FindMosqueSearchField(
                query = state.searchQuery,
                onQueryChange = onSearchQueryChange,
                horizontalPadding = 0.dp
            )
            FindMosqueListBody(
                state = state,
                selectedMosqueId = selectedMosqueId,
                onMosqueClick = onMosqueClick,
                horizontalPadding = 0.dp
            )
        }

        
        Surface(
            color = SakinaColors.White,
            shape = RoundedCornerShape(20.dp),
            modifier = Modifier
                .weight(0.6f)
                .fillMaxHeight()
        ) {
            if (selectedMosqueId == null) {
                EmptyDetailPane()
            } else {
                InlineMosqueDetail(
                    mosqueId = selectedMosqueId,
                    onFollowChanged = onFollowChanged
                )
            }
        }
    }
}

@Composable
private fun FindMosqueTopBar(
    onOpenDrawer: () -> Unit,
    horizontalPadding: Dp = 16.dp
) {
    val outerPadding = if (horizontalPadding > 16.dp) horizontalPadding - 16.dp else 0.dp

    SakinaTopBar(
        title = "Community",
        onOpenDrawer = onOpenDrawer,
        modifier = Modifier
            .statusBarsPadding()
            .padding(horizontal = outerPadding)
    )
}

@Composable
private fun FindMosqueSearchField(
    query: String,
    onQueryChange: (String) -> Unit,
    horizontalPadding: Dp = 16.dp
) {
    OutlinedTextField(
        value = query,
        onValueChange = onQueryChange,
        placeholder = { Text("Search mosques") },
        leadingIcon = {
            Icon(Icons.Outlined.Search, contentDescription = "Search", tint = SakinaColors.SecondaryText)
        },
        singleLine = true,
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = horizontalPadding)
    )
}

@Composable
private fun FindMosqueListBody(
    state: FindMosqueUIState,
    selectedMosqueId: String?,
    onMosqueClick: (String) -> Unit,
    horizontalPadding: Dp
) {
    when {
        state.isLoading -> {
            Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                CircularProgressIndicator(color = SakinaColors.AccentGold)
            }
        }
        state.errorMessage != null -> {
            Box(
                modifier = Modifier.fillMaxSize().padding(24.dp),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = state.errorMessage,
                    color = SakinaColors.ErrorRed,
                    fontSize = 14.sp,
                    textAlign = TextAlign.Center
                )
            }
        }
        state.mosques.isEmpty() -> {
            EmptyMosques()
        }
        state.filteredMosques.isEmpty() -> {
            Box(
                modifier = Modifier.fillMaxSize().padding(24.dp),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = "No mosques match your search.",
                    color = SakinaColors.SecondaryText,
                    fontSize = 14.sp,
                    textAlign = TextAlign.Center
                )
            }
        }
        else -> {
            LazyColumn(
                contentPadding = PaddingValues(
                    start = horizontalPadding,
                    end = horizontalPadding,
                    top = 8.dp,
                    bottom = 24.dp
                ),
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
                items(state.filteredMosques, key = { it.mosqueId }) { mosque ->
                    MosqueCard(
                        mosque = mosque,
                        isSelected = selectedMosqueId == mosque.mosqueId,
                        isFollowing = state.followedMosqueId == mosque.mosqueId,
                        onClick = { onMosqueClick(mosque.mosqueId) }
                    )
                }
            }
        }
    }
}

@Composable
private fun MosqueCard(
    mosque: Mosque,
    isSelected: Boolean,
    isFollowing: Boolean,
    onClick: () -> Unit
) {
    PremiumCard(
        modifier = Modifier
            .fillMaxWidth()
            .semantics {
                val followers = "${mosque.followerCount} ${if (mosque.followerCount == 1) "follower" else "followers"}"
                contentDescription = "${if (isSelected) "Selected mosque. " else ""}${mosque.name}. ${mosque.address}. $followers. Tap to view mosque details."
            }
            .clickable(onClick = onClick)
    ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(
                    text = mosque.name,
                    color = SakinaColors.BodyText,
                    fontSize = 16.sp,
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier.weight(1f)
                )
                if (isFollowing) {
                    Surface(
                        color = SakinaColors.PrimaryGreen,
                        shape = RoundedCornerShape(8.dp)
                    ) {
                        Text(
                            text = "Following",
                            color = SakinaColors.AccentGold,
                            fontSize = 10.sp,
                            fontWeight = FontWeight.Bold,
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                        )
                    }
                }
            }
            Spacer(Modifier.height(4.dp))
            Text(
                text = mosque.address,
                color = SakinaColors.SecondaryText,
                fontSize = 13.sp
            )
            if (mosque.jummahTime.isNotBlank()) {
                Spacer(Modifier.height(6.dp))
                Text(
                    text = "Jummah: ${mosque.jummahTime}",
                    color = SakinaColors.WarningAmber,
                    fontSize = 12.sp,
                    fontWeight = FontWeight.SemiBold
                )
            }
            Spacer(Modifier.height(6.dp))
            Text(
                text = "${mosque.followerCount} ${if (mosque.followerCount == 1) "follower" else "followers"}",
                color = SakinaColors.MutedText,
                fontSize = 11.sp
            )
    }
}

@Composable
private fun EmptyMosques() {
    Box(
        modifier = Modifier.fillMaxSize().padding(24.dp),
        contentAlignment = Alignment.Center
    ) {
        PremiumEmptyState(
            title = "No mosques registered yet",
            message = "Your local community will appear here as verified mosques join Sakina."
        )
    }
}

@Composable
private fun EmptyDetailPane() {
    Box(
        modifier = Modifier.fillMaxSize().padding(32.dp),
        contentAlignment = Alignment.Center
    ) {
        PremiumEmptyState(
            title = "Select a mosque",
            message = "Tap a mosque to see its details, announcements, and follow status."
        )
    }
}

@Composable
private fun InlineMosqueDetail(
    mosqueId: String,
    onFollowChanged: () -> Unit
) {
    val vm: MosqueDetailViewModel = hiltViewModel(key = "inline-mosque-detail-$mosqueId")
    MosqueDetailScreen(
        mosqueId = mosqueId,
        onNavigateBack = {},
        showBackButton = false,
        onFollowChanged = onFollowChanged,
        vm = vm
    )
}
