package com.example.ui.theme

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import com.example.data.preferences.AppThemeStyle

data class SkoolzzExtendedColors(
    val glassSurface: Color,
    val neonBorder: Color,
    val accentViolet: Color,
    val accentPink: Color,
    val accentAmber: Color,
    val accentTeal: Color,
    val overdue: Color,
    val success: Color,
    val isDark: Boolean
)

val LocalSkoolzzColors = staticCompositionLocalOf {
    SkoolzzExtendedColors(
        glassSurface = LightSurface,
        neonBorder = CobaltPrimary,
        accentViolet = CobaltContainer,
        accentPink = PinkAccent,
        accentAmber = AmberTertiary,
        accentTeal = TurquoiseNeon,
        overdue = OverdueRed,
        success = SuccessMint,
        isDark = false
    )
}

private val SkoolzzShapes = Shapes(
    small = RoundedCornerShape(12.dp),
    medium = RoundedCornerShape(16.dp),
    large = RoundedCornerShape(24.dp),
    extraLarge = RoundedCornerShape(30.dp)
)

@Composable
fun SkoolzzTheme(
    themeStyle: AppThemeStyle = AppThemeStyle.TURKIS_NEON,
    darkTheme: Boolean = false,
    highContrast: Boolean = false,
    fontScale: Float = 1.0f,
    content: @Composable () -> Unit
) {
    val primaryAccent = when (themeStyle) {
        AppThemeStyle.TURKIS_NEON -> if (darkTheme) Color(0xFF60A5FA) else CobaltPrimary
        AppThemeStyle.VIOLETT_AKZENT -> if (darkTheme) Color(0xFF9D4EDD) else CobaltContainer
        AppThemeStyle.KLINIK_SMARAGD -> if (darkTheme) Color(0xFF2DD4BF) else TurquoiseNeon
    }
    val secondaryAccent = when (themeStyle) {
        AppThemeStyle.TURKIS_NEON -> if (darkTheme) Color(0xFF2DD4BF) else TurquoiseNeon
        AppThemeStyle.VIOLETT_AKZENT -> if (darkTheme) Color(0xFF00E5CC) else TurquoiseNeon
        AppThemeStyle.KLINIK_SMARAGD -> if (darkTheme) Color(0xFF60A5FA) else CobaltPrimary
    }

    val colorScheme = if (darkTheme) {
        darkColorScheme(
            primary = primaryAccent,
            onPrimary = AnthraciteDeep,
            primaryContainer = Color(0xFF1D4ED8),
            onPrimaryContainer = Color.White,
            secondary = secondaryAccent,
            onSecondary = AnthraciteDeep,
            secondaryContainer = Color(0xFF0F766E),
            onSecondaryContainer = Color(0xFFCCFBF1),
            tertiary = WarningAmber,
            onTertiary = Color.White,
            background = AnthraciteDeep,
            onBackground = DarkTextPrimary,
            surface = if (highContrast) AnthraciteCardHighContrast else AnthraciteSurface,
            onSurface = DarkTextPrimary,
            surfaceVariant = Color(0xFF1E2633),
            onSurfaceVariant = if (highContrast) DarkTextPrimary else DarkTextSecondary,
            outline = primaryAccent.copy(alpha = if (highContrast) 0.9f else 0.5f),
            outlineVariant = Color(0xFF334155),
            error = Color(0xFFF87171)
        )
    } else {
        lightColorScheme(
            primary = primaryAccent,
            onPrimary = Color.White,
            primaryContainer = CobaltContainer,
            onPrimaryContainer = Color(0xFFFEFCFF),
            secondary = secondaryAccent,
            onSecondary = Color.White,
            secondaryContainer = TurquoiseContainer,
            onSecondaryContainer = TurquoiseDim,
            tertiary = AmberTertiary,
            onTertiary = Color.White,
            background = LightBackground,
            onBackground = LightTextPrimary,
            surface = LightSurface,
            onSurface = LightTextPrimary,
            surfaceVariant = LightSurfaceVariant,
            onSurfaceVariant = if (highContrast) LightTextPrimary else LightTextSecondary,
            outline = LightOutline,
            outlineVariant = if (highContrast) LightTextPrimary else LightOutlineVariant,
            error = OverdueRed,
            errorContainer = ErrorContainerLight
        )
    }

    val extended = SkoolzzExtendedColors(
        glassSurface = if (darkTheme) {
            if (highContrast) AnthraciteCardHighContrast else AnthraciteCard
        } else {
            if (highContrast) Color.White else LightSurface
        },
        neonBorder = if (darkTheme) {
            primaryAccent.copy(alpha = if (highContrast) 0.9f else 0.6f)
        } else {
            if (highContrast) primaryAccent.copy(alpha = 0.85f) else Color.White.copy(alpha = 0.95f)
        },
        accentViolet = CobaltContainer,
        accentPink = PinkAccent,
        accentAmber = AmberTertiary,
        accentTeal = TurquoiseNeon,
        overdue = OverdueRed,
        success = SuccessMint,
        isDark = darkTheme
    )

    CompositionLocalProvider(LocalSkoolzzColors provides extended) {
        MaterialTheme(
            colorScheme = colorScheme,
            typography = buildSkoolzzTypography(fontScale),
            shapes = SkoolzzShapes,
            content = content
        )
    }
}
