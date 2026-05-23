package com.sakina.app.presentation.screens.notes

import androidx.compose.runtime.mutableStateOf
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.sakina.app.data.auth.AuthRepository
import com.sakina.app.data.auth.Response
import com.sakina.app.data.note.NoteRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.launch

import androidx.compose.runtime.getValue
import androidx.compose.runtime.setValue
@HiltViewModel
class NotesListViewModel @Inject constructor(
    private val authRepository: AuthRepository,
    private val noteRepository: NoteRepository
) : ViewModel() {

    var uiState by mutableStateOf(NotesListUIState())
        private set

    init {
        observeNotes()
    }

    private fun observeNotes() {
        val uid = authRepository.currentUser?.uid
        if (uid == null) {
            uiState = uiState.copy(isLoading = false, errorMessage = "Not signed in")
            return
        }

        viewModelScope.launch {
            noteRepository.observeNotes(uid).collectLatest { response ->
                when (response) {
                    Response.Loading -> {
                        uiState = uiState.copy(isLoading = true)
                    }
                    is Response.Success -> {
                        
                        val allTags = response.data
                            .flatMap { it.tags }
                            .distinct()
                            .sorted()
                        uiState = uiState.copy(
                            notes = response.data,
                            availableTags = allTags,
                            isLoading = false,
                            errorMessage = null
                        )
                    }
                    is Response.Failure -> {
                        uiState = uiState.copy(
                            isLoading = false,
                            errorMessage = friendlyError(response.e)
                        )
                    }
                }
            }
        }
    }

    fun onSearchQueryChange(value: String) {
        uiState = uiState.copy(searchQuery = value)
    }

    fun onTagSelected(tag: String?) {
        
        val newTag = if (uiState.selectedTag == tag) null else tag
        uiState = uiState.copy(selectedTag = newTag)
    }

    fun deleteNote(noteId: String) {
        val uid = authRepository.currentUser?.uid ?: return
        if (noteId.isBlank()) return

        uiState = uiState.copy(deletingNoteId = noteId, errorMessage = null)
        viewModelScope.launch {
            when (val response = noteRepository.deleteNote(uid, noteId)) {
                is Response.Success -> {
                    uiState = uiState.copy(deletingNoteId = null)
                }
                is Response.Failure -> {
                    uiState = uiState.copy(
                        deletingNoteId = null,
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
                "You do not have permission to manage these notes"
            else -> "Could not load notes"
        }
    }
}