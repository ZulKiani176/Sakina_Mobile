@file:Suppress("DEPRECATION", "SameParameterValue", "UNUSED_PARAMETER", "unused")

package com.sakina.app.espresso.security

import com.google.firebase.auth.FirebaseUser
import com.sakina.app.data.auth.AuthRepository
import com.sakina.app.data.auth.Response
import com.sakina.app.data.user.User
import com.sakina.app.data.user.UserRepository
import com.sakina.app.presentation.screens.settings.SettingsViewModel
import io.mockk.coEvery
import io.mockk.every
import io.mockk.mockk

internal fun createSettingsViewModel(): SettingsViewModel {
    val authRepository = mockk<AuthRepository>(relaxed = true)
    val userRepository = mockk<UserRepository>(relaxed = true)
    val firebaseUser = mockk<FirebaseUser>()
    every { firebaseUser.uid } returns "test-uid-123"
    every { authRepository.currentUser } returns firebaseUser
    coEvery { userRepository.getUserProfile("test-uid-123") } returns Response.Success(
        User(uid = "test-uid-123", notificationsEnabled = true, highContrastEnabled = false)
    )
    return SettingsViewModel(authRepository, userRepository)
}

