@file:Suppress("DEPRECATION", "SameParameterValue", "UNUSED_PARAMETER", "unused")

package com.sakina.app.espresso.tasbeeh

import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import com.google.firebase.auth.FirebaseUser
import com.sakina.app.HiltTestActivity
import com.sakina.app.data.auth.AuthRepository
import com.sakina.app.data.auth.Response
import com.sakina.app.data.tasbeeh.TasbeehRepository
import com.sakina.app.data.tasbeeh.TasbeehSession
import com.sakina.app.presentation.screens.tasbeeh.TasbeehScreen
import com.sakina.app.presentation.screens.tasbeeh.TasbeehViewModel
import dagger.hilt.android.testing.HiltAndroidRule
import dagger.hilt.android.testing.HiltAndroidTest
import io.mockk.coEvery
import io.mockk.every
import io.mockk.mockk
import org.junit.Before
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import androidx.test.ext.junit.runners.AndroidJUnit4

@HiltAndroidTest
@RunWith(AndroidJUnit4::class)
class TasbeehSaveUiTest {
@get:Rule(order = 0)
    val hiltRule = HiltAndroidRule(this)

    @get:Rule(order = 1)
    val composeRule = createAndroidComposeRule<HiltTestActivity>()

    private val testUid = "test-uid-123"

    @Before
    fun setUp() {
        hiltRule.inject()
    }

    private fun createViewModel(currentUser: FirebaseUser?): TasbeehViewModel {
        val authRepository = mockk<AuthRepository>()
        val tasbeehRepository = mockk<TasbeehRepository>()
        every { authRepository.currentUser } returns currentUser
        coEvery { tasbeehRepository.saveSession(eq(testUid), any()) } answers {
            Response.Success(secondArg<TasbeehSession>())
        }
        return TasbeehViewModel(authRepository, tasbeehRepository)
    }

    private fun mockFirebaseUser(): FirebaseUser {
        val user = mockk<FirebaseUser>()
        every { user.uid } returns testUid
        return user
    }

    @Test
        fun `target shows saved`() {
        // Checks hitting the tasbeeh target shows a saved message.
            val vm = createViewModel(currentUser = mockFirebaseUser())
            vm.onTargetTextChange("1")
    
            composeRule.setContent {
                TasbeehScreen(onOpenDrawer = {}, onNavigateToHistory = {}, vm = vm)
            }
    
            composeRule.onNodeWithContentDescription("Increment dhikr counter, currently 0 of 1").performClick()
            composeRule.waitForIdle()
    
            composeRule.onNodeWithText("Session saved").assertIsDisplayed()
        }
}

