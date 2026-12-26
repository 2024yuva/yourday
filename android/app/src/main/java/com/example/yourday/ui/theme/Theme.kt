package com.example.yourday.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Typography
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.Font
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.sp
import com.example.yourday.R

// Exact Sarvam.ai font families
val MatterFont = FontFamily(
    Font(R.font.matter, FontWeight.Normal),
    Font(R.font.matter, FontWeight.Medium),
    Font(R.font.matter, FontWeight.SemiBold),
    Font(R.font.matter, FontWeight.Bold)
)

val SeasonMixFont = FontFamily(
    Font(R.font.season_mix, FontWeight.Normal),
    Font(R.font.season_mix, FontWeight.Medium),
    Font(R.font.season_mix, FontWeight.SemiBold),
    Font(R.font.season_mix, FontWeight.Bold)
)

val MatterMonoFont = FontFamily(
    Font(R.font.matter_mono_regular, FontWeight.Normal),
    Font(R.font.matter_mono_medium, FontWeight.Medium)
)

// Exact Sarvam.ai Light Palette (from sarvam.ai)
object SarvamColors {
    val PureWhite = Color(0xFFFFFFFF)
    val SoftSurface = Color(0xFFF7F8FC)
    val PillGray = Color(0xFFF5F5F5)
    val BorderHairline = Color(0xFFE5E7EB)
    val BorderStrong = Color(0xFFD5D5D5)
    val SarvamInk = Color(0xFF1E2033)
    val Charcoal = Color(0xFF141414)
    val MutedText = Color(0xFF5A6072)
    val SubtleText = Color(0xFF6B7280)
    val CobaltBlue = Color(0xFF4B6BF5)
    val Periwinkle = Color(0xFFC1CCF5)
    val PeriwinkleSoft = Color(0xFFEEF2FF)
    val Saffron = Color(0xFFFF7A2F)
    val SaffronSoft = Color(0xFFFFF4ED)
    val WarmSand = Color(0xFFF1C5AA)
    val EmeraldMint = Color(0xFF059669)
    val EmeraldSoft = Color(0xFFECFDF5)
    val CoralError = Color(0xFFDC2626)
    val ErrorSoft = Color(0xFFFEF2F2)
}

private val SarvamLightColorScheme = lightColorScheme(
    primary = SarvamColors.SarvamInk,
    onPrimary = SarvamColors.PureWhite,
    primaryContainer = SarvamColors.PeriwinkleSoft,
    onPrimaryContainer = SarvamColors.SarvamInk,
    secondary = SarvamColors.CobaltBlue,
    onSecondary = SarvamColors.PureWhite,
    secondaryContainer = SarvamColors.SaffronSoft,
    onSecondaryContainer = SarvamColors.SarvamInk,
    tertiary = SarvamColors.EmeraldMint,
    onTertiary = SarvamColors.PureWhite,
    background = SarvamColors.PureWhite,
    onBackground = SarvamColors.Charcoal,
    surface = SarvamColors.PureWhite,
    onSurface = SarvamColors.Charcoal,
    surfaceVariant = SarvamColors.SoftSurface,
    onSurfaceVariant = SarvamColors.MutedText,
    outline = SarvamColors.BorderHairline,
    error = SarvamColors.CoralError,
    errorContainer = SarvamColors.ErrorSoft,
    onErrorContainer = SarvamColors.CoralError
)

val SarvamTypography = Typography(
    displayLarge = TextStyle(
        fontFamily = MatterMonoFont,
        fontWeight = FontWeight.Medium,
        fontSize = 48.sp,
        letterSpacing = (-1).sp
    ),
    headlineLarge = TextStyle(
        fontFamily = SeasonMixFont,
        fontWeight = FontWeight.Medium,
        fontSize = 28.sp,
        lineHeight = 34.sp
    ),
    headlineMedium = TextStyle(
        fontFamily = SeasonMixFont,
        fontWeight = FontWeight.Medium,
        fontSize = 24.sp,
        lineHeight = 30.sp
    ),
    titleLarge = TextStyle(
        fontFamily = SeasonMixFont,
        fontWeight = FontWeight.Medium,
        fontSize = 20.sp,
        lineHeight = 26.sp
    ),
    titleMedium = TextStyle(
        fontFamily = MatterFont,
        fontWeight = FontWeight.SemiBold,
        fontSize = 16.sp,
        lineHeight = 22.sp
    ),
    titleSmall = TextStyle(
        fontFamily = MatterFont,
        fontWeight = FontWeight.Medium,
        fontSize = 14.sp,
        lineHeight = 20.sp
    ),
    bodyLarge = TextStyle(
        fontFamily = MatterFont,
        fontWeight = FontWeight.Normal,
        fontSize = 16.sp,
        lineHeight = 23.sp
    ),
    bodyMedium = TextStyle(
        fontFamily = MatterFont,
        fontWeight = FontWeight.Normal,
        fontSize = 14.sp,
        lineHeight = 21.sp
    ),
    bodySmall = TextStyle(
        fontFamily = MatterFont,
        fontWeight = FontWeight.Normal,
        fontSize = 12.sp,
        lineHeight = 17.sp
    ),
    labelLarge = TextStyle(
        fontFamily = MatterFont,
        fontWeight = FontWeight.Medium,
        fontSize = 14.sp
    ),
    labelMedium = TextStyle(
        fontFamily = MatterFont,
        fontWeight = FontWeight.Medium,
        fontSize = 12.sp
    ),
    labelSmall = TextStyle(
        fontFamily = MatterMonoFont,
        fontWeight = FontWeight.Normal,
        fontSize = 11.sp
    )
)

@Composable
fun YourdayTheme(
    content: @Composable () -> Unit
) {
    MaterialTheme(
        colorScheme = SarvamLightColorScheme,
        typography = SarvamTypography,
        content = content
    )
}
