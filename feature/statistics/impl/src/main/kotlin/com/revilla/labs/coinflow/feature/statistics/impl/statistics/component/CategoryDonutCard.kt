package com.revilla.labs.coinflow.feature.statistics.impl.statistics.component

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.tooling.preview.PreviewLightDark
import androidx.compose.ui.unit.dp
import com.revilla.labs.coinflow.core.designsystem.component.EmptyState
import com.revilla.labs.coinflow.core.designsystem.theme.CoinflowTheme
import com.revilla.labs.coinflow.core.model.Category
import com.revilla.labs.coinflow.core.model.CategoryShare
import com.revilla.labs.coinflow.core.model.Money
import com.revilla.labs.coinflow.core.ui.presentation.labelRes
import com.revilla.labs.coinflow.feature.statistics.impl.R

@Composable
internal fun CategoryDonutCard(
    shares: List<CategoryShare>,
    total: Money,
    modifier: Modifier = Modifier,
) {
    val description = stringResource(
        R.string.statistics_donut_description,
        shares.map { share ->
            stringResource(R.string.statistics_donut_item, stringResource(share.category.labelRes), share.percentage)
        }.joinToString(", "),
    )
    Column(
        modifier = modifier
            .fillMaxWidth()
            .background(MaterialTheme.colorScheme.surface, StatisticsDimensions.CardShape)
            .padding(StatisticsDimensions.CardPadding),
        verticalArrangement = Arrangement.spacedBy(14.dp),
    ) {
        Text(
            text = stringResource(R.string.statistics_by_category),
            style = MaterialTheme.typography.titleSmall,
            color = MaterialTheme.colorScheme.onSurface,
            modifier = Modifier.semantics { heading() },
        )
        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(16.dp)) {
            DonutChart(shares = shares, total = total, description = description)
            Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(7.dp)) {
                if (shares.isEmpty()) {
                    EmptyState(
                        message = stringResource(R.string.statistics_empty),
                        hint = stringResource(R.string.statistics_empty_hint),
                    )
                }
                shares.forEach { share -> ShareLegendRow(share = share) }
            }
        }
    }
}

@PreviewLightDark
@Composable
private fun CategoryDonutCardPreview() {
    CoinflowTheme {
        Surface(color = MaterialTheme.colorScheme.background) {
            CategoryDonutCard(
                shares = listOf(
                    CategoryShare(Category.FOOD, Money(74_273), 34),
                    CategoryShare(Category.TRANSPORT, Money(41_506), 19),
                    CategoryShare(Category.UTILITIES, Money(39_321), 18),
                ),
                total = Money(218_450),
                modifier = Modifier.padding(16.dp),
            )
        }
    }
}
