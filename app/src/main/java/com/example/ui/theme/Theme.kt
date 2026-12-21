package com.example.ui.theme

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.unit.dp

private val NkLightColorScheme = lightColorScheme(
    primary = NkMagenta,
    onPrimary = NkWhite,
    primaryContainer = NkBlushStrong,
    onPrimaryContainer = NkMagentaDark,
    secondary = NkPink,
    onSecondary = NkWhite,
    secondaryContainer = NkBlush,
    onSecondaryContainer = NkMagenta,
    tertiary = NkGreen,
    onTertiary = NkWhite,
    tertiaryContainer = NkGreenBg,
    onTertiaryContainer = NkGreen,
    background = NkWhite,
    onBackground = NkInk,
    surface = NkWhite,
    onSurface = NkInk,
    surfaceVariant = NkSurfaceAlt,
    onSurfaceVariant = NkMuted,
    outline = NkBorder,
    outlineVariant = NkBorder,
    error = NkRed,
    onError = NkWhite,
    errorContainer = NkRedBg,
    onErrorContainer = NkRed
)

val NkShapes = Shapes(
    extraSmall = RoundedCornerShape(6.dp),
    small = RoundedCornerShape(10.dp),
    medium = RoundedCornerShape(14.dp),
    large = RoundedCornerShape(18.dp),
    extraLarge = RoundedCornerShape(24.dp)
)

@Composable
fun NKCommunicationTheme(content: @Composable () -> Unit) {
    MaterialTheme(
        colorScheme = NkLightColorScheme,
        typography = Typography,
        shapes = NkShapes,
        content = content
    )
}
