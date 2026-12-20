package com.revilla.labs.coinflow.core.designsystem.theme

import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.ui.graphics.Color

private val Indigo = Color(0xFF4B4CED)
private val IndigoDeep = Color(0xFF3536B8)
private val IndigoLight = Color(0xFF8B93FF)
private val IndigoPale = Color(0xFFBFC1FF)
private val Cyan = Color(0xFF37B6E9)
private val GradientBlue = Color(0xFF2A93E0)
private val Navy = Color(0xFF242C3B)
private val Night = Color(0xFF222834)
private val NightSurface = Color(0xFF2A3242)
private val NightElevated = Color(0xFF353F54)
private val Amber = Color(0xFFF2A93B)
private val AmberDeep = Color(0xFFC2700A)
private val CyanDeep = Color(0xFF168BBD)
private val Red = Color(0xFFE5484D)

internal val LightColorScheme = lightColorScheme(
    primary = Indigo,
    onPrimary = Color.White,
    primaryContainer = Color(0xFFE4E5FD),
    onPrimaryContainer = IndigoDeep,
    secondaryContainer = Color(0xFFE4E5FD),
    onSecondaryContainer = IndigoDeep,
    tertiary = Cyan,
    onTertiary = Navy,
    background = Color(0xFFF3F5F9),
    onBackground = Navy,
    surface = Color.White,
    onSurface = Navy,
    surfaceVariant = Color(0xFFE6E9F1),
    onSurfaceVariant = Color(0xFF5D6678),
    inverseSurface = Navy,
    inverseOnSurface = Color.White,
    error = Color(0xFFC2261F),
    onError = Color.White,
    outline = Color(0xFFDFE3EC),
    outlineVariant = Color(0xFFEDF0F5),
)

internal val DarkColorScheme = darkColorScheme(
    primary = IndigoLight,
    onPrimary = Color(0xFF1E2430),
    primaryContainer = Indigo,
    onPrimaryContainer = Color.White,
    secondaryContainer = Color(0xFF2F3266),
    onSecondaryContainer = IndigoPale,
    tertiary = Cyan,
    onTertiary = Night,
    background = Night,
    onBackground = Color(0xFFE9EDF5),
    surface = NightSurface,
    onSurface = Color(0xFFE9EDF5),
    surfaceVariant = Color(0xFF1E2430),
    onSurfaceVariant = Color(0xFFA3ADBF),
    surfaceContainerHigh = NightElevated,
    inverseSurface = Color(0xFFE9EDF5),
    inverseOnSurface = Night,
    error = Color(0xFFFF8A84),
    onError = Night,
    outline = Color(0xFF3A4459),
    outlineVariant = NightElevated,
)

internal val LightExtendedColors = CoinflowExtendedColors(
    summaryCard = SummaryCardColors(
        container = Navy,
        content = Color.White,
        secondaryContent = Color(0xFFAEB7C8),
        track = NightElevated,
        accent = Cyan,
    ),
    warning = Color(0xFFB45309),
    warningContainer = Color(0xFFFDEBD0),
    onWarningContainer = Color(0xFF8A4304),
    errorContainer = Color(0xFFFDE3E2),
    onErrorContainer = Color(0xFFA11D17),
    mutedContent = Color(0xFF424B5E),
    budgetNearLimit = AmberDeep,
    budgetOverLimit = Red,
    brandGradient = BrandGradient(start = GradientBlue, end = Indigo),
    categories = CategoryPalette(
        food = CategoryColors(container = Color(0xFFFFEFD2), content = Color(0xFF8A5300), chart = AmberDeep),
        transport = CategoryColors(container = Color(0xFFD9F2FC), content = Color(0xFF0B6C93), chart = CyanDeep),
        utilities = CategoryColors(container = Color(0xFFE4E5FD), content = IndigoDeep, chart = Indigo),
        shopping = CategoryColors(container = Color(0xFFFFE2D6), content = Color(0xFFB23C12), chart = Color(0xFFE8613C)),
        health = CategoryColors(container = Color(0xFFFFE0E6), content = Color(0xFFB0163E), chart = Color(0xFFD9467A)),
        leisure = CategoryColors(container = Color(0xFFD4F3EC), content = Color(0xFF0D6B60), chart = Color(0xFF1FA58F)),
    ),
)

internal val DarkExtendedColors = CoinflowExtendedColors(
    summaryCard = SummaryCardColors(
        container = NightElevated,
        content = Color(0xFFF2F4F8),
        secondaryContent = Color(0xFFB7C0D0),
        track = Color(0xFF4A5670),
        accent = Cyan,
    ),
    warning = Color(0xFFF5B454),
    warningContainer = Color(0xFF47361A),
    onWarningContainer = Color(0xFFF7C46B),
    errorContainer = Color(0xFF4A2026),
    onErrorContainer = Color(0xFFFF9F99),
    mutedContent = Color(0xFFA3ADBF),
    budgetNearLimit = Amber,
    budgetOverLimit = Red,
    brandGradient = BrandGradient(start = GradientBlue, end = Indigo),
    categories = CategoryPalette(
        food = CategoryColors(container = Color(0xFF463519), content = Color(0xFFF7C46B), chart = Amber),
        transport = CategoryColors(container = Color(0xFF173B52), content = Color(0xFF7FD3F5), chart = Cyan),
        utilities = CategoryColors(container = Color(0xFF2F3266), content = IndigoPale, chart = Color(0xFF7C7EF7)),
        shopping = CategoryColors(container = Color(0xFF4A2A22), content = Color(0xFFFFA98A), chart = Color(0xFFE8613C)),
        health = CategoryColors(container = Color(0xFF4A2232), content = Color(0xFFFF9DB4), chart = Color(0xFFD9467A)),
        leisure = CategoryColors(container = Color(0xFF173E3D), content = Color(0xFF7EDCCB), chart = Color(0xFF1FA58F)),
    ),
)
