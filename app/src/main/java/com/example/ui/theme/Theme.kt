package com.example.ui.theme

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp

private val LightColors = lightColorScheme(
    primary = EmeraldPrimary,
    onPrimary = EmeraldOnPrimary,
    primaryContainer = EmeraldContainer,
    onPrimaryContainer = EmeraldOnContainer,
    secondary = GoldSecondary,
    onSecondary = GoldOnSecondary,
    secondaryContainer = GoldContainer,
    onSecondaryContainer = GoldOnContainer,
    tertiary = TealTertiary,
    onTertiary = TealOnTertiary,
    tertiaryContainer = TealContainer,
    onTertiaryContainer = TealOnContainer,
    background = ParchmentBackground,
    onBackground = InkPrimary,
    surface = ParchmentSurface,
    onSurface = InkPrimary,
    surfaceVariant = ParchmentSurfaceVariant,
    onSurfaceVariant = InkSecondary,
    surfaceContainerLowest = ParchmentCard,
    surfaceContainerLow = ColorTokens.LightLow,
    surfaceContainer = ColorTokens.LightContainer,
    surfaceContainerHigh = ColorTokens.LightHigh,
    outline = ParchmentOutline,
    outlineVariant = ColorTokens.LightOutlineVariant,
    error = LiveRed
)

private val DarkColors = darkColorScheme(
    primary = NightEmeraldPrimary,
    onPrimary = NightEmeraldOnPrimary,
    primaryContainer = NightEmeraldContainer,
    onPrimaryContainer = NightEmeraldOnContainer,
    secondary = NightGoldSecondary,
    onSecondary = NightGoldOnSecondary,
    secondaryContainer = NightGoldContainer,
    onSecondaryContainer = NightGoldOnContainer,
    tertiary = NightTealTertiary,
    onTertiary = NightTealOnTertiary,
    tertiaryContainer = NightTealContainer,
    onTertiaryContainer = NightTealOnContainer,
    background = NightBackground,
    onBackground = NightInkPrimary,
    surface = NightSurface,
    onSurface = NightInkPrimary,
    surfaceVariant = NightSurfaceVariant,
    onSurfaceVariant = NightInkSecondary,
    surfaceContainerLowest = NightBackground,
    surfaceContainerLow = NightSurface,
    surfaceContainer = NightCard,
    surfaceContainerHigh = NightSurfaceVariant,
    outline = NightOutline,
    outlineVariant = ColorTokens.NightOutlineVariant,
    error = LiveRed
)

private object ColorTokens {
    val LightLow = androidx.compose.ui.graphics.Color(0xFFF7F2E8)
    val LightContainer = androidx.compose.ui.graphics.Color(0xFFF2ECDE)
    val LightHigh = androidx.compose.ui.graphics.Color(0xFFEBE3D2)
    val LightOutlineVariant = androidx.compose.ui.graphics.Color(0xFFE4DCCB)
    val NightOutlineVariant = androidx.compose.ui.graphics.Color(0xFF1F3830)
}

val AppShapes = Shapes(
    small = RoundedCornerShape(10.dp),
    medium = RoundedCornerShape(16.dp),
    large = RoundedCornerShape(22.dp),
    extraLarge = RoundedCornerShape(28.dp)
)

enum class ReadingTheme(val labelAr: String) {
    LIGHT("نهاري"),
    SEPIA("مصحف دافئ"),
    NIGHT("ليلي مريح")
}

@Composable
fun NoorAlImanTheme(
    darkTheme: Boolean = false,
    content: @Composable () -> Unit
) {
    val colorScheme = if (darkTheme) DarkColors else LightColors

    CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
        MaterialTheme(
            colorScheme = colorScheme,
            typography = AppTypography,
            shapes = AppShapes,
            content = content
        )
    }
}
