@file:Suppress("DEPRECATION")

package com.sakina.app.espresso.security

import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performTextInput
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.google.firebase.auth.FirebaseAuthInvalidCredentialsException
import com.google.firebase.auth.FirebaseUser
import com.sakina.app.HiltTestActivity
import com.sakina.app.data.auth.AuthRepository
import com.sakina.app.data.auth.Response
import com.sakina.app.data.user.User
import com.sakina.app.data.user.UserRepository
import com.sakina.app.presentation.screens.settings.SettingsScreen
import com.sakina.app.presentation.screens.settings.SettingsViewModel
import dagger.hilt.android.testing.HiltAndroidRule
import dagger.hilt.android.testing.HiltAndroidTest
import io.mockk.coEvery
import io.mockk.every
import io.mockk.mockk
import org.junit.Before
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith

@HiltAndroidTest
@RunWith(AndroidJUnit4::class)
class SettingsCurrentPasswordUiTest {
    @get:Rule(order = 0)
    val hiltRule = HiltAndroidRule(this)

    @get:Rule(order = 1)
    val composeRule = createAndroidComposeRule<HiltTestActivity>()

    @Before
    fun setUp() {
        hiltRule.inject()
    }

    @Test
    fun wrongCurrentPasswordShowsSafeError() {
        val authRepository = mockAuthRepository()
        val userRepository = mockUserRepository()
        coEvery { authRepository.changePassword("wrongpass1", "newpass123") } returns
                Response.Failure(FirebaseAuthInvalidCredentialsException("ERROR_WRONG_PASSWORD", "wrong password"))
        val vm = SettingsViewModel(authRepository, userRepository)

        composeRule.setContent {
            SettingsScreen(onNavigateBack = {}, vm = vm)
        }

        composeRule.onNodeWithTag("settings_current_password_field").performTextInput("wrongpass1")
        composeRule.onNodeWithTag("settings_new_password_field").performTextInput("newpass123")
        composeRule.onNodeWithTag("settings_confirm_password_field").performTextInput("newpass123")
        composeRule.onNodeWithTag("settings_update_password_button").performClick()
        composeRule.waitForIdle()

        composeRule.onNodeWithText("Current password is incorrect").assertIsDisplayed()
    }

    private fun mockAuthRepository(): AuthRepository {
        val authRepository = mockk<AuthRepository>(relaxed = true)
        val firebaseUser = mockk<FirebaseUser>()
        every { firebaseUser.uid } returns "test-uid-123"
        every { authRepository.currentUser } returns firebaseUser
        return authRepository
    }

    private fun mockUserRepository(): UserRepository {
        val userRepository = mockk<UserRepository>(relaxed = true)
        coEvery { userRepository.getUserProfile("test-uid-123") } returns Response.Success(
            User(uid = "test-uid-123", notificationsEnabled = true, highContrastEnabled = false)
        )
        return userRepository
    }
}
