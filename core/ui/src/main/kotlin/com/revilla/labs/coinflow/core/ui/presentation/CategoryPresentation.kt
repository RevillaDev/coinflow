package com.revilla.labs.coinflow.core.ui.presentation

import androidx.annotation.StringRes
import androidx.compose.ui.graphics.vector.ImageVector
import com.revilla.labs.coinflow.core.designsystem.icon.CoinflowIcons
import com.revilla.labs.coinflow.core.designsystem.theme.CategoryColors
import com.revilla.labs.coinflow.core.designsystem.theme.CategoryPalette
import com.revilla.labs.coinflow.core.model.Category

@get:StringRes
val Category.labelRes: Int
    get() = 0

val Category.icon: ImageVector
    get() = CoinflowIcons.Food

fun CategoryPalette.colorsFor(category: Category): CategoryColors = food
