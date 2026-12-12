package com.example.ui.theme

import android.os.Build
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.dynamicDarkColorScheme
import androidx.compose.material3.dynamicLightColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp

private val LightColorScheme = lightColorScheme(
    primary = DeepForestTeal,
    onPrimary = Color.White,
    primaryContainer = Color(0xFFD1EAE4),
    onPrimaryContainer = DeepForestTealDark,
    secondary = SageLeaf,
    onSecondary = Color.White,
    secondaryContainer = Color(0xFFD7EFE2),
    onSecondaryContainer = Color(0xFF103826),
    tertiary = WarmTerracotta,
    onTertiary = Color.White,
    tertiaryContainer = SoftTerracotta,
    onTertiaryContainer = Color(0xFF6A2710),
    background = WarmSandBackground,
    onBackground = InkSlate,
    surface = WarmPaperSurface,
    onSurface = InkSlate,
    surfaceVariant = WarmStoneContainer,
    onSurfaceVariant = MutedSlate,
    outline = WarmStoneVariant,
    error = CrimsonError,
    onError = Color.White,
    errorContainer = CrimsonSoft,
    onErrorContainer = CrimsonError,
)

private val DarkColorScheme = darkColorScheme(
    primary = MintPrimaryDark,
    onPrimary = DarkOnPrimary,
    primaryContainer = Color(0xFF164A41),
    onPrimaryContainer = Color(0xFFA7F3DE),
    secondary = Color(0xFF7FD1A7),
    onSecondary = Color(0xFF0A3321),
    secondaryContainer = Color(0xFF1A4633),
    onSecondaryContainer = Color(0xFFC8F3DB),
    tertiary = TerracottaDark,
    onTertiary = Color(0xFF4F1B0A),
    tertiaryContainer = Color(0xFF6B2B16),
    onTertiaryContainer = Color(0xFFFFDBD0),
    background = DarkForestBackground,
    onBackground = LightInkDark,
    surface = DarkForestSurface,
    onSurface = LightInkDark,
    surfaceVariant = DarkForestSurfaceVariant,
    onSurfaceVariant = MutedInkDark,
    outline = Color(0xFF334740),
    error = Color(0xFFFCA5A5),
    onError = Color(0xFF5C0B0B),
    errorContainer = Color(0xFF7F1D1D),
    onErrorContainer = Color(0xFFFEE2E2),
)

val SendaShapes = Shapes(
    small = RoundedCornerShape(10.dp),
    medium = RoundedCornerShape(16.dp),
    large = RoundedCornerShape(22.dp),
    extraLarge = RoundedCornerShape(28.dp),
)

@Composable
fun SendaTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    dynamicColor: Boolean = false,
    content: @Composable () -> Unit,
) {
    val colorScheme = when {
        dynamicColor && Build.VERSION.SDK_INT >= Build.VERSION_CODES.S -> {
            val context = LocalContext.current
            if (darkTheme) dynamicDarkColorScheme(context) else dynamicLightColorScheme(context)
        }
        darkTheme -> DarkColorScheme
        else -> LightColorScheme
    }

    MaterialTheme(
        colorScheme = colorScheme,
        typography = SendaTypography,
        shapes = SendaShapes,
        content = content,
    )
}
