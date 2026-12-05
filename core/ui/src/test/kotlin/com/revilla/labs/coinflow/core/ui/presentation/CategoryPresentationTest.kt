package com.revilla.labs.coinflow.core.ui.presentation

import androidx.compose.ui.graphics.Color
import com.revilla.labs.coinflow.core.designsystem.icon.CoinflowIcons
import com.revilla.labs.coinflow.core.designsystem.theme.CategoryColors
import com.revilla.labs.coinflow.core.designsystem.theme.CategoryPalette
import com.revilla.labs.coinflow.core.model.Category
import com.revilla.labs.coinflow.core.ui.R
import org.junit.Assert.assertEquals
import org.junit.Assert.assertSame
import org.junit.Test

class CategoryPresentationTest {

    private val palette = CategoryPalette(
        food = colorsWith(1),
        transport = colorsWith(2),
        utilities = colorsWith(3),
        shopping = colorsWith(4),
        health = colorsWith(5),
        leisure = colorsWith(6),
    )

    @Test
    fun `every category uses its own palette entry`() {
        val expected = mapOf(
            Category.FOOD to palette.food,
            Category.TRANSPORT to palette.transport,
            Category.UTILITIES to palette.utilities,
            Category.SHOPPING to palette.shopping,
            Category.HEALTH to palette.health,
            Category.LEISURE to palette.leisure,
        )

        expected.forEach { (category, colors) -> assertSame(colors, palette.colorsFor(category)) }
    }

    @Test
    fun `every category uses its own icon`() {
        val expected = mapOf(
            Category.FOOD to CoinflowIcons.Food,
            Category.TRANSPORT to CoinflowIcons.Transport,
            Category.UTILITIES to CoinflowIcons.Utilities,
            Category.SHOPPING to CoinflowIcons.Shopping,
            Category.HEALTH to CoinflowIcons.Health,
            Category.LEISURE to CoinflowIcons.Leisure,
        )

        expected.forEach { (category, icon) -> assertSame(icon, category.icon) }
    }

    @Test
    fun `every category uses its own label`() {
        val expected = mapOf(
            Category.FOOD to R.string.category_food,
            Category.TRANSPORT to R.string.category_transport,
            Category.UTILITIES to R.string.category_utilities,
            Category.SHOPPING to R.string.category_shopping,
            Category.HEALTH to R.string.category_health,
            Category.LEISURE to R.string.category_leisure,
        )

        expected.forEach { (category, label) -> assertEquals(label, category.labelRes) }
    }

    private fun colorsWith(seed: Int) = CategoryColors(
        container = Color(seed),
        content = Color(seed + 10),
        chart = Color(seed + 20),
    )
}
