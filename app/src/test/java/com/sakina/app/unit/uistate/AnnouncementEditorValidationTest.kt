package com.sakina.app.unit.uistate

import com.sakina.app.presentation.screens.manage.AnnouncementEditorUIState
import org.junit.Assert.assertTrue
import org.junit.Test

class AnnouncementEditorValidationTest {
    @Test
    fun `announcement valid when mosque title and body present`() {
        // Checks that announcements require a mosque, title, and body before saving.
        val state = AnnouncementEditorUIState(
            mosqueId = "mosque-1",
            title = "Jummah reminder",
            body = "Prayer starts at 13:30"
        )

        assertTrue(state.isValid())
    }
}
