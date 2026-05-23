package com.sakina.app.presentation.screens.settings

import com.sakina.app.presentation.components.library.sakinaScreenBackground

import com.sakina.app.ui.theme.SakinaColors

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.ArrowBack
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.mutableStateOf
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.sakina.app.data.auth.AuthRepository
import com.sakina.app.data.auth.Response
import com.sakina.app.data.user.FieldUpdate
import com.sakina.app.data.user.UserRepository
import com.sakina.app.presentation.components.library.PremiumCard
import com.sakina.app.presentation.components.library.QuietSectionHeader
import com.sakina.app.presentation.components.library.SakinaAccessibilityProvider
import com.sakina.app.presentation.components.library.sakinaReadableSecondaryColor
import com.sakina.app.presentation.validation.InputValidators
import com.google.firebase.auth.FirebaseAuthInvalidCredentialsException
import com.google.firebase.auth.FirebaseAuthRecentLoginRequiredException
import com.google.firebase.auth.FirebaseAuthWeakPasswordException
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.launch
import javax.inject.Inject

import androidx.compose.runtime.getValue
import androidx.compose.runtime.setValue
@HiltViewModel
class SettingsViewModel @Inject constructor(
    private val authRepository: AuthRepository,
    private val userRepository: UserRepository
) : ViewModel() {

    var notificationsEnabled by mutableStateOf(true)
        private set

    var highContrastEnabled by mutableStateOf(false)
        private set

    var securityMessage by mutableStateOf<String?>(null)
        private set

    var currentPassword by mutableStateOf("")
        private set

    var newPassword by mutableStateOf("")
        private set

    var confirmNewPassword by mutableStateOf("")
        private set

    var passwordErrorMessage by mutableStateOf<String?>(null)
        private set

    var passwordSuccessMessage by mutableStateOf<String?>(null)
        private set

    var isChangingPassword by mutableStateOf(false)
        private set

    init {
        loadCurrent()
    }

    private fun loadCurrent() {
        val uid = authRepository.currentUser?.uid ?: return
        viewModelScope.launch {
            when (val res = userRepository.getUserProfile(uid)) {
                is Response.Success -> {
                    notificationsEnabled = res.data.notificationsEnabled
                    highContrastEnabled = res.data.highContrastEnabled
                }
                is Response.Failure -> Unit
                Response.Loading -> Unit
            }
        }
    }

    fun toggleNotifications(enabled: Boolean) {
        val uid = authRepository.currentUser?.uid ?: return
        notificationsEnabled = enabled
        viewModelScope.launch {
            userRepository.updateUserProfile(
                uid = uid,
                notificationsEnabled = FieldUpdate.SetTo(enabled)
            )
        }
    }

    fun toggleHighContrast(enabled: Boolean) {
        val uid = authRepository.currentUser?.uid ?: return
        highContrastEnabled = enabled
        securityMessage = if (enabled) {
            "High contrast enabled for improved WCAG readability"
        } else {
            "High contrast disabled"
        }
        viewModelScope.launch {
            when (userRepository.updateUserProfile(
                uid = uid,
                highContrastEnabled = FieldUpdate.SetTo(enabled)
            )) {
                is Response.Success -> Unit
                is Response.Failure -> {
                    highContrastEnabled = !enabled
                    securityMessage = "Could not update high contrast setting. Try again."
                }
                Response.Loading -> Unit
            }
        }
    }

    fun onPasswordFieldsChange(
        currentPassword: String? = null,
        newPassword: String? = null,
        confirmNewPassword: String? = null
    ) {
        this.currentPassword = currentPassword ?: this.currentPassword
        this.newPassword = newPassword ?: this.newPassword
        this.confirmNewPassword = confirmNewPassword ?: this.confirmNewPassword
        passwordErrorMessage = null
        passwordSuccessMessage = null
    }

    fun changePassword() {
        val validationError = validatePasswordChange()
        if (validationError != null) {
            passwordErrorMessage = validationError
            passwordSuccessMessage = null
            return
        }

        isChangingPassword = true
        passwordErrorMessage = null
        passwordSuccessMessage = null

        viewModelScope.launch {
            when (val response = authRepository.changePassword(currentPassword, newPassword)) {
                is Response.Success -> {
                    isChangingPassword = false
                    currentPassword = ""
                    newPassword = ""
                    confirmNewPassword = ""
                    passwordSuccessMessage = "Password changed successfully"
                }
                is Response.Failure -> {
                    isChangingPassword = false
                    passwordErrorMessage = friendlyPasswordError(response.e)
                }
                Response.Loading -> Unit
            }
        }
    }

    private fun validatePasswordChange(): String? {
        return when {
            currentPassword.isBlank() -> "Enter your current password"
            InputValidators.validateSignupPassword(newPassword) != null ->
                InputValidators.validateSignupPassword(newPassword)
            confirmNewPassword.isBlank() -> "Confirm your new password"
            newPassword != confirmNewPassword -> "New passwords do not match"
            currentPassword == newPassword -> "Choose a password you have not used here"
            else -> null
        }
    }

    private fun friendlyPasswordError(throwable: Throwable): String {
        return when (throwable) {
            is FirebaseAuthWeakPasswordException -> "New password does not meet the security requirements"
            is FirebaseAuthInvalidCredentialsException -> "Current password is incorrect"
            is FirebaseAuthRecentLoginRequiredException -> "Please sign in again before changing your password"
            else -> "Password could not be changed. Check your connection and try again."
        }
    }
}

@Composable
fun SettingsScreen(
    onNavigateBack: () -> Unit,
    vm: SettingsViewModel = hiltViewModel()
) {
    SakinaAccessibilityProvider(highContrastEnabled = vm.highContrastEnabled) {
        BoxWithConstraints(
            modifier = Modifier
                .fillMaxSize()
                .sakinaScreenBackground()
        ) {
            if (maxWidth < 600.dp) {
                SettingsPhoneLayout(vm = vm, onNavigateBack = onNavigateBack)
            } else {
                SettingsTabletLayout(vm = vm, onNavigateBack = onNavigateBack)
            }
        }
    }
}

@Composable
private fun SettingsPhoneLayout(
    vm: SettingsViewModel,
    onNavigateBack: () -> Unit
) {
    Column(modifier = Modifier.fillMaxSize()) {
        SettingsTopBar(onNavigateBack = onNavigateBack)
        SettingsBody(
            vm = vm,
            modifier = Modifier
                .verticalScroll(rememberScrollState())
                .padding(24.dp)
        )
    }
}

@Composable
private fun SettingsTabletLayout(
    vm: SettingsViewModel,
    onNavigateBack: () -> Unit
) {
    Column(modifier = Modifier.fillMaxSize()) {
        SettingsTopBar(onNavigateBack = onNavigateBack)
        SettingsTabletBody(
            vm = vm,
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 32.dp, vertical = 24.dp)
        )
    }
}

@Composable
private fun SettingsTopBar(onNavigateBack: () -> Unit) {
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
            text = "Settings",
            color = SakinaColors.PrimaryGreen,
            fontSize = 18.sp,
            fontWeight = FontWeight.SemiBold
        )
    }
}

@Composable
private fun SettingsBody(
    vm: SettingsViewModel,
    modifier: Modifier = Modifier
) {
    Column(modifier = modifier) {
        QuietSectionHeader(text = "ACCESSIBILITY")
        PremiumCard(modifier = Modifier.fillMaxWidth()) {
            SettingsSwitchRow(
                title = "High contrast mode",
                subtitle = "Uses stronger text and card contrast for WCAG-friendly readability",
                checked = vm.highContrastEnabled,
                onCheckedChange = { vm.toggleHighContrast(it) }
            )
        }

        Spacer(Modifier.height(18.dp))

        QuietSectionHeader(text = "ACCOUNT SECURITY")
        PasswordChangeCard(vm = vm)

        Spacer(Modifier.height(18.dp))

        QuietSectionHeader(text = "NOTIFICATIONS")
        PremiumCard(modifier = Modifier.fillMaxWidth()) {
            SettingsSwitchRow(
                title = "Prayer reminders",
                subtitle = "Push notification when next prayer is due",
                checked = vm.notificationsEnabled,
                onCheckedChange = { vm.toggleNotifications(it) }
            )
        }

        vm.securityMessage?.let { message ->
            Spacer(Modifier.height(10.dp))
            Text(text = message, color = SakinaColors.SuccessGreen, fontSize = 12.sp)
        }

        Spacer(Modifier.height(18.dp))

        QuietSectionHeader(text = "SECURITY")
        PremiumCard(modifier = Modifier.fillMaxWidth()) {
            SecurityInfoRow(
                title = "Account protection",
                detail = "Email verification, password reset, suspended account handling and role checks are enabled."
            )
            Spacer(Modifier.height(12.dp))
            SecurityInfoRow(
                title = "Admin audit trail",
                detail = "Admin approvals, rejections, suspensions and profile deletions are recorded for accountability."
            )
            Spacer(Modifier.height(12.dp))
            SecurityInfoRow(
                title = "Data protection",
                detail = "Firestore rules enforce ownership and role-based access. Network traffic is HTTPS-only."
            )
            Spacer(Modifier.height(12.dp))
            SecurityInfoRow(
                title = "Location privacy",
                detail = "Location is used on-device for prayer times and Qibla direction, with London fallback if permission is unavailable."
            )
            Spacer(Modifier.height(12.dp))
            SecurityInfoRow(
                title = "Privacy-aware recovery",
                detail = "Password reset uses neutral wording so the app does not reveal whether an email is registered."
            )
        }

        Spacer(Modifier.height(18.dp))

        QuietSectionHeader(text = "ABOUT")
        PremiumCard(modifier = Modifier.fillMaxWidth()) {
            Text(
                text = "Sakina v1.0",
                color = SakinaColors.BodyText,
                fontSize = 14.sp,
                fontWeight = FontWeight.SemiBold
            )
            Text(
                text = "An Islamic companion app",
                color = SakinaColors.SecondaryText,
                fontSize = 12.sp
            )
        }
    }
}

@Composable
private fun SettingsTabletBody(
    vm: SettingsViewModel,
    modifier: Modifier = Modifier
) {
    Row(
        modifier = modifier,
        horizontalArrangement = Arrangement.spacedBy(24.dp)
    ) {
        Column(
            modifier = Modifier
                .weight(0.42f)
                .verticalScroll(rememberScrollState())
        ) {
            QuietSectionHeader(text = "ACCESSIBILITY")
            PremiumCard(modifier = Modifier.fillMaxWidth()) {
                SettingsSwitchRow(
                    title = "High contrast mode",
                    subtitle = "Uses stronger text and card contrast for WCAG-friendly readability",
                    checked = vm.highContrastEnabled,
                    onCheckedChange = { vm.toggleHighContrast(it) }
                )
            }

            Spacer(Modifier.height(18.dp))

            QuietSectionHeader(text = "NOTIFICATIONS")
            PremiumCard(modifier = Modifier.fillMaxWidth()) {
                SettingsSwitchRow(
                    title = "Prayer reminders",
                    subtitle = "Push notification when next prayer is due",
                    checked = vm.notificationsEnabled,
                    onCheckedChange = { vm.toggleNotifications(it) }
                )
            }

            vm.securityMessage?.let { message ->
                Spacer(Modifier.height(10.dp))
                Text(text = message, color = SakinaColors.SuccessGreen, fontSize = 12.sp)
            }

            Spacer(Modifier.height(18.dp))

            QuietSectionHeader(text = "ABOUT")
            PremiumCard(modifier = Modifier.fillMaxWidth()) {
                Text(
                    text = "Sakina v1.0",
                    color = SakinaColors.BodyText,
                    fontSize = 14.sp,
                    fontWeight = FontWeight.SemiBold
                )
                Text(
                    text = "An Islamic companion app",
                    color = sakinaReadableSecondaryColor(),
                    fontSize = 12.sp
                )
            }
        }

        Column(
            modifier = Modifier
                .weight(0.58f)
                .widthIn(max = 560.dp)
                .verticalScroll(rememberScrollState())
        ) {
            QuietSectionHeader(text = "ACCOUNT SECURITY")
            PasswordChangeCard(vm = vm)

            Spacer(Modifier.height(18.dp))

            QuietSectionHeader(text = "SECURITY")
            PremiumCard(modifier = Modifier.fillMaxWidth()) {
                SecurityInfoRow(
                    title = "Account protection",
                    detail = "Email verification, password reset, suspended account handling and role checks are enabled."
                )
                Spacer(Modifier.height(12.dp))
                SecurityInfoRow(
                    title = "Admin audit trail",
                    detail = "Admin approvals, rejections, suspensions and profile deletions are recorded for accountability."
                )
                Spacer(Modifier.height(12.dp))
                SecurityInfoRow(
                    title = "Data protection",
                    detail = "Firestore rules enforce ownership and role-based access. Network traffic is HTTPS-only."
                )
                Spacer(Modifier.height(12.dp))
                SecurityInfoRow(
                    title = "Location privacy",
                    detail = "Location is used on-device for prayer times and Qibla direction, with London fallback if permission is unavailable."
                )
                Spacer(Modifier.height(12.dp))
                SecurityInfoRow(
                    title = "Privacy-aware recovery",
                    detail = "Password reset uses neutral wording so the app does not reveal whether an email is registered."
                )
            }
        }
    }
}

@Composable
private fun PasswordChangeCard(vm: SettingsViewModel) {
    PremiumCard(modifier = Modifier.fillMaxWidth()) {
        Text(
            text = "Change password",
            color = SakinaColors.BodyText,
            fontSize = 14.sp,
            fontWeight = FontWeight.SemiBold
        )
        Text(
            text = "Re-enter your current password before choosing a new one.",
            color = sakinaReadableSecondaryColor(),
            fontSize = 12.sp
        )

        Spacer(Modifier.height(12.dp))

        OutlinedTextField(
            value = vm.currentPassword,
            onValueChange = { vm.onPasswordFieldsChange(currentPassword = it) },
            label = { Text("Current password") },
            visualTransformation = PasswordVisualTransformation(),
            singleLine = true,
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Password),
            modifier = Modifier
                .fillMaxWidth()
                .testTag("settings_current_password_field")
        )

        Spacer(Modifier.height(10.dp))

        OutlinedTextField(
            value = vm.newPassword,
            onValueChange = { vm.onPasswordFieldsChange(newPassword = it) },
            label = { Text("New password") },
            supportingText = { Text("At least 8 characters with a letter and a number") },
            visualTransformation = PasswordVisualTransformation(),
            singleLine = true,
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Password),
            modifier = Modifier
                .fillMaxWidth()
                .testTag("settings_new_password_field")
        )

        Spacer(Modifier.height(10.dp))

        OutlinedTextField(
            value = vm.confirmNewPassword,
            onValueChange = { vm.onPasswordFieldsChange(confirmNewPassword = it) },
            label = { Text("Confirm new password") },
            visualTransformation = PasswordVisualTransformation(),
            singleLine = true,
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Password),
            modifier = Modifier
                .fillMaxWidth()
                .testTag("settings_confirm_password_field")
        )

        vm.passwordErrorMessage?.let { message ->
            Spacer(Modifier.height(10.dp))
            Text(text = message, color = SakinaColors.ErrorRed, fontSize = 12.sp)
        }

        vm.passwordSuccessMessage?.let { message ->
            Spacer(Modifier.height(10.dp))
            Text(text = message, color = SakinaColors.SuccessGreen, fontSize = 12.sp)
        }

        Spacer(Modifier.height(14.dp))

        Button(
            onClick = { vm.changePassword() },
            enabled = !vm.isChangingPassword,
            colors = ButtonDefaults.buttonColors(
                containerColor = SakinaColors.PrimaryGreen,
                contentColor = SakinaColors.Background
            ),
            modifier = Modifier
                .fillMaxWidth()
                .height(48.dp)
                .testTag("settings_update_password_button")
        ) {
            if (vm.isChangingPassword) {
                CircularProgressIndicator(
                    color = SakinaColors.Background,
                    modifier = Modifier.size(18.dp),
                    strokeWidth = 2.dp
                )
            } else {
                Text("Update password", fontSize = 14.sp, fontWeight = FontWeight.SemiBold)
            }
        }
    }
}

@Composable
private fun SettingsSwitchRow(
    title: String,
    subtitle: String,
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = title,
                color = SakinaColors.BodyText,
                fontSize = 14.sp,
                fontWeight = FontWeight.SemiBold
            )
            Text(
                text = subtitle,
                color = sakinaReadableSecondaryColor(),
                fontSize = 12.sp
            )
        }
        Switch(
            checked = checked,
            onCheckedChange = onCheckedChange,
            colors = SwitchDefaults.colors(
                checkedThumbColor = SakinaColors.Background,
                checkedTrackColor = SakinaColors.PrimaryGreen
            )
        )
    }
}

@Composable
private fun SecurityInfoRow(
    title: String,
    detail: String
) {
    Row(verticalAlignment = Alignment.Top) {
        Box(
            modifier = Modifier
                .padding(top = 4.dp)
                .size(8.dp)
                .background(SakinaColors.SuccessGreen, androidx.compose.foundation.shape.CircleShape)
        )
        Column(modifier = Modifier.padding(start = 10.dp)) {
            Text(
                text = title,
                color = SakinaColors.BodyText,
                fontSize = 13.sp,
                fontWeight = FontWeight.SemiBold
            )
            Text(
                text = detail,
                color = sakinaReadableSecondaryColor(),
                fontSize = 12.sp
            )
        }
    }
}
