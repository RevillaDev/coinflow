package com.revilla.labs.coinflow.feature.home.impl.home.component

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.PreviewLightDark
import androidx.compose.ui.unit.dp
import com.revilla.labs.coinflow.core.designsystem.theme.CoinflowTheme
import com.revilla.labs.coinflow.core.model.Category
import com.revilla.labs.coinflow.core.model.Money
import com.revilla.labs.coinflow.feature.home.impl.R
import com.revilla.labs.coinflow.feature.home.impl.domain.CategoryShare

private const val LEGEND_COLUMNS = 2

@Composable
internal fun CategoryBreakdownCard(
    shares: List<CategoryShare>,
    onSeeDetail: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Column(
        modifier = modifier
            .fillMaxWidth()
            .background(MaterialTheme.colorScheme.surface, HomeDimensions.CardShape)
            .padding(start = HomeDimensions.CardPadding, end = 4.dp, bottom = HomeDimensions.CardPadding),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        SectionHeader(
            title = stringResource(R.string.home_by_category),
            actionLabel = stringResource(R.string.home_see_detail),
            onAction = onSeeDetail,
        )
        CategoryShareBar(shares = shares, modifier = Modifier.padding(end = 12.dp))
        shares.chunked(LEGEND_COLUMNS).forEach { row ->
            Row(modifier = Modifier.fillMaxWidth()) {
                row.forEach { share ->
                    CategoryLegendItem(share = share, modifier = Modifier.weight(1f))
                }
                repeat(LEGEND_COLUMNS - row.size) {
                    Spacer(modifier = Modifier.weight(1f))
                }
            }
        }
    }
}

@PreviewLightDark
@Composable
private fun CategoryBreakdownCardPreview() {
    CoinflowTheme {
        Surface(color = MaterialTheme.colorScheme.background) {
            CategoryBreakdownCard(
                shares = listOf(
                    CategoryShare(Category.FOOD, Money(74_273), 34),
                    CategoryShare(Category.TRANSPORT, Money(41_506), 19),
                    CategoryShare(Category.UTILITIES, Money(39_321), 18),
                    CategoryShare(Category.SHOPPING, Money(32_768), 15),
                    CategoryShare(Category.LEISURE, Money(30_582), 14),
                ),
                onSeeDetail = {},
                modifier = Modifier.padding(16.dp),
            )
        }
    }
}
