@file:Suppress("DEPRECATION")

package com.sakina.app.espresso.login

import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.assertIsNotEnabled
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performTextInput
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.sakina.app.HiltTestActivity
import com.sakina.app.presentation.screens.login.LoginScreen
import com.sakina.app.presentation.screens.login.LoginViewModel
import dagger.hilt.android.testing.HiltAndroidRule
import dagger.hilt.android.testing.HiltAndroidTest
import io.mockk.mockk
import org.junit.Before
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith

@HiltAndroidTest
@RunWith(AndroidJUnit4::class)
class LoginMalformedEmailUiTest {
    @get:Rule(order = 0)
    val hiltRule = HiltAndroidRule(this)

    @get:Rule(order = 1)
    val composeRule = createAndroidComposeRule<HiltTestActivity>()

    @Before
    fun setUp() {
        hiltRule.inject()
    }

    @Test
    fun malformedEmailDisablesLogin() {
        val vm = LoginViewModel(mockk(relaxed = true))

        composeRule.setContent {
            LoginScreen(onNavigateToSignup = {}, onNavigateToVerify = {}, onNavigateToHome = {}, vm = vm)
        }

        composeRule.onNodeWithTag("login_email_field").performTextInput("not-an-email")
        composeRule.onNodeWithTag("login_password_field").performTextInput("sakina123")

        composeRule.onNodeWithText("Enter a valid email address").assertIsDisplayed()
        composeRule.onNodeWithTag("login_sign_in_button").assertIsNotEnabled()
    }
}
