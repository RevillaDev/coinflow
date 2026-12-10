package com.revilla.labs.coinflow.core.designsystem.theme

import androidx.compose.material3.Typography
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.sp

private const val TABULAR_FIGURES = "tnum"

private val MaterialTypography = Typography()

internal val CoinflowTypography = Typography(
    displayLarge = MaterialTypography.displayLarge.copy(fontFamily = DisplayFontFamily),
    displayMedium = MaterialTypography.displayMedium.copy(fontFamily = DisplayFontFamily),
    displaySmall = TextStyle(
        fontFamily = DisplayFontFamily,
        fontWeight = FontWeight.SemiBold,
        fontSize = 38.sp,
        lineHeight = 44.sp,
        fontFeatureSettings = TABULAR_FIGURES,
    ),
    headlineLarge = MaterialTypography.headlineLarge.copy(fontFamily = DisplayFontFamily),
    headlineMedium = MaterialTypography.headlineMedium.copy(fontFamily = DisplayFontFamily),
    headlineSmall = TextStyle(
        fontFamily = DisplayFontFamily,
        fontWeight = FontWeight.SemiBold,
        fontSize = 24.sp,
        lineHeight = 30.sp,
    ),
    titleLarge = MaterialTypography.titleLarge.copy(fontFamily = BodyFontFamily),
    titleMedium = MaterialTypography.titleMedium.copy(fontFamily = BodyFontFamily),
    titleSmall = TextStyle(
        fontFamily = BodyFontFamily,
        fontWeight = FontWeight.SemiBold,
        fontSize = 15.sp,
        lineHeight = 20.sp,
    ),
    bodyLarge = MaterialTypography.bodyLarge.copy(fontFamily = BodyFontFamily),
    bodyMedium = TextStyle(
        fontFamily = BodyFontFamily,
        fontWeight = FontWeight.Normal,
        fontSize = 14.sp,
        lineHeight = 20.sp,
    ),
    bodySmall = TextStyle(
        fontFamily = BodyFontFamily,
        fontWeight = FontWeight.Normal,
        fontSize = 13.sp,
        lineHeight = 18.sp,
    ),
    labelLarge = MaterialTypography.labelLarge.copy(fontFamily = BodyFontFamily),
    labelMedium = TextStyle(
        fontFamily = BodyFontFamily,
        fontWeight = FontWeight.Normal,
        fontSize = 12.sp,
        lineHeight = 16.sp,
    ),
    labelSmall = TextStyle(
        fontFamily = BodyFontFamily,
        fontWeight = FontWeight.Medium,
        fontSize = 11.sp,
        lineHeight = 16.sp,
    ),
)
