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

private val DeckLinkDarkColorScheme = darkColorScheme(
    primary = Indigo400,
    onPrimary = PureWhite,
    primaryContainer = IndigoTintDark,
    onPrimaryContainer = Indigo400,
    secondary = Zinc200,
    onSecondary = Zinc950,
    secondaryContainer = Zinc850,
    onSecondaryContainer = Zinc50,
    tertiary = Emerald500,
    onTertiary = Zinc950,
    tertiaryContainer = EmeraldTintDark,
    onTertiaryContainer = Emerald500,
    error = Rose500,
    onError = PureWhite,
    background = Zinc950,
    onBackground = Zinc50,
    surface = Zinc925,
    onSurface = Zinc50,
    surfaceVariant = Zinc900,
    onSurfaceVariant = Zinc400,
    surfaceContainerLowest = Zinc950,
    surfaceContainerLow = Zinc925,
    surfaceContainer = Zinc900,
    surfaceContainerHigh = Zinc850,
    surfaceContainerHighest = Zinc800,
    outline = Color(0xFF23232A),
    outlineVariant = Color(0xFF34343E)
)

private val DeckLinkLightColorScheme = lightColorScheme(
    primary = Indigo600,
    onPrimary = PureWhite,
    primaryContainer = IndigoTintLight,
    onPrimaryContainer = Indigo600,
    secondary = Zinc950,
    onSecondary = PureWhite,
    secondaryContainer = Zinc100,
    onSecondaryContainer = Zinc950,
    tertiary = Emerald600,
    onTertiary = PureWhite,
    tertiaryContainer = EmeraldTintLight,
    onTertiaryContainer = Emerald600,
    error = Rose600,
    onError = PureWhite,
    background = Zinc50,
    onBackground = Zinc950,
    surface = PureWhite,
    onSurface = Zinc950,
    surfaceVariant = Zinc100,
    onSurfaceVariant = Zinc500,
    surfaceContainerLowest = PureWhite,
    surfaceContainerLow = Zinc50,
    surfaceContainer = Zinc100,
    surfaceContainerHigh = Zinc200,
    surfaceContainerHighest = Color(0xFFD4D4D8),
    outline = Zinc200,
    outlineVariant = Color(0xFFD4D4D8)
)

val DeckLinkShapes = Shapes(
    extraSmall = RoundedCornerShape(6.dp),
    small = RoundedCornerShape(10.dp),
    medium = RoundedCornerShape(14.dp),
    large = RoundedCornerShape(18.dp),
    extraLarge = RoundedCornerShape(22.dp)
)

object DeckLinkTokens {
    val palette: DeckLinkPalette
        @Composable
        @ReadOnlyComposable
        get() = LocalDeckLinkPalette.current
}

@Composable
fun DeckLinkTheme(
    darkTheme: Boolean = true,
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
