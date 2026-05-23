package com.sakina.app.presentation.screens.notes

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
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Add
import androidx.compose.material.icons.outlined.Search
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import com.sakina.app.data.note.Note
import com.sakina.app.presentation.components.library.PremiumCard
import com.sakina.app.presentation.components.library.PremiumEmptyState
import com.sakina.app.presentation.components.library.SakinaTopBar

import androidx.compose.runtime.getValue
import androidx.compose.runtime.setValue
@Composable
fun NotesListScreen(
    onOpenDrawer: () -> Unit,
    onNavigateToEditor: (noteId: String?) -> Unit,
    vm: NotesListViewModel = hiltViewModel()
) {
    val state = vm.uiState
    var selectedNoteId by remember { mutableStateOf<String?>(null) }
    var isCreatingNew by remember { mutableStateOf(false) }
    var newNoteKey by remember { mutableIntStateOf(0) }

    BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
        if (maxWidth < 600.dp) {
            NotesPhoneLayout(
                state = state,
                onOpenDrawer = onOpenDrawer,
                onNavigateToEditor = onNavigateToEditor,
                onSearchQueryChange = { vm.onSearchQueryChange(it) },
                onTagSelected = { vm.onTagSelected(it) },
                onDeleteNote = { vm.deleteNote(it) }
            )
        } else {
            NotesTabletLayout(
                state = state,
                selectedNoteId = selectedNoteId,
                isCreatingNew = isCreatingNew,
                newNoteKey = newNoteKey,
                onOpenDrawer = onOpenDrawer,
                onSearchQueryChange = { vm.onSearchQueryChange(it) },
                onTagSelected = { vm.onTagSelected(it) },
                onDeleteNote = { noteId ->
                    if (selectedNoteId == noteId) selectedNoteId = null
                    vm.deleteNote(noteId)
                },
                onSelectNote = { noteId ->
                    selectedNoteId = noteId
                    isCreatingNew = false
                },
                onCreateNote = {
                    selectedNoteId = null
                    isCreatingNew = true
                    newNoteKey += 1
                },
                onCloseEditor = {
                    selectedNoteId = null
                    isCreatingNew = false
                }
            )
        }
    }
}

@Composable
private fun NotesPhoneLayout(
    state: NotesListUIState,
    onOpenDrawer: () -> Unit,
    onNavigateToEditor: (noteId: String?) -> Unit,
    onSearchQueryChange: (String) -> Unit,
    onTagSelected: (String?) -> Unit,
    onDeleteNote: (String) -> Unit
) {
    Scaffold(
        containerColor = SakinaColors.Background,
        floatingActionButton = {
            FloatingActionButton(
                onClick = { onNavigateToEditor(null) },
                containerColor = SakinaColors.PrimaryGreen,
                contentColor = SakinaColors.AccentGold
            ) {
                Icon(Icons.Outlined.Add, contentDescription = "New note")
            }
        }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .sakinaScreenBackground()
                .padding(innerPadding)
        ) {
            NotesTopBar(onOpenDrawer = onOpenDrawer)
            NotesFilters(
                state = state,
                onSearchQueryChange = onSearchQueryChange,
                onTagSelected = onTagSelected
            )
            NotesListBody(
                state = state,
                onCreate = { onNavigateToEditor(null) },
                onSelectNote = { onNavigateToEditor(it) },
                onDeleteNote = onDeleteNote,
                bottomPadding = 96.dp
            )
        }
    }
}

@Composable
private fun NotesTabletLayout(
    state: NotesListUIState,
    selectedNoteId: String?,
    isCreatingNew: Boolean,
    newNoteKey: Int,
    onOpenDrawer: () -> Unit,
    onSearchQueryChange: (String) -> Unit,
    onTagSelected: (String?) -> Unit,
    onDeleteNote: (String) -> Unit,
    onSelectNote: (String) -> Unit,
    onCreateNote: () -> Unit,
    onCloseEditor: () -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxSize()
            .sakinaScreenBackground()
            .padding(horizontal = 24.dp, vertical = 16.dp),
        horizontalArrangement = Arrangement.spacedBy(20.dp)
    ) {
        Scaffold(
            containerColor = SakinaColors.Background,
            floatingActionButton = {
                FloatingActionButton(
                    onClick = onCreateNote,
                    containerColor = SakinaColors.PrimaryGreen,
                    contentColor = SakinaColors.AccentGold
                ) {
                    Icon(Icons.Outlined.Add, contentDescription = "New note")
                }
            },
            modifier = Modifier.weight(0.35f)
        ) { innerPadding ->
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding)
            ) {
                NotesTopBar(onOpenDrawer = onOpenDrawer)
                NotesFilters(
                    state = state,
                    onSearchQueryChange = onSearchQueryChange,
                    onTagSelected = onTagSelected
                )
                NotesListBody(
                    state = state,
                    onCreate = onCreateNote,
                    onSelectNote = onSelectNote,
                    onDeleteNote = onDeleteNote,
                    bottomPadding = 96.dp
                )
            }
        }

        Surface(
            color = SakinaColors.White,
            shape = RoundedCornerShape(20.dp),
            modifier = Modifier
                .weight(0.65f)
                .fillMaxSize()
        ) {
            when {
                selectedNoteId != null -> {
                    InlineNoteEditor(
                        noteId = selectedNoteId,
                        editorKey = selectedNoteId,
                        onClose = onCloseEditor
                    )
                }
                isCreatingNew -> {
                    InlineNoteEditor(
                        noteId = null,
                        editorKey = "new-$newNoteKey",
                        onClose = onCloseEditor
                    )
                }
                else -> {
                    EmptyEditorPane()
                }
            }
        }
    }
}

@Composable
private fun NotesTopBar(onOpenDrawer: () -> Unit) {
    SakinaTopBar(title = "Notes", onOpenDrawer = onOpenDrawer)
}

@Composable
private fun NotesFilters(
    state: NotesListUIState,
    onSearchQueryChange: (String) -> Unit,
    onTagSelected: (String?) -> Unit
) {
    OutlinedTextField(
        value = state.searchQuery,
        onValueChange = onSearchQueryChange,
        placeholder = { Text("Search notes") },
        leadingIcon = {
            Icon(Icons.Outlined.Search, contentDescription = "Search", tint = SakinaColors.SecondaryText)
        },
        singleLine = true,
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp)
    )

    if (state.availableTags.isNotEmpty()) {
        LazyRow(
            contentPadding = PaddingValues(horizontal = 16.dp, vertical = 8.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            items(state.availableTags) { tag ->
                TagChip(
                    label = tag,
                    selected = state.selectedTag == tag,
                    onClick = { onTagSelected(tag) }
                )
            }
        }
    }
}

@Composable
private fun NotesListBody(
    state: NotesListUIState,
    onCreate: () -> Unit,
    onSelectNote: (String) -> Unit,
    onDeleteNote: (String) -> Unit,
    bottomPadding: androidx.compose.ui.unit.Dp
) {
    when {
        state.isLoading -> {
            Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                CircularProgressIndicator(color = SakinaColors.AccentGold)
            }
        }
        state.notes.isEmpty() -> {
            EmptyNotes()
        }
        state.filteredNotes.isEmpty() -> {
            Box(
                modifier = Modifier.fillMaxSize().padding(24.dp),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = "No notes match your search.",
                    color = SakinaColors.SecondaryText,
                    fontSize = 14.sp,
                    textAlign = TextAlign.Center
                )
            }
        }
        else -> {
            LazyColumn(
                contentPadding = PaddingValues(
                    start = 16.dp,
                    end = 16.dp,
                    top = 8.dp,
                    bottom = bottomPadding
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
                items(state.filteredNotes, key = { it.noteId }) { note ->
                    NoteCard(
                        note = note,
                        isDeleting = state.deletingNoteId == note.noteId,
                        onClick = { onSelectNote(note.noteId) },
                        onDelete = { onDeleteNote(note.noteId) }
                    )
                }
            }
        }
    }
}

@Composable
private fun InlineNoteEditor(
    noteId: String?,
    editorKey: String,
    onClose: () -> Unit
) {
    val vm: NoteEditorViewModel = hiltViewModel(key = "inline-note-editor-$editorKey")
    NoteEditorScreen(
        onNavigateBack = onClose,
        noteId = noteId,
        vm = vm
    )
}

@Composable
private fun EmptyEditorPane() {
    Box(
        modifier = Modifier.fillMaxSize().padding(32.dp),
        contentAlignment = Alignment.Center
    ) {
        PremiumEmptyState(
            title = "Select a note to edit",
            message = "Use the + button to start a new reflection."
        )
    }
}

@Composable
private fun TagChip(
    label: String,
    selected: Boolean,
    onClick: () -> Unit
) {
    Surface(
        color = if (selected) SakinaColors.PrimaryGreen else SakinaColors.White,
        shape = RoundedCornerShape(20.dp),
        modifier = Modifier
            .height(36.dp)
            .clickable(onClick = onClick)
    ) {
        Box(
            modifier = Modifier.padding(horizontal = 16.dp),
            contentAlignment = Alignment.Center
        ) {
            Text(
                text = "#$label",
                color = if (selected) SakinaColors.Background else SakinaColors.BodyText,
                fontSize = 13.sp,
                fontWeight = FontWeight.SemiBold
            )
        }
    }
}

@Composable
private fun NoteCard(
    note: Note,
    isDeleting: Boolean,
    onClick: () -> Unit,
    onDelete: () -> Unit
) {
    PremiumCard(
        modifier = Modifier
            .fillMaxWidth()
            .semantics {
                val title = note.title.ifBlank { "Untitled note" }
                val preview = note.body.ifBlank { "No body text" }
                contentDescription = "$title. $preview. Tap to edit note."
            }
            .clickable(onClick = onClick)
    ) {
            Text(
                text = note.title.ifBlank { "Untitled note" },
                color = SakinaColors.BodyText,
                fontSize = 15.sp,
                fontWeight = FontWeight.Bold
            )
            if (note.body.isNotBlank()) {
                Spacer(Modifier.height(4.dp))
                Text(
                    text = note.body,
                    color = SakinaColors.SecondaryText,
                    fontSize = 13.sp,
                    maxLines = 2
                )
            }
            if (note.tags.isNotEmpty()) {
                Spacer(Modifier.height(8.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    note.tags.take(3).forEach { tag ->
                        Surface(
                            color = SakinaColors.Sand,
                            shape = RoundedCornerShape(8.dp)
                        ) {
                            Text(
                                text = "#$tag",
                                color = SakinaColors.WarningAmber,
                                fontSize = 11.sp,
                                fontWeight = FontWeight.SemiBold,
                                modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                            )
                        }
                    }
                }
            }
            Spacer(Modifier.height(8.dp))
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(
                    text = "Tap to edit",
                    color = SakinaColors.MutedText,
                    fontSize = 11.sp,
                    modifier = Modifier.weight(1f)
                )
                IconButton(
                    onClick = onDelete,
                    enabled = !isDeleting,
                    modifier = Modifier.size(48.dp)
                ) {
                    Text(
                        text = if (isDeleting) "..." else "✕",
                        color = SakinaColors.ErrorRed,
                        fontSize = 14.sp,
                        fontWeight = FontWeight.Bold
                    )
                }
            }
    }
}

@Composable
private fun EmptyNotes() {
    Box(
        modifier = Modifier.fillMaxSize().padding(24.dp),
        contentAlignment = Alignment.Center
    ) {
        PremiumEmptyState(
            title = "No notes yet",
            message = "Your reflections will appear here. Tap + to write the first one."
        )
    }
}
