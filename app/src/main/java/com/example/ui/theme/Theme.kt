package com.example.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp

@Immutable
data class PharmacySemanticColors(
    val success: Color,
    val successContainer: Color,
    val warning: Color,
    val warningContainer: Color,
    val danger: Color,
    val dangerContainer: Color,
)

private val LightSemanticColors = PharmacySemanticColors(
    success = StatusSuccessLight,
    successContainer = StatusSuccessContainerLight,
    warning = StatusWarningLight,
    warningContainer = StatusWarningContainerLight,
    danger = StatusDangerLight,
    dangerContainer = StatusDangerContainerLight,
)

private val DarkSemanticColors = PharmacySemanticColors(
    success = StatusSuccessDark,
    successContainer = StatusSuccessContainerDark,
    warning = StatusWarningDark,
    warningContainer = StatusWarningContainerDark,
    danger = StatusDangerDark,
    dangerContainer = StatusDangerContainerDark,
)

val LocalPharmacyColors = staticCompositionLocalOf { LightSemanticColors }

private val LightColorScheme = lightColorScheme(
    primary = EmeraldPrimary,
    onPrimary = EmeraldOnPrimary,
    primaryContainer = EmeraldPrimaryContainer,
    onPrimaryContainer = EmeraldOnPrimaryContainer,
    secondary = SlateSecondary,
    onSecondary = SlateOnSecondary,
    secondaryContainer = SlateSecondaryContainer,
    onSecondaryContainer = SlateOnSecondaryContainer,
    tertiary = TealTertiary,
    onTertiary = TealOnTertiary,
    tertiaryContainer = TealTertiaryContainer,
    onTertiaryContainer = TealOnTertiaryContainer,
    background = AlabasterBackground,
    onBackground = SlateInk,
    surface = PureSurface,
    onSurface = SlateInk,
    surfaceVariant = SoftMintSurfaceVariant,
    onSurfaceVariant = MutedSlate,
    outline = HairlineOutline,
    outlineVariant = SlateSecondaryContainer,
    error = StatusDangerLight,
    onError = Color.White,
    errorContainer = StatusDangerContainerLight,
    onErrorContainer = StatusDangerLight,
)

private val DarkColorScheme = darkColorScheme(
    primary = BrightTealPrimary,
    onPrimary = DarkTealOnPrimary,
    primaryContainer = DarkEmeraldContainer,
    onPrimaryContainer = MintOnContainer,
    secondary = DarkSlateSecondary,
    onSecondary = DarkSlateOnSecondary,
    secondaryContainer = DarkSlateContainer,
    onSecondaryContainer = LightSlateOnContainer,
    tertiary = CyanTertiary,
    onTertiary = DarkCyanOnTertiary,
    tertiaryContainer = DarkCyanContainer,
    onTertiaryContainer = LightCyanOnContainer,
    background = DeepNavyBackground,
    onBackground = CrispOffWhite,
    surface = ElevatedCharcoalSurface,
    onSurface = CrispOffWhite,
    surfaceVariant = CharcoalSurfaceVariant,
    onSurfaceVariant = MutedLightSlate,
    outline = DarkHairlineOutline,
    outlineVariant = DarkSlateContainer,
    error = StatusDangerDark,
    onError = Color(0xFF450A0A),
    errorContainer = StatusDangerContainerDark,
    onErrorContainer = StatusDangerDark,
)

val PharmacyShapes = Shapes(
    small = RoundedCornerShape(10.dp),
    medium = RoundedCornerShape(16.dp),
    large = RoundedCornerShape(22.dp),
)

object PharmacyTheme {
    val colors: PharmacySemanticColors
        @Composable
        get() = LocalPharmacyColors.current
}

@Composable
fun SKPharmacyTheme(
    darkThemeMode: String = "SYSTEM",
    languageCode: String = "bn",
    content: @Composable () -> Unit,
) {
    val isDark = when (darkThemeMode) {
        "DARK" -> true
        "LIGHT" -> false
        else -> isSystemInDarkTheme()
    }
    val colorScheme = if (isDark) DarkColorScheme else LightColorScheme
    val semantic = if (isDark) DarkSemanticColors else LightSemanticColors
    val strings = com.example.util.stringsForLanguage(languageCode)

    androidx.compose.runtime.CompositionLocalProvider(
        LocalPharmacyColors provides semantic,
        com.example.util.LocalAppStrings provides strings,
    ) {
        MaterialTheme(
            colorScheme = colorScheme,
            typography = PharmacyTypography,
            shapes = PharmacyShapes,
            content = content,
        )
    }
}
