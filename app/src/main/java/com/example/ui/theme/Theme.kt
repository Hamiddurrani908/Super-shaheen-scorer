package com.example.ui.theme

import android.app.Activity
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.SideEffect
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.unit.dp
import androidx.core.view.WindowCompat

private val SuperShaheenColorScheme = darkColorScheme(
    primary = CricketGreen,
    onPrimary = PureWhite,
    primaryContainer = CricketGreenDark,
    onPrimaryContainer = PureWhite,
    secondary = SubtleGold,
    onSecondary = BgDark,
    secondaryContainer = GoldMuted,
    onSecondaryContainer = GoldSoft,
    tertiary = BoundaryBlue,
    onTertiary = PureWhite,
    background = BgDark,
    onBackground = PureWhite,
    surface = SurfaceCharcoal,
    onSurface = PureWhite,
    surfaceVariant = SurfaceElevated,
    onSurfaceVariant = MutedText,
    outline = SurfaceBorder,
    outlineVariant = SurfaceBorder,
    error = WicketRed,
    onError = PureWhite
)

private val AppShapes = Shapes(
    small = RoundedCornerShape(8.dp),
    medium = RoundedCornerShape(12.dp),
    large = RoundedCornerShape(16.dp),
    extraLarge = RoundedCornerShape(20.dp)
)

@Composable
fun TeamScorerTheme(
    content: @Composable () -> Unit
) {
    val view = LocalView.current
    if (!view.isInEditMode) {
        SideEffect {
            val window = (view.context as? Activity)?.window ?: return@SideEffect
            WindowCompat.getInsetsController(window, view).isAppearanceLightStatusBars = false
            WindowCompat.getInsetsController(window, view).isAppearanceLightNavigationBars = false
        }
    }

    MaterialTheme(
        colorScheme = SuperShaheenColorScheme,
        typography = Typography,
        shapes = AppShapes,
        content = content
    )
}
