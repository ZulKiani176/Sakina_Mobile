package com.sakina.app.unit.security

import com.google.firebase.auth.FirebaseUser
import com.sakina.app.data.admin.AdminAuditRepository
import com.sakina.app.data.auth.AuthRepository
import com.sakina.app.data.auth.Response
import com.sakina.app.data.mosque.MosqueRepository
import com.sakina.app.data.user.User
import com.sakina.app.data.user.UserRepository
import com.sakina.app.data.user.UserRole
import com.sakina.app.presentation.screens.admin.AdminUsersViewModel
import com.sakina.app.presentation.screens.settings.SettingsViewModel
import io.mockk.coEvery
import io.mockk.every
import io.mockk.mockk
import kotlinx.coroutines.flow.flowOf

internal fun createAdminUsersViewModel(): AdminUsersViewModel {
    val authRepository = mockk<AuthRepository>()
    val userRepository = mockk<UserRepository>(relaxed = true)
    val mosqueRepository = mockk<MosqueRepository>(relaxed = true)
    val auditRepository = mockk<AdminAuditRepository>(relaxed = true)
    val firebaseUser = mockk<FirebaseUser>()
    every { firebaseUser.uid } returns "admin-uid"
    every { authRepository.currentUser } returns firebaseUser
    every { userRepository.observeAllUsers() } returns flowOf(
        Response.Success(listOf(User(uid = "admin-uid", role = UserRole.ADMIN)))
    )
    return AdminUsersViewModel(authRepository, userRepository, mosqueRepository, auditRepository)
}

internal fun createSettingsViewModel(): SettingsViewModel {
    val authRepository = mockk<AuthRepository>()
    val userRepository = mockk<UserRepository>(relaxed = true)
    val firebaseUser = mockk<FirebaseUser>()
    every { firebaseUser.uid } returns "test-uid-123"
    every { authRepository.currentUser } returns firebaseUser
    coEvery { userRepository.getUserProfile("test-uid-123") } returns Response.Success(
        User(uid = "test-uid-123", notificationsEnabled = true, highContrastEnabled = false)
    )
    return SettingsViewModel(authRepository, userRepository)
}
