@file:Suppress("DEPRECATION")

package com.sakina.app.espresso.admin

import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.google.firebase.auth.FirebaseUser
import com.sakina.app.HiltTestActivity
import com.sakina.app.data.admin.AdminAuditRepository
import com.sakina.app.data.auth.AuthRepository
import com.sakina.app.data.auth.Response
import com.sakina.app.data.mosque.Mosque
import com.sakina.app.data.mosque.MosqueRepository
import com.sakina.app.data.user.User
import com.sakina.app.data.user.UserRepository
import com.sakina.app.data.user.UserRole
import com.sakina.app.presentation.screens.admin.AdminUsersScreen
import com.sakina.app.presentation.screens.admin.AdminUsersViewModel
import dagger.hilt.android.testing.HiltAndroidRule
import dagger.hilt.android.testing.HiltAndroidTest
import io.mockk.coEvery
import io.mockk.every
import io.mockk.mockk
import kotlinx.coroutines.flow.flowOf
import org.junit.Before
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith

@HiltAndroidTest
@RunWith(AndroidJUnit4::class)
class AdminDeleteMosqueUiTest {
    @get:Rule(order = 0)
    val hiltRule = HiltAndroidRule(this)

    @get:Rule(order = 1)
    val composeRule = createAndroidComposeRule<HiltTestActivity>()

    @Before
    fun setUp() {
        hiltRule.inject()
    }

    @Test
    fun adminCanDeleteMosqueFromControls() {
        val mosque = Mosque(
            mosqueId = "mosque-1",
            name = "Test Mosque",
            address = "1 Test Road",
            imamId = "imam-uid",
            followerCount = 2
        )
        val mosqueRepository = mockk<MosqueRepository>(relaxed = true)
        every { mosqueRepository.observeAllMosques() } returns flowOf(Response.Success(listOf(mosque)))
        coEvery { mosqueRepository.deleteMosqueAsAdmin(mosque) } returns Response.Success(Unit)
        val auditRepository = mockk<AdminAuditRepository>(relaxed = true)
        coEvery { auditRepository.recordAdminAction(any(), any(), any(), any(), any()) } returns Response.Success(Unit)
        val vm = AdminUsersViewModel(
            authRepository = mockAuthRepository(),
            userRepository = mockUserRepository(),
            mosqueRepository = mosqueRepository,
            adminAuditRepository = auditRepository
        )

        composeRule.setContent {
            AdminUsersScreen(onOpenDrawer = {}, vm = vm)
        }

        composeRule.onNodeWithText("Delete mosque and demote Imam").performScrollTo().performClick()
        composeRule.onNodeWithText("Delete mosque?").assertIsDisplayed()
        composeRule.onNodeWithText("Delete mosque").performClick()
        composeRule.waitForIdle()

        composeRule.onNodeWithText("Mosque deleted and Imam changed to Member").assertIsDisplayed()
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
            Response.Success(listOf(User(uid = "admin-uid", role = UserRole.ADMIN)))
        )
        return userRepository
    }
}
