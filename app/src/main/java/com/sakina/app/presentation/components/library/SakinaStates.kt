@file:Suppress("unused")

package com.sakina.app.presentation.components.library

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.sp
import com.sakina.app.ui.theme.SakinaColors
import com.sakina.app.ui.theme.SakinaShapes
import com.sakina.app.ui.theme.SakinaSpacing

@Composable
fun EmptyState(
    title: String,
    message: String,
    modifier: Modifier = Modifier,
    actionLabel: String? = null,
    onAction: (() -> Unit)? = null
) {
    Column(
        modifier = modifier.padding(SakinaSpacing.xxl),
        verticalArrangement = Arrangement.Center,
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(
            text = title,
            color = SakinaColors.PrimaryGreen,
            fontSize = 18.sp,
            fontWeight = FontWeight.Bold,
            textAlign = TextAlign.Center
        )
        Spacer(Modifier.height(SakinaSpacing.sm))
        Text(
            text = message,
            color = SakinaColors.SecondaryText,
            fontSize = 13.sp,
            textAlign = TextAlign.Center
        )
        if (actionLabel != null && onAction != null) {
            Spacer(Modifier.height(SakinaSpacing.lg))
            SecondaryButton(text = actionLabel, onClick = onAction)
        }
    }
}

@Composable
fun LoadingState(modifier: Modifier = Modifier) {
    Box(
        modifier = modifier.fillMaxSize(),
        contentAlignment = Alignment.Center
    ) {
        CircularProgressIndicator(color = SakinaColors.AccentGold)
    }
}

@Composable
fun DefaultLocationBanner(modifier: Modifier = Modifier) {
    Surface(
        color = SakinaColors.WarningBackground,
        shape = SakinaShapes.medium,
        modifier = modifier
    ) {
        Column(modifier = Modifier.padding(SakinaSpacing.lg)) {
            Text(
                text = "Using default location",
                color = SakinaColors.WarningAmber,
                fontSize = 13.sp,
                fontWeight = FontWeight.Bold
            )
            Spacer(Modifier.height(SakinaSpacing.xs))
            Text(
                text = "Using default location (London). Tap your phone's location settings to use your actual position.",
                color = SakinaColors.WarningAmber,
                fontSize = 12.sp
            )
        }
    }
}
