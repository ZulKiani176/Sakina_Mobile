package com.sakina.app.presentation.screens.community

import androidx.compose.runtime.mutableStateOf
import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.sakina.app.data.auth.AuthRepository
import com.sakina.app.data.auth.Response
import com.sakina.app.data.mosque.MosqueRepository
import com.sakina.app.data.user.FieldUpdate
import com.sakina.app.data.user.UserRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.launch

import androidx.compose.runtime.getValue
import androidx.compose.runtime.setValue
@HiltViewModel
class MosqueDetailViewModel @Inject constructor(
    private val authRepository: AuthRepository,
    private val userRepository: UserRepository,
    private val mosqueRepository: MosqueRepository,
    savedStateHandle: SavedStateHandle
) : ViewModel() {

    var uiState by mutableStateOf(MosqueDetailUIState())
        private set

    private var currentMosqueId: String? = null

    init {
        val mosqueId = savedStateHandle.get<String>("mosqueId")
        if (!mosqueId.isNullOrBlank()) {
            loadMosque(mosqueId)
        }
    }

    

    fun loadForInline(mosqueId: String?) {
        if (mosqueId.isNullOrBlank()) {
            uiState = MosqueDetailUIState(isLoading = false)
            currentMosqueId = null
            return
        }
        if (currentMosqueId == mosqueId) return
        loadMosque(mosqueId)
    }

    private fun loadMosque(mosqueId: String) {
        currentMosqueId = mosqueId
        uiState = uiState.copy(isLoading = true, errorMessage = null)

        
        viewModelScope.launch {
            when (val response = mosqueRepository.getMosque(mosqueId)) {
                is Response.Success -> {
                    uiState = uiState.copy(mosque = response.data, isLoading = false)
                }
                is Response.Failure -> {
                    uiState = uiState.copy(
                        isLoading = false,
                        errorMessage = "Could not load mosque"
                    )
                    return@launch
                }
                Response.Loading -> Unit
            }
        }

        
        viewModelScope.launch {
            mosqueRepository.observeAnnouncements(mosqueId).collectLatest { response ->
                if (response is Response.Success) {
                    uiState = uiState.copy(announcements = response.data)
                }
            }
        }

        
        viewModelScope.launch {
            val uid = authRepository.currentUser?.uid ?: return@launch
            when (val res = userRepository.getUserProfile(uid)) {
                is Response.Success -> {
                    uiState = uiState.copy(isFollowing = res.data.followedMosqueId == mosqueId)
                }
                is Response.Failure -> Unit
                Response.Loading -> Unit
            }
        }
    }

    fun toggleFollow() {
        val mosqueId = currentMosqueId ?: return
        val uid = authRepository.currentUser?.uid ?: return
        if (uiState.isFollowProcessing) return

        val wasFollowing = uiState.isFollowing
        uiState = uiState.copy(
            isFollowProcessing = true,
            errorMessage = null,
            statusMessage = null
        )

        viewModelScope.launch {
            
            
            
            val newFollowedValue: String? = if (wasFollowing) null else mosqueId
            val userUpdate = userRepository.updateUserProfile(
                uid = uid,
                followedMosqueId = FieldUpdate.SetTo(newFollowedValue)
            )

            if (userUpdate is Response.Failure) {
                uiState = uiState.copy(
                    isFollowProcessing = false,
                    errorMessage = "Could not update follow"
                )
                return@launch
            }

            
            val delta = if (wasFollowing) -1 else 1
            val countUpdate = mosqueRepository.adjustFollowerCount(mosqueId, delta)

            uiState = when (countUpdate) {
                is Response.Success -> {
                    val updatedMosque = uiState.mosque?.copy(
                        followerCount = (uiState.mosque!!.followerCount + delta).coerceAtLeast(0)
                    )
                    uiState.copy(
                        isFollowing = !wasFollowing,
                        isFollowProcessing = false,
                        mosque = updatedMosque,
                        statusMessage = if (wasFollowing) "Unfollowed" else "Following"
                    )
                }
                is Response.Failure -> uiState.copy(
                    isFollowProcessing = false,
                    isFollowing = !wasFollowing, 
                    errorMessage = "Updated follow but counter sync failed"
                )
                Response.Loading -> uiState
            }
        }
    }
}