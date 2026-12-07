package com.revilla.labs.coinflow.feature.statistics.impl.statistics.component

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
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
import com.revilla.labs.coinflow.core.designsystem.icon.CoinflowIcons
import com.revilla.labs.coinflow.core.designsystem.theme.CoinflowTheme
import com.revilla.labs.coinflow.core.model.Category
import com.revilla.labs.coinflow.core.ui.presentation.labelRes
import com.revilla.labs.coinflow.feature.statistics.impl.R
import com.revilla.labs.coinflow.feature.statistics.impl.domain.MonthComparison
import java.time.YearMonth
import kotlin.math.absoluteValue

private val CardShape = RoundedCornerShape(18.dp)
private val IconBoxShape = RoundedCornerShape(12.dp)
private val IconBoxSize = 40.dp
private val IconSize = 20.dp

@Composable
internal fun MonthComparisonCard(comparison: MonthComparison, modifier: Modifier = Modifier) {
    val scheme = MaterialTheme.colorScheme
    val previousMonth = comparison.previousMonth.fullName()
    val change = comparison.changePercentage
    val headline = when {
        change < 0 -> stringResource(R.string.statistics_comparison_less, change.absoluteValue, previousMonth)
        change > 0 -> stringResource(R.string.statistics_comparison_more, change, previousMonth)
        else -> stringResource(R.string.statistics_comparison_same, previousMonth)
    }
    Row(
        modifier = modifier
            .fillMaxWidth()
            .background(scheme.primaryContainer, CardShape)
            .padding(horizontal = 16.dp, vertical = 14.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        Box(
            modifier = Modifier
                .size(IconBoxSize)
                .background(scheme.primary, IconBoxShape),
            contentAlignment = Alignment.Center,
        ) {
            Icon(
                imageVector = CoinflowIcons.Trend,
                contentDescription = null,
                tint = scheme.onPrimary,
                modifier = Modifier.size(IconSize),
            )
        }
        Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
            Text(
                text = headline,
                style = MaterialTheme.typography.bodyMedium,
                fontWeight = FontWeight.SemiBold,
                color = scheme.onPrimaryContainer,
            )
            comparison.topCategory?.let { category ->
                Text(
                    text = stringResource(R.string.statistics_top_category, stringResource(category.labelRes)),
                    style = MaterialTheme.typography.bodyMedium,
                    color = scheme.onPrimaryContainer,
                )
            }
        }
    }
}

@PreviewLightDark
@Composable
private fun MonthComparisonCardPreview() {
    CoinflowTheme {
        Surface(color = MaterialTheme.colorScheme.background) {
            MonthComparisonCard(
                comparison = MonthComparison(YearMonth.of(2026, 11), changePercentage = -12, topCategory = Category.FOOD),
                modifier = Modifier.padding(16.dp),
            )
        }
    }
}
