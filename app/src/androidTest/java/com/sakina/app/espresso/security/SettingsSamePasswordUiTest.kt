@file:Suppress("DEPRECATION")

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
class SettingsSamePasswordUiTest {
    @get:Rule(order = 0)
    val hiltRule = HiltAndroidRule(this)

    @get:Rule(order = 1)
    val composeRule = createAndroidComposeRule<HiltTestActivity>()

    @Before
    fun setUp() {
        hiltRule.inject()
    }

    @Test
    fun samePasswordIsRejected() {
        composeRule.setContent {
            SettingsScreen(onNavigateBack = {}, vm = createSettingsViewModel())
        }

        composeRule.onNodeWithTag("settings_current_password_field").performTextInput("samepass1")
        composeRule.onNodeWithTag("settings_new_password_field").performTextInput("samepass1")
        composeRule.onNodeWithTag("settings_confirm_password_field").performTextInput("samepass1")
        composeRule.onNodeWithTag("settings_update_password_button").performClick()

        composeRule.onNodeWithText("Choose a password you have not used here").assertIsDisplayed()
    }
}
