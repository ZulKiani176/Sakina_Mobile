package com.sakina.app.presentation.screens.notes

import androidx.compose.runtime.mutableStateOf
import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.sakina.app.data.auth.AuthRepository
import com.sakina.app.data.auth.Response
import com.sakina.app.data.note.NoteRepository
import com.sakina.app.data.tasbeeh.DhikrType
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject
import kotlinx.coroutines.launch

import androidx.compose.runtime.getValue
import androidx.compose.runtime.setValue
@HiltViewModel
class NoteEditorViewModel @Inject constructor(
    private val authRepository: AuthRepository,
    private val noteRepository: NoteRepository,
    savedStateHandle: SavedStateHandle
) : ViewModel() {

    var uiState by mutableStateOf(NoteEditorUIState())
        private set

    init {
        val noteId = savedStateHandle.get<String>("noteId")
        if (!noteId.isNullOrBlank()) {
            loadExistingNote(noteId)
        }
    }

    fun loadForInlineEditor(noteId: String?) {
        if (noteId.isNullOrBlank()) {
            uiState = NoteEditorUIState()
            return
        }

        if (uiState.noteId == noteId && !uiState.savedAndExit) return

        loadExistingNote(noteId)
    }

    private fun loadExistingNote(noteId: String) {
        val uid = authRepository.currentUser?.uid ?: return
        uiState = uiState.copy(isLoading = true, noteId = noteId)
        viewModelScope.launch {
            when (val response = noteRepository.getNote(uid, noteId)) {
                is Response.Success -> {
                    val note = response.data
                    uiState = uiState.copy(
                        noteId = note.noteId,
                        title = note.title,
                        body = note.body,
                        tags = note.tags,
                        linkedDhikrType = note.linkedDhikrType,
                        isLoading = false
                    )
                }
                is Response.Failure -> {
                    uiState = uiState.copy(
                        isLoading = false,
                        errorMessage = "Could not load note"
                    )
                }
                Response.Loading -> Unit
            }
        }
    }

    fun onChange(
        title: String? = null,
        body: String? = null,
        tagInputText: String? = null,
        linkedDhikrType: DhikrType? = null,
        clearLinkedDhikr: Boolean = false
    ) {
        uiState = uiState.copy(
            title = title ?: uiState.title,
            body = body ?: uiState.body,
            tagInputText = tagInputText ?: uiState.tagInputText,
            linkedDhikrType = if (clearLinkedDhikr) null else (linkedDhikrType ?: uiState.linkedDhikrType),
            errorMessage = null
        )
    }

    fun addTag() {
        val raw = uiState.tagInputText.trim().lowercase().removePrefix("#")
        if (raw.isBlank() || raw in uiState.tags) {
            uiState = uiState.copy(tagInputText = "")
            return
        }
        uiState = uiState.copy(
            tags = uiState.tags + raw,
            tagInputText = ""
        )
    }

    fun removeTag(tag: String) {
        uiState = uiState.copy(tags = uiState.tags - tag)
    }

    fun saveNote() {
        if (!uiState.canSave()) {
            uiState = uiState.copy(errorMessage = "Title is required")
            return
        }
        val uid = authRepository.currentUser?.uid
        if (uid == null) {
            uiState = uiState.copy(errorMessage = "Not signed in")
            return
        }

        uiState = uiState.copy(isSaving = true, errorMessage = null)
        viewModelScope.launch {
            val response = if (uiState.noteId == null) {
                
                noteRepository.createNote(
                    uid = uid,
                    title = uiState.title.trim(),
                    body = uiState.body.trim(),
                    tags = uiState.tags,
                    linkedDhikrType = uiState.linkedDhikrType
                )
            } else {
                
                noteRepository.updateNote(
                    uid = uid,
                    noteId = uiState.noteId!!,
                    title = uiState.title.trim(),
                    body = uiState.body.trim(),
                    tags = uiState.tags,
                    linkedDhikrType = uiState.linkedDhikrType
                )
            }

            uiState = when (response) {
                is Response.Success<*> -> uiState.copy(isSaving = false, savedAndExit = true)
                is Response.Failure -> uiState.copy(
                    isSaving = false,
                    errorMessage = friendlyError(response.e)
                )
                Response.Loading -> uiState
            }
        }
    }

    fun deleteNote() {
        val uid = authRepository.currentUser?.uid
        val noteId = uiState.noteId
        if (uid == null || noteId.isNullOrBlank()) return

        uiState = uiState.copy(isSaving = true, errorMessage = null)
        viewModelScope.launch {
            when (val response = noteRepository.deleteNote(uid, noteId)) {
                is Response.Success -> {
                    uiState = uiState.copy(isSaving = false, savedAndExit = true)
                }
                is Response.Failure -> {
                    uiState = uiState.copy(
                        isSaving = false,
                        errorMessage = friendlyError(response.e)
                    )
                }
                Response.Loading -> Unit
            }
        }
    }

    private fun friendlyError(e: Throwable): String {
        return when {
            e.message?.contains("network", ignoreCase = true) == true ->
                "Network error, check your connection"
            e.message?.contains("permission", ignoreCase = true) == true ->
                "You do not have permission to save this note"
            else -> "Could not save note. Please try again."
        }
    }
}
