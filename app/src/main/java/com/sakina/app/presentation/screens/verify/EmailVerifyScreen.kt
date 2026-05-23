package com.sakina.app.presentation.screens.verify

import com.sakina.app.presentation.components.library.sakinaScreenBackground

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.MarkEmailRead
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import com.sakina.app.presentation.components.library.AuthHero
import com.sakina.app.ui.theme.SakinaColors

@Composable
fun EmailVerifyScreen(
    onVerified: () -> Unit,
    onSignOut: () -> Unit,
    vm: EmailVerifyViewModel = hiltViewModel()
) {
    val state = vm.uiState

    LaunchedEffect(Unit) {
        vm.startPolling(onVerified = onVerified)
    }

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
                EmailVerifyContent(
                    state = state,
                    vm = vm,
                    onSignOut = onSignOut,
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
private fun EmailVerifyContent(
    state: EmailVerifyUIState,
    vm: EmailVerifyViewModel,
    onSignOut: () -> Unit,
    modifier: Modifier
) {
    Column(
        modifier = modifier,
        verticalArrangement = Arrangement.Top,
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Surface(
            shape = RoundedCornerShape(40.dp),
            color = SakinaColors.WarningBackground,
            modifier = Modifier.size(80.dp)
        ) {
            Box(contentAlignment = Alignment.Center) {
                Icon(
                    imageVector = Icons.Outlined.MarkEmailRead,
                    contentDescription = null,
                    tint = SakinaColors.PrimaryGreen,
                    modifier = Modifier.size(36.dp)
                )
            }
        }

        Spacer(Modifier.height(24.dp))

        Text(
            text = "Verify your email",
            color = SakinaColors.PrimaryGreen,
            fontSize = 24.sp,
            fontWeight = FontWeight.Bold
        )

        Spacer(Modifier.height(12.dp))

        Text(
            text = "We sent a verification link to",
            color = SakinaColors.SecondaryText,
            fontSize = 14.sp,
            textAlign = TextAlign.Center
        )
        Text(
            text = state.email,
            color = SakinaColors.BodyText,
            fontSize = 15.sp,
            fontWeight = FontWeight.SemiBold,
            textAlign = TextAlign.Center
        )

        Spacer(Modifier.height(24.dp))

        Text(
            text = "Click the link in the email then return here. We will detect verification automatically.",
            color = SakinaColors.SecondaryText,
            fontSize = 13.sp,
            textAlign = TextAlign.Center,
            modifier = Modifier.padding(horizontal = 16.dp)
        )

        Spacer(Modifier.height(24.dp))

        CircularProgressIndicator(color = SakinaColors.AccentGold)

        Spacer(Modifier.height(8.dp))
        Text(
            text = "Waiting for verification",
            color = SakinaColors.MutedText,
            fontSize = 12.sp
        )

        Spacer(Modifier.height(40.dp))

        state.resendSuccessMessage?.let { msg ->
            Text(text = msg, color = SakinaColors.SuccessGreen, fontSize = 13.sp)
            Spacer(Modifier.height(8.dp))
        }
        state.errorMessage?.let { err ->
            Text(text = err, color = SakinaColors.ErrorRed, fontSize = 13.sp)
            Spacer(Modifier.height(8.dp))
        }

        Button(
            onClick = { vm.resendVerificationEmail() },
            enabled = !state.isResending,
            colors = ButtonDefaults.buttonColors(
                containerColor = SakinaColors.PrimaryGreen,
                contentColor = SakinaColors.Background
            ),
            modifier = Modifier
                .fillMaxWidth()
                .height(48.dp)
        ) {
            if (state.isResending) {
                CircularProgressIndicator(
                    color = SakinaColors.Background,
                    modifier = Modifier.size(18.dp),
                    strokeWidth = 2.dp
                )
            } else {
                Text("Resend email", fontSize = 14.sp, fontWeight = FontWeight.SemiBold)
            }
        }

        Spacer(Modifier.height(12.dp))

        OutlinedButton(
            onClick = onSignOut,
            modifier = Modifier
                .fillMaxWidth()
                .height(48.dp)
        ) {
            Text(
                "Sign out and use a different email",
                fontSize = 14.sp,
                color = SakinaColors.SecondaryText
            )
        }
    }
}
