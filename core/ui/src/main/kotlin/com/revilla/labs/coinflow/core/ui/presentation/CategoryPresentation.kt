package com.revilla.labs.coinflow.core.ui.presentation

import androidx.annotation.StringRes
import androidx.compose.ui.graphics.vector.ImageVector
import com.revilla.labs.coinflow.core.designsystem.icon.CoinflowIcons
import com.revilla.labs.coinflow.core.designsystem.theme.CategoryColors
import com.revilla.labs.coinflow.core.designsystem.theme.CategoryPalette
import com.revilla.labs.coinflow.core.model.Category
import com.revilla.labs.coinflow.core.ui.R

@get:StringRes
val Category.labelRes: Int
    get() = when (this) {
        Category.FOOD -> R.string.category_food
        Category.TRANSPORT -> R.string.category_transport
        Category.UTILITIES -> R.string.category_utilities
        Category.SHOPPING -> R.string.category_shopping
        Category.HEALTH -> R.string.category_health
        Category.LEISURE -> R.string.category_leisure
    }

val Category.icon: ImageVector
    get() = when (this) {
        Category.FOOD -> CoinflowIcons.Food
        Category.TRANSPORT -> CoinflowIcons.Transport
        Category.UTILITIES -> CoinflowIcons.Utilities
        Category.SHOPPING -> CoinflowIcons.Shopping
        Category.HEALTH -> CoinflowIcons.Health
        Category.LEISURE -> CoinflowIcons.Leisure
    }

fun CategoryPalette.colorsFor(category: Category): CategoryColors = when (category) {
    Category.FOOD -> food
    Category.TRANSPORT -> transport
    Category.UTILITIES -> utilities
    Category.SHOPPING -> shopping
    Category.HEALTH -> health
    Category.LEISURE -> leisure
}
