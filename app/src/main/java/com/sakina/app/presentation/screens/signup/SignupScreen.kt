package com.sakina.app.presentation.screens.signup

import com.sakina.app.presentation.components.library.sakinaScreenBackground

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
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import com.sakina.app.presentation.components.library.AuthHero
import com.sakina.app.presentation.validation.InputValidators
import com.sakina.app.presentation.validation.ValidationHint
import com.sakina.app.ui.theme.SakinaColors

@Composable
fun SignupScreen(
    onNavigateToVerify: () -> Unit,
    onNavigateBack: () -> Unit,
    vm: SignupViewModel = hiltViewModel()
) {
    val state = vm.uiState

    BoxWithConstraints(
        modifier = Modifier
            .fillMaxSize()
            .sakinaScreenBackground()
    ) {
        val isCompact = maxWidth < 600.dp
        Column(modifier = Modifier.fillMaxSize()) {
            AuthHero(height = if (isCompact) 210.dp else 250.dp)
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .verticalScroll(rememberScrollState()),
                contentAlignment = Alignment.TopCenter
            ) {
                SignupContent(
                    state = state,
                    vm = vm,
                    onNavigateToVerify = onNavigateToVerify,
                    onNavigateBack = onNavigateBack,
                    modifier = Modifier
                        .fillMaxWidth()
                        .widthIn(max = 480.dp)
                        .padding(horizontal = if (isCompact) 24.dp else 32.dp, vertical = 24.dp)
                )
            }
        }
    }
}

@Composable
private fun SignupContent(
    state: SignupUIState,
    vm: SignupViewModel,
    onNavigateToVerify: () -> Unit,
    onNavigateBack: () -> Unit,
    modifier: Modifier
) {
    Column(
        modifier = modifier,
        verticalArrangement = Arrangement.Top
    ) {
        Text(
            text = "Create your account",
            color = SakinaColors.PrimaryGreen,
            fontSize = 28.sp,
            fontWeight = FontWeight.Bold,
            modifier = Modifier.padding(bottom = 4.dp)
        )
        Text(
            text = "Begin your journey with Sakina",
            color = SakinaColors.SecondaryText,
            fontSize = 14.sp,
            modifier = Modifier.padding(bottom = 28.dp)
        )

        OutlinedTextField(
            value = state.displayName,
            onValueChange = { vm.onChange(displayName = it) },
            label = { Text("Display name") },
            singleLine = true,
            isError = state.displayNameError != null,
            supportingText = state.displayNameError?.let { { Text(it) } },
            modifier = Modifier
                .fillMaxWidth()
                .testTag("signup_display_name_field")
        )

        Spacer(Modifier.height(12.dp))

        OutlinedTextField(
            value = state.email,
            onValueChange = { vm.onChange(email = it) },
            label = { Text("Email") },
            singleLine = true,
            isError = state.emailError != null,
            supportingText = state.emailError?.let { { Text(it) } },
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Email),
            modifier = Modifier
                .fillMaxWidth()
                .testTag("signup_email_field")
        )

        Spacer(Modifier.height(12.dp))

        OutlinedTextField(
            value = state.password,
            onValueChange = { vm.onChange(password = it) },
            label = { Text("Password") },
            singleLine = true,
            visualTransformation = PasswordVisualTransformation(),
            isError = state.passwordError != null,
            supportingText = state.passwordError?.let { { Text(it) } },
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Password),
            modifier = Modifier
                .fillMaxWidth()
                .testTag("signup_password_field")
        )
        PasswordGuidance(hints = InputValidators.passwordGuidance(state.password))

        Spacer(Modifier.height(12.dp))

        OutlinedTextField(
            value = state.confirmPassword,
            onValueChange = { vm.onChange(confirmPassword = it) },
            label = { Text("Confirm password") },
            singleLine = true,
            visualTransformation = PasswordVisualTransformation(),
            isError = state.confirmPasswordError != null,
            supportingText = state.confirmPasswordError?.let { { Text(it) } },
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Password),
            modifier = Modifier
                .fillMaxWidth()
                .testTag("signup_confirm_password_field")
        )

        Spacer(Modifier.height(24.dp))

        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    "I am applying as an Imam",
                    color = SakinaColors.BodyText,
                    fontSize = 14.sp,
                    fontWeight = FontWeight.SemiBold
                )
                Text(
                    "Your account will await admin verification",
                    color = SakinaColors.SecondaryText,
                    fontSize = 12.sp
                )
            }
            Switch(
                checked = state.applyingAsImam,
                onCheckedChange = { vm.onChange(applyingAsImam = it) },
                colors = SwitchDefaults.colors(
                    checkedThumbColor = SakinaColors.Background,
                    checkedTrackColor = SakinaColors.PrimaryGreen
                )
            )
        }

        state.generalError?.let { err ->
            Spacer(Modifier.height(12.dp))
            Text(text = err, color = SakinaColors.ErrorRed, fontSize = 13.sp)
        }

        Spacer(Modifier.height(24.dp))

        Button(
            onClick = { vm.signUp(onSuccess = onNavigateToVerify) },
            enabled = state.isValid() && !state.isLoading,
            colors = ButtonDefaults.buttonColors(
                containerColor = SakinaColors.PrimaryGreen,
                contentColor = SakinaColors.Background
            ),
            modifier = Modifier
                .fillMaxWidth()
                .height(52.dp)
                .testTag("signup_create_button")
        ) {
            if (state.isLoading) {
                CircularProgressIndicator(
                    color = SakinaColors.Background,
                    modifier = Modifier.size(20.dp),
                    strokeWidth = 2.dp
                )
            } else {
                Text("Create account", fontSize = 16.sp, fontWeight = FontWeight.SemiBold)
            }
        }

        Spacer(Modifier.height(8.dp))

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.Center,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                "Already have an account?",
                color = SakinaColors.SecondaryText,
                fontSize = 14.sp
            )
            TextButton(onClick = onNavigateBack) {
                Text(
                    "Sign in",
                    color = SakinaColors.PrimaryGreen,
                    fontSize = 14.sp,
                    fontWeight = FontWeight.SemiBold
                )
            }
        }

        Spacer(Modifier.height(24.dp))
    }
}

@Composable
private fun PasswordGuidance(hints: List<ValidationHint>) {
    Column(modifier = Modifier.padding(top = 6.dp)) {
        hints.forEach { hint ->
            Text(
                text = "${if (hint.passed) "Met" else "Needed"}: ${hint.label}",
                color = if (hint.passed) SakinaColors.SuccessGreen else SakinaColors.SecondaryText,
                fontSize = 12.sp
            )
        }
    }
}
