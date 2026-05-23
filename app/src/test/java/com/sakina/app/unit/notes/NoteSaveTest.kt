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
import io.mockk.coVerify
import io.mockk.every
import io.mockk.mockk
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test

@OptIn(ExperimentalCoroutinesApi::class)
class NoteSaveTest {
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
        fun `signed in user can save note`() = runTest {
        // Checks that a signed-in user can create a note.
            val repository = mockk<NoteRepository>()
            coEvery {
                repository.createNote(testUid, "Reflection", "Body", listOf("ramadan"), null)
            } returns Response.Success(Note(noteId = "note-1", title = "Reflection"))
            val vm = createViewModel(currentUser = mockFirebaseUser(), noteRepository = repository)
    
            vm.onChange(title = " Reflection ", body = " Body ", tagInputText = "ramadan")
            vm.addTag()
            vm.saveNote()
    
            coVerify { repository.createNote(testUid, "Reflection", "Body", listOf("ramadan"), null) }
            assertTrue(vm.uiState.savedAndExit)
        }
}
