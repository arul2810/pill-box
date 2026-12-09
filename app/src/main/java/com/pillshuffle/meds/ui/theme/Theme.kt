package com.pillshuffle.meds.ui.theme

import android.os.Build
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.Typography
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.dynamicDarkColorScheme
import androidx.compose.material3.dynamicLightColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

// Brand & Expressive Material 3 Palette
val FlowerGold = Color(0xFFF7CF3D)

@Immutable
data class PillBoxSemanticColors(
    val success: Color,
    val onSuccess: Color,
    val successContainer: Color,
    val onSuccessContainer: Color,
    val warning: Color,
    val onWarning: Color,
    val warningContainer: Color,
    val onWarningContainer: Color,
    val morningAccent: Color,
    val morningContainer: Color,
    val afternoonAccent: Color,
    val afternoonContainer: Color,
    val dinnerAccent: Color,
    val dinnerContainer: Color,
    val glowPrimary: Color,
    val glowWarm: Color
)

private val LightSemanticColors = PillBoxSemanticColors(
    success = Color(0xFF146C43),
    onSuccess = Color(0xFFFFFFFF),
    successContainer = Color(0xFFD1F4E0),
    onSuccessContainer = Color(0xFF063A22),
    warning = Color(0xFF945D00),
    onWarning = Color(0xFFFFFFFF),
    warningContainer = Color(0xFFFFECC4),
    onWarningContainer = Color(0xFF472A00),
    morningAccent = Color(0xFFB36B00),
    morningContainer = Color(0xFFFFEFC8),
    afternoonAccent = Color(0xFF0F766E),
    afternoonContainer = Color(0xFFD2F4EE),
    dinnerAccent = Color(0xFF5B43C8),
    dinnerContainer = Color(0xFFE9E2FF),
    glowPrimary = Color(0xFF8B6CF0),
    glowWarm = Color(0xFFFFCE1F)
)

private val DarkSemanticColors = PillBoxSemanticColors(
    success = Color(0xFF6FE3A4),
    onSuccess = Color(0xFF00381D),
    successContainer = Color(0xFF0D472B),
    onSuccessContainer = Color(0xFFC8F7DB),
    warning = Color(0xFFFFD066),
    onWarning = Color(0xFF422C00),
    warningContainer = Color(0xFF4D3400),
    onWarningContainer = Color(0xFFFFE7B0),
    morningAccent = Color(0xFFFFD066),
    morningContainer = Color(0xFF42310E),
    afternoonAccent = Color(0xFF6AE0CC),
    afternoonContainer = Color(0xFF0E3D37),
    dinnerAccent = Color(0xFFC8B8FF),
    dinnerContainer = Color(0xFF332763),
    glowPrimary = Color(0xFF8B6CF0),
    glowWarm = Color(0xFFFFCE1F)
)

val LocalPillBoxColors = staticCompositionLocalOf { LightSemanticColors }

// Material 3 Expressive Light Color Scheme (High-Contrast Elder-Friendly)
private val ModernLightColorScheme = lightColorScheme(
    primary = Color(0xFF5B43C8),
    onPrimary = Color(0xFFFFFFFF),
    primaryContainer = Color(0xFFE8E0FF),
    onPrimaryContainer = Color(0xFF1A0962),
    secondary = Color(0xFF5D5970),
    onSecondary = Color(0xFFFFFFFF),
    secondaryContainer = Color(0xFFE5E0F6),
    onSecondaryContainer = Color(0xFF1B172B),
    tertiary = Color(0xFF146C43),
    onTertiary = Color(0xFFFFFFFF),
    tertiaryContainer = Color(0xFFD1F4E0),
    onTertiaryContainer = Color(0xFF05381F),
    background = Color(0xFFF7F5FC),
    onBackground = Color(0xFF1A1922),
    surface = Color(0xFFF7F5FC),
    onSurface = Color(0xFF1A1922),
    surfaceVariant = Color(0xFFE7E3F2),
    onSurfaceVariant = Color(0xFF494657),
    surfaceContainerLowest = Color(0xFFFFFFFF),
    surfaceContainerLow = Color(0xFFF3F0FA),
    surfaceContainer = Color(0xFFEDE9F7),
    surfaceContainerHigh = Color(0xFFE6E1F2),
    surfaceContainerHighest = Color(0xFFDFD9EC),
    outline = Color(0xFF7A768A),
    outlineVariant = Color(0xFFCDC7DB),
    error = Color(0xFFBA1A1A),
    onError = Color(0xFFFFFFFF),
    errorContainer = Color(0xFFFFDAD6),
    onErrorContainer = Color(0xFF410002)
)

// Material 3 Expressive Dark Color Scheme
private val ModernDarkColorScheme = darkColorScheme(
    primary = Color(0xFFCBBFFF),
    onPrimary = Color(0xFF2B137E),
    primaryContainer = Color(0xFF4229A4),
    onPrimaryContainer = Color(0xFFE8E0FF),
    secondary = Color(0xFFC9C4DC),
    onSecondary = Color(0xFF312E41),
    secondaryContainer = Color(0xFF474459),
    onSecondaryContainer = Color(0xFFE5E0F6),
    tertiary = Color(0xFF7BE5AA),
    onTertiary = Color(0xFF00391E),
    tertiaryContainer = Color(0xFF0C5232),
    onTertiaryContainer = Color(0xFFD1F4E0),
    background = Color(0xFF131218),
    onBackground = Color(0xFFE7E4F0),
    surface = Color(0xFF131218),
    onSurface = Color(0xFFE7E4F0),
    surfaceVariant = Color(0xFF2E2C38),
    onSurfaceVariant = Color(0xFFC8C4D6),
    surfaceContainerLowest = Color(0xFF0E0D12),
    surfaceContainerLow = Color(0xFF1B1A22),
    surfaceContainer = Color(0xFF201F29),
    surfaceContainerHigh = Color(0xFF2A2935),
    surfaceContainerHighest = Color(0xFF353342),
    outline = Color(0xFF928EA2),
    outlineVariant = Color(0xFF474457),
    error = Color(0xFFFFB4AB),
    onError = Color(0xFF690005),
    errorContainer = Color(0xFF93000A),
    onErrorContainer = Color(0xFFFFDAD6)
)

// Exact 5 Card Gradient Styles from Figma Riff 28 Card Shuffle (high contrast on both light & dark)
data class CardGradientStyle(
    val startColor: Color,
    val endColor: Color,
    val contentColor: Color,
    val secondaryContentColor: Color,
    val chipBackground: Color,
    val chipBorder: Color,
    val ringColor: Color
)

val FigmaCardStyles: List<CardGradientStyle> = listOf(
    CardGradientStyle(
        startColor = Color(0xFF7E5EE8),
        endColor = Color(0xFF5134C4),
        contentColor = Color(0xFFFFFFFF),
        secondaryContentColor = Color(0xE6FFFFFF),
        chipBackground = Color(0x2BFFFFFF),
        chipBorder = Color(0x70FFFFFF),
        ringColor = Color(0x2BFFFFFF)
    ),
    CardGradientStyle(
        startColor = Color(0xFFFFD347),
        endColor = Color(0xFFF5A524),
        contentColor = Color(0xFF19150A),
        secondaryContentColor = Color(0xD619150A),
        chipBackground = Color(0x2419150A),
        chipBorder = Color(0x6619150A),
        ringColor = Color(0x2219150A)
    ),
    CardGradientStyle(
        startColor = Color(0xFF3DDC84),
        endColor = Color(0xFF7CB7FF),
        contentColor = Color(0xFF0C1814),
        secondaryContentColor = Color(0xD60C1814),
        chipBackground = Color(0x240C1814),
        chipBorder = Color(0x660C1814),
        ringColor = Color(0x220C1814)
    ),
    CardGradientStyle(
        startColor = Color(0xFFC5B5FF),
        endColor = Color(0xFF8B6CF0),
        contentColor = Color(0xFF140D2B),
        secondaryContentColor = Color(0xD6140D2B),
        chipBackground = Color(0x24140D2B),
        chipBorder = Color(0x66140D2B),
        ringColor = Color(0x22140D2B)
    ),
    CardGradientStyle(
        startColor = Color(0xFFFFE58A),
        endColor = Color(0xFFC2B2FF),
        contentColor = Color(0xFF181426),
        secondaryContentColor = Color(0xD6181426),
        chipBackground = Color(0x24181426),
        chipBorder = Color(0x66181426),
        ringColor = Color(0x22181426)
    )
)

// Round 2 Confirmation Accent Card Palette (Distinct emerald/mint safety check cue)
val Round2CardStyles: List<CardGradientStyle> = listOf(
    CardGradientStyle(
        startColor = Color(0xFF3DDC84),
        endColor = Color(0xFF179E59),
        contentColor = Color(0xFF072112),
        secondaryContentColor = Color(0xDB072112),
        chipBackground = Color(0x24072112),
        chipBorder = Color(0x6E072112),
        ringColor = Color(0x24072112)
    ),
    CardGradientStyle(
        startColor = Color(0xFFA7F3C9),
        endColor = Color(0xFF3DDC84),
        contentColor = Color(0xFF072112),
        secondaryContentColor = Color(0xDB072112),
        chipBackground = Color(0x24072112),
        chipBorder = Color(0x6E072112),
        ringColor = Color(0x24072112)
    ),
    CardGradientStyle(
        startColor = Color(0xFFFFE58A),
        endColor = Color(0xFF3DDC84),
        contentColor = Color(0xFF072112),
        secondaryContentColor = Color(0xDB072112),
        chipBackground = Color(0x24072112),
        chipBorder = Color(0x6E072112),
        ringColor = Color(0x24072112)
    )
)

private val ExpressiveShapes = Shapes(
    small = RoundedCornerShape(14.dp),
    medium = RoundedCornerShape(20.dp),
    large = RoundedCornerShape(28.dp),
    extraLarge = RoundedCornerShape(32.dp)
)

private val ElderMaterialTypography = Typography(
    displayMedium = TextStyle(
        fontSize = 40.sp,
        lineHeight = 46.sp,
        fontWeight = FontWeight.Bold,
        letterSpacing = (-0.6).sp
    ),
    headlineLarge = TextStyle(
        fontSize = 31.sp,
        lineHeight = 38.sp,
        fontWeight = FontWeight.Bold,
        letterSpacing = (-0.4).sp
    ),
    headlineMedium = TextStyle(
        fontSize = 25.sp,
        lineHeight = 31.sp,
        fontWeight = FontWeight.Bold
    ),
    titleLarge = TextStyle(
        fontSize = 22.sp,
        lineHeight = 28.sp,
        fontWeight = FontWeight.SemiBold
    ),
    titleMedium = TextStyle(
        fontSize = 19.sp,
        lineHeight = 25.sp,
        fontWeight = FontWeight.SemiBold
    ),
    bodyLarge = TextStyle(
        fontSize = 18.sp,
        lineHeight = 25.sp,
        fontWeight = FontWeight.Normal
    ),
    bodyMedium = TextStyle(
        fontSize = 16.sp,
        lineHeight = 22.sp,
        fontWeight = FontWeight.Normal
    ),
    labelLarge = TextStyle(
        fontSize = 18.sp,
        lineHeight = 23.sp,
        fontWeight = FontWeight.Bold
    ),
    labelMedium = TextStyle(
        fontSize = 14.sp,
        lineHeight = 19.sp,
        fontWeight = FontWeight.Bold,
        letterSpacing = 0.6.sp
    )
)

object PillBoxTheme {
    val semantic: PillBoxSemanticColors
        @Composable get() = LocalPillBoxColors.current
}

@Composable
fun PillShuffleTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    dynamicColor: Boolean = false,
    content: @Composable () -> Unit
) {
    val colorScheme = when {
        dynamicColor && Build.VERSION.SDK_INT >= Build.VERSION_CODES.S -> {
            val context = LocalContext.current
            if (darkTheme) dynamicDarkColorScheme(context) else dynamicLightColorScheme(context)
        }
        darkTheme -> ModernDarkColorScheme
        else -> ModernLightColorScheme
    }
    val semanticColors = if (darkTheme) DarkSemanticColors else LightSemanticColors

    CompositionLocalProvider(LocalPillBoxColors provides semanticColors) {
        MaterialTheme(
            colorScheme = colorScheme,
            shapes = ExpressiveShapes,
            typography = ElderMaterialTypography,
            content = content
        )
    }
}
