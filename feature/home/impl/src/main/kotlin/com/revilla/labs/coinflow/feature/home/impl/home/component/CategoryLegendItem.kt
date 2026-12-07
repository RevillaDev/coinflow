package com.revilla.labs.coinflow.feature.home.impl.home.component

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.PreviewLightDark
import androidx.compose.ui.unit.dp
import com.revilla.labs.coinflow.core.designsystem.theme.CoinflowTheme
import com.revilla.labs.coinflow.core.model.Category
import com.revilla.labs.coinflow.core.model.Money
import com.revilla.labs.coinflow.core.ui.presentation.colorsFor
import com.revilla.labs.coinflow.core.ui.presentation.labelRes
import com.revilla.labs.coinflow.feature.home.impl.R
import com.revilla.labs.coinflow.feature.home.impl.domain.CategoryShare

private val DotSize = 8.dp

@Composable
internal fun CategoryLegendItem(share: CategoryShare, modifier: Modifier = Modifier) {
    val color = CoinflowTheme.extendedColors.categories.colorsFor(share.category).chart
    Row(
        modifier = modifier,
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(6.dp),
    ) {
        Box(modifier = Modifier.size(DotSize).background(color, CircleShape))
        Text(
            text = stringResource(R.string.home_category_share, stringResource(share.category.labelRes), share.percentage),
            style = MaterialTheme.typography.labelMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
    }
}

@PreviewLightDark
@Composable
private fun CategoryLegendItemPreview() {
    CoinflowTheme {
        Surface(color = MaterialTheme.colorScheme.surface) {
            CategoryLegendItem(share = CategoryShare(Category.FOOD, Money(3_400), 34), modifier = Modifier.padding(16.dp))
        }
    }
}
