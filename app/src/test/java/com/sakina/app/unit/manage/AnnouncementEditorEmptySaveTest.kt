package com.sakina.app.unit.manage

import androidx.lifecycle.SavedStateHandle
import com.sakina.app.MainDispatcherRule
import com.sakina.app.data.auth.AuthRepository
import com.sakina.app.data.mosque.MosqueRepository
import com.sakina.app.presentation.screens.manage.AnnouncementEditorViewModel
import io.mockk.mockk
import kotlinx.coroutines.ExperimentalCoroutinesApi
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test

@OptIn(ExperimentalCoroutinesApi::class)
class AnnouncementEditorEmptySaveTest {
    @get:Rule
    val mainDispatcherRule = MainDispatcherRule()

    @Test
    fun `announcement editor rejects empty save`() {
        // Checks that announcement saving is blocked until title and body are present.
        val vm = AnnouncementEditorViewModel(
            mockk<AuthRepository>(relaxed = true),
            mockk<MosqueRepository>(relaxed = true),
            SavedStateHandle(mapOf("mosqueId" to "mosque-1"))
        )

        vm.saveAnnouncement()

        assertEquals("Title and body are required", vm.uiState.errorMessage)
    }
}
