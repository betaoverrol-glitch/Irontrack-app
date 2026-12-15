package com.example.ui.theme

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp

private val IronDarkColorScheme = darkColorScheme(
    primary = ElectricGreen,
    onPrimary = IronBackgroundDark,
    primaryContainer = Color(0xFF233015),
    onPrimaryContainer = ElectricGreen,
    secondary = IronWhite,
    onSecondary = IronBackgroundDark,
    secondaryContainer = IronSurfaceHighDark,
    onSecondaryContainer = IronTextPrimaryDark,
    tertiary = CarbsColor,
    onTertiary = IronBackgroundDark,
    background = IronBackgroundDark,
    onBackground = IronTextPrimaryDark,
    surface = IronSurfaceDark,
    onSurface = IronTextPrimaryDark,
    surfaceVariant = IronSurfaceElevatedDark,
    onSurfaceVariant = IronTextSecondaryDark,
    surfaceContainerLow = IronSurfaceDark,
    surfaceContainer = IronSurfaceElevatedDark,
    surfaceContainerHigh = IronSurfaceHighDark,
    outline = IronOutlineDark,
    outlineVariant = Color(0xFF222731),
    error = DangerColor,
    onError = IronBackgroundDark
)

private val IronLightColorScheme = lightColorScheme(
    primary = IronGreenLightMode,
    onPrimary = Color.White,
    primaryContainer = Color(0xFFD9F7B0),
    onPrimaryContainer = Color(0xFF1A3A00),
    secondary = IronTextPrimaryLight,
    onSecondary = Color.White,
    secondaryContainer = IronSurfaceElevatedLight,
    onSecondaryContainer = IronTextPrimaryLight,
    tertiary = Color(0xFF006D9E),
    onTertiary = Color.White,
    background = IronBackgroundLight,
    onBackground = IronTextPrimaryLight,
    surface = IronSurfaceLight,
    onSurface = IronTextPrimaryLight,
    surfaceVariant = IronSurfaceElevatedLight,
    onSurfaceVariant = IronTextSecondaryLight,
    surfaceContainerLow = IronSurfaceLight,
    surfaceContainer = IronSurfaceElevatedLight,
    surfaceContainerHigh = Color(0xFFE3E8EF),
    outline = IronOutlineLight,
    outlineVariant = Color(0xFFE5EAF0),
    error = Color(0xFFC62828),
    onError = Color.White
)

val IronTrackShapes = Shapes(
    small = RoundedCornerShape(10.dp),
    medium = RoundedCornerShape(16.dp),
    large = RoundedCornerShape(22.dp),
    extraLarge = RoundedCornerShape(28.dp)
)

@Composable
fun IronTrackTheme(
    darkTheme: Boolean = true,
    content: @Composable () -> Unit
) {
    val colorScheme = if (darkTheme) IronDarkColorScheme else IronLightColorScheme
    MaterialTheme(
        colorScheme = colorScheme,
        typography = IronTrackTypography,
        shapes = IronTrackShapes,
        content = content
    )
}
