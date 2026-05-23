package com.sakina.app.unit.notes

import androidx.lifecycle.SavedStateHandle
import com.google.firebase.auth.FirebaseUser
import com.sakina.app.MainDispatcherRule
import com.sakina.app.data.auth.AuthRepository
import com.sakina.app.data.note.NoteRepository
import com.sakina.app.presentation.screens.notes.NoteEditorViewModel
import io.mockk.every
import io.mockk.mockk
import kotlinx.coroutines.ExperimentalCoroutinesApi
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test

@OptIn(ExperimentalCoroutinesApi::class)
class NoteDuplicateTagTest {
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
        fun `duplicate tag ignored`() {
        // Checks that adding the same note tag twice does not duplicate it.
            val vm = createViewModel(currentUser = null)
    
            vm.onChange(tagInputText = "reflection")
            vm.addTag()
            vm.onChange(tagInputText = "reflection")
            vm.addTag()
    
            assertEquals(listOf("reflection"), vm.uiState.tags)
        }
}
