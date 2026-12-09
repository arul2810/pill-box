package com.pillshuffle.meds.ui.components

import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.size
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.pillshuffle.meds.ui.theme.FlowerGold
import com.pillshuffle.meds.ui.theme.PillBoxTheme
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin

/**
 * Modern Material 3 surface backdrop with a subtle pastel (Light) or soft ambient (Dark) radial wash
 * echoing the Figma Riff 28 ambient motion while preserving crisp Material 3 tonal legibility.
 */
@Composable
fun AmbientGlowBackground(
    modifier: Modifier = Modifier,
    topAccentColor: Color = PillBoxTheme.semantic.glowPrimary,
    bottomAccentColor: Color = PillBoxTheme.semantic.glowWarm,
    content: @Composable BoxScope.() -> Unit
) {
    val isDark = isSystemInDarkTheme()
    val transition = rememberInfiniteTransition(label = "ambientGlow")
    val drift by transition.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 8000, easing = LinearEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "glowDrift"
    )

    val topAlpha = if (isDark) 0.22f else 0.12f
    val bottomAlpha = if (isDark) 0.16f else 0.11f

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
    ) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            val w = size.width
            val h = size.height

            val primaryCenter = Offset(
                x = w * (0.14f + 0.10f * drift),
                y = h * (0.20f + 0.06f * drift)
            )
            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(
                        topAccentColor.copy(alpha = topAlpha),
                        topAccentColor.copy(alpha = topAlpha * 0.3f),
                        Color.Transparent
                    ),
                    center = primaryCenter,
                    radius = w * 0.85f
                ),
                radius = w * 0.85f,
                center = primaryCenter
            )

            val warmCenter = Offset(
                x = w * (0.86f - 0.12f * drift),
                y = h * (0.82f - 0.08f * drift)
            )
            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(
                        bottomAccentColor.copy(alpha = bottomAlpha),
                        bottomAccentColor.copy(alpha = bottomAlpha * 0.3f),
                        Color.Transparent
                    ),
                    center = warmCenter,
                    radius = w * 0.80f
                ),
                radius = w * 0.80f,
                center = warmCenter
            )
        }
        content()
    }
}

/**
 * Purple 6-petal flower mark with golden center inspired by the Figma Splash Screen (node 1:3).
 */
@Composable
fun PillFlowerLogo(
    modifier: Modifier = Modifier,
    size: Dp = 44.dp
) {
    val petalColors = listOf(
        Color(0xFF3E187A),
        Color(0xFF53229B),
        Color(0xFF6630B8),
        Color(0xFF7942CE),
        Color(0xFF8E5DE0),
        Color(0xFFA77DF0)
    )
    Canvas(modifier = modifier.size(size)) {
        val cx = this.size.width / 2f
        val cy = this.size.height / 2f
        val orbit = this.size.minDimension * 0.24f
        val petalR = this.size.minDimension * 0.23f

        for (i in 0 until 6) {
            val angle = (i * 60.0 - 120.0) * PI / 180.0
            val px = cx + (orbit * cos(angle)).toFloat()
            val py = cy + (orbit * sin(angle)).toFloat()
            drawCircle(
                color = petalColors[i],
                radius = petalR,
                center = Offset(px, py)
            )
        }
        drawCircle(
            color = FlowerGold,
            radius = this.size.minDimension * 0.16f,
            center = Offset(cx, cy)
        )
    }
}
