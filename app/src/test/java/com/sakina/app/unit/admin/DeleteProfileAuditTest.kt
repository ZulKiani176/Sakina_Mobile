package com.sakina.app.unit.admin

import com.google.firebase.auth.FirebaseUser
import com.sakina.app.MainDispatcherRule
import com.sakina.app.data.admin.AdminAuditRepository
import com.sakina.app.data.auth.AuthRepository
import com.sakina.app.data.auth.Response
import com.sakina.app.data.mosque.MosqueRepository
import com.sakina.app.data.user.User
import com.sakina.app.data.user.UserRepository
import com.sakina.app.data.user.UserRole
import com.sakina.app.presentation.screens.admin.AdminUsersViewModel
import io.mockk.coEvery
import io.mockk.coVerify
import io.mockk.every
import io.mockk.mockk
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test

@OptIn(ExperimentalCoroutinesApi::class)
class DeleteProfileAuditTest {
@get:Rule
    val mainDispatcherRule = MainDispatcherRule()

    private val adminUid = "admin-uid"
    private val targetUid = "target-uid"

    private fun createViewModel(
        userRepository: UserRepository = mockUserRepository(),
        mosqueRepository: MosqueRepository = mockk(relaxed = true),
        adminAuditRepository: AdminAuditRepository = mockk(relaxed = true)
    ): AdminUsersViewModel {
        val authRepository = mockk<AuthRepository>()
        every { authRepository.currentUser } returns mockFirebaseUser()
        return AdminUsersViewModel(authRepository, userRepository, mosqueRepository, adminAuditRepository)
    }

    private fun mockUserRepository(): UserRepository {
        val userRepository = mockk<UserRepository>(relaxed = true)
        every { userRepository.observeAllUsers() } returns flowOf(
            Response.Success(listOf(User(uid = adminUid, role = UserRole.ADMIN)))
        )
        return userRepository
    }

    private fun mockFirebaseUser(): FirebaseUser {
        val user = mockk<FirebaseUser>()
        every { user.uid } returns adminUid
        return user
    }

    @Test
        fun `delete logs audit entry`() = runTest {
        // Checks that deleting a profile creates an admin audit log.
            val userRepository = mockUserRepository()
            val auditRepository = mockk<AdminAuditRepository>()
            coEvery { userRepository.deleteUserProfile(targetUid) } returns Response.Success(Unit)
            coEvery {
                auditRepository.recordAdminAction(adminUid, "USER_PROFILE_DELETED", "Deleted a Firestore user profile", targetUid, null)
            } returns Response.Success(Unit)
            every { auditRepository.observeRecentLogs(any()) } returns flowOf(Response.Success(emptyList()))
            val vm = createViewModel(userRepository = userRepository, adminAuditRepository = auditRepository)
    
            vm.deleteProfile(targetUid)
    
            coVerify {
                auditRepository.recordAdminAction(adminUid, "USER_PROFILE_DELETED", "Deleted a Firestore user profile", targetUid, null)
            }
            assertEquals("User profile deleted", vm.uiState.statusMessage)
        }
}
