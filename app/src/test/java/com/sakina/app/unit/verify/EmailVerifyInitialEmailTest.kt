package com.sakina.app.unit.verify

import com.google.firebase.auth.FirebaseUser
import com.sakina.app.data.auth.AuthRepository
import com.sakina.app.presentation.screens.verify.EmailVerifyViewModel
import io.mockk.every
import io.mockk.mockk
import org.junit.Assert.assertEquals
import org.junit.Test

class EmailVerifyInitialEmailTest {
    @Test
    fun `email verify shows current email`() {
        // Checks that the verification screen starts with the signed-in user's email.
        val authRepository = mockk<AuthRepository>()
        val firebaseUser = mockk<FirebaseUser>()
        every { firebaseUser.email } returns "test@example.com"
        every { authRepository.currentUser } returns firebaseUser

        val vm = EmailVerifyViewModel(authRepository)

        assertEquals("test@example.com", vm.uiState.email)
    }
}
