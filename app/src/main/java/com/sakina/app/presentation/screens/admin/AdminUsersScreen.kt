@file:Suppress("UNUSED_VALUE")

package com.sakina.app.presentation.screens.admin

import com.sakina.app.presentation.components.library.sakinaScreenBackground

import com.sakina.app.ui.theme.SakinaColors

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import com.sakina.app.data.mosque.Mosque
import com.sakina.app.data.user.User
import com.sakina.app.data.user.UserRole

import androidx.compose.runtime.getValue
import androidx.compose.runtime.setValue
@Composable
fun AdminUsersScreen(
    onOpenDrawer: () -> Unit,
    vm: AdminUsersViewModel = hiltViewModel()
) {
    val state = vm.uiState
    var pendingDelete by remember { mutableStateOf<User?>(null) }
    var pendingSuspension by remember { mutableStateOf<Pair<User, Boolean>?>(null) }
    var pendingMosqueDelete by remember { mutableStateOf<Mosque?>(null) }

    pendingDelete?.let { user ->
        AlertDialog(
            onDismissRequest = { pendingDelete = null },
            title = { Text("Delete user profile?") },
            text = {
                Text(
                    "This removes ${user.displayName.ifBlank { user.email }} from Sakina's user database. Firebase Auth deletion still requires server-side admin tooling."
                )
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        vm.deleteProfile(user.uid)
                        pendingDelete = null
                    }
                ) {
                    Text("Delete", color = SakinaColors.ErrorRed)
                }
            },
            dismissButton = {
                TextButton(onClick = { pendingDelete = null }) {
                    Text("Cancel")
                }
            }
        )
    }

    pendingSuspension?.let { (user, suspended) ->
        AlertDialog(
            onDismissRequest = { pendingSuspension = null },
            title = { Text(if (suspended) "Suspend user?" else "Reactivate user?") },
            text = {
                Text(
                    if (suspended) {
                        "${user.displayName.ifBlank { user.email }} will be blocked from using protected app features."
                    } else {
                        "${user.displayName.ifBlank { user.email }} will regain access to protected app features."
                    }
                )
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        vm.setSuspended(user.uid, suspended)
                        pendingSuspension = null
                    }
                ) {
                    Text(if (suspended) "Suspend" else "Reactivate")
                }
            },
            dismissButton = {
                TextButton(onClick = { pendingSuspension = null }) {
                    Text("Cancel")
                }
            }
        )
    }

    pendingMosqueDelete?.let { mosque ->
        AlertDialog(
            onDismissRequest = { pendingMosqueDelete = null },
            title = { Text("Delete mosque?") },
            text = {
                Text(
                    "This deletes ${mosque.name}, removes its announcements, clears followers, and changes the owning Imam back to Member."
                )
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        vm.deleteMosque(mosque)
                        pendingMosqueDelete = null
                    }
                ) {
                    Text("Delete mosque", color = SakinaColors.ErrorRed)
                }
            },
            dismissButton = {
                TextButton(onClick = { pendingMosqueDelete = null }) {
                    Text("Cancel")
                }
            }
        )
    }

    BoxWithConstraints(
        modifier = Modifier
            .fillMaxSize()
            .sakinaScreenBackground()
    ) {
        val isCompact = maxWidth < 600.dp
        Column(
            modifier = Modifier
                .fillMaxSize()
                .then(if (isCompact) Modifier else Modifier.widthIn(max = 900.dp))
        ) {
            AdminTopBar(title = "Admin controls", onOpenDrawer = onOpenDrawer)

            state.statusMessage?.let {
                Text(
                    text = it,
                    color = SakinaColors.SuccessGreen,
                    fontSize = 13.sp,
                    modifier = Modifier.padding(horizontal = 24.dp, vertical = 4.dp)
                )
            }

            state.mosqueErrorMessage?.let {
                Text(
                    text = it,
                    color = SakinaColors.ErrorRed,
                    fontSize = 13.sp,
                    modifier = Modifier.padding(horizontal = 24.dp, vertical = 4.dp)
                )
            }

            when {
                state.isLoading && state.isMosquesLoading -> LoadingBox()
                state.errorMessage != null -> {
                    Text(
                        text = state.errorMessage,
                        color = SakinaColors.ErrorRed,
                        fontSize = 13.sp,
                        modifier = Modifier.padding(24.dp)
                    )
                }
                else -> {
                    LazyColumn(
                        contentPadding = PaddingValues(
                            start = if (isCompact) 16.dp else 32.dp,
                            end = if (isCompact) 16.dp else 32.dp,
                            bottom = 24.dp
                        ),
                        verticalArrangement = Arrangement.spacedBy(8.dp),
                        modifier = Modifier.fillMaxSize()
                    ) {
                        item {
                            AdminSectionTitle(
                                title = "Users",
                                subtitle = "Manage roles, suspensions and user profiles"
                            )
                        }
                        if (state.users.isEmpty()) {
                            item { EmptyAdminMessage("No users found") }
                        } else {
                            items(state.users, key = { it.uid }) { user ->
                                UserRoleCard(
                                    user = user,
                                    isCurrentUser = user.uid == state.currentUid,
                                    updating = state.updatingUid == user.uid,
                                    onRoleClick = { role -> vm.updateRole(user.uid, role) },
                                    onSuspensionClick = { suspended -> pendingSuspension = user to suspended },
                                    onDeleteClick = { pendingDelete = user }
                                )
                            }
                        }

                        item {
                            Spacer(Modifier.height(16.dp))
                            AdminSectionTitle(
                                title = "Mosques",
                                subtitle = "Delete test mosques and return their Imam account to Member"
                            )
                        }
                        when {
                            state.isMosquesLoading -> item { LoadingBox() }
                            state.mosques.isEmpty() -> item { EmptyAdminMessage("No mosques found") }
                            else -> {
                                items(state.mosques, key = { it.mosqueId }) { mosque ->
                                    MosqueAdminCard(
                                        mosque = mosque,
                                        deleting = state.deletingMosqueId == mosque.mosqueId,
                                        onDeleteClick = { pendingMosqueDelete = mosque }
                                    )
                                }
                            }
                        }
                    }
                }
                }
        }
    }
}

@Composable
private fun AdminSectionTitle(
    title: String,
    subtitle: String
) {
    Column(modifier = Modifier.padding(top = 8.dp, bottom = 4.dp)) {
        Text(
            text = title.uppercase(),
            color = SakinaColors.MutedText,
            fontSize = 11.sp,
            fontWeight = FontWeight.Bold
        )
        Text(
            text = subtitle,
            color = SakinaColors.SecondaryText,
            fontSize = 12.sp
        )
    }
}

@Composable
private fun UserRoleCard(
    user: User,
    isCurrentUser: Boolean,
    updating: Boolean,
    onRoleClick: (UserRole) -> Unit,
    onSuspensionClick: (Boolean) -> Unit,
    onDeleteClick: () -> Unit
) {
    Surface(
        color = SakinaColors.White,
        shape = RoundedCornerShape(16.dp),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = user.displayName.ifBlank { "Unnamed user" },
                        color = SakinaColors.BodyText,
                        fontSize = 16.sp,
                        fontWeight = FontWeight.Bold,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Text(
                        text = if (user.suspended) "${user.email} - Suspended" else user.email,
                        color = if (user.suspended) SakinaColors.ErrorRed else SakinaColors.SecondaryText,
                        fontSize = 12.sp,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
                if (updating) {
                    CircularProgressIndicator(
                        color = SakinaColors.AccentGold,
                        strokeWidth = 2.dp
                    )
                }
            }

            Spacer(Modifier.height(12.dp))

            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                listOf(UserRole.MEMBER, UserRole.ADMIN).forEach { role ->
                    val selected = user.role == role
                    FilterChip(
                        selected = selected,
                        enabled = !updating && !(isCurrentUser && role != UserRole.ADMIN),
                        onClick = { onRoleClick(role) },
                        label = { Text(role.name.replace('_', ' '), fontSize = 11.sp) },
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = SakinaColors.PrimaryGreen,
                            selectedLabelColor = SakinaColors.Background
                        ),
                        border = FilterChipDefaults.filterChipBorder(
                            enabled = true,
                            selected = selected,
                            borderColor = SakinaColors.MutedText,
                            selectedBorderColor = SakinaColors.PrimaryGreen
                        )
                    )
                }
            }

            if (user.role == UserRole.PENDING_IMAM || user.role == UserRole.IMAM) {
                Spacer(Modifier.height(8.dp))
                Text(
                    text = "Imam status is managed through verification requests.",
                    color = SakinaColors.MutedText,
                    fontSize = 11.sp,
                    fontWeight = FontWeight.SemiBold
                )
            }

            if (isCurrentUser) {
                Spacer(Modifier.height(8.dp))
                Text(
                    text = "Current admin account",
                    color = SakinaColors.MutedText,
                    fontSize = 11.sp,
                    fontWeight = FontWeight.SemiBold
                )
            }

            Spacer(Modifier.height(12.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Button(
                    onClick = { onSuspensionClick(!user.suspended) },
                    enabled = !updating && !isCurrentUser,
                    colors = ButtonDefaults.buttonColors(
                        containerColor = if (user.suspended) SakinaColors.SuccessGreen else SakinaColors.ErrorRed,
                        contentColor = SakinaColors.Background
                    ),
                    modifier = Modifier.weight(1f)
                ) {
                    Text(
                        text = if (user.suspended) "Reactivate" else "Suspend",
                        fontSize = 12.sp,
                        fontWeight = FontWeight.SemiBold
                    )
                }

                OutlinedButton(
                    onClick = onDeleteClick,
                    enabled = !updating && !isCurrentUser,
                    modifier = Modifier.weight(1f)
                ) {
                    Text(
                        text = "Delete profile",
                        color = SakinaColors.ErrorRed,
                        fontSize = 12.sp,
                        fontWeight = FontWeight.SemiBold
                    )
                }
            }
        }
    }
}

@Composable
private fun MosqueAdminCard(
    mosque: Mosque,
    deleting: Boolean,
    onDeleteClick: () -> Unit
) {
    Surface(
        color = SakinaColors.White,
        shape = RoundedCornerShape(16.dp),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = mosque.name.ifBlank { "Unnamed mosque" },
                        color = SakinaColors.BodyText,
                        fontSize = 16.sp,
                        fontWeight = FontWeight.Bold,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Text(
                        text = mosque.address.ifBlank { "No address" },
                        color = SakinaColors.SecondaryText,
                        fontSize = 12.sp,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
                if (deleting) {
                    CircularProgressIndicator(
                        color = SakinaColors.AccentGold,
                        strokeWidth = 2.dp
                    )
                }
            }

            Spacer(Modifier.height(8.dp))

            Text(
                text = "Imam UID: ${mosque.imamId.ifBlank { "Unknown" }}",
                color = SakinaColors.MutedText,
                fontSize = 11.sp,
                fontWeight = FontWeight.SemiBold,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            Text(
                text = "${mosque.followerCount} ${if (mosque.followerCount == 1) "follower" else "followers"}",
                color = SakinaColors.MutedText,
                fontSize = 11.sp
            )

            Spacer(Modifier.height(12.dp))

            OutlinedButton(
                onClick = onDeleteClick,
                enabled = !deleting,
                modifier = Modifier.fillMaxWidth()
            ) {
                Text(
                    text = "Delete mosque and demote Imam",
                    color = SakinaColors.ErrorRed,
                    fontSize = 12.sp,
                    fontWeight = FontWeight.SemiBold
                )
            }
        }
    }
}
