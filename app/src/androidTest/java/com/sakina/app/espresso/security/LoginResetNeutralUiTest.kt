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
import com.sakina.app.presentation.screens.login.LoginScreen
import com.sakina.app.presentation.screens.login.LoginViewModel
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
class LoginResetNeutralUiTest {
    @get:Rule(order = 0)
    val hiltRule = HiltAndroidRule(this)

    @get:Rule(order = 1)
    val composeRule = createAndroidComposeRule<HiltTestActivity>()

    @Before
    fun setUp() {
        hiltRule.inject()
    }

    @Test
    fun resetMessageIsNeutral() {
        val authRepository = mockk<AuthRepository>()
        coEvery { authRepository.sendPasswordReset("missing@example.com") } returns
                Response.Failure(IllegalArgumentException("user-not-found"))
        val vm = LoginViewModel(authRepository)

        composeRule.setContent {
            LoginScreen(onNavigateToSignup = {}, onNavigateToVerify = {}, onNavigateToHome = {}, vm = vm)
        }

        composeRule.onNodeWithTag("login_email_field").performTextInput("missing@example.com")
        composeRule.onNodeWithTag("login_forgot_password_button").performClick()
        composeRule.waitForIdle()

        composeRule.onNodeWithText("If an account exists, a reset email has been sent").assertIsDisplayed()
    }
}
