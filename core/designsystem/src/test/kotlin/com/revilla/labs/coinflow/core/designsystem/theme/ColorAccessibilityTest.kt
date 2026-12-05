package com.revilla.labs.coinflow.core.designsystem.theme

import androidx.compose.material3.ColorScheme
import androidx.compose.ui.graphics.Color
import org.junit.Assert.assertTrue
import org.junit.Test

class ColorAccessibilityTest {

    @Test
    fun `every light theme text pair meets WCAG AA`() {
        assertAllMeet(MINIMUM_TEXT_CONTRAST, textPairs(LightColorScheme, LightExtendedColors))
    }

    @Test
    fun `every dark theme text pair meets WCAG AA`() {
        assertAllMeet(MINIMUM_TEXT_CONTRAST, textPairs(DarkColorScheme, DarkExtendedColors))
    }

    @Test
    fun `white icons on the brand gradient meet the non-text minimum`() {
        val gradient = LightExtendedColors.brandGradient

        assertAllMeet(
            MINIMUM_NON_TEXT_CONTRAST,
            listOf(
                ColorPair("white icon on gradient start", Color.White, gradient.start),
                ColorPair("white icon on gradient end", Color.White, gradient.end),
            ),
        )
    }

    private fun textPairs(scheme: ColorScheme, extended: CoinflowExtendedColors): List<ColorPair> {
        val card = extended.summaryCard
        val categoryPairs = extended.categories.all.mapIndexed { index, category ->
            ColorPair("category $index content on container", category.content, category.container)
        }
        return listOf(
            ColorPair("onBackground on background", scheme.onBackground, scheme.background),
            ColorPair("onSurface on surface", scheme.onSurface, scheme.surface),
            ColorPair("onSurfaceVariant on surface", scheme.onSurfaceVariant, scheme.surface),
            ColorPair("onSurfaceVariant on background", scheme.onSurfaceVariant, scheme.background),
            ColorPair("onSurfaceVariant on surfaceVariant", scheme.onSurfaceVariant, scheme.surfaceVariant),
            ColorPair("primary on surface", scheme.primary, scheme.surface),
            ColorPair("onPrimary on primary", scheme.onPrimary, scheme.primary),
            ColorPair("onPrimaryContainer on primaryContainer", scheme.onPrimaryContainer, scheme.primaryContainer),
            ColorPair("onSecondaryContainer on secondaryContainer", scheme.onSecondaryContainer, scheme.secondaryContainer),
            ColorPair("onTertiary on tertiary", scheme.onTertiary, scheme.tertiary),
            ColorPair("error on surface", scheme.error, scheme.surface),
            ColorPair("onError on error", scheme.onError, scheme.error),
            ColorPair("summary card content", card.content, card.container),
            ColorPair("summary card secondary content", card.secondaryContent, card.container),
            ColorPair("summary card accent", card.accent, card.container),
            ColorPair("warning on surface", extended.warning, scheme.surface),
            ColorPair("onWarningContainer on warningContainer", extended.onWarningContainer, extended.warningContainer),
            ColorPair("onErrorContainer on errorContainer", extended.onErrorContainer, extended.errorContainer),
        ) + categoryPairs
    }

    private fun assertAllMeet(minimum: Double, pairs: List<ColorPair>) {
        val failing = pairs
            .map { pair -> pair to pair.foreground.contrastRatioAgainst(pair.background) }
            .filter { (_, ratio) -> ratio < minimum }
            .map { (pair, ratio) -> "${pair.name} = ${"%.2f".format(ratio)}:1" }

        assertTrue("Pairs below $minimum:1 -> $failing", failing.isEmpty())
    }

    private data class ColorPair(val name: String, val foreground: Color, val background: Color)

    private companion object {
        const val MINIMUM_TEXT_CONTRAST = 4.5
        const val MINIMUM_NON_TEXT_CONTRAST = 3.0
    }
}
