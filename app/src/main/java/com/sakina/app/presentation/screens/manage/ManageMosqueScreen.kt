package com.sakina.app.presentation.screens.manage

import com.sakina.app.presentation.components.library.sakinaScreenBackground

import com.sakina.app.ui.theme.SakinaColors

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.FlowRow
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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Add
import androidx.compose.material.icons.outlined.Menu
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import com.sakina.app.data.mosque.Announcement

@Composable
fun ManageMosqueScreen(
    onOpenDrawer: () -> Unit,
    onCreateAnnouncement: (mosqueId: String) -> Unit,
    onEditAnnouncement: (mosqueId: String, announcementId: String) -> Unit,
    vm: ManageMosqueViewModel = hiltViewModel()
) {
    val state = vm.uiState

    BoxWithConstraints(
        modifier = Modifier
            .fillMaxSize()
            .sakinaScreenBackground()
    ) {
        if (maxWidth < 600.dp) {
            ManageMosquePhoneLayout(
                state = state,
                onOpenDrawer = onOpenDrawer,
                onSelectMosque = { vm.selectMosque(it) },
                onChange = vm::onChange,
                onSave = { vm.saveMosque() },
                onCreateAnnouncement = onCreateAnnouncement,
                onEditAnnouncement = onEditAnnouncement
            )
        } else {
            ManageMosqueTabletLayout(
                state = state,
                onOpenDrawer = onOpenDrawer,
                onSelectMosque = { vm.selectMosque(it) },
                onChange = vm::onChange,
                onSave = { vm.saveMosque() },
                onCreateAnnouncement = onCreateAnnouncement,
                onEditAnnouncement = onEditAnnouncement
            )
        }
    }
}

@Composable
private fun ManageMosquePhoneLayout(
    state: ManageMosqueUIState,
    onOpenDrawer: () -> Unit,
    onSelectMosque: (String) -> Unit,
    onChange: (String?, String?, String?, String?) -> Unit,
    onSave: () -> Unit,
    onCreateAnnouncement: (String) -> Unit,
    onEditAnnouncement: (String, String) -> Unit
) {
    Column(modifier = Modifier.fillMaxSize()) {
        ManageTopBar(onOpenDrawer = onOpenDrawer)
        if (state.isLoading) {
            LoadingBox()
        } else if (!state.hasMosque) {
            NoAssignedMosqueMessage()
        } else {
            LazyColumn(contentPadding = PaddingValues(bottom = 24.dp)) {
                item {
                    MosqueForm(
                        state = state,
                        onSelectMosque = onSelectMosque,
                        onChange = onChange,
                        onSave = onSave,
                        modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp)
                    )
                }
                item {
                    AnnouncementsHeader(
                        state = state,
                        onCreateAnnouncement = onCreateAnnouncement,
                        modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp)
                    )
                }
                announcementItems(
                    state = state,
                    onEditAnnouncement = onEditAnnouncement,
                    horizontalPadding = 16.dp
                )
            }
        }
    }
}

@Composable
private fun ManageMosqueTabletLayout(
    state: ManageMosqueUIState,
    onOpenDrawer: () -> Unit,
    onSelectMosque: (String) -> Unit,
    onChange: (String?, String?, String?, String?) -> Unit,
    onSave: () -> Unit,
    onCreateAnnouncement: (String) -> Unit,
    onEditAnnouncement: (String, String) -> Unit
) {
    Column(modifier = Modifier.fillMaxSize()) {
        ManageTopBar(onOpenDrawer = onOpenDrawer)
        if (state.isLoading) {
            LoadingBox()
        } else if (!state.hasMosque) {
            NoAssignedMosqueMessage()
        } else {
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
                        .verticalScroll(rememberScrollState())
                ) {
                    MosqueForm(
                        state = state,
                        onSelectMosque = onSelectMosque,
                        onChange = onChange,
                        onSave = onSave
                    )
                }
                Column(
                    modifier = Modifier
                        .weight(0.6f)
                        .fillMaxHeight()
                ) {
                    AnnouncementsHeader(
                        state = state,
                        onCreateAnnouncement = onCreateAnnouncement,
                        modifier = Modifier.padding(bottom = 8.dp)
                    )
                    LazyColumn(contentPadding = PaddingValues(bottom = 24.dp)) {
                        announcementItems(
                            state = state,
                            onEditAnnouncement = onEditAnnouncement,
                            horizontalPadding = 0.dp
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun ManageTopBar(onOpenDrawer: () -> Unit) {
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
            text = "Manage",
            color = SakinaColors.PrimaryGreen,
            fontSize = 22.sp,
            fontWeight = FontWeight.Bold
        )
    }
}

@Composable
private fun MosqueForm(
    state: ManageMosqueUIState,
    onSelectMosque: (String) -> Unit,
    onChange: (String?, String?, String?, String?) -> Unit,
    onSave: () -> Unit,
    modifier: Modifier = Modifier
) {
    Surface(
        color = SakinaColors.White,
        shape = RoundedCornerShape(20.dp),
        modifier = modifier.fillMaxWidth()
    ) {
        Column(modifier = Modifier.padding(20.dp)) {
            DetailHeading("ASSIGNED MOSQUE")
            Spacer(Modifier.height(8.dp))
            AssignedMosqueSelector(
                state = state,
                onSelectMosque = onSelectMosque
            )
            Spacer(Modifier.height(18.dp))
            DetailHeading("MOSQUE PROFILE")
            Spacer(Modifier.height(12.dp))
            OutlinedTextField(
                value = state.name,
                onValueChange = { onChange(it, null, null, null) },
                label = { Text("Mosque name") },
                singleLine = true,
                modifier = Modifier.fillMaxWidth()
            )
            Spacer(Modifier.height(12.dp))
            OutlinedTextField(
                value = state.address,
                onValueChange = { onChange(null, it, null, null) },
                label = { Text("Address") },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(96.dp)
            )
            Spacer(Modifier.height(12.dp))
            OutlinedTextField(
                value = state.jummahTime,
                onValueChange = { onChange(null, null, it, null) },
                label = { Text("Jummah time") },
                singleLine = true,
                modifier = Modifier.fillMaxWidth()
            )
            Spacer(Modifier.height(12.dp))
            OutlinedTextField(
                value = state.description,
                onValueChange = { onChange(null, null, null, it) },
                label = { Text("Description") },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(140.dp)
            )

            state.statusMessage?.let {
                Spacer(Modifier.height(12.dp))
                Text(it, color = SakinaColors.SuccessGreen, fontSize = 13.sp)
            }
            state.errorMessage?.let {
                Spacer(Modifier.height(12.dp))
                Text(it, color = SakinaColors.ErrorRed, fontSize = 13.sp)
            }

            Spacer(Modifier.height(20.dp))
            Button(
                onClick = onSave,
                enabled = state.isValid(),
                colors = ButtonDefaults.buttonColors(
                    containerColor = SakinaColors.PrimaryGreen,
                    contentColor = SakinaColors.Background
                ),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(52.dp)
            ) {
                if (state.isSaving) {
                    CircularProgressIndicator(
                        color = SakinaColors.Background,
                        modifier = Modifier.size(20.dp),
                        strokeWidth = 2.dp
                    )
                } else {
                    Text(
                        text = "Save mosque profile",
                        fontWeight = FontWeight.SemiBold
                    )
                }
            }
        }
    }
}

@Composable
private fun AssignedMosqueSelector(
    state: ManageMosqueUIState,
    onSelectMosque: (String) -> Unit
) {
    FlowRow(
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        state.assignedMosques.forEach { mosque ->
            val selected = mosque.mosqueId == state.mosqueId
            FilterChip(
                selected = selected,
                onClick = { onSelectMosque(mosque.mosqueId) },
                label = {
                    Text(
                        text = mosque.name,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                },
                colors = FilterChipDefaults.filterChipColors(
                    selectedContainerColor = SakinaColors.PrimaryGreen,
                    selectedLabelColor = SakinaColors.Background
                )
            )
        }
    }
}

@Composable
private fun DetailHeading(text: String) {
    Text(
        text = text,
        color = SakinaColors.MutedText,
        fontSize = 11.sp,
        fontWeight = FontWeight.Bold
    )
}

@Composable
private fun AnnouncementsHeader(
    state: ManageMosqueUIState,
    onCreateAnnouncement: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    Row(
        modifier = modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            text = "ANNOUNCEMENTS",
            color = SakinaColors.MutedText,
            fontSize = 11.sp,
            fontWeight = FontWeight.Bold,
            modifier = Modifier.weight(1f)
        )
        IconButton(
            onClick = { state.mosqueId?.let(onCreateAnnouncement) },
            enabled = state.mosqueId != null
        ) {
            Icon(Icons.Outlined.Add, contentDescription = "New announcement", tint = SakinaColors.PrimaryGreen)
        }
    }
}

private fun androidx.compose.foundation.lazy.LazyListScope.announcementItems(
    state: ManageMosqueUIState,
    onEditAnnouncement: (String, String) -> Unit,
    horizontalPadding: androidx.compose.ui.unit.Dp
) {
    val mosqueId = state.mosqueId
    if (!state.hasMosque) {
        item { EmptyAnnouncementMessage("No assigned mosque selected.", horizontalPadding) }
    } else if (state.announcements.isEmpty()) {
        item { EmptyAnnouncementMessage("No announcements yet", horizontalPadding) }
    } else {
        items(state.announcements, key = { it.announcementId }) { announcement ->
            AnnouncementManageCard(
                announcement = announcement,
                horizontalPadding = horizontalPadding,
                onClick = {
                    if (mosqueId != null) {
                        onEditAnnouncement(mosqueId, announcement.announcementId)
                    }
                }
            )
        }
    }
}

@Composable
private fun NoAssignedMosqueMessage() {
    Box(
        modifier = Modifier.fillMaxSize().padding(24.dp),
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
                    text = "No mosque assigned",
                    color = SakinaColors.PrimaryGreen,
                    fontSize = 24.sp,
                    fontWeight = FontWeight.Bold,
                    textAlign = TextAlign.Center
                )
                Spacer(Modifier.height(8.dp))
                Text(
                    text = "An admin needs to approve your Imam application before this tab can manage a mosque.",
                    color = SakinaColors.SecondaryText,
                    fontSize = 14.sp,
                    textAlign = TextAlign.Center
                )
            }
        }
    }
}

@Composable
private fun AnnouncementManageCard(
    announcement: Announcement,
    horizontalPadding: androidx.compose.ui.unit.Dp,
    onClick: () -> Unit
) {
    Surface(
        color = SakinaColors.White,
        shape = RoundedCornerShape(16.dp),
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = horizontalPadding, vertical = 4.dp)
            .clickable(onClick = onClick)
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            if (announcement.pinned) {
                Text("PINNED", color = SakinaColors.AccentGold, fontSize = 10.sp, fontWeight = FontWeight.Bold)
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
            Spacer(Modifier.height(8.dp))
            Text("Tap to edit", color = SakinaColors.MutedText, fontSize = 11.sp)
        }
    }
}

@Composable
private fun EmptyAnnouncementMessage(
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
            textAlign = TextAlign.Center,
            modifier = Modifier.padding(20.dp)
        )
    }
}

@Composable
private fun LoadingBox() {
    Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
        CircularProgressIndicator(color = SakinaColors.AccentGold)
    }
}
