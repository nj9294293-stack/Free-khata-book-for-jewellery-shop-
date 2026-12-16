package com.example.ui.theme

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp

private val RoyalLightColorScheme = lightColorScheme(
    primary = RoyalMaroon,
    onPrimary = Color.White,
    primaryContainer = RoyalMaroonContainer,
    onPrimaryContainer = OnRoyalMaroonContainer,
    secondary = HeritageGold,
    onSecondary = Color.White,
    secondaryContainer = HeritageGoldContainer,
    onSecondaryContainer = OnHeritageGoldContainer,
    tertiary = JamaEmerald,
    onTertiary = Color.White,
    tertiaryContainer = JamaEmeraldBg,
    onTertiaryContainer = JamaEmerald,
    background = IvoryBackground,
    onBackground = InkPrimary,
    surface = PureCardSurface,
    onSurface = InkPrimary,
    surfaceVariant = WarmSurfaceVariant,
    onSurfaceVariant = InkSecondary,
    outline = GoldenOutline,
    outlineVariant = SubtleDivider,
    error = UdhaarCrimson,
    onError = Color.White,
    errorContainer = UdhaarCrimsonBg,
    onErrorContainer = UdhaarCrimson
)

private val RoyalDarkColorScheme = darkColorScheme(
    primary = DarkGoldPrimary,
    onPrimary = RoyalMaroonDark,
    primaryContainer = RoyalMaroon,
    onPrimaryContainer = HeritageGoldBright,
    secondary = DarkMaroonSecondary,
    onSecondary = RoyalMaroonDark,
    secondaryContainer = DarkVelvetSurfaceHigh,
    onSecondaryContainer = HeritageGoldLight,
    tertiary = Color(0xFF6DD49E),
    onTertiary = Color(0xFF00391D),
    background = DarkVelvetBg,
    onBackground = DarkTextPrimary,
    surface = DarkVelvetSurface,
    onSurface = DarkTextPrimary,
    surfaceVariant = DarkVelvetSurfaceHigh,
    onSurfaceVariant = DarkTextSecondary,
    outline = DarkOutline,
    outlineVariant = Color(0xFF3A2328),
    error = Color(0xFFFF8A8F),
    onError = Color(0xFF560A10),
    errorContainer = Color(0xFF4D151B),
    onErrorContainer = Color(0xFFFFDAD9)
)

val AbhishekShapes = Shapes(
    small = RoundedCornerShape(10.dp),
    medium = RoundedCornerShape(16.dp),
    large = RoundedCornerShape(22.dp),
    extraLarge = RoundedCornerShape(28.dp)
)

@Composable
fun AbhishekJewellersTheme(
    darkTheme: Boolean = false,
    content: @Composable () -> Unit
) {
    // Warm royal jewellery theme intentionally keeps high-contrast ivory & maroon counter look
    val colorScheme = if (darkTheme) RoyalDarkColorScheme else RoyalLightColorScheme

    MaterialTheme(
        colorScheme = colorScheme,
        typography = AbhishekTypography,
        shapes = AbhishekShapes,
        content = content
    )
}
