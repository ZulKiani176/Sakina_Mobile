@file:Suppress("DEPRECATION", "SameParameterValue", "UNUSED_PARAMETER", "unused")

package com.sakina.app.espresso.notes

import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performTextInput
import androidx.lifecycle.SavedStateHandle
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.google.firebase.auth.FirebaseUser
import com.sakina.app.HiltTestActivity
import com.sakina.app.data.auth.AuthRepository
import com.sakina.app.data.note.NoteRepository
import com.sakina.app.presentation.screens.notes.NoteEditorScreen
import com.sakina.app.presentation.screens.notes.NoteEditorViewModel
import dagger.hilt.android.testing.HiltAndroidRule
import dagger.hilt.android.testing.HiltAndroidTest
import io.mockk.every
import io.mockk.mockk
import org.junit.Before
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith

@HiltAndroidTest
@RunWith(AndroidJUnit4::class)
class NoteTagUiTest {
@get:Rule(order = 0)
    val hiltRule = HiltAndroidRule(this)

    @get:Rule(order = 1)
    val composeRule = createAndroidComposeRule<HiltTestActivity>()

    private val testUid = "test-uid-123"

    @Before
    fun setUp() {
        hiltRule.inject()
    }

    private fun createViewModel(repository: NoteRepository): NoteEditorViewModel {
        val authRepository = mockk<AuthRepository>()
        val user = mockk<FirebaseUser>()
        every { user.uid } returns testUid
        every { authRepository.currentUser } returns user
        return NoteEditorViewModel(authRepository, repository, SavedStateHandle())
    }

    @Test
        fun `tag chip appears`() {
        // Checks adding a note tag shows the tag pill on screen.
            val vm = createViewModel(mockk(relaxed = true))
    
            composeRule.setContent {
                NoteEditorScreen(onNavigateBack = {}, vm = vm)
            }
    
            composeRule.onNodeWithTag("note_tag_field").performTextInput("dua")
            composeRule.onNodeWithText("Add").performClick()
    
            composeRule.onNodeWithText("#dua").assertIsDisplayed()
        }
}

