package com.example.ui.theme

import androidx.compose.runtime.Immutable
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color

// Clean Porcelain & Cool Slate Neutrals (Modern Consumer / Pro App System)
val Slate950 = Color(0xFF0B1120)
val Slate925 = Color(0xFF101727)
val Slate900 = Color(0xFF161F33)
val Slate850 = Color(0xFF1E293B)
val Slate800 = Color(0xFF283548)
val Slate700 = Color(0xFF334155)
val Slate600 = Color(0xFF475569)
val Slate500 = Color(0xFF64748B)
val Slate400 = Color(0xFF94A3B8)
val Slate300 = Color(0xFFCBD5E1)
val Slate200 = Color(0xFFE2E8F0)
val Slate150 = Color(0xFFEBF0F6)
val Slate100 = Color(0xFFF1F5F9)
val Slate50 = Color(0xFFF5F7FB)

val PureWhite = Color(0xFFFFFFFF)
val PureBlack = Color(0xFF000000)

// Primary Brand Blue (Crisp, trustworthy, universal modern app blue)
val Blue500 = Color(0xFF3B82F6)
val Blue600 = Color(0xFF2563EB)
val Blue400 = Color(0xFF60A5FA)
val BlueTintLight = Color(0xFFEFF6FF)
val BlueTintDark = Color(0x293B82F6)

// Legacy aliases kept for any direct references
val Indigo500 = Blue500
val Indigo400 = Blue400
val Indigo600 = Blue600
val IndigoTintDark = BlueTintDark
val IndigoTintLight = BlueTintLight

// Minimal Colorful Category Accents (clean saturated foreground + soft tinted container)
val Emerald600 = Color(0xFF059669)
val Emerald500 = Color(0xFF10B981)
val Emerald400 = Color(0xFF34D399)
val EmeraldTintLight = Color(0xFFECFDF5)
val EmeraldTintDark = Color(0x2610B981)

val Orange600 = Color(0xFFEA580C)
val Orange500 = Color(0xFFF97316)
val Orange400 = Color(0xFFFB923C)
val OrangeTintLight = Color(0xFFFFF7ED)
val OrangeTintDark = Color(0x26F97316)

val Violet600 = Color(0xFF7C3AED)
val Violet500 = Color(0xFF8B5CF6)
val Violet400 = Color(0xFFA78BFA)
val VioletTintLight = Color(0xFFF5F3FF)
val VioletTintDark = Color(0x268B5CF6)

val Sky600 = Color(0xFF0284C7)
val Sky500 = Color(0xFF0EA5E9)
val Sky400 = Color(0xFF38BDF8)
val SkyTintLight = Color(0xFFF0F9FF)
val SkyTintDark = Color(0x260EA5E9)

val Amber600 = Color(0xFFD97706)
val Amber500 = Color(0xFFF59E0B)
val Amber400 = Color(0xFFFBBF24)
val AmberTintLight = Color(0xFFFFFBEB)
val AmberTintDark = Color(0x26F59E0B)

val Rose600 = Color(0xFFE11D48)
val Rose500 = Color(0xFFF43F5E)
val Rose400 = Color(0xFFFB7185)
val RoseTintLight = Color(0xFFFFF1F2)
val RoseTintDark = Color(0x26F43F5E)

val Teal600 = Color(0xFF0D9488)
val Teal500 = Color(0xFF14B8A6)
val Teal400 = Color(0xFF2DD4BF)
val TealTintLight = Color(0xFFF0FDFA)
val TealTintDark = Color(0x2614B8A6)

@Immutable
data class AccentSwatch(
    val fg: Color,
    val soft: Color
)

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
    val dangerSoft: Color,
    // Purposeful minimal-colorful category swatches
    val blue: AccentSwatch,
    val emerald: AccentSwatch,
    val orange: AccentSwatch,
    val violet: AccentSwatch,
    val sky: AccentSwatch,
    val amber: AccentSwatch,
    val rose: AccentSwatch,
    val teal: AccentSwatch
)

val LightDeckLinkPalette = DeckLinkPalette(
    isDark = false,
    canvas = Slate50,
    surface = PureWhite,
    surfaceElevated = PureWhite,
    surfaceSubtle = Slate100,
    border = Color(0xFFE6ECF4),
    borderStrong = Color(0xFFCBD5E1),
    ink = Color(0xFF0F172A),
    inkSecondary = Color(0xFF475569),
    inkMuted = Color(0xFF64748B),
    accent = Blue600,
    accentOn = PureWhite,
    accentSoft = BlueTintLight,
    live = Emerald600,
    liveSoft = EmeraldTintLight,
    warning = Amber600,
    warningSoft = AmberTintLight,
    danger = Rose600,
    dangerSoft = RoseTintLight,
    blue = AccentSwatch(fg = Blue600, soft = BlueTintLight),
    emerald = AccentSwatch(fg = Emerald600, soft = EmeraldTintLight),
    orange = AccentSwatch(fg = Orange600, soft = OrangeTintLight),
    violet = AccentSwatch(fg = Violet600, soft = VioletTintLight),
    sky = AccentSwatch(fg = Sky600, soft = SkyTintLight),
    amber = AccentSwatch(fg = Amber600, soft = AmberTintLight),
    rose = AccentSwatch(fg = Rose600, soft = RoseTintLight),
    teal = AccentSwatch(fg = Teal600, soft = TealTintLight)
)

val DarkDeckLinkPalette = DeckLinkPalette(
    isDark = true,
    canvas = Slate950,
    surface = Slate925,
    surfaceElevated = Slate900,
    surfaceSubtle = Slate850,
    border = Color(0xFF1F2B3F),
    borderStrong = Color(0xFF31415A),
    ink = Color(0xFFF8FAFC),
    inkSecondary = Slate300,
    inkMuted = Slate400,
    accent = Blue400,
    accentOn = Color(0xFF081224),
    accentSoft = BlueTintDark,
    live = Emerald400,
    liveSoft = EmeraldTintDark,
    warning = Amber400,
    warningSoft = AmberTintDark,
    danger = Rose400,
    dangerSoft = RoseTintDark,
    blue = AccentSwatch(fg = Blue400, soft = BlueTintDark),
    emerald = AccentSwatch(fg = Emerald400, soft = EmeraldTintDark),
    orange = AccentSwatch(fg = Orange400, soft = OrangeTintDark),
    violet = AccentSwatch(fg = Violet400, soft = VioletTintDark),
    sky = AccentSwatch(fg = Sky400, soft = SkyTintDark),
    amber = AccentSwatch(fg = Amber400, soft = AmberTintDark),
    rose = AccentSwatch(fg = Rose400, soft = RoseTintDark),
    teal = AccentSwatch(fg = Teal400, soft = TealTintDark)
)

val LocalDeckLinkPalette = staticCompositionLocalOf { LightDeckLinkPalette }
