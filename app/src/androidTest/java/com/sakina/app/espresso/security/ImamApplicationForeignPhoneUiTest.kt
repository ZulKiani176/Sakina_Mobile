@file:Suppress("DEPRECATION")

package com.sakina.app.espresso.security

import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.assertIsNotEnabled
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performTextInput
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.sakina.app.HiltTestActivity
import com.sakina.app.presentation.screens.verify.ImamApplicationFormScreen
import com.sakina.app.presentation.screens.verify.ImamApplicationViewModel
import dagger.hilt.android.testing.HiltAndroidRule
import dagger.hilt.android.testing.HiltAndroidTest
import io.mockk.mockk
import org.junit.Before
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith

@HiltAndroidTest
@RunWith(AndroidJUnit4::class)
class ImamApplicationForeignPhoneUiTest {
    @get:Rule(order = 0)
    val hiltRule = HiltAndroidRule(this)

    @get:Rule(order = 1)
    val composeRule = createAndroidComposeRule<HiltTestActivity>()

    @Before
    fun setUp() {
        hiltRule.inject()
    }

    @Test
    fun foreignPhoneNumberIsRejected() {
        val vm = ImamApplicationViewModel(mockk(relaxed = true), mockk(relaxed = true))

        composeRule.setContent {
            ImamApplicationFormScreen(onNavigateBack = {}, onSubmitted = {}, vm = vm)
        }

        composeRule.onNodeWithTag("imam_application_mosque_name_field").performTextInput("Test Mosque")
        composeRule.onNodeWithTag("imam_application_mosque_address_field").performTextInput("1 Test Road")
        composeRule.onNodeWithTag("imam_application_contact_phone_field").performTextInput("+331234567890")

        composeRule.onNodeWithText("Use a UK phone number").assertIsDisplayed()
        composeRule.onNodeWithTag("imam_application_submit_button").assertIsNotEnabled()
    }
}
