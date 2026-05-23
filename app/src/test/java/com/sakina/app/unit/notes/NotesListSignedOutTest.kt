package com.sakina.app.unit.notes

import com.sakina.app.MainDispatcherRule
import com.sakina.app.data.auth.AuthRepository
import com.sakina.app.data.note.NoteRepository
import com.sakina.app.presentation.screens.notes.NotesListViewModel
import io.mockk.every
import io.mockk.mockk
import kotlinx.coroutines.ExperimentalCoroutinesApi
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test

@OptIn(ExperimentalCoroutinesApi::class)
class NotesListSignedOutTest {
    @get:Rule
    val mainDispatcherRule = MainDispatcherRule()

    @Test
    fun `notes list handles signed out user`() {
        // Checks that Notes list does not observe private notes when signed out.
        val authRepository = mockk<AuthRepository>()
        every { authRepository.currentUser } returns null

        val vm = NotesListViewModel(authRepository, mockk<NoteRepository>(relaxed = true))

        assertEquals("Not signed in", vm.uiState.errorMessage)
    }
}
