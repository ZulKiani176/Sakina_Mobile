package com.sakina.app.presentation.screens.manage

import com.sakina.app.presentation.components.library.sakinaScreenBackground

import com.sakina.app.ui.theme.SakinaColors

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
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
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel

@Composable
fun AnnouncementEditorScreen(
    onNavigateBack: () -> Unit,
    vm: AnnouncementEditorViewModel = hiltViewModel()
) {
    val state = vm.uiState

    LaunchedEffect(state.savedAndExit) {
        if (state.savedAndExit) onNavigateBack()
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
                .widthIn(max = 560.dp)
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
                    text = if (state.announcementId == null) "New announcement" else "Edit announcement",
                    color = SakinaColors.PrimaryGreen,
                    fontSize = 18.sp,
                    fontWeight = FontWeight.SemiBold,
                    modifier = Modifier.weight(1f)
                )
                if (state.announcementId != null) {
                    IconButton(
                        onClick = { vm.deleteAnnouncement() },
                        enabled = !state.isSaving
                    ) {
                        Text("x", color = SakinaColors.ErrorRed, fontSize = 18.sp, fontWeight = FontWeight.Bold)
                    }
                }
            }

            if (state.isLoading) {
                Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                    CircularProgressIndicator(color = SakinaColors.AccentGold)
                }
            } else {
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .verticalScroll(rememberScrollState())
                        .padding(24.dp)
                ) {
                    OutlinedTextField(
                        value = state.title,
                        onValueChange = { vm.onChange(title = it) },
                        label = { Text("Title") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                    Spacer(Modifier.height(12.dp))
                    OutlinedTextField(
                        value = state.body,
                        onValueChange = { vm.onChange(body = it) },
                        label = { Text("Body") },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(220.dp)
                    )
                    Spacer(Modifier.height(16.dp))
                    Surface(
                        color = SakinaColors.White,
                        shape = RoundedCornerShape(16.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable { vm.onChange(pinned = !state.pinned) }
                    ) {
                        Row(
                            modifier = Modifier.padding(16.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = "Pinned announcement",
                                    color = SakinaColors.BodyText,
                                    fontSize = 14.sp,
                                    fontWeight = FontWeight.SemiBold
                                )
                                Text(
                                    text = "Pinned posts stay at the top of the feed",
                                    color = SakinaColors.SecondaryText,
                                    fontSize = 12.sp
                                )
                            }
                            Switch(
                                checked = state.pinned,
                                onCheckedChange = { vm.onChange(pinned = it) },
                                colors = SwitchDefaults.colors(
                                    checkedThumbColor = SakinaColors.Background,
                                    checkedTrackColor = SakinaColors.PrimaryGreen
                                )
                            )
                        }
                    }

                    state.errorMessage?.let {
                        Spacer(Modifier.height(12.dp))
                        Text(it, color = SakinaColors.ErrorRed, fontSize = 13.sp)
                    }

                    Spacer(Modifier.height(24.dp))
                    Button(
                        onClick = { vm.saveAnnouncement() },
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
                                text = if (state.announcementId == null) "Post announcement" else "Save changes",
                                fontWeight = FontWeight.SemiBold
                            )
                        }
                    }
                }
            }
        }
    }
}
