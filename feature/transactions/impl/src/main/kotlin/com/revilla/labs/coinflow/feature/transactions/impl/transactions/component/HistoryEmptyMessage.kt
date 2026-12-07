package com.revilla.labs.coinflow.feature.transactions.impl.transactions.component

import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.PreviewLightDark
import androidx.compose.ui.unit.dp
import com.revilla.labs.coinflow.core.designsystem.theme.CoinflowTheme
import com.revilla.labs.coinflow.feature.transactions.impl.R

@Composable
internal fun HistoryEmptyMessage(isFiltered: Boolean, modifier: Modifier = Modifier) {
    Text(
        text = stringResource(if (isFiltered) R.string.transactions_no_results else R.string.transactions_empty),
        style = MaterialTheme.typography.bodyMedium,
        color = MaterialTheme.colorScheme.onSurfaceVariant,
        textAlign = TextAlign.Center,
        modifier = modifier
            .fillMaxWidth()
            .padding(vertical = 24.dp),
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
