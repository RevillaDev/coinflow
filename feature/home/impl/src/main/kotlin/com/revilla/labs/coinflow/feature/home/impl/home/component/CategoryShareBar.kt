package com.revilla.labs.coinflow.feature.home.impl.home.component

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.tooling.preview.PreviewLightDark
import androidx.compose.ui.unit.dp
import com.revilla.labs.coinflow.core.designsystem.theme.CoinflowTheme
import com.revilla.labs.coinflow.core.model.Category
import com.revilla.labs.coinflow.core.model.Money
import com.revilla.labs.coinflow.core.ui.presentation.colorsFor
import com.revilla.labs.coinflow.feature.home.impl.domain.CategoryShare

private val BarHeight = 12.dp
private val BarShape = RoundedCornerShape(6.dp)

@Composable
internal fun CategoryShareBar(shares: List<CategoryShare>, modifier: Modifier = Modifier) {
    val palette = CoinflowTheme.extendedColors.categories
    Row(
        modifier = modifier
            .fillMaxWidth()
            .height(BarHeight)
            .clip(BarShape)
            .clearAndSetSemantics {},
        horizontalArrangement = Arrangement.spacedBy(3.dp),
    ) {
        shares.forEach { share ->
            Box(
                modifier = Modifier
                    .weight(share.amount.minorUnits.toFloat())
                    .fillMaxHeight()
                    .background(palette.colorsFor(share.category).chart),
            )
        }
    }
}

@PreviewLightDark
@Composable
private fun CategoryShareBarPreview() {
    CoinflowTheme {
        Surface(color = MaterialTheme.colorScheme.surface) {
            CategoryShareBar(
                shares = listOf(
                    CategoryShare(Category.FOOD, Money(3_400), 34),
                    CategoryShare(Category.TRANSPORT, Money(1_900), 19),
                    CategoryShare(Category.UTILITIES, Money(1_800), 18),
                ),
                modifier = Modifier.padding(16.dp),
            )
        }
    }
}
