package com.revilla.labs.coinflow.feature.recurring.impl.form.component

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.tooling.preview.PreviewLightDark
import androidx.compose.ui.unit.dp
import com.revilla.labs.coinflow.core.designsystem.icon.CoinflowIcons
import com.revilla.labs.coinflow.core.designsystem.theme.CoinflowTheme

@Composable
internal fun RecurringFormRow(
    icon: ImageVector,
    label: String,
    modifier: Modifier = Modifier,
    content: @Composable () -> Unit,
) {
    Row(
        modifier = modifier
            .fillMaxWidth()
            .height(RecurringExpenseFormDimensions.RowHeight)
            .clip(RecurringExpenseFormDimensions.RowShape)
            .background(MaterialTheme.colorScheme.surface)
            .padding(horizontal = RecurringExpenseFormDimensions.RowHorizontalPadding),
        horizontalArrangement = Arrangement.spacedBy(RecurringExpenseFormDimensions.RowSpacing),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Icon(
            imageVector = icon,
            contentDescription = null,
            tint = MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.size(RecurringExpenseFormDimensions.IconSize),
        )
        Text(
            text = label,
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.width(RecurringExpenseFormDimensions.RowLabelWidth),
        )
        Box(modifier = Modifier.weight(1f)) {
            content()
        }
    }
}

@PreviewLightDark
@Composable
private fun RecurringFormRowPreview() {
    CoinflowTheme {
        Surface(color = MaterialTheme.colorScheme.background) {
            RecurringFormRow(icon = CoinflowIcons.Calendar, label = "Cada mes", modifier = Modifier.padding(16.dp)) {
                Text(text = "Día 10", style = MaterialTheme.typography.bodyMedium)
            }
        }
    }
}
