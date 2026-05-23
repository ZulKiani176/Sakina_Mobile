package com.sakina.app.presentation.components.library

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Menu
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.sakina.app.ui.theme.SakinaColors

val LocalHighContrastMode = staticCompositionLocalOf { false }

@Composable
fun SakinaAccessibilityProvider(
    highContrastEnabled: Boolean,
    content: @Composable () -> Unit
) {
    CompositionLocalProvider(
        LocalHighContrastMode provides highContrastEnabled,
        content = content
    )
}

@Composable
fun sakinaReadableSecondaryColor(): Color {
    return if (LocalHighContrastMode.current) SakinaColors.BodyText else SakinaColors.SecondaryText
}

@Composable
fun sakinaReadableMutedColor(): Color {
    return if (LocalHighContrastMode.current) SakinaColors.PrimaryGreen else SakinaColors.WarningAmber
}

@Composable
fun Modifier.sakinaScreenBackground(): Modifier {
    val highContrast = LocalHighContrastMode.current
    val backgroundColor = if (highContrast) Color.White else SakinaColors.Background
    val patternColor = if (highContrast) SakinaColors.PrimaryGreen.copy(alpha = 0.08f) else SakinaColors.PrimaryGreen.copy(alpha = 0.025f)
    val lineColor = if (highContrast) SakinaColors.WarningAmber.copy(alpha = 0.06f) else SakinaColors.AccentGold.copy(alpha = 0.025f)

    return drawBehind {
    drawRect(backgroundColor)
    val spacing = 72.dp.toPx()
    val radius = 22.dp.toPx()
    var y = -spacing
    while (y < size.height + spacing) {
        var x = -spacing
        while (x < size.width + spacing) {
            drawCircle(
                color = patternColor,
                radius = radius,
                center = Offset(x, y)
            )
            drawLine(
                color = lineColor,
                start = Offset(x - radius, y),
                end = Offset(x + radius, y),
                strokeWidth = 1.dp.toPx()
            )
            drawLine(
                color = lineColor,
                start = Offset(x, y - radius),
                end = Offset(x, y + radius),
                strokeWidth = 1.dp.toPx()
            )
            x += spacing
        }
        y += spacing
    }
    }
}

@Composable
fun SakinaTopBar(
    title: String,
    modifier: Modifier = Modifier,
    onOpenDrawer: (() -> Unit)? = null,
    action: (@Composable () -> Unit)? = null
) {
    val titleColor = if (LocalHighContrastMode.current) SakinaColors.BodyText else SakinaColors.PrimaryGreen
    Row(
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = 18.dp, vertical = 14.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        if (onOpenDrawer != null) {
            IconButton(onClick = onOpenDrawer, modifier = Modifier.size(48.dp)) {
                Icon(
                    Icons.Outlined.Menu,
                    contentDescription = "Open menu",
                    tint = titleColor
                )
            }
        }
        Text(
            text = title,
            color = titleColor,
            fontSize = 22.sp,
            fontWeight = FontWeight.Bold,
            modifier = Modifier.weight(1f)
        )
        action?.invoke()
    }
}

@Composable
fun FeatureHeroCard(
    title: String,
    subtitle: String,
    modifier: Modifier = Modifier,
    icon: ImageVector? = null,
    content: (@Composable ColumnScope.() -> Unit)? = null
) {
    val highContrast = LocalHighContrastMode.current
    val subtitleColor = if (LocalHighContrastMode.current) SakinaColors.White else SakinaColors.Background.copy(alpha = 0.78f)
    Surface(
        shape = RoundedCornerShape(28.dp),
        color = Color.Transparent,
        modifier = modifier.fillMaxWidth()
    ) {
        Box {
            Canvas(modifier = Modifier.matchParentSize()) {
                drawRoundRect(
                    brush = Brush.linearGradient(
                        colors = if (highContrast) {
                            listOf(Color(0xFF06261D), SakinaColors.PrimaryGreen)
                        } else {
                            listOf(SakinaColors.PrimaryGreen, Color(0xFF145541))
                        }
                    ),
                    cornerRadius = androidx.compose.ui.geometry.CornerRadius(28.dp.toPx(), 28.dp.toPx())
                )
                val spacing = 58.dp.toPx()
                val radius = 18.dp.toPx()
                var y = -spacing
                while (y < size.height + spacing) {
                    var x = -spacing
                    while (x < size.width + spacing) {
                        drawCircle(
                            color = SakinaColors.AccentGold.copy(alpha = 0.07f),
                            radius = radius,
                            center = Offset(x, y)
                        )
                        x += spacing
                    }
                    y += spacing
                }
            }
            Column(modifier = Modifier.padding(22.dp)) {
                if (icon != null) {
                    Surface(
                        color = SakinaColors.Background.copy(alpha = 0.14f),
                        shape = CircleShape,
                        modifier = Modifier.size(46.dp)
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Icon(
                                imageVector = icon,
                                contentDescription = null,
                                tint = SakinaColors.AccentGold,
                                modifier = Modifier.size(24.dp)
                            )
                        }
                    }
                    Spacer(Modifier.height(16.dp))
                }
                Text(
                    text = title,
                    color = SakinaColors.Background,
                    fontSize = 29.sp,
                    fontWeight = FontWeight.Bold,
                    lineHeight = 33.sp
                )
                Spacer(Modifier.height(6.dp))
                Text(
                    text = subtitle,
                    color = subtitleColor,
                    fontSize = 13.sp,
                    lineHeight = 18.sp
                )
                if (content != null) {
                    Spacer(Modifier.height(16.dp))
                    content()
                }
            }
        }
    }
}

@Composable
fun PremiumCard(
    modifier: Modifier = Modifier,
    content: @Composable ColumnScope.() -> Unit
) {
    val highContrast = LocalHighContrastMode.current
    val borderColor = if (highContrast) SakinaColors.PrimaryGreen else Color.Transparent
    val cardColor = if (highContrast) Color.White else SakinaColors.White.copy(alpha = 0.96f)
    Surface(
        color = cardColor,
        shape = RoundedCornerShape(24.dp),
        tonalElevation = 0.dp,
        shadowElevation = if (highContrast) 2.dp else 0.dp,
        border = androidx.compose.foundation.BorderStroke(if (highContrast) 2.dp else 1.dp, borderColor),
        modifier = modifier
    ) {
        Column(modifier = Modifier.padding(18.dp), content = content)
    }
}

@Composable
fun QuietSectionHeader(
    text: String,
    modifier: Modifier = Modifier
) {
    Text(
        text = text.uppercase(),
        color = sakinaReadableMutedColor(),
        fontSize = 11.sp,
        fontWeight = FontWeight.Bold,
        letterSpacing = 0.sp,
        modifier = modifier.padding(bottom = 8.dp)
    )
}

@Composable
fun PremiumEmptyState(
    title: String,
    message: String,
    modifier: Modifier = Modifier,
    action: (@Composable () -> Unit)? = null
) {
    val bodyColor = sakinaReadableSecondaryColor()
    Column(
        modifier = modifier.padding(24.dp),
        verticalArrangement = Arrangement.Center,
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        BrandLogo(size = 58.dp)
        Spacer(Modifier.height(16.dp))
        Text(
            text = title,
            color = SakinaColors.PrimaryGreen,
            fontSize = 20.sp,
            fontWeight = FontWeight.Bold,
            textAlign = TextAlign.Center
        )
        Spacer(Modifier.height(6.dp))
        Text(
            text = message,
            color = bodyColor,
            fontSize = 13.sp,
            textAlign = TextAlign.Center,
            lineHeight = 18.sp
        )
        if (action != null) {
            Spacer(Modifier.height(16.dp))
            action()
        }
    }
}
