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
import io.mockk.every
import io.mockk.mockk
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.flowOf
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test

@OptIn(ExperimentalCoroutinesApi::class)
class BlockDirectImamRoleTest {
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
        fun `blocks direct imam role`() {
        // Checks that admins cannot assign IMAM directly outside the verification flow.
            val vm = createViewModel()
    
            vm.updateRole(targetUid, UserRole.IMAM)
    
            assertEquals("Imam roles must be handled through verification requests", vm.uiState.errorMessage)
        }
}
