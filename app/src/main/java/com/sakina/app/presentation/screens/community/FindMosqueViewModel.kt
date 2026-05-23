package com.sakina.app.presentation.screens.community

import androidx.compose.runtime.mutableStateOf
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.sakina.app.data.auth.AuthRepository
import com.sakina.app.data.auth.Response
import com.sakina.app.data.mosque.MosqueRepository
import com.sakina.app.data.user.UserRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.launch

import androidx.compose.runtime.getValue
import androidx.compose.runtime.setValue
@HiltViewModel
class FindMosqueViewModel @Inject constructor(
    private val authRepository: AuthRepository,
    private val userRepository: UserRepository,
    private val mosqueRepository: MosqueRepository
) : ViewModel() {

    var uiState by mutableStateOf(FindMosqueUIState())
        private set

    init {
        observeMosques()
        loadFollowedMosque()
    }

    private fun observeMosques() {
        viewModelScope.launch {
            mosqueRepository.observeAllMosques().collectLatest { response ->
                uiState = when (response) {
                    Response.Loading -> uiState.copy(isLoading = true)
                    is Response.Success -> uiState.copy(
                        mosques = response.data,
                        isLoading = false,
                        errorMessage = null
                    )
                    is Response.Failure -> uiState.copy(
                        isLoading = false,
                        errorMessage = friendlyError(response.e)
                    )
                }
            }
        }
    }

    private fun loadFollowedMosque() {
        val uid = authRepository.currentUser?.uid ?: return
        viewModelScope.launch {
            when (val res = userRepository.getUserProfile(uid)) {
                is Response.Success -> {
                    uiState = uiState.copy(followedMosqueId = res.data.followedMosqueId)
                }
                is Response.Failure -> Unit
                Response.Loading -> Unit
            }
        }
    }

    fun onSearchQueryChange(value: String) {
        uiState = uiState.copy(searchQuery = value)
    }

    

    fun refreshFollowedMosque() {
        loadFollowedMosque()
    }

    private fun friendlyError(e: Throwable): String = when {
        e.message?.contains("network", ignoreCase = true) == true ->
            "Network error, check your connection"
        e.message?.contains("permission", ignoreCase = true) == true ->
            "You do not have permission to view mosques"
        else -> "Could not load mosques"
    }
}