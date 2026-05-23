package com.sakina.app.presentation.screens.login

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
import com.sakina.app.ui.theme.SakinaColors

@Composable
fun LoginScreen(
    onNavigateToSignup: () -> Unit,
    onNavigateToVerify: () -> Unit,
    onNavigateToHome: () -> Unit,
    vm: LoginViewModel = hiltViewModel()
) {
    val state = vm.uiState

    BoxWithConstraints(
        modifier = Modifier
            .fillMaxSize()
            .sakinaScreenBackground()
    ) {
        val isCompact = maxWidth < 600.dp
        Column(modifier = Modifier.fillMaxSize()) {
            AuthHero(height = if (isCompact) 230.dp else 260.dp)
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .verticalScroll(rememberScrollState()),
                contentAlignment = Alignment.TopCenter
            ) {
                LoginContent(
                    state = state,
                    vm = vm,
                    onNavigateToSignup = onNavigateToSignup,
                    onNavigateToVerify = onNavigateToVerify,
                    onNavigateToHome = onNavigateToHome,
                    modifier = Modifier
                        .fillMaxWidth()
                        .widthIn(max = 480.dp)
                        .padding(horizontal = if (isCompact) 24.dp else 32.dp, vertical = 28.dp)
                )
            }
        }
    }
}

@Composable
private fun LoginContent(
    state: LoginUIState,
    vm: LoginViewModel,
    onNavigateToSignup: () -> Unit,
    onNavigateToVerify: () -> Unit,
    onNavigateToHome: () -> Unit,
    modifier: Modifier
) {
    Column(
        modifier = modifier,
        verticalArrangement = Arrangement.Top
    ) {
        Text(
            text = "Welcome back",
            color = SakinaColors.PrimaryGreen,
            fontSize = 28.sp,
            fontWeight = FontWeight.Bold,
            modifier = Modifier.padding(bottom = 4.dp)
        )
        Text(
            text = "Sign in to continue your worship routine",
            color = SakinaColors.SecondaryText,
            fontSize = 14.sp,
            modifier = Modifier.padding(bottom = 28.dp)
        )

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
                .testTag("login_email_field")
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
                .testTag("login_password_field")
        )

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.End
        ) {
            TextButton(
                onClick = { vm.sendPasswordReset() },
                enabled = state.canSendPasswordReset(),
                modifier = Modifier.testTag("login_forgot_password_button")
            ) {
                if (state.isResetSending) {
                    CircularProgressIndicator(
                        color = SakinaColors.PrimaryGreen,
                        modifier = Modifier.size(16.dp),
                        strokeWidth = 2.dp
                    )
                } else {
                    Text(
                        text = "Forgot password?",
                        color = SakinaColors.PrimaryGreen,
                        fontSize = 13.sp,
                        fontWeight = FontWeight.SemiBold
                    )
                }
            }
        }

        state.generalError?.let { err ->
            Spacer(Modifier.height(12.dp))
            Text(text = err, color = SakinaColors.ErrorRed, fontSize = 13.sp)
        }

        state.successMessage?.let { msg ->
            Spacer(Modifier.height(12.dp))
            Text(text = msg, color = SakinaColors.SuccessGreen, fontSize = 13.sp)
        }

        Spacer(Modifier.height(24.dp))

        Button(
            onClick = {
                vm.signIn { isEmailVerified ->
                    if (isEmailVerified) onNavigateToHome() else onNavigateToVerify()
                }
            },
            enabled = state.isValid() && !state.isLoading,
            colors = ButtonDefaults.buttonColors(
                containerColor = SakinaColors.PrimaryGreen,
                contentColor = SakinaColors.Background
            ),
            modifier = Modifier
                .fillMaxWidth()
                .height(52.dp)
                .testTag("login_sign_in_button")
        ) {
            if (state.isLoading) {
                CircularProgressIndicator(
                    color = SakinaColors.Background,
                    modifier = Modifier.size(20.dp),
                    strokeWidth = 2.dp
                )
            } else {
                Text("Sign in", fontSize = 16.sp, fontWeight = FontWeight.SemiBold)
            }
        }

        Spacer(Modifier.height(16.dp))

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.Center,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = "New to Sakina?",
                color = SakinaColors.SecondaryText,
                fontSize = 14.sp
            )
            Spacer(Modifier.size(4.dp))
            TextButton(onClick = onNavigateToSignup) {
                Text(
                    "Create an account",
                    color = SakinaColors.PrimaryGreen,
                    fontSize = 14.sp,
                    fontWeight = FontWeight.SemiBold
                )
            }
        }
    }
}
