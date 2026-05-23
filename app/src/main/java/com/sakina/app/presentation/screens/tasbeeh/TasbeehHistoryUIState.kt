package com.sakina.app.presentation.screens.tasbeeh

import com.sakina.app.data.tasbeeh.TasbeehSession

data class TasbeehHistoryUIState(
    val sessions: List<TasbeehSession> = emptyList(),
    val isLoading: Boolean = true,
    val deletingSessionId: String? = null,
    val errorMessage: String? = null
)
