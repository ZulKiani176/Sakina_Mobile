package com.sakina.app.presentation.components.library

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.size
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.sakina.app.ui.theme.SakinaColors

@Composable
fun AuthHero(
    height: Dp,
    modifier: Modifier = Modifier
) {
    Box(
        modifier = modifier
            .fillMaxWidth()
            .height(height)
            .background(SakinaColors.PrimaryGreen),
        contentAlignment = Alignment.Center
    ) {
        Canvas(modifier = Modifier.matchParentSize()) {
            val spacing = 56.dp.toPx()
            val radius = 18.dp.toPx()
            var y = -spacing
            while (y < size.height + spacing) {
                var x = -spacing
                while (x < size.width + spacing) {
                    drawCircle(
                        color = SakinaColors.AccentGold.copy(alpha = 0.055f),
                        radius = radius,
                        center = Offset(x, y)
                    )
                    drawLine(
                        color = SakinaColors.AccentGold.copy(alpha = 0.045f),
                        start = Offset(x - radius, y),
                        end = Offset(x + radius, y),
                        strokeWidth = 1.dp.toPx()
                    )
                    drawLine(
                        color = SakinaColors.AccentGold.copy(alpha = 0.045f),
                        start = Offset(x, y - radius),
                        end = Offset(x, y + radius),
                        strokeWidth = 1.dp.toPx()
                    )
                    x += spacing
                }
                y += spacing
            }
        }

        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            BrandLogo(size = 72.dp)
            Spacer(Modifier.height(12.dp))
            Text(
                text = "Sakina",
                color = SakinaColors.AccentGold,
                fontSize = 34.sp,
                fontWeight = FontWeight.Bold,
                textAlign = TextAlign.Center
            )
            Text(
                text = "Your companion for daily worship",
                color = Color.White.copy(alpha = 0.82f),
                fontSize = 13.sp,
                textAlign = TextAlign.Center
            )
        }
    }
}
