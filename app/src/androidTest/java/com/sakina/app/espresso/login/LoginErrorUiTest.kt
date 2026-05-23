@file:Suppress("DEPRECATION", "SameParameterValue", "UNUSED_PARAMETER", "unused")

package com.sakina.app.espresso.login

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
class LoginErrorUiTest {
@get:Rule(order = 0)
    val hiltRule = HiltAndroidRule(this)

    @get:Rule(order = 1)
    val composeRule = createAndroidComposeRule<HiltTestActivity>()

    private val testEmail = "test@example.com"
    private val testPassword = "sakina123"

    @Before
    fun setUp() {
        hiltRule.inject()
    }

    @Test
        fun `wrong login shows error`() {
        // Checks the login screen shows a clear error for bad credentials.
            val authRepository = mockk<AuthRepository>()
            coEvery { authRepository.signIn(testEmail, testPassword) } returns
                    Response.Failure(IllegalArgumentException("invalid-credential"))
            val vm = LoginViewModel(authRepository)
    
            composeRule.setContent {
                LoginScreen(onNavigateToSignup = {}, onNavigateToVerify = {}, onNavigateToHome = {}, vm = vm)
            }
    
            composeRule.onNodeWithTag("login_email_field").performTextInput(testEmail)
            composeRule.onNodeWithTag("login_password_field").performTextInput(testPassword)
            composeRule.onNodeWithTag("login_sign_in_button").performClick()
            composeRule.waitForIdle()
    
            composeRule.onNodeWithText("Email or password is incorrect").assertIsDisplayed()
        }
}

