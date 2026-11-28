package com.example.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.unit.dp

private val VidyaLightColorScheme = lightColorScheme(
    primary = PeacockIndigo,
    onPrimary = OnPeacockIndigo,
    primaryContainer = SkyWashContainer,
    onPrimaryContainer = OnSkyWashContainer,
    secondary = MarigoldSaffron,
    onSecondary = OnMarigoldSaffron,
    secondaryContainer = WarmHoneyContainer,
    onSecondaryContainer = OnWarmHoneyContainer,
    tertiary = BotanicalSage,
    onTertiary = OnBotanicalSage,
    tertiaryContainer = SoftMintContainer,
    onTertiaryContainer = OnSoftMintContainer,
    error = GentleTerracotta,
    onError = OnGentleTerracotta,
    errorContainer = SoftApricotContainer,
    onErrorContainer = OnSoftApricotContainer,
    background = WarmIvoryBackground,
    onBackground = DeepInkText,
    surface = WarmPaperSurface,
    onSurface = DeepInkText,
    surfaceVariant = WarmParchmentSurface,
    onSurfaceVariant = SlateSecondaryText,
    surfaceContainerLowest = ElevatedPaperSurface,
    surfaceContainerLow = WarmPaperSurface,
    surfaceContainer = WarmParchmentSurface,
    surfaceContainerHigh = WarmSandContainer,
    outline = SoftPaperOutline,
    outlineVariant = SubtlePaperDivider
)

private val VidyaDarkColorScheme = darkColorScheme(
    primary = LightPeacockPrimary,
    onPrimary = OnLightPeacockPrimary,
    primaryContainer = DarkPeacockContainer,
    onPrimaryContainer = OnDarkPeacockContainer,
    secondary = LightMarigoldSecondary,
    onSecondary = OnLightMarigoldSecondary,
    secondaryContainer = DarkMarigoldContainer,
    onSecondaryContainer = OnDarkMarigoldContainer,
    tertiary = LightSageTertiary,
    onTertiary = OnLightSageTertiary,
    tertiaryContainer = DarkSageContainer,
    onTertiaryContainer = OnDarkSageContainer,
    error = LightTerracottaError,
    onError = OnLightTerracottaError,
    errorContainer = DarkTerracottaContainer,
    onErrorContainer = OnDarkTerracottaContainer,
    background = DarkChalkboardBackground,
    onBackground = LightChalkText,
    surface = DarkChalkboardSurface,
    onSurface = LightChalkText,
    surfaceVariant = DarkChalkboardCard,
    onSurfaceVariant = MutedChalkText,
    surfaceContainerLowest = DarkChalkboardBackground,
    surfaceContainerLow = DarkChalkboardSurface,
    surfaceContainer = DarkChalkboardCard,
    surfaceContainerHigh = DarkChalkboardElevated,
    outline = DarkChalkOutline,
    outlineVariant = DarkChalkboardElevated
)

val VidyaShapes = Shapes(
    small = RoundedCornerShape(10.dp),
    medium = RoundedCornerShape(16.dp),
    large = RoundedCornerShape(22.dp),
    extraLarge = RoundedCornerShape(28.dp)
)

@Composable
fun VidyaTutorTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    content: @Composable () -> Unit
) {
    // Use our intentional Warm Editorial Notebook palette consistently so brand tones shine
    val colorScheme = if (darkTheme) VidyaDarkColorScheme else VidyaLightColorScheme

    MaterialTheme(
        colorScheme = colorScheme,
        typography = Typography,
        shapes = VidyaShapes,
        content = content
    )
}
