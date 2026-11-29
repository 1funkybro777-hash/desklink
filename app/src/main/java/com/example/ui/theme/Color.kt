package com.example.ui.theme

import androidx.compose.runtime.Immutable
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color

// Obsidian Studio (Dark) — Linear / Vercel / Raycast calibrated neutral zinc
val Zinc950 = Color(0xFF09090B)
val Zinc925 = Color(0xFF101014)
val Zinc900 = Color(0xFF16161B)
val Zinc850 = Color(0xFF1E1E24)
val Zinc800 = Color(0xFF27272F)
val Zinc700 = Color(0xFF3A3A46)
val Zinc500 = Color(0xFF71717A)
val Zinc400 = Color(0xFFA1A1AA)
val Zinc200 = Color(0xFFE4E4E7)
val Zinc100 = Color(0xFFF4F4F5)
val Zinc50 = Color(0xFFFAFAFA)

// Signature Linear-grade Indigo-Cobalt Accent
val Indigo500 = Color(0xFF6366F1)
val Indigo400 = Color(0xFF818CF8)
val Indigo600 = Color(0xFF4F46E5)
val IndigoTintDark = Color(0x246366F1)
val IndigoTintLight = Color(0xFFEEF2FF)

// Functional Telemetry Semantics (used sparingly & purposefully)
val Emerald500 = Color(0xFF10B981)
val Emerald600 = Color(0xFF059669)
val EmeraldTintDark = Color(0x2210B981)
val EmeraldTintLight = Color(0xFFECFDF5)

val Amber500 = Color(0xFFF59E0B)
val AmberTintDark = Color(0x22F59E0B)
val AmberTintLight = Color(0xFFFFFBEB)

val Rose500 = Color(0xFFF43F5E)
val Rose600 = Color(0xFFE11D48)
val RoseTintDark = Color(0x22F43F5E)
val RoseTintLight = Color(0xFFFFF1F2)

val PureWhite = Color(0xFFFFFFFF)
val PureBlack = Color(0xFF000000)

@Immutable
data class DeckLinkPalette(
    val isDark: Boolean,
    val canvas: Color,
    val surface: Color,
    val surfaceElevated: Color,
    val surfaceSubtle: Color,
    val border: Color,
    val borderStrong: Color,
    val ink: Color,
    val inkSecondary: Color,
    val inkMuted: Color,
    val accent: Color,
    val accentOn: Color,
    val accentSoft: Color,
    val live: Color,
    val liveSoft: Color,
    val warning: Color,
    val warningSoft: Color,
    val danger: Color,
    val dangerSoft: Color
)

val DarkDeckLinkPalette = DeckLinkPalette(
    isDark = true,
    canvas = Zinc950,
    surface = Zinc925,
    surfaceElevated = Zinc900,
    surfaceSubtle = Zinc850,
    border = Color(0xFF23232A),
    borderStrong = Color(0xFF34343E),
    ink = Zinc50,
    inkSecondary = Zinc400,
    inkMuted = Zinc500,
    accent = Indigo400,
    accentOn = PureWhite,
    accentSoft = IndigoTintDark,
    live = Emerald500,
    liveSoft = EmeraldTintDark,
    warning = Amber500,
    warningSoft = AmberTintDark,
    danger = Rose500,
    dangerSoft = RoseTintDark
)

val LightDeckLinkPalette = DeckLinkPalette(
    isDark = false,
    canvas = Zinc50,
    surface = PureWhite,
    surfaceElevated = PureWhite,
    surfaceSubtle = Zinc100,
    border = Zinc200,
    borderStrong = Color(0xFFD4D4D8),
    ink = Zinc950,
    inkSecondary = Color(0xFF52525B),
    inkMuted = Zinc500,
    accent = Indigo600,
    accentOn = PureWhite,
    accentSoft = IndigoTintLight,
    live = Emerald600,
    liveSoft = EmeraldTintLight,
    warning = Color(0xFFD97706),
    warningSoft = AmberTintLight,
    danger = Rose600,
    dangerSoft = RoseTintLight
)

val LocalDeckLinkPalette = staticCompositionLocalOf { DarkDeckLinkPalette }
