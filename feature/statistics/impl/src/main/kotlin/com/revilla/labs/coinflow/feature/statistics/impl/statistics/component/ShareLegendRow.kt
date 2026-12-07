package com.revilla.labs.coinflow.feature.statistics.impl.statistics.component

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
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
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.PreviewLightDark
import androidx.compose.ui.unit.dp
import com.revilla.labs.coinflow.core.designsystem.theme.CoinflowTheme
import com.revilla.labs.coinflow.core.model.Category
import com.revilla.labs.coinflow.core.model.CategoryShare
import com.revilla.labs.coinflow.core.model.Money
import com.revilla.labs.coinflow.core.ui.presentation.colorsFor
import com.revilla.labs.coinflow.core.ui.presentation.labelRes
import com.revilla.labs.coinflow.feature.statistics.impl.R

private val DotSize = 8.dp

@Composable
internal fun ShareLegendRow(share: CategoryShare, modifier: Modifier = Modifier) {
    val color = CoinflowTheme.extendedColors.categories.colorsFor(share.category).chart
    Row(
        modifier = modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        Box(modifier = Modifier.size(DotSize).background(color, CircleShape))
        Text(
            text = stringResource(share.category.labelRes),
            style = MaterialTheme.typography.labelMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.weight(1f),
        )
        Text(
            text = stringResource(R.string.statistics_share, share.percentage),
            style = MaterialTheme.typography.labelMedium,
            fontWeight = FontWeight.SemiBold,
            color = MaterialTheme.colorScheme.onSurface,
        )
    }
}

@PreviewLightDark
@Composable
private fun ShareLegendRowPreview() {
    CoinflowTheme {
        Surface(color = MaterialTheme.colorScheme.surface) {
            ShareLegendRow(share = CategoryShare(Category.FOOD, Money(74_273), 34), modifier = Modifier.padding(16.dp))
        }
    }
}
