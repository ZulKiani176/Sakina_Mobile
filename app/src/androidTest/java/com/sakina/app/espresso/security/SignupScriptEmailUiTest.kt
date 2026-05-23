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
import com.sakina.app.data.auth.AuthRepository
import com.sakina.app.data.user.UserRepository
import com.sakina.app.presentation.screens.signup.SignupScreen
import com.sakina.app.presentation.screens.signup.SignupViewModel
import dagger.hilt.android.testing.HiltAndroidRule
import dagger.hilt.android.testing.HiltAndroidTest
import io.mockk.mockk
import org.junit.Before
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith

@HiltAndroidTest
@RunWith(AndroidJUnit4::class)
class SignupScriptEmailUiTest {
    @get:Rule(order = 0)
    val hiltRule = HiltAndroidRule(this)

    @get:Rule(order = 1)
    val composeRule = createAndroidComposeRule<HiltTestActivity>()

    @Before
    fun setUp() {
        hiltRule.inject()
    }

    @Test
    fun scriptEmailIsRejected() {
        val vm = SignupViewModel(mockk(relaxed = true), mockk(relaxed = true))

        composeRule.setContent {
            SignupScreen(onNavigateToVerify = {}, onNavigateBack = {}, vm = vm)
        }

        composeRule.onNodeWithTag("signup_display_name_field").performTextInput("Security User")
        composeRule.onNodeWithTag("signup_email_field").performTextInput("<script>alert(1)</script>")
        composeRule.onNodeWithTag("signup_password_field").performTextInput("sakina123")
        composeRule.onNodeWithTag("signup_confirm_password_field").performTextInput("sakina123")

        composeRule.onNodeWithText("Enter a valid email address").assertIsDisplayed()
        composeRule.onNodeWithTag("signup_create_button").assertIsNotEnabled()
    }
}
