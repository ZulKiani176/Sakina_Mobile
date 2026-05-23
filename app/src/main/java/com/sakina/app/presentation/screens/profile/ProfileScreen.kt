package com.sakina.app.presentation.screens.profile

import com.sakina.app.presentation.components.library.SakinaAccessibilityProvider
import com.sakina.app.presentation.components.library.sakinaScreenBackground

import com.sakina.app.ui.theme.SakinaColors

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.ArrowBack
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.mutableStateOf
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.sakina.app.data.auth.AuthRepository
import com.sakina.app.data.auth.Response
import com.sakina.app.data.user.FieldUpdate
import com.sakina.app.data.user.User
import com.sakina.app.data.user.UserRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.launch
import javax.inject.Inject

import androidx.compose.runtime.getValue
import androidx.compose.runtime.setValue
@HiltViewModel
class ProfileViewModel @Inject constructor(
    private val authRepository: AuthRepository,
    private val userRepository: UserRepository
) : ViewModel() {

    var user by mutableStateOf<User?>(null)
        private set
    var displayNameDraft by mutableStateOf("")
        private set
    var isSaving by mutableStateOf(false)
        private set
    var errorMessage by mutableStateOf<String?>(null)
        private set
    var savedMessage by mutableStateOf<String?>(null)
        private set

    init {
        load()
    }

    private fun load() {
        val uid = authRepository.currentUser?.uid ?: return
        viewModelScope.launch {
            when (val res = userRepository.getUserProfile(uid)) {
                is Response.Success -> {
                    user = res.data
                    displayNameDraft = res.data.displayName
                }
                is Response.Failure -> errorMessage = "Could not load profile"
                Response.Loading -> Unit
            }
        }
    }

    fun onDisplayNameChange(value: String) {
        displayNameDraft = value
        savedMessage = null
        errorMessage = null
    }

    fun saveProfile() {
        val uid = authRepository.currentUser?.uid ?: return
        if (displayNameDraft.isBlank()) {
            errorMessage = "Name cannot be empty"
            return
        }
        isSaving = true
        savedMessage = null
        errorMessage = null
        viewModelScope.launch {
            when (userRepository.updateUserProfile(
                uid = uid,
                displayName = FieldUpdate.SetTo(displayNameDraft.trim())
            )) {
                is Response.Success -> {
                    isSaving = false
                    savedMessage = "Profile saved"
                    user = user?.copy(displayName = displayNameDraft.trim())
                }
                is Response.Failure -> {
                    isSaving = false
                    errorMessage = "Save failed. Try again."
                }
                Response.Loading -> Unit
            }
        }
    }
}

@Composable
fun ProfileScreen(
    onNavigateBack: () -> Unit,
    vm: ProfileViewModel = hiltViewModel()
) {
    SakinaAccessibilityProvider(highContrastEnabled = vm.user?.highContrastEnabled == true) {
        BoxWithConstraints(
            modifier = Modifier
                .fillMaxSize()
                .sakinaScreenBackground()
        ) {
            if (maxWidth < 600.dp) {
                ProfilePhoneLayout(vm = vm, onNavigateBack = onNavigateBack)
            } else {
                ProfileTabletLayout(vm = vm, onNavigateBack = onNavigateBack)
            }
        }
    }
}

@Composable
private fun ProfilePhoneLayout(
    vm: ProfileViewModel,
    onNavigateBack: () -> Unit
) {
    Column(modifier = Modifier.fillMaxSize()) {
        ProfileTopBar(onNavigateBack = onNavigateBack)
        ProfileBody(vm = vm, modifier = Modifier.padding(24.dp))
    }
}

@Composable
private fun ProfileTabletLayout(
    vm: ProfileViewModel,
    onNavigateBack: () -> Unit
) {
    Column(modifier = Modifier.fillMaxSize()) {
        ProfileTopBar(onNavigateBack = onNavigateBack)
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 24.dp),
            contentAlignment = Alignment.TopCenter
        ) {
            ProfileBody(
                vm = vm,
                modifier = Modifier
                    .widthIn(max = 480.dp)
                    .fillMaxWidth()
                    .padding(vertical = 24.dp)
            )
        }
    }
}

@Composable
private fun ProfileTopBar(onNavigateBack: () -> Unit) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .statusBarsPadding()
            .padding(horizontal = 8.dp, vertical = 8.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        IconButton(onClick = onNavigateBack) {
            Icon(
                Icons.AutoMirrored.Outlined.ArrowBack,
                contentDescription = "Back",
                tint = SakinaColors.PrimaryGreen
            )
        }
        Text(
            text = "Profile",
            color = SakinaColors.PrimaryGreen,
            fontSize = 18.sp,
            fontWeight = FontWeight.SemiBold
        )
    }
}

@Composable
private fun ProfileBody(
    vm: ProfileViewModel,
    modifier: Modifier = Modifier
) {
    val user = vm.user

    if (user == null) {
        Box(modifier = modifier.fillMaxWidth(), contentAlignment = Alignment.Center) {
            CircularProgressIndicator(color = SakinaColors.AccentGold)
        }
        return
    }

    Column(modifier = modifier) {
        Surface(
            color = SakinaColors.PrimaryGreen,
            shape = CircleShape,
            modifier = Modifier
                .size(72.dp)
                .align(Alignment.CenterHorizontally)
        ) {
            Box(contentAlignment = Alignment.Center) {
                Text(
                    text = (user.displayName.firstOrNull()?.uppercase() ?: "?"),
                    color = SakinaColors.AccentGold,
                    fontSize = 28.sp,
                    fontWeight = FontWeight.Bold
                )
            }
        }

        Spacer(Modifier.height(24.dp))

        Text(
            text = "DISPLAY NAME",
            color = SakinaColors.MutedText,
            fontSize = 11.sp,
            fontWeight = FontWeight.Bold
        )
        OutlinedTextField(
            value = vm.displayNameDraft,
            onValueChange = { vm.onDisplayNameChange(it) },
            singleLine = true,
            modifier = Modifier
                .fillMaxWidth()
                .padding(top = 6.dp)
        )

        Spacer(Modifier.height(16.dp))

        Text(text = "EMAIL", color = SakinaColors.MutedText, fontSize = 11.sp, fontWeight = FontWeight.Bold)
        Text(
            text = user.email,
            color = SakinaColors.BodyText,
            fontSize = 14.sp,
            modifier = Modifier.padding(top = 4.dp)
        )

        Spacer(Modifier.height(16.dp))

        Text(text = "ROLE", color = SakinaColors.MutedText, fontSize = 11.sp, fontWeight = FontWeight.Bold)
        Text(
            text = user.role.name,
            color = SakinaColors.PrimaryGreen,
            fontSize = 14.sp,
            fontWeight = FontWeight.SemiBold,
            modifier = Modifier.padding(top = 4.dp)
        )

        vm.savedMessage?.let { msg ->
            Spacer(Modifier.height(12.dp))
            Text(text = msg, color = SakinaColors.SuccessGreen, fontSize = 13.sp)
        }
        vm.errorMessage?.let { err ->
            Spacer(Modifier.height(12.dp))
            Text(text = err, color = SakinaColors.ErrorRed, fontSize = 13.sp)
        }

        Spacer(Modifier.height(24.dp))

        Button(
            onClick = { vm.saveProfile() },
            enabled = !vm.isSaving && vm.displayNameDraft != user.displayName,
            colors = ButtonDefaults.buttonColors(
                containerColor = SakinaColors.PrimaryGreen,
                contentColor = SakinaColors.Background
            ),
            modifier = Modifier
                .fillMaxWidth()
                .height(48.dp)
        ) {
            if (vm.isSaving) {
                CircularProgressIndicator(
                    color = SakinaColors.Background,
                    modifier = Modifier.size(18.dp),
                    strokeWidth = 2.dp
                )
            } else {
                Text("Save changes", fontSize = 14.sp, fontWeight = FontWeight.SemiBold)
            }
        }
    }
}
