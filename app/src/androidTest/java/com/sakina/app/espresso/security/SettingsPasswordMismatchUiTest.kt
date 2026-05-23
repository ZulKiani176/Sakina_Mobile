@file:Suppress("DEPRECATION", "SameParameterValue", "UNUSED_PARAMETER", "unused")

package com.sakina.app.espresso.security

import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performTextInput
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.sakina.app.HiltTestActivity
import com.sakina.app.presentation.screens.settings.SettingsScreen
import dagger.hilt.android.testing.HiltAndroidRule
import dagger.hilt.android.testing.HiltAndroidTest
import org.junit.Before
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith

@HiltAndroidTest
@RunWith(AndroidJUnit4::class)
class SettingsPasswordMismatchUiTest {

    @get:Rule(order = 0)
    val hiltRule = HiltAndroidRule(this)

    @get:Rule(order = 1)
    val composeRule = createAndroidComposeRule<HiltTestActivity>()

    @Before
    fun setUp() {
        hiltRule.inject()
    }

    @Test
    fun `password mismatch shows error`() {
        // Checks account security form rejects mismatched new passwords.
        composeRule.setContent {
            SettingsScreen(onNavigateBack = {}, vm = createSettingsViewModel())
        }

        composeRule.onNodeWithTag("settings_current_password_field").performTextInput("oldpass123")
        composeRule.onNodeWithTag("settings_new_password_field").performTextInput("newpass123")
        composeRule.onNodeWithTag("settings_confirm_password_field").performTextInput("different123")
        composeRule.onNodeWithTag("settings_update_password_button").performClick()

        composeRule.onNodeWithText("New passwords do not match").assertIsDisplayed()
    }
}

