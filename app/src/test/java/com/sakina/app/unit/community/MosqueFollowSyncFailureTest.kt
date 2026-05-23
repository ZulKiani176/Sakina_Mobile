package com.sakina.app.unit.community

import androidx.lifecycle.SavedStateHandle
import com.google.firebase.auth.FirebaseUser
import com.sakina.app.MainDispatcherRule
import com.sakina.app.data.auth.AuthRepository
import com.sakina.app.data.auth.Response
import com.sakina.app.data.mosque.Mosque
import com.sakina.app.data.mosque.MosqueRepository
import com.sakina.app.data.user.FieldUpdate
import com.sakina.app.data.user.User
import com.sakina.app.data.user.UserRepository
import com.sakina.app.presentation.screens.community.MosqueDetailViewModel
import io.mockk.coEvery
import io.mockk.every
import io.mockk.mockk
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test

@OptIn(ExperimentalCoroutinesApi::class)
class MosqueFollowSyncFailureTest {
@get:Rule
    val mainDispatcherRule = MainDispatcherRule()

    private val testUid = "test-uid-123"
    private val mosqueId = "mosque-1"

    private fun createViewModel(
        userRepository: UserRepository,
        mosqueRepository: MosqueRepository
    ): MosqueDetailViewModel {
        val authRepository = mockk<AuthRepository>()
        every { authRepository.currentUser } returns mockFirebaseUser()
        return MosqueDetailViewModel(
            authRepository = authRepository,
            userRepository = userRepository,
            mosqueRepository = mosqueRepository,
            savedStateHandle = SavedStateHandle()
        )
    }

    private fun mockMosqueRepository(): MosqueRepository {
        val mosqueRepository = mockk<MosqueRepository>()
        coEvery { mosqueRepository.getMosque(mosqueId) } returns Response.Success(
            Mosque(mosqueId = mosqueId, name = "Central Mosque", followerCount = 10)
        )
        every { mosqueRepository.observeAnnouncements(mosqueId) } returns flowOf(Response.Success(emptyList()))
        return mosqueRepository
    }

    private fun mockFirebaseUser(): FirebaseUser {
        val firebaseUser = mockk<FirebaseUser>()
        every { firebaseUser.uid } returns testUid
        return firebaseUser
    }

    @Test
        fun `counter failure keeps follow`() = runTest {
        // Checks that a follower count sync failure does not undo the user follow state.
            val userRepository = mockk<UserRepository>()
            val mosqueRepository = mockMosqueRepository()
            coEvery { userRepository.getUserProfile(testUid) } returns
                    Response.Success(User(uid = testUid, followedMosqueId = null))
            coEvery {
                userRepository.updateUserProfile(
                    uid = testUid,
                    followedMosqueId = FieldUpdate.SetTo(mosqueId)
                )
            } returns Response.Success(Unit)
            coEvery { mosqueRepository.adjustFollowerCount(mosqueId, 1) } returns
                    Response.Failure(IllegalStateException("network"))
            val vm = createViewModel(userRepository = userRepository, mosqueRepository = mosqueRepository)
    
            vm.loadForInline(mosqueId)
            vm.toggleFollow()
    
            assertTrue(vm.uiState.isFollowing)
            assertEquals("Updated follow but counter sync failed", vm.uiState.errorMessage)
        }
}
