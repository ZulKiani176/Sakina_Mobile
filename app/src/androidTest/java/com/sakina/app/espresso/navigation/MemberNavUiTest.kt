@file:Suppress("DEPRECATION", "SameParameterValue", "UNUSED_PARAMETER", "unused")

package com.sakina.app.espresso.navigation

import androidx.compose.foundation.layout.Column
import androidx.compose.material3.Text
import androidx.compose.ui.test.assertCountEquals
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.test.onAllNodesWithText
import androidx.compose.ui.test.onNodeWithText
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.sakina.app.HiltTestActivity
import com.sakina.app.data.user.UserRole
import com.sakina.app.navigation.NavScreen
import com.sakina.app.presentation.components.BottomNavBar
import dagger.hilt.android.testing.HiltAndroidRule
import dagger.hilt.android.testing.HiltAndroidTest
import org.junit.Before
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith

@HiltAndroidTest
@RunWith(AndroidJUnit4::class)
class MemberNavUiTest {
@get:Rule(order = 0)
    val hiltRule = HiltAndroidRule(this)

    @get:Rule(order = 1)
    val composeRule = createAndroidComposeRule<HiltTestActivity>()

    @Before
    fun setUp() {
        hiltRule.inject()
    }

    private fun setBottomNav(role: UserRole) {
        composeRule.setContent {
            val navController = rememberNavController()
            Column {
                NavHost(navController = navController, startDestination = NavScreen.Home.route) {
                    composable(NavScreen.Home.route) { Text("Home screen") }
                    composable(NavScreen.Tasbeeh.route) { Text("Tasbeeh screen") }
                    composable(NavScreen.Qibla.route) { Text("Qibla screen") }
                    composable(NavScreen.Prayers.route) { Text("Prayers screen") }
                    composable(NavScreen.Community.route) { Text("Community screen") }
                    composable(NavScreen.ManageMosque.route) { Text("Manage screen") }
                    composable(NavScreen.AdminHome.route) { Text("Admin screen") }
                    composable(NavScreen.AdminPendingQueue.route) { Text("Queue screen") }
                    composable(NavScreen.AdminUsers.route) { Text("Users screen") }
                }
                BottomNavBar(navController = navController, role = role)
            }
        }
    }

    @Test
        fun `member tabs visible`() {
        // Checks the member bottom navigation shows the member destinations.
            setBottomNav(UserRole.MEMBER)
    
            composeRule.onNodeWithText("Home").assertIsDisplayed()
            composeRule.onNodeWithText("Tasbeeh").assertIsDisplayed()
            composeRule.onNodeWithText("Qibla").assertIsDisplayed()
            composeRule.onNodeWithText("Prayers").assertIsDisplayed()
            composeRule.onNodeWithText("Community").assertIsDisplayed()
        }

    @Test
    fun memberDoesNotSeeAdminTabs() {
        setBottomNav(UserRole.MEMBER)

        composeRule.onAllNodesWithText("Admin").assertCountEquals(0)
        composeRule.onAllNodesWithText("Queue").assertCountEquals(0)
        composeRule.onAllNodesWithText("Users").assertCountEquals(0)
    }
}

