package com.sakina.app.presentation.screens.notes

import com.sakina.app.data.tasbeeh.DhikrType

data class NoteEditorUIState(
    val noteId: String? = null,                       
    val title: String = "",
    val body: String = "",
    val tagInputText: String = "",                    
    val tags: List<String> = emptyList(),             
    val linkedDhikrType: DhikrType? = null,
    val isLoading: Boolean = false,                   
    val isSaving: Boolean = false,
    val errorMessage: String? = null,
    val savedAndExit: Boolean = false                 
) {
    fun canSave(): Boolean =
        title.isNotBlank() && !isSaving && !isLoading
}