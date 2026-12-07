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
    val overdue: Color,
    val success: Color,
    val isDark: Boolean
)

val LocalSkoolzzColors = staticCompositionLocalOf {
    SkoolzzExtendedColors(
        glassSurface = LightSurface,
        neonBorder = TurquoiseNeon,
        accentViolet = VioletAccent,
        accentPink = PinkAccent,
        overdue = OverdueRed,
        success = SuccessMint,
        isDark = false
    )
}

private val SkoolzzShapes = Shapes(
    small = RoundedCornerShape(16.dp),
    medium = RoundedCornerShape(22.dp),
    large = RoundedCornerShape(28.dp),
    extraLarge = RoundedCornerShape(34.dp)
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
        AppThemeStyle.TURKIS_NEON -> if (darkTheme) Color(0xFF00E5CC) else TurquoiseNeon
        AppThemeStyle.VIOLETT_AKZENT -> VioletAccent
        AppThemeStyle.KLINIK_SMARAGD -> EmeraldAccent
    }
    val secondaryAccent = when (themeStyle) {
        AppThemeStyle.TURKIS_NEON -> VioletAccent
        AppThemeStyle.VIOLETT_AKZENT -> if (darkTheme) Color(0xFF00E5CC) else TurquoiseNeon
        AppThemeStyle.KLINIK_SMARAGD -> TurquoiseDim
    }

    val colorScheme = if (darkTheme) {
        darkColorScheme(
            primary = primaryAccent,
            onPrimary = AnthraciteDeep,
            secondary = secondaryAccent,
            onSecondary = DarkTextPrimary,
            tertiary = PinkAccent,
            onTertiary = Color.White,
            background = AnthraciteDeep,
            onBackground = DarkTextPrimary,
            surface = if (highContrast) AnthraciteCardHighContrast else AnthraciteSurface,
            onSurface = DarkTextPrimary,
            surfaceVariant = Color(0xFF1E2633),
            onSurfaceVariant = if (highContrast) DarkTextPrimary else DarkTextSecondary,
            outline = primaryAccent.copy(alpha = if (highContrast) 0.9f else 0.5f),
            error = OverdueRed
        )
    } else {
        lightColorScheme(
            primary = primaryAccent,
            onPrimary = Color.White,
            secondary = secondaryAccent,
            onSecondary = Color.White,
            tertiary = PinkAccent,
            onTertiary = Color.White,
            background = LightBackground,
            onBackground = LightTextPrimary,
            surface = LightSurface,
            onSurface = LightTextPrimary,
            surfaceVariant = LightSurfaceVariant,
            onSurfaceVariant = if (highContrast) LightTextPrimary else LightTextSecondary,
            outline = primaryAccent.copy(alpha = if (highContrast) 0.85f else 0.35f),
            error = OverdueRed
        )
    }

    val extended = SkoolzzExtendedColors(
        glassSurface = if (darkTheme) {
            if (highContrast) AnthraciteCardHighContrast else AnthraciteCard
        } else {
            if (highContrast) Color.White else LightSurface
        },
        neonBorder = primaryAccent.copy(alpha = if (highContrast) 0.9f else if (darkTheme) 0.6f else 0.35f),
        accentViolet = VioletAccent,
        accentPink = PinkAccent,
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
