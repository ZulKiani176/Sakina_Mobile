package com.sakina.app.unit.admin

import com.google.firebase.auth.FirebaseUser
import com.sakina.app.MainDispatcherRule
import com.sakina.app.data.admin.AdminAuditRepository
import com.sakina.app.data.auth.AuthRepository
import com.sakina.app.data.auth.Response
import com.sakina.app.data.mosque.Mosque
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
class DeleteMosqueAuditTest {
    @get:Rule
    val mainDispatcherRule = MainDispatcherRule()

    private val adminUid = "admin-uid"
    private val imamUid = "imam-uid"
    private val mosque = Mosque(
        mosqueId = "mosque-123",
        name = "Test Mosque",
        address = "1 Test Road",
        imamId = imamUid
    )

    @Test
    fun `delete mosque logs audit entry`() = runTest {
        // Checks that admin mosque deletion records an audit entry.
        val authRepository = mockAuthRepository()
        val userRepository = mockUserRepository()
        val mosqueRepository = mockk<MosqueRepository>(relaxed = true)
        val auditRepository = mockk<AdminAuditRepository>()
        every { mosqueRepository.observeAllMosques() } returns flowOf(Response.Success(listOf(mosque)))
        coEvery { mosqueRepository.deleteMosqueAsAdmin(mosque) } returns Response.Success(Unit)
        coEvery {
            auditRepository.recordAdminAction(
                adminUid = adminUid,
                action = "MOSQUE_DELETED",
                detail = "Deleted mosque Test Mosque and demoted owning Imam",
                targetUid = imamUid,
                targetId = "mosque-123"
            )
        } returns Response.Success(Unit)
        val vm = AdminUsersViewModel(
            authRepository = authRepository,
            userRepository = userRepository,
            mosqueRepository = mosqueRepository,
            adminAuditRepository = auditRepository
        )

        vm.deleteMosque(mosque)

        coVerify {
            auditRepository.recordAdminAction(
                adminUid = adminUid,
                action = "MOSQUE_DELETED",
                detail = "Deleted mosque Test Mosque and demoted owning Imam",
                targetUid = imamUid,
                targetId = "mosque-123"
            )
        }
        assertEquals("Mosque deleted and Imam changed to Member", vm.uiState.statusMessage)
    }

    private fun mockAuthRepository(): AuthRepository {
        val authRepository = mockk<AuthRepository>()
        val firebaseUser = mockk<FirebaseUser>()
        every { firebaseUser.uid } returns adminUid
        every { authRepository.currentUser } returns firebaseUser
        return authRepository
    }

    private fun mockUserRepository(): UserRepository {
        val userRepository = mockk<UserRepository>(relaxed = true)
        every { userRepository.observeAllUsers() } returns flowOf(
            Response.Success(listOf(User(uid = adminUid, role = UserRole.ADMIN)))
        )
        return userRepository
    }
}
