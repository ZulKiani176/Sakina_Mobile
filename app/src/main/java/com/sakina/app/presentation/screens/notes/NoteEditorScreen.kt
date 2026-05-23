package com.sakina.app.presentation.screens.notes

import com.sakina.app.presentation.components.library.sakinaScreenBackground

import com.sakina.app.ui.theme.SakinaColors

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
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
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import com.sakina.app.data.tasbeeh.DhikrType

@Composable
fun NoteEditorScreen(
    onNavigateBack: () -> Unit,
    noteId: String? = null,
    vm: NoteEditorViewModel = hiltViewModel()
) {
    val state = vm.uiState

    LaunchedEffect(noteId) {
        if (noteId != null) {
            vm.loadForInlineEditor(noteId)
        }
    }

    
    LaunchedEffect(state.savedAndExit) {
        if (state.savedAndExit) onNavigateBack()
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .sakinaScreenBackground()
    ) {
        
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
                text = if (state.noteId == null) "New note" else "Edit note",
                color = SakinaColors.PrimaryGreen,
                fontSize = 18.sp,
                fontWeight = FontWeight.SemiBold,
                modifier = Modifier.weight(1f)
            )
            if (state.noteId != null) {
                IconButton(
                    onClick = { vm.deleteNote() },
                    enabled = !state.isSaving
                ) {
                    Text(
                        text = "✕",
                        color = SakinaColors.ErrorRed,
                        fontSize = 18.sp,
                        fontWeight = FontWeight.Bold
                    )
                }
            }
        }

        if (state.isLoading) {
            Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                CircularProgressIndicator(color = SakinaColors.AccentGold)
            }
            return@Column
        }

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
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("note_title_field")
            )
            Spacer(Modifier.height(12.dp))

            
            OutlinedTextField(
                value = state.body,
                onValueChange = { vm.onChange(body = it) },
                label = { Text("Body") },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(200.dp)
                    .testTag("note_body_field")
            )
            Spacer(Modifier.height(16.dp))

            
            Text(
                text = "TAGS",
                color = SakinaColors.MutedText,
                fontSize = 11.sp,
                fontWeight = FontWeight.Bold
            )
            Spacer(Modifier.height(8.dp))

            if (state.tags.isNotEmpty()) {
                LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    items(state.tags) { tag ->
                        TagPill(
                            label = tag,
                            onRemove = { vm.removeTag(tag) }
                        )
                    }
                }
                Spacer(Modifier.height(8.dp))
            }

            Row(verticalAlignment = Alignment.CenterVertically) {
                OutlinedTextField(
                    value = state.tagInputText,
                    onValueChange = { vm.onChange(tagInputText = it) },
                    placeholder = { Text("Add a tag (e.g. dua)") },
                    singleLine = true,
                    modifier = Modifier
                        .weight(1f)
                        .testTag("note_tag_field")
                )
                Spacer(Modifier.size(8.dp))
                OutlinedButton(
                    onClick = { vm.addTag() },
                    enabled = state.tagInputText.isNotBlank()
                ) {
                    Text("Add", color = SakinaColors.PrimaryGreen)
                }
            }

            Spacer(Modifier.height(20.dp))

            
            Text(
                text = "LINK TO DHIKR (OPTIONAL)",
                color = SakinaColors.MutedText,
                fontSize = 11.sp,
                fontWeight = FontWeight.Bold
            )
            Spacer(Modifier.height(8.dp))

            Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                DhikrLinkChip("None", state.linkedDhikrType == null) {
                    vm.onChange(clearLinkedDhikr = true)
                }
                DhikrLinkChip("SubhanAllah", state.linkedDhikrType == DhikrType.SUBHANALLAH) {
                    vm.onChange(linkedDhikrType = DhikrType.SUBHANALLAH)
                }
                DhikrLinkChip("Alhamdulillah", state.linkedDhikrType == DhikrType.ALHAMDULILLAH) {
                    vm.onChange(linkedDhikrType = DhikrType.ALHAMDULILLAH)
                }
            }
            Spacer(Modifier.height(6.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                DhikrLinkChip("Allahu Akbar", state.linkedDhikrType == DhikrType.ALLAHU_AKBAR) {
                    vm.onChange(linkedDhikrType = DhikrType.ALLAHU_AKBAR)
                }
                DhikrLinkChip("Custom", state.linkedDhikrType == DhikrType.CUSTOM) {
                    vm.onChange(linkedDhikrType = DhikrType.CUSTOM)
                }
            }

            state.errorMessage?.let { error ->
                Spacer(Modifier.height(12.dp))
                Text(
                    text = error,
                    color = SakinaColors.ErrorRed,
                    fontSize = 13.sp
                )
            }

            Spacer(Modifier.height(24.dp))

            Button(
                onClick = { vm.saveNote() },
                enabled = state.canSave(),
                colors = ButtonDefaults.buttonColors(
                    containerColor = SakinaColors.PrimaryGreen,
                    contentColor = SakinaColors.Background
                ),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(52.dp)
                    .testTag("note_save_button")
            ) {
                if (state.isSaving) {
                    CircularProgressIndicator(
                        color = SakinaColors.Background,
                        modifier = Modifier.size(20.dp),
                        strokeWidth = 2.dp
                    )
                } else {
                    Text(
                        text = if (state.noteId == null) "Create note" else "Save changes",
                        fontSize = 16.sp,
                        fontWeight = FontWeight.SemiBold
                    )
                }
            }

            Spacer(Modifier.height(24.dp))
        }
    }
}

@Composable
private fun TagPill(
    label: String,
    onRemove: () -> Unit
) {
    Surface(
        color = SakinaColors.Sand,
        shape = RoundedCornerShape(20.dp),
        modifier = Modifier.height(32.dp)
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = "#$label",
                color = SakinaColors.WarningAmber,
                fontSize = 12.sp,
                fontWeight = FontWeight.SemiBold
            )
            Spacer(Modifier.size(6.dp))
            Text(
                text = "✕",
                color = SakinaColors.WarningAmber,
                fontSize = 12.sp,
                modifier = Modifier.clickable(onClick = onRemove)
            )
        }
    }
}

@Composable
private fun DhikrLinkChip(
    label: String,
    selected: Boolean,
    onClick: () -> Unit
) {
    Surface(
        color = if (selected) SakinaColors.AccentGold else SakinaColors.White,
        shape = RoundedCornerShape(14.dp),
        modifier = Modifier
            .height(36.dp)
            .clickable(onClick = onClick)
    ) {
        Box(
            modifier = Modifier.padding(horizontal = 14.dp),
            contentAlignment = Alignment.Center
        ) {
            Text(
                text = label,
                color = SakinaColors.BodyText,
                fontSize = 12.sp,
                fontWeight = FontWeight.SemiBold
            )
        }
    }
}
