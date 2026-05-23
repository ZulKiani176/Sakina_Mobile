package com.sakina.app.unit.tasbeeh

import com.google.firebase.auth.FirebaseUser
import com.sakina.app.MainDispatcherRule
import com.sakina.app.data.auth.AuthRepository
import com.sakina.app.data.tasbeeh.DhikrType
import com.sakina.app.data.tasbeeh.TasbeehRepository
import com.sakina.app.presentation.screens.tasbeeh.TasbeehViewModel
import io.mockk.every
import io.mockk.mockk
import kotlinx.coroutines.ExperimentalCoroutinesApi
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test

@OptIn(ExperimentalCoroutinesApi::class)
class CustomDhikrLabelTest {
@get:Rule
    val mainDispatcherRule = MainDispatcherRule()

    private val testUid = "test-uid-123"

    private fun createViewModel(
        currentUser: FirebaseUser?,
        tasbeehRepository: TasbeehRepository = mockk(relaxed = true)
    ): TasbeehViewModel {
        val authRepository = mockk<AuthRepository>()
        every { authRepository.currentUser } returns currentUser
        return TasbeehViewModel(authRepository, tasbeehRepository)
    }

    private fun mockFirebaseUser(): FirebaseUser {
        val firebaseUser = mockk<FirebaseUser>()
        every { firebaseUser.uid } returns testUid
        return firebaseUser
    }

    @Test
        fun `custom dhikr needs label`() {
        // Checks that a custom dhikr session cannot save without a label.
            val vm = createViewModel(currentUser = mockFirebaseUser())
            vm.onChange(selectedDhikrType = DhikrType.CUSTOM)
            vm.increment()
    
            vm.saveCompletedSession()
    
            assertEquals("Enter a custom dhikr name to save this session", vm.uiState.errorMessage)
        }
}
