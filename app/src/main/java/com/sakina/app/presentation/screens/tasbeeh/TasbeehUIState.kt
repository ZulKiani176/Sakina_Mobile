package com.sakina.app.presentation.screens.tasbeeh

import com.google.firebase.Timestamp
import com.sakina.app.data.tasbeeh.DhikrType

data class TasbeehUIState(
    val selectedDhikrType: DhikrType = DhikrType.SUBHANALLAH,
    val customLabel: String = "",
    val count: Int = 0,
    val targetCount: Int = 33,
    val customTargetText: String = "33",
    val startedAt: Timestamp = Timestamp.now(),
    val isSaving: Boolean = false,
    val hasSavedCurrentSession: Boolean = false,
    val savedMessage: String? = null,
    val errorMessage: String? = null
) {
    val progress: Float
        get() = if (targetCount <= 0) 0f else (count.toFloat() / targetCount.toFloat()).coerceIn(0f, 1f)

    val isComplete: Boolean
        get() = targetCount > 0 && count >= targetCount

    val displayLabel: String
        get() = when (selectedDhikrType) {
            DhikrType.SUBHANALLAH -> "SubhanAllah"
            DhikrType.ALHAMDULILLAH -> "Alhamdulillah"
            DhikrType.ALLAHU_AKBAR -> "Allahu Akbar"
            DhikrType.CUSTOM -> customLabel.ifBlank { "Custom dhikr" }
        }

    fun canSave(): Boolean {
        return targetCount > 0 &&
                count > 0 &&
                (selectedDhikrType != DhikrType.CUSTOM || customLabel.isNotBlank())
    }
}
