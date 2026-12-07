package com.revilla.labs.coinflow.feature.expense.impl.form.component

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.PreviewLightDark
import androidx.compose.ui.unit.dp
import com.revilla.labs.coinflow.core.designsystem.theme.CoinflowTheme

@Composable
internal fun FormSection(
    title: String,
    modifier: Modifier = Modifier,
    content: @Composable () -> Unit,
) {
    Column(modifier = modifier, verticalArrangement = Arrangement.spacedBy(ExpenseFormDimensions.ItemSpacing)) {
        Text(
            text = title,
            style = MaterialTheme.typography.titleSmall,
            color = MaterialTheme.colorScheme.onBackground,
        )
        content()
    }
}

@PreviewLightDark
@Composable
private fun FormSectionPreview() {
    CoinflowTheme {
        Surface(color = MaterialTheme.colorScheme.background) {
            FormSection(title = "Categoría", modifier = Modifier.padding(16.dp)) {
                Text(text = "Contenido", color = MaterialTheme.colorScheme.onBackground)
            }
        }
    }
}
