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
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import com.example.util.LocalUsePersianDigits

enum class ThemeMode(val labelFa: String) {
    SYSTEM("خودکار سیستم"),
    LIGHT("حالت روشن"),
    DARK("حالت تاریک")
}

enum class AccentPalette(val labelFa: String, val previewColor: Color) {
    TURQUOISE("فیروزه‌ای اصیل", TurquoisePrimaryLight),
    LAPIS("لاجوردی", LapisPrimaryLight),
    EMERALD("زمردی", EmeraldPrimaryLight),
    PLUM("ارغوانی", PlumPrimaryLight)
}

val SamanShapes = Shapes(
    small = RoundedCornerShape(12.dp),
    medium = RoundedCornerShape(18.dp),
    large = RoundedCornerShape(24.dp),
    extraLarge = RoundedCornerShape(28.dp)
)

@Composable
fun SamanTheme(
    themeMode: ThemeMode = ThemeMode.SYSTEM,
    accentPalette: AccentPalette = AccentPalette.TURQUOISE,
    useDynamicColor: Boolean = false,
    usePersianDigits: Boolean = true,
    content: @Composable () -> Unit
) {
    val isDark = when (themeMode) {
        ThemeMode.SYSTEM -> isSystemInDarkTheme()
        ThemeMode.LIGHT -> false
        ThemeMode.DARK -> true
    }

    val colorScheme = if (useDynamicColor && Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
        val context = LocalContext.current
        if (isDark) dynamicDarkColorScheme(context) else dynamicLightColorScheme(context)
    } else {
        buildPaletteColorScheme(isDark = isDark, palette = accentPalette)
    }

    CompositionLocalProvider(
        LocalLayoutDirection provides LayoutDirection.Rtl,
        LocalUsePersianDigits provides usePersianDigits
    ) {
        MaterialTheme(
            colorScheme = colorScheme,
            typography = SamanTypography,
            shapes = SamanShapes,
            content = content
        )
    }
}

private fun buildPaletteColorScheme(isDark: Boolean, palette: AccentPalette) =
    if (isDark) {
        val (primary, container) = when (palette) {
            AccentPalette.TURQUOISE -> TurquoisePrimaryDark to TurquoiseContainerDark
            AccentPalette.LAPIS -> LapisPrimaryDark to LapisContainerDark
            AccentPalette.EMERALD -> EmeraldPrimaryDark to EmeraldContainerDark
            AccentPalette.PLUM -> PlumPrimaryDark to PlumContainerDark
        }
        darkColorScheme(
            primary = primary,
            onPrimary = Color(0xFF00201E),
            primaryContainer = container,
            onPrimaryContainer = Color(0xFFEAF0EE),
            secondary = SaffronSecondaryDark,
            onSecondary = SaffronOnSecondaryDark,
            secondaryContainer = SaffronContainerDark,
            onSecondaryContainer = SaffronOnContainerDark,
            tertiary = LapisPrimaryDark,
            background = DarkBackground,
            onBackground = DarkOnSurface,
            surface = DarkSurface,
            onSurface = DarkOnSurface,
            surfaceVariant = DarkSurfaceVariant,
            onSurfaceVariant = DarkOnSurfaceVariant,
            outline = DarkOutline
        )
    } else {
        val (primary, container) = when (palette) {
            AccentPalette.TURQUOISE -> TurquoisePrimaryLight to TurquoiseContainerLight
            AccentPalette.LAPIS -> LapisPrimaryLight to LapisContainerLight
            AccentPalette.EMERALD -> EmeraldPrimaryLight to EmeraldContainerLight
            AccentPalette.PLUM -> PlumPrimaryLight to PlumContainerLight
        }
        lightColorScheme(
            primary = primary,
            onPrimary = Color.White,
            primaryContainer = container,
            onPrimaryContainer = Color(0xFF0A1F1D),
            secondary = SaffronSecondaryLight,
            onSecondary = SaffronOnSecondaryLight,
            secondaryContainer = SaffronContainerLight,
            onSecondaryContainer = SaffronOnContainerLight,
            tertiary = LapisPrimaryLight,
            background = LightBackground,
            onBackground = LightOnSurface,
            surface = LightSurface,
            onSurface = LightOnSurface,
            surfaceVariant = LightSurfaceVariant,
            onSurfaceVariant = LightOnSurfaceVariant,
            outline = LightOutline
        )
    }
