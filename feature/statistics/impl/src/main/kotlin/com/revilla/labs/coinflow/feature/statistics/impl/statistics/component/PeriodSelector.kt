package com.revilla.labs.coinflow.feature.statistics.impl.statistics.component

import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.PreviewLightDark
import androidx.compose.ui.unit.dp
import com.revilla.labs.coinflow.core.designsystem.component.AnimatedSegmentedControl
import com.revilla.labs.coinflow.core.designsystem.component.SegmentedOption
import com.revilla.labs.coinflow.core.designsystem.theme.CoinflowTheme
import com.revilla.labs.coinflow.feature.statistics.impl.R
import com.revilla.labs.coinflow.feature.statistics.impl.domain.StatisticsPeriod

@Composable
internal fun PeriodSelector(
    selected: StatisticsPeriod,
    onPeriodSelected: (StatisticsPeriod) -> Unit,
    modifier: Modifier = Modifier,
) {
    AnimatedSegmentedControl(
        options = listOf(
            SegmentedOption(StatisticsPeriod.WEEK, stringResource(R.string.statistics_period_week)),
            SegmentedOption(StatisticsPeriod.MONTH, stringResource(R.string.statistics_period_month)),
            SegmentedOption(StatisticsPeriod.YEAR, stringResource(R.string.statistics_period_year)),
        ),
        selected = selected,
        onSelected = onPeriodSelected,
        modifier = modifier,
    )
}

@PreviewLightDark
@Composable
private fun PeriodSelectorPreview() {
    CoinflowTheme {
        Surface(color = MaterialTheme.colorScheme.background) {
            PeriodSelector(selected = StatisticsPeriod.MONTH, onPeriodSelected = {}, modifier = Modifier.padding(16.dp))
        }
    }
}
