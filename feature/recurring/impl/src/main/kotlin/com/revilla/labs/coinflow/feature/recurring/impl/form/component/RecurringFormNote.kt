package com.revilla.labs.coinflow.feature.recurring.impl.form.component

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.PreviewLightDark
import androidx.compose.ui.unit.dp
import com.revilla.labs.coinflow.core.designsystem.icon.CoinflowIcons
import com.revilla.labs.coinflow.core.designsystem.theme.CoinflowTheme

@Composable
internal fun RecurringFormNote(text: String, modifier: Modifier = Modifier) {
    Row(
        modifier = modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(RecurringExpenseFormDimensions.NoteSpacing),
        verticalAlignment = Alignment.Top,
    ) {
        Icon(
            imageVector = CoinflowIcons.Info,
            contentDescription = null,
            tint = MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.size(RecurringExpenseFormDimensions.NoteIconSize),
        )
        Text(
            text = text,
            style = MaterialTheme.typography.labelMedium.copy(
                lineHeight = RecurringExpenseFormDimensions.NoteLineHeight,
            ),
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.weight(1f),
        )
    }
}

@PreviewLightDark
@Composable
private fun RecurringFormNotePreview() {
    CoinflowTheme {
        Surface(color = MaterialTheme.colorScheme.background) {
            RecurringFormNote(
                text = "El primer cobro será el 10 dic 2026 y luego se registrará solo cada mes.",
                modifier = Modifier.padding(16.dp),
            )
        }
    }
}
