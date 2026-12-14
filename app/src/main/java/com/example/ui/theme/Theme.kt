package com.example.ui.theme

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.remember
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import com.example.i18n.AppLanguage
import com.example.i18n.LocalAppStrings
import com.example.i18n.stringsFor

private val ColorErrorSoft = androidx.compose.ui.graphics.Color(0xFFFCA5A5)

private val MidnightDawnColorScheme = darkColorScheme(
    primary = SunriseAmber,
    onPrimary = OnSunrise,
    primaryContainer = SunriseContainer,
    onPrimaryContainer = SunriseSoft,
    secondary = CelestialBlue,
    onSecondary = OnCelestial,
    secondaryContainer = CelestialContainer,
    onSecondaryContainer = CelestialBlue,
    tertiary = SolvedEmerald,
    onTertiary = OnCelestial,
    tertiaryContainer = SolvedEmeraldContainer,
    onTertiaryContainer = SolvedEmerald,
    background = MidnightBg,
    onBackground = LunarText,
    surface = MidnightSurface,
    onSurface = LunarText,
    surfaceVariant = MidnightSurfaceVariant,
    onSurfaceVariant = IndigoMutedText,
    surfaceContainerLowest = MidnightBg,
    surfaceContainerLow = MidnightSurface,
    surfaceContainer = MidnightSurfaceVariant,
    surfaceContainerHigh = MidnightSurfaceHigh,
    surfaceContainerHighest = MidnightOutline,
    outline = MidnightOutline,
    outlineVariant = MidnightOutlineSubtle,
    error = AlertCrimson,
    onError = LunarText,
    errorContainer = AlertCrimsonContainer,
    onErrorContainer = ColorErrorSoft
)

private val AwakeShapes = Shapes(
    small = RoundedCornerShape(12.dp),
    medium = RoundedCornerShape(18.dp),
    large = RoundedCornerShape(24.dp),
    extraLarge = RoundedCornerShape(32.dp)
)

@Composable
fun AwakeIQTheme(
    language: AppLanguage = AppLanguage.AR,
    content: @Composable () -> Unit
) {
    val isArabic = language == AppLanguage.AR
    val layoutDirection = if (isArabic) LayoutDirection.Rtl else LayoutDirection.Ltr
    val typography = remember(isArabic) { buildAwakeTypography(isArabic) }
    val strings = remember(language) { stringsFor(language) }

    CompositionLocalProvider(
        LocalLayoutDirection provides layoutDirection,
        LocalAppStrings provides strings
    ) {
        MaterialTheme(
            colorScheme = MidnightDawnColorScheme,
            typography = typography,
            shapes = AwakeShapes,
            content = content
        )
    }
}
