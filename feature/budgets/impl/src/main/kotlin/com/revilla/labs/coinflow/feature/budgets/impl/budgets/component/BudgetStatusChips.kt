package com.revilla.labs.coinflow.feature.budgets.impl.budgets.component

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.pluralStringResource
import androidx.compose.ui.tooling.preview.PreviewLightDark
import androidx.compose.ui.unit.dp
import com.revilla.labs.coinflow.core.designsystem.theme.CoinflowTheme
import com.revilla.labs.coinflow.feature.budgets.impl.R

@Composable
internal fun BudgetStatusChips(
    overBudgetCount: Int,
    nearLimitCount: Int,
    onTrackCount: Int,
    modifier: Modifier = Modifier,
) {
    val extended = CoinflowTheme.extendedColors
    val scheme = MaterialTheme.colorScheme
    Row(
        modifier = modifier.horizontalScroll(rememberScrollState()),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        if (overBudgetCount > 0) {
            BudgetStatusChip(
                text = pluralStringResource(R.plurals.budgets_over_count, overBudgetCount, overBudgetCount),
                containerColor = extended.errorContainer,
                contentColor = extended.onErrorContainer,
            )
        }
        if (nearLimitCount > 0) {
            BudgetStatusChip(
                text = pluralStringResource(R.plurals.budgets_near_count, nearLimitCount, nearLimitCount),
                containerColor = extended.warningContainer,
                contentColor = extended.onWarningContainer,
            )
        }
        if (onTrackCount > 0) {
            BudgetStatusChip(
                text = pluralStringResource(R.plurals.budgets_on_track_count, onTrackCount, onTrackCount),
                containerColor = scheme.primaryContainer,
                contentColor = scheme.onPrimaryContainer,
            )
        }
    }
}

@PreviewLightDark
@Composable
private fun BudgetStatusChipsPreview() {
    CoinflowTheme {
        Surface(color = MaterialTheme.colorScheme.background) {
            BudgetStatusChips(overBudgetCount = 1, nearLimitCount = 1, onTrackCount = 4, modifier = Modifier.padding(16.dp))
        }
    }
}
