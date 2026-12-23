package com.example.ui.theme

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.unit.dp

private val EditorialLibraryColorScheme = darkColorScheme(
    primary = PureWhitePill,
    onPrimary = PillInk,
    primaryContainer = EditorialElevated,
    onPrimaryContainer = WarmWhite,
    secondary = EditorialOrange,
    onSecondary = WarmWhite,
    secondaryContainer = EditorialOrangeMuted,
    onSecondaryContainer = WarmWhite,
    tertiary = MutedGrey,
    onTertiary = EditorialBg,
    background = EditorialBg,
    onBackground = WarmWhite,
    surface = EditorialSurface,
    onSurface = WarmWhite,
    surfaceVariant = EditorialElevated,
    onSurfaceVariant = MutedGrey,
    outline = HairlineDark,
    outlineVariant = HairlineDark,
    error = EditorialError,
    onError = EditorialBg,
    errorContainer = EditorialErrorBg,
    onErrorContainer = EditorialError
)

val InnerRoomShapes = Shapes(
    small = RoundedCornerShape(999.dp),
    medium = RoundedCornerShape(12.dp),
    large = RoundedCornerShape(16.dp),
    extraLarge = RoundedCornerShape(20.dp)
)

@Composable
fun InnerRoomTheme(content: @Composable () -> Unit) {
    MaterialTheme(
        colorScheme = EditorialLibraryColorScheme,
        typography = InnerRoomTypography,
        shapes = InnerRoomShapes,
        content = content
    )
}
