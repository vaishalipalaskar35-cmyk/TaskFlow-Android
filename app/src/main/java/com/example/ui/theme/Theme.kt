package com.example.ui.theme

import android.app.Activity
import androidx.compose.material3.ColorScheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Typography
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.ReadOnlyComposable
import androidx.compose.runtime.SideEffect
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.sp
import androidx.core.view.WindowCompat

@Immutable
data class MonoTokens(
    val isDark: Boolean,
    val canvas: Color,
    val surface: Color,
    val surfaceElevated: Color,
    val border: Color,
    val borderStrong: Color,
    val textPrimary: Color,
    val textSecondary: Color,
    val textMuted: Color,
    // Primary high-contrast card (crisp white in both modes)
    val cardPrimary: Color,
    val onCardPrimary: Color,
    val onCardPrimarySub: Color,
    val onCardPrimaryMuted: Color,
    val cardPrimaryBorder: Color,
    val cardPrimaryBadge: Color,
    // Inverted secondary card (dark graphite)
    val cardInverted: Color,
    val onCardInverted: Color,
    val onCardInvertedSub: Color,
    val cardInvertedBorder: Color,
    val cardInvertedBadge: Color,
    // Accent pill / CTA (inverted vs canvas)
    val accentBg: Color,
    val onAccentBg: Color,
    // Chips on surface
    val chipBg: Color,
    val chipBorder: Color,
    val chipSelectedBg: Color,
    val chipSelectedText: Color,
    // Grayscale chart bands
    val chartOnTime: Color,
    val chartLate: Color,
    val chartOngoing: Color,
    val chartTrack: Color
)

private val DarkMonoTokens = MonoTokens(
    isDark = true,
    canvas = DarkMonoBackground,
    surface = DarkMonoSurface,
    surfaceElevated = DarkMonoSurfaceElevated,
    border = DarkMonoBorder,
    borderStrong = DarkMonoBadgeBorderDark,
    textPrimary = DarkMonoTextPrimary,
    textSecondary = DarkMonoTextSecondary,
    textMuted = DarkMonoTextMuted,
    cardPrimary = DarkMonoCardPrimary,
    onCardPrimary = DarkMonoOnCardPrimary,
    onCardPrimarySub = DarkMonoOnCardPrimarySub,
    onCardPrimaryMuted = DarkMonoOnCardPrimaryMuted,
    cardPrimaryBorder = DarkMonoBorderLight,
    cardPrimaryBadge = DarkMonoBadgeLight,
    cardInverted = DarkMonoCardSecondary,
    onCardInverted = DarkMonoOnCardSecondary,
    onCardInvertedSub = DarkMonoOnCardSecondarySub,
    cardInvertedBorder = DarkMonoBadgeBorderDark,
    cardInvertedBadge = DarkMonoBadgeDark,
    accentBg = Color.White,
    onAccentBg = Color.Black,
    chipBg = DarkMonoSurfaceElevated,
    chipBorder = DarkMonoBadgeBorderDark,
    chipSelectedBg = Color.White,
    chipSelectedText = Color.Black,
    chartOnTime = DarkMonoChart1,
    chartLate = DarkMonoChart2,
    chartOngoing = DarkMonoChart3,
    chartTrack = DarkMonoChartTrack
)

private val LightMonoTokens = MonoTokens(
    isDark = false,
    canvas = LightMonoBackground,
    surface = LightMonoSurface,
    surfaceElevated = LightMonoSurfaceElevated,
    border = LightMonoBorder,
    borderStrong = LightMonoBorderStrong,
    textPrimary = LightMonoTextPrimary,
    textSecondary = LightMonoTextSecondary,
    textMuted = LightMonoTextMuted,
    cardPrimary = LightMonoCardPrimary,
    onCardPrimary = LightMonoOnCardPrimary,
    onCardPrimarySub = LightMonoOnCardPrimarySub,
    onCardPrimaryMuted = LightMonoOnCardPrimaryMuted,
    cardPrimaryBorder = LightMonoBorder,
    cardPrimaryBadge = LightMonoBadgeLight,
    cardInverted = LightMonoCardSecondary,
    onCardInverted = LightMonoOnCardSecondary,
    onCardInvertedSub = LightMonoOnCardSecondarySub,
    cardInvertedBorder = LightMonoCardSecondary,
    cardInvertedBadge = LightMonoBadgeDark,
    accentBg = Color(0xFF09090B),
    onAccentBg = Color.White,
    chipBg = LightMonoBadgeLight,
    chipBorder = LightMonoBorderStrong,
    chipSelectedBg = Color(0xFF09090B),
    chipSelectedText = Color.White,
    chartOnTime = LightMonoChart1,
    chartLate = LightMonoChart2,
    chartOngoing = LightMonoChart3,
    chartTrack = LightMonoChartTrack
)

val LocalMonoTokens = staticCompositionLocalOf { DarkMonoTokens }

object TaskFlowColors {
    val tokens: MonoTokens
        @Composable
        @ReadOnlyComposable
        get() = LocalMonoTokens.current
}

private val MonochromeDarkColorScheme = darkColorScheme(
    primary = Color.White,
    onPrimary = Color.Black,
    primaryContainer = DarkMonoSurfaceElevated,
    onPrimaryContainer = Color.White,
    secondary = DarkMonoTextSecondary,
    onSecondary = Color.Black,
    secondaryContainer = DarkMonoBadgeDark,
    onSecondaryContainer = Color.White,
    tertiary = Color(0xFFD4D4D8),
    onTertiary = Color.Black,
    background = DarkMonoBackground,
    onBackground = DarkMonoTextPrimary,
    surface = DarkMonoSurface,
    onSurface = DarkMonoTextPrimary,
    surfaceVariant = DarkMonoSurfaceElevated,
    onSurfaceVariant = DarkMonoTextSecondary,
    outline = DarkMonoBorder,
    outlineVariant = Color(0xFF1F1F23),
    error = Color(0xFFF87171),
    onError = Color.Black
)

private val MonochromeLightColorScheme = lightColorScheme(
    primary = Color(0xFF09090B),
    onPrimary = Color.White,
    primaryContainer = LightMonoSurfaceElevated,
    onPrimaryContainer = Color(0xFF09090B),
    secondary = LightMonoTextSecondary,
    onSecondary = Color.White,
    secondaryContainer = LightMonoBadgeLight,
    onSecondaryContainer = Color(0xFF09090B),
    tertiary = Color(0xFF71717A),
    onTertiary = Color.White,
    background = LightMonoBackground,
    onBackground = LightMonoTextPrimary,
    surface = LightMonoSurface,
    onSurface = LightMonoTextPrimary,
    surfaceVariant = LightMonoSurfaceElevated,
    onSurfaceVariant = LightMonoTextSecondary,
    outline = LightMonoBorder,
    outlineVariant = LightMonoBorderStrong,
    error = Color(0xFFDC2626),
    onError = Color.White
)

val TaskFlowTypography = Typography(
    displayLarge = TextStyle(
        fontFamily = FontFamily.SansSerif,
        fontWeight = FontWeight.Bold,
        fontSize = 32.sp,
        lineHeight = 38.sp,
        letterSpacing = (-0.5).sp
    ),
    headlineLarge = TextStyle(
        fontFamily = FontFamily.SansSerif,
        fontWeight = FontWeight.Bold,
        fontSize = 26.sp,
        lineHeight = 32.sp,
        letterSpacing = (-0.3).sp
    ),
    headlineMedium = TextStyle(
        fontFamily = FontFamily.SansSerif,
        fontWeight = FontWeight.Bold,
        fontSize = 22.sp,
        lineHeight = 28.sp,
        letterSpacing = (-0.2).sp
    ),
    headlineSmall = TextStyle(
        fontFamily = FontFamily.SansSerif,
        fontWeight = FontWeight.SemiBold,
        fontSize = 20.sp,
        lineHeight = 26.sp
    ),
    titleLarge = TextStyle(
        fontFamily = FontFamily.SansSerif,
        fontWeight = FontWeight.Bold,
        fontSize = 18.sp,
        lineHeight = 24.sp
    ),
    titleMedium = TextStyle(
        fontFamily = FontFamily.SansSerif,
        fontWeight = FontWeight.SemiBold,
        fontSize = 16.sp,
        lineHeight = 22.sp
    ),
    titleSmall = TextStyle(
        fontFamily = FontFamily.SansSerif,
        fontWeight = FontWeight.SemiBold,
        fontSize = 14.sp,
        lineHeight = 20.sp
    ),
    bodyLarge = TextStyle(
        fontFamily = FontFamily.SansSerif,
        fontWeight = FontWeight.Normal,
        fontSize = 14.sp,
        lineHeight = 20.sp,
        letterSpacing = 0.2.sp
    ),
    bodyMedium = TextStyle(
        fontFamily = FontFamily.SansSerif,
        fontWeight = FontWeight.Normal,
        fontSize = 13.sp,
        lineHeight = 18.sp
    ),
    bodySmall = TextStyle(
        fontFamily = FontFamily.SansSerif,
        fontWeight = FontWeight.Normal,
        fontSize = 12.sp,
        lineHeight = 16.sp
    ),
    labelLarge = TextStyle(
        fontFamily = FontFamily.SansSerif,
        fontWeight = FontWeight.SemiBold,
        fontSize = 14.sp,
        lineHeight = 20.sp
    ),
    labelMedium = TextStyle(
        fontFamily = FontFamily.SansSerif,
        fontWeight = FontWeight.Medium,
        fontSize = 12.sp,
        lineHeight = 16.sp
    ),
    labelSmall = TextStyle(
        fontFamily = FontFamily.SansSerif,
        fontWeight = FontWeight.Medium,
        fontSize = 11.sp,
        lineHeight = 14.sp
    )
)

@Composable
fun TaskFlowTheme(
    darkTheme: Boolean = true,
    content: @Composable () -> Unit
) {
    val colorScheme: ColorScheme = if (darkTheme) MonochromeDarkColorScheme else MonochromeLightColorScheme
    val monoTokens: MonoTokens = if (darkTheme) DarkMonoTokens else LightMonoTokens

    val view = LocalView.current
    if (!view.isInEditMode) {
        SideEffect {
            val window = (view.context as? Activity)?.window
            window?.let {
                val controller = WindowCompat.getInsetsController(it, view)
                controller.isAppearanceLightStatusBars = !darkTheme
                controller.isAppearanceLightNavigationBars = !darkTheme
            }
        }
    }

    CompositionLocalProvider(LocalMonoTokens provides monoTokens) {
        MaterialTheme(
            colorScheme = colorScheme,
            typography = TaskFlowTypography,
            content = content
        )
    }
}
