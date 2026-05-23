package com.sakina.app.presentation.components.library

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.Canvas
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.sakina.app.ui.theme.SakinaColors

@Composable
fun BrandLogo(
    modifier: Modifier = Modifier,
    size: Dp = 64.dp
) {
    Surface(
        shape = CircleShape,
        color = SakinaColors.PrimaryGreen,
        modifier = modifier.size(size)
    ) {
        Box(contentAlignment = Alignment.Center) {
            Canvas(modifier = Modifier.size(size)) {
                val w = this.size.width
                val h = this.size.height
                val center = Offset(w / 2f, h / 2f)
                val crescentRadius = w * 0.23f

                drawCircle(
                    color = SakinaColors.AccentGold,
                    radius = crescentRadius,
                    center = Offset(center.x - w * 0.03f, center.y - h * 0.03f)
                )
                drawCircle(
                    color = SakinaColors.PrimaryGreen,
                    radius = crescentRadius * 0.86f,
                    center = Offset(center.x + w * 0.07f, center.y - h * 0.07f)
                )

                rotate(degrees = -18f, pivot = Offset(center.x + w * 0.18f, center.y - h * 0.2f)) {
                    val starCenter = Offset(center.x + w * 0.18f, center.y - h * 0.2f)
                    val outer = w * 0.075f
                    val inner = outer * 0.45f
                    val path = Path()
                    for (i in 0 until 16) {
                    val angle = Math.toRadians(i * 22.5 - 90)
                        val radius = if (i % 2 == 0) outer else inner
                        val x = starCenter.x + kotlin.math.cos(angle).toFloat() * radius
                        val y = starCenter.y + kotlin.math.sin(angle).toFloat() * radius
                        if (i == 0) path.moveTo(x, y) else path.lineTo(x, y)
                    }
                    path.close()
                    drawPath(path = path, color = SakinaColors.AccentGold)
                }

                drawRoundRect(
                    color = SakinaColors.AccentGold.copy(alpha = 0.92f),
                    topLeft = Offset(center.x - w * 0.055f, center.y + h * 0.03f),
                    size = androidx.compose.ui.geometry.Size(w * 0.11f, h * 0.27f),
                    cornerRadius = androidx.compose.ui.geometry.CornerRadius(w * 0.04f, w * 0.04f)
                )
                drawCircle(
                    color = SakinaColors.AccentGold.copy(alpha = 0.92f),
                    radius = w * 0.09f,
                    center = Offset(center.x, center.y + h * 0.01f)
                )
            }
        }
    }
}
