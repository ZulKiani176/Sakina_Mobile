@file:Suppress("DEPRECATION")

package com.sakina.app.espresso.admin

import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.assertIsNotEnabled
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.test.onNodeWithText
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.google.firebase.auth.FirebaseUser
import com.sakina.app.HiltTestActivity
import com.sakina.app.data.admin.AdminAuditRepository
import com.sakina.app.data.auth.AuthRepository
import com.sakina.app.data.auth.Response
import com.sakina.app.data.mosque.MosqueRepository
import com.sakina.app.data.user.User
import com.sakina.app.data.user.UserRepository
import com.sakina.app.data.user.UserRole
import com.sakina.app.presentation.screens.admin.AdminUsersScreen
import com.sakina.app.presentation.screens.admin.AdminUsersViewModel
import dagger.hilt.android.testing.HiltAndroidRule
import dagger.hilt.android.testing.HiltAndroidTest
import io.mockk.every
import io.mockk.mockk
import kotlinx.coroutines.flow.flowOf
import org.junit.Before
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith

@HiltAndroidTest
@RunWith(AndroidJUnit4::class)
class AdminSelfProtectionUiTest {
    @get:Rule(order = 0)
    val hiltRule = HiltAndroidRule(this)

    @get:Rule(order = 1)
    val composeRule = createAndroidComposeRule<HiltTestActivity>()

    @Before
    fun setUp() {
        hiltRule.inject()
    }

    @Test
    fun currentAdminCannotDeleteOwnProfile() {
        val vm = AdminUsersViewModel(
            authRepository = mockAuthRepository(),
            userRepository = mockUserRepository(),
            mosqueRepository = mockMosqueRepository(),
            adminAuditRepository = mockk(relaxed = true)
        )

        composeRule.setContent {
            AdminUsersScreen(onOpenDrawer = {}, vm = vm)
        }

        composeRule.onNodeWithText("Current admin account").assertIsDisplayed()
        composeRule.onNodeWithText("Delete profile").assertIsNotEnabled()
    }

    private fun mockAuthRepository(): AuthRepository {
        val authRepository = mockk<AuthRepository>()
        val firebaseUser = mockk<FirebaseUser>()
        every { firebaseUser.uid } returns "admin-uid"
        every { authRepository.currentUser } returns firebaseUser
        return authRepository
    }

    private fun mockUserRepository(): UserRepository {
        val userRepository = mockk<UserRepository>(relaxed = true)
        every { userRepository.observeAllUsers() } returns flowOf(
            Response.Success(
                listOf(
                    User(
                        uid = "admin-uid",
                        email = "admin@example.com",
                        displayName = "Admin User",
                        role = UserRole.ADMIN
                    )
                )
            )
        )
        return userRepository
    }

    private fun mockMosqueRepository(): MosqueRepository {
        val mosqueRepository = mockk<MosqueRepository>(relaxed = true)
        every { mosqueRepository.observeAllMosques() } returns flowOf(Response.Success(emptyList()))
        return mosqueRepository
    }
}
