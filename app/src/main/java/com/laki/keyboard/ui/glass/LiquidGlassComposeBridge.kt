package com.laki.keyboard.ui.glass

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp

/**
 * Jetpack Compose Liquid Glass Surface Bridge for Laki Keyboard.
 * Derived from Kyant/AndroidLiquidGlass backdrop Modifier architecture.
 */
@Composable
fun LiquidGlassSurface(
    modifier: Modifier = Modifier,
    isPressed: Boolean = false,
    content: @Composable () -> Unit = {}
) {
    val glassShape = RoundedCornerShape(12.dp)
    
    val bgBrush = Brush.linearGradient(
        colors = listOf(
            Color(LiquidGlassUtils.COLOR_GLASS_BG_START),
            Color(LiquidGlassUtils.COLOR_GLASS_BG_END)
        )
    )

    val sheenBrush = Brush.verticalGradient(
        colors = listOf(
            Color(if (isPressed) 0x60FFFFFF else 0x40FFFFFF),
            Color(0x00FFFFFF)
        )
    )

    Box(
        modifier = modifier
            .shadow(
                elevation = if (isPressed) 8.dp else 4.dp,
                shape = glassShape,
                ambientColor = Color(LiquidGlassUtils.COLOR_GLASS_GLOW),
                spotColor = Color(LiquidGlassUtils.COLOR_GLASS_GLOW)
            )
            .background(brush = bgBrush, shape = glassShape)
            .background(brush = sheenBrush, shape = glassShape)
            .border(
                width = 1.dp,
                color = Color(if (isPressed) 0x90A0C8FF else LiquidGlassUtils.COLOR_GLASS_BORDER.toLong()),
                shape = glassShape
            )
    ) {
        content()
    }
}
