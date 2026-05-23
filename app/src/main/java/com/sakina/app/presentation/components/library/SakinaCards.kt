@file:Suppress("unused")

package com.sakina.app.presentation.components.library

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import com.sakina.app.ui.theme.SakinaColors
import com.sakina.app.ui.theme.SakinaShapes
import com.sakina.app.ui.theme.SakinaSpacing

@Composable
fun AppCard(
    modifier: Modifier = Modifier,
    content: @Composable ColumnScope.() -> Unit
) {
    Surface(
        color = SakinaColors.White,
        shape = SakinaShapes.large,
        modifier = modifier
    ) {
        Column(modifier = Modifier.padding(SakinaSpacing.xl), content = content)
    }
}
