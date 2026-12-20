package com.revilla.labs.coinflow.feature.home.impl.home.component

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
import com.revilla.labs.coinflow.core.designsystem.icon.CoinflowIcons
import com.revilla.labs.coinflow.core.designsystem.theme.CoinflowTheme
import com.revilla.labs.coinflow.feature.home.impl.R
import java.time.YearMonth

@Composable
internal fun HomeHeader(
    month: YearMonth,
    onMonthSelectorClick: () -> Unit,
    onSettingsClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Row(
        modifier = modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
            Text(
                text = stringResource(R.string.home_month_summary),
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
            Text(
                text = month.displayName(),
                style = MaterialTheme.typography.headlineSmall,
                color = MaterialTheme.colorScheme.onBackground,
                modifier = Modifier.semantics { heading() },
            )
        }
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            HeaderButton(
                icon = CoinflowIcons.Calendar,
                contentDescription = stringResource(R.string.home_change_month),
                onClick = onMonthSelectorClick,
            )
            HeaderButton(
                icon = CoinflowIcons.Settings,
                contentDescription = stringResource(R.string.home_settings),
                onClick = onSettingsClick,
            )
        }
    }
}

@PreviewLightDark
@Composable
private fun HomeHeaderPreview() {
    CoinflowTheme {
        Surface(color = MaterialTheme.colorScheme.background) {
            HomeHeader(
                month = YearMonth.of(2026, 12),
                onMonthSelectorClick = {},
                onSettingsClick = {},
                modifier = Modifier.padding(16.dp),
            )
        }
    }
}
