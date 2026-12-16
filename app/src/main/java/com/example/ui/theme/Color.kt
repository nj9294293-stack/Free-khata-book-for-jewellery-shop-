package com.example.ui.theme

import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color

// Royal Heritage Jewellery Palette — Zaveri Maroon, Burnished 22K Gold & Champagne Ivory
val RoyalMaroon = Color(0xFF660E21)
val RoyalMaroonRich = Color(0xFF7D142A)
val RoyalMaroonDark = Color(0xFF3E0613)
val RoyalMaroonDeepest = Color(0xFF2B030C)
val RoyalMaroonContainer = Color(0xFFFBECF0)
val OnRoyalMaroonContainer = Color(0xFF3B0511)

val HeritageGold = Color(0xFFC28A20)
val HeritageGoldDeep = Color(0xFF9C6910)
val HeritageGoldLight = Color(0xFFE6BC65)
val HeritageGoldBright = Color(0xFFF7DD97)
val ChampagneTint = Color(0xFFFFF8E8)
val HeritageGoldContainer = Color(0xFFFFF3D4)
val OnHeritageGoldContainer = Color(0xFF543600)

val IvoryBackground = Color(0xFFFAF4EB)
val PureCardSurface = Color(0xFFFFFFFF)
val WarmSurfaceVariant = Color(0xFFF3E9DC)
val GoldenOutline = Color(0xFFE3CFB4)
val GoldenOutlineStrong = Color(0xFFD4B483)
val SubtleDivider = Color(0xFFEDE0CE)

val InkPrimary = Color(0xFF211316)
val InkSecondary = Color(0xFF695357)
val InkMuted = Color(0xFF8C7679)

// Semantic Jewellery Counter Status Tokens
val UdhaarCrimson = Color(0xFFB31E2A)
val UdhaarCrimsonBg = Color(0xFFFDECEE)

val JamaEmerald = Color(0xFF12693E)
val JamaEmeraldBg = Color(0xFFE5F6ED)

val GirviAmber = Color(0xFF945E00)
val GirviAmberBg = Color(0xFFFFF3D1)

// Luxury Metallic & Velvet Brushes
val BrushedGoldHorizontalBrush = Brush.horizontalGradient(
    colors = listOf(
        Color(0xFFA87214),
        Color(0xFFE5BA5D),
        Color(0xFFF4D688),
        Color(0xFFC48B22)
    )
)

val SubtleGoldWashBrush = Brush.linearGradient(
    colors = listOf(
        Color(0xFFFFFAF0),
        Color(0xFFFFF3D6)
    )
)

val RoyalVelvetGradientBrush = Brush.verticalGradient(
    colors = listOf(
        RoyalMaroonDeepest.copy(alpha = 0.84f),
        RoyalMaroon.copy(alpha = 0.88f),
        RoyalMaroonDark.copy(alpha = 0.96f)
    )
)

val RoyalMaroonButtonBrush = Brush.horizontalGradient(
    colors = listOf(
        RoyalMaroonDark,
        RoyalMaroon,
        RoyalMaroonRich
    )
)

// Dark Theme Royal Velvet Tokens
val DarkVelvetBg = Color(0xFF160B0E)
val DarkVelvetSurface = Color(0xFF221216)
val DarkVelvetSurfaceHigh = Color(0xFF2E191E)
val DarkGoldPrimary = Color(0xFFE6BC62)
val DarkMaroonSecondary = Color(0xFFF2B3BD)
val DarkTextPrimary = Color(0xFFFAF1EA)
val DarkTextSecondary = Color(0xFFCBB6B9)
val DarkOutline = Color(0xFF4B3036)
