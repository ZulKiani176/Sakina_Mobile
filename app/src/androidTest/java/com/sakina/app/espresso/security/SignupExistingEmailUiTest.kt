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
import com.sakina.app.data.auth.AuthRepository
import com.sakina.app.data.auth.Response
import com.sakina.app.presentation.screens.signup.SignupScreen
import com.sakina.app.presentation.screens.signup.SignupViewModel
import dagger.hilt.android.testing.HiltAndroidRule
import dagger.hilt.android.testing.HiltAndroidTest
import io.mockk.coEvery
import io.mockk.mockk
import org.junit.Before
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith

@HiltAndroidTest
@RunWith(AndroidJUnit4::class)
class SignupExistingEmailUiTest {
    @get:Rule(order = 0)
    val hiltRule = HiltAndroidRule(this)

    @get:Rule(order = 1)
    val composeRule = createAndroidComposeRule<HiltTestActivity>()

    @Before
    fun setUp() {
        hiltRule.inject()
    }

    @Test
    fun existingEmailShowsSafeMessage() {
        val authRepository = mockk<AuthRepository>()
        coEvery { authRepository.signUp("test@example.com", "sakina123") } returns
                Response.Failure(IllegalArgumentException("email address is already in use"))
        val vm = SignupViewModel(authRepository, mockk(relaxed = true))

        composeRule.setContent {
            SignupScreen(onNavigateToVerify = {}, onNavigateBack = {}, vm = vm)
        }

        composeRule.onNodeWithTag("signup_display_name_field").performTextInput("Test User")
        composeRule.onNodeWithTag("signup_email_field").performTextInput("test@example.com")
        composeRule.onNodeWithTag("signup_password_field").performTextInput("sakina123")
        composeRule.onNodeWithTag("signup_confirm_password_field").performTextInput("sakina123")
        composeRule.onNodeWithTag("signup_create_button").performClick()
        composeRule.waitForIdle()

        composeRule.onNodeWithText("An account with this email already exists").assertIsDisplayed()
    }
}
