package com.revilla.labs.coinflow.feature.transactions.impl.transactions.component

import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.PreviewLightDark
import androidx.compose.ui.unit.dp
import com.revilla.labs.coinflow.core.designsystem.component.EmptyState
import com.revilla.labs.coinflow.core.designsystem.theme.CoinflowTheme
import com.revilla.labs.coinflow.feature.transactions.impl.R

@Composable
internal fun HistoryEmptyMessage(isFiltered: Boolean, modifier: Modifier = Modifier) {
    EmptyState(
        message = stringResource(if (isFiltered) R.string.transactions_no_results else R.string.transactions_empty),
        hint = stringResource(if (isFiltered) R.string.transactions_no_results_hint else R.string.transactions_empty_hint),
        modifier = modifier.padding(vertical = 24.dp),
    )
}

@PreviewLightDark
@Composable
private fun HistoryEmptyMessagePreview() {
    CoinflowTheme {
        Surface(color = MaterialTheme.colorScheme.background) {
            HistoryEmptyMessage(isFiltered = true)
        }
    }
}
