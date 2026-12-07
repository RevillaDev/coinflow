package com.revilla.labs.coinflow.feature.expense.impl.form.component

import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.tooling.preview.PreviewLightDark
import androidx.compose.ui.unit.dp
import com.revilla.labs.coinflow.core.designsystem.icon.CoinflowIcons
import com.revilla.labs.coinflow.core.designsystem.theme.CoinflowTheme

@Composable
internal fun FormRowIcon(icon: ImageVector, modifier: Modifier = Modifier) {
    Icon(
        imageVector = icon,
        contentDescription = null,
        tint = MaterialTheme.colorScheme.onSurfaceVariant,
        modifier = modifier.size(ExpenseFormDimensions.IconSize),
    )
}

@PreviewLightDark
@Composable
private fun FormRowIconPreview() {
    CoinflowTheme {
        Surface(color = MaterialTheme.colorScheme.surface) {
            FormRowIcon(icon = CoinflowIcons.Calendar, modifier = Modifier.padding(16.dp))
        }
    }
}
