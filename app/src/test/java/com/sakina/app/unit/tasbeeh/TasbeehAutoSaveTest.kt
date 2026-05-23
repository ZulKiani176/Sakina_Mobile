package com.sakina.app.unit.tasbeeh

import com.google.firebase.auth.FirebaseUser
import com.sakina.app.MainDispatcherRule
import com.sakina.app.data.auth.AuthRepository
import com.sakina.app.data.auth.Response
import com.sakina.app.data.tasbeeh.TasbeehRepository
import com.sakina.app.data.tasbeeh.TasbeehSession
import com.sakina.app.presentation.screens.tasbeeh.TasbeehViewModel
import io.mockk.coEvery
import io.mockk.coVerify
import io.mockk.every
import io.mockk.mockk
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.emptyFlow
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test

@OptIn(ExperimentalCoroutinesApi::class)
class TasbeehAutoSaveTest {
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
        fun `target saves once`() = runTest {
        // Checks that reaching the target saves one session only.
            val repository = mockk<TasbeehRepository>()
            coEvery { repository.saveSession(eq(testUid), any()) } answers {
                Response.Success(secondArg<TasbeehSession>())
            }
            every { repository.observeSessions(any()) } returns emptyFlow()
            val vm = createViewModel(currentUser = mockFirebaseUser(), tasbeehRepository = repository)
            vm.onTargetTextChange("2")
    
            vm.increment()
            vm.increment()
            vm.increment()
    
            coVerify(exactly = 1) { repository.saveSession(eq(testUid), any()) }
            assertTrue(vm.uiState.hasSavedCurrentSession)
        }
}
