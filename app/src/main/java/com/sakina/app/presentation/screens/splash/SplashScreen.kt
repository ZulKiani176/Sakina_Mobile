package com.sakina.app.presentation.screens.splash

import com.sakina.app.presentation.components.library.sakinaScreenBackground

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import com.sakina.app.navigation.AuthViewModel
import com.sakina.app.presentation.components.library.AuthHero
import com.sakina.app.ui.theme.SakinaColors
import kotlinx.coroutines.delay

@Composable
fun SplashScreen(
    onNavigateToLogin: () -> Unit,
    onNavigateToVerify: () -> Unit,
    onNavigateToHome: () -> Unit,
    authViewModel: AuthViewModel = hiltViewModel()
) {
    LaunchedEffect(Unit) {
        delay(1000)
        val user = authViewModel.currentUser
        when {
            user == null -> onNavigateToLogin()
            !user.isEmailVerified -> onNavigateToVerify()
            else -> onNavigateToHome()
        }
    }

    BoxWithConstraints(
        modifier = Modifier
            .fillMaxSize()
            .sakinaScreenBackground()
    ) {
        val isCompact = maxWidth < 600.dp
        Column(modifier = Modifier.fillMaxSize()) {
            AuthHero(height = if (isCompact) 300.dp else 340.dp)
            Column(
                modifier = Modifier.fillMaxSize(),
                verticalArrangement = Arrangement.Center,
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Text(
                    text = "Preparing your space",
                    color = SakinaColors.PrimaryGreen,
                    fontSize = 18.sp,
                    fontWeight = FontWeight.SemiBold
                )
                Spacer(Modifier.height(18.dp))
                CircularProgressIndicator(color = SakinaColors.AccentGold)
            }
        }
    }
}
