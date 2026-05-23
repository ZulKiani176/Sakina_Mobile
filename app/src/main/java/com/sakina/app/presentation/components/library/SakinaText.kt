@file:Suppress("unused")

package com.sakina.app.presentation.components.library

import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.sp
import com.sakina.app.ui.theme.SakinaColors
import com.sakina.app.ui.theme.SakinaSpacing

@Composable
fun SectionHeader(
    text: String,
    modifier: Modifier = Modifier
) {
    Text(
        text = text.uppercase(),
        color = SakinaColors.MutedText,
        fontSize = 11.sp,
        fontWeight = FontWeight.Bold,
        modifier = modifier.padding(bottom = SakinaSpacing.sm)
    )
}

@Composable
fun ErrorBanner(
    message: String,
    modifier: Modifier = Modifier
) {
    Text(
        text = message,
        color = SakinaColors.ErrorRed,
        fontSize = 13.sp,
        modifier = modifier.padding(SakinaSpacing.lg)
    )
}
