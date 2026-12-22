package com.example.ui.theme

import android.app.Activity
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.ReadOnlyComposable
import androidx.compose.runtime.SideEffect
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.unit.dp
import androidx.core.view.WindowCompat

private val DeckLinkLightColorScheme = lightColorScheme(
    primary = Blue600,
    onPrimary = PureWhite,
    primaryContainer = BlueTintLight,
    onPrimaryContainer = Blue600,
    secondary = Teal600,
    onSecondary = PureWhite,
    secondaryContainer = TealTintLight,
    onSecondaryContainer = Teal600,
    tertiary = Violet600,
    onTertiary = PureWhite,
    tertiaryContainer = VioletTintLight,
    onTertiaryContainer = Violet600,
    error = Rose600,
    onError = PureWhite,
    errorContainer = RoseTintLight,
    onErrorContainer = Rose600,
    background = Slate50,
    onBackground = Color(0xFF0F172A),
    surface = PureWhite,
    onSurface = Color(0xFF0F172A),
    surfaceVariant = Slate100,
    onSurfaceVariant = Slate500,
    surfaceContainerLowest = PureWhite,
    surfaceContainerLow = Slate50,
    surfaceContainer = Slate100,
    surfaceContainerHigh = Slate150,
    surfaceContainerHighest = Slate200,
    outline = Color(0xFFE6ECF4),
    outlineVariant = Slate300
)

private val DeckLinkDarkColorScheme = darkColorScheme(
    primary = Blue400,
    onPrimary = Color(0xFF081224),
    primaryContainer = BlueTintDark,
    onPrimaryContainer = Blue400,
    secondary = Teal400,
    onSecondary = Color(0xFF06201E),
    secondaryContainer = TealTintDark,
    onSecondaryContainer = Teal400,
    tertiary = Violet400,
    onTertiary = Color(0xFF1A1033),
    tertiaryContainer = VioletTintDark,
    onTertiaryContainer = Violet400,
    error = Rose400,
    onError = Color(0xFF2B0A14),
    errorContainer = RoseTintDark,
    onErrorContainer = Rose400,
    background = Slate950,
    onBackground = Color(0xFFF8FAFC),
    surface = Slate925,
    onSurface = Color(0xFFF8FAFC),
    surfaceVariant = Slate900,
    onSurfaceVariant = Slate300,
    surfaceContainerLowest = Slate950,
    surfaceContainerLow = Slate925,
    surfaceContainer = Slate900,
    surfaceContainerHigh = Slate850,
    surfaceContainerHighest = Slate800,
    outline = Color(0xFF1F2B3F),
    outlineVariant = Color(0xFF31415A)
)

val DeckLinkShapes = Shapes(
    extraSmall = RoundedCornerShape(8.dp),
    small = RoundedCornerShape(12.dp),
    medium = RoundedCornerShape(16.dp),
    large = RoundedCornerShape(20.dp),
    extraLarge = RoundedCornerShape(26.dp)
)

object DeckLinkTokens {
    val palette: DeckLinkPalette
        @Composable
        @ReadOnlyComposable
        get() = LocalDeckLinkPalette.current
}

@Composable
fun DeckLinkTheme(
    darkTheme: Boolean = false,
    content: @Composable () -> Unit
) {
    val palette = if (darkTheme) DarkDeckLinkPalette else LightDeckLinkPalette
    val colorScheme = if (darkTheme) DeckLinkDarkColorScheme else DeckLinkLightColorScheme

    val view = LocalView.current
    if (!view.isInEditMode) {
        SideEffect {
            val window = (view.context as? Activity)?.window
            if (window != null) {
                val controller = WindowCompat.getInsetsController(window, view)
                controller.isAppearanceLightStatusBars = !darkTheme
                controller.isAppearanceLightNavigationBars = !darkTheme
            }
        }
    }

    CompositionLocalProvider(LocalDeckLinkPalette provides palette) {
        MaterialTheme(
            colorScheme = colorScheme,
            typography = DeckLinkTypography,
            shapes = DeckLinkShapes,
            content = content
        )
    }
}
