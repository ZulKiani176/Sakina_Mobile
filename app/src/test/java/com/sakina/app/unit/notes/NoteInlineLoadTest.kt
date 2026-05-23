package com.sakina.app.unit.notes

import androidx.lifecycle.SavedStateHandle
import com.google.firebase.auth.FirebaseUser
import com.sakina.app.MainDispatcherRule
import com.sakina.app.data.auth.AuthRepository
import com.sakina.app.data.auth.Response
import com.sakina.app.data.note.Note
import com.sakina.app.data.note.NoteRepository
import com.sakina.app.presentation.screens.notes.NoteEditorViewModel
import io.mockk.coEvery
import io.mockk.every
import io.mockk.mockk
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test

@OptIn(ExperimentalCoroutinesApi::class)
class NoteInlineLoadTest {
@get:Rule
    val mainDispatcherRule = MainDispatcherRule()

    private val testUid = "test-uid-123"

    private fun createViewModel(
        currentUser: FirebaseUser?,
        noteRepository: NoteRepository = mockk(relaxed = true),
        savedStateHandle: SavedStateHandle = SavedStateHandle()
    ): NoteEditorViewModel {
        val authRepository = mockk<AuthRepository>()
        every { authRepository.currentUser } returns currentUser
        return NoteEditorViewModel(authRepository, noteRepository, savedStateHandle)
    }

    private fun mockFirebaseUser(): FirebaseUser {
        val firebaseUser = mockk<FirebaseUser>()
        every { firebaseUser.uid } returns testUid
        return firebaseUser
    }

    @Test
        fun `inline editor loads note`() = runTest {
        // Checks that the tablet inline editor loads the selected note.
            val repository = mockk<NoteRepository>()
            coEvery { repository.getNote(testUid, "note-1") } returns Response.Success(
                Note(noteId = "note-1", title = "Existing", body = "Saved body", tags = listOf("tag"))
            )
            val vm = createViewModel(currentUser = mockFirebaseUser(), noteRepository = repository)
    
            vm.loadForInlineEditor("note-1")
    
            assertEquals("Existing", vm.uiState.title)
            assertEquals(listOf("tag"), vm.uiState.tags)
        }
}
