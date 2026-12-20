package com.revilla.labs.coinflow.core.designsystem.theme

import androidx.compose.runtime.Immutable
import androidx.compose.ui.graphics.Color

@Immutable
data class CoinflowExtendedColors(
    val summaryCard: SummaryCardColors,
    val warning: Color,
    val warningContainer: Color,
    val onWarningContainer: Color,
    val errorContainer: Color,
    val onErrorContainer: Color,
    val mutedContent: Color,
    val budgetNearLimit: Color,
    val budgetOverLimit: Color,
    val brandGradient: BrandGradient,
    val categories: CategoryPalette,
)

@Immutable
data class SummaryCardColors(
    val container: Color,
    val content: Color,
    val secondaryContent: Color,
    val track: Color,
    val accent: Color,
)

@Immutable
data class BrandGradient(
    val start: Color,
    val end: Color,
)

@Immutable
data class CategoryColors(
    val container: Color,
    val content: Color,
    val chart: Color,
)

@Immutable
data class CategoryPalette(
    val food: CategoryColors,
    val transport: CategoryColors,
    val utilities: CategoryColors,
    val shopping: CategoryColors,
    val health: CategoryColors,
    val leisure: CategoryColors,
) {
    val all: List<CategoryColors>
        get() = listOf(food, transport, utilities, shopping, health, leisure)
}
