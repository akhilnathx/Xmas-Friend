package com.example.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp

private val LightHolidayColorScheme = lightColorScheme(
    primary = Cranberry,
    onPrimary = Color.White,
    primaryContainer = CranberrySoft,
    onPrimaryContainer = OnCranberrySoft,
    secondary = SprucePine,
    onSecondary = Color.White,
    secondaryContainer = SpruceSoft,
    onSecondaryContainer = OnSpruceSoft,
    tertiary = BurnishedGold,
    onTertiary = Color.White,
    tertiaryContainer = GoldLight,
    onTertiaryContainer = OnGoldSoft,
    background = IvoryParchment,
    onBackground = EspressoInk,
    surface = WarmSurface,
    onSurface = EspressoInk,
    surfaceVariant = LinenCard,
    onSurfaceVariant = MutedCocoa,
    surfaceContainerLowest = Color(0xFFFFFFFF),
    surfaceContainerLow = WarmSurface,
    surfaceContainer = LinenCard,
    surfaceContainerHigh = LinenVariant,
    surfaceContainerHighest = Color(0xFFDFD1C1),
    outline = OutlineParchment,
    outlineVariant = SubtleOutline,
    error = Color(0xFFB3261E),
    onError = Color.White,
)

private val DarkHolidayColorScheme = darkColorScheme(
    primary = CranberryGlow,
    onPrimary = Color(0xFF3E0A10),
    primaryContainer = CranberryDarkContainer,
    onPrimaryContainer = Color(0xFFFFD9DC),
    secondary = SageAccent,
    onSecondary = Color(0xFF0A2E22),
    secondaryContainer = SageDarkContainer,
    onSecondaryContainer = Color(0xFFC8EFE0),
    tertiary = WarmGoldDark,
    onTertiary = Color(0xFF362500),
    tertiaryContainer = GoldDarkContainer,
    onTertiaryContainer = Color(0xFFFFDF9B),
    background = MidnightPine,
    onBackground = SoftParchment,
    surface = PineCard,
    onSurface = SoftParchment,
    surfaceVariant = PineElevated,
    onSurfaceVariant = SageMuted,
    surfaceContainerLowest = Color(0xFF0A1713),
    surfaceContainerLow = Color(0xFF12241E),
    surfaceContainer = PineCard,
    surfaceContainerHigh = PineElevated,
    surfaceContainerHighest = PineVariant,
    outline = PineOutline,
    outlineVariant = PineOutlineSubtle,
    error = Color(0xFFF2B8B5),
    onError = Color(0xFF601410),
)

val HolidayShapes = Shapes(
    small = RoundedCornerShape(10.dp),
    medium = RoundedCornerShape(16.dp),
    large = RoundedCornerShape(24.dp),
    extraLarge = RoundedCornerShape(30.dp),
)

@Composable
fun KrisKringleTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    content: @Composable () -> Unit,
) {
    val colorScheme = if (darkTheme) DarkHolidayColorScheme else LightHolidayColorScheme

    MaterialTheme(
        colorScheme = colorScheme,
        typography = AppTypography,
        shapes = HolidayShapes,
        content = content,
    )
}
