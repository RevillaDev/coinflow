package com.revilla.labs.coinflow.feature.recurring.impl.form.component

import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.PreviewLightDark
import androidx.compose.ui.unit.dp
import com.revilla.labs.coinflow.core.designsystem.theme.CoinflowTheme

@Composable
internal fun RecurringFormRowValue(text: String, modifier: Modifier = Modifier) {
    Text(
        text = text,
        style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.SemiBold),
        color = MaterialTheme.colorScheme.onSurface,
        modifier = modifier,
    )
}

@PreviewLightDark
@Composable
private fun RecurringFormRowValuePreview() {
    CoinflowTheme {
        Surface(color = MaterialTheme.colorScheme.surface) {
            RecurringFormRowValue(text = "Día 10", modifier = Modifier.padding(16.dp))
        }
    }
}
