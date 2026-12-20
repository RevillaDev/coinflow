package com.revilla.labs.coinflow.feature.recurring.impl.form.component

import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.material3.Button
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.PreviewLightDark
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.revilla.labs.coinflow.core.designsystem.icon.CoinflowIcons
import com.revilla.labs.coinflow.core.designsystem.theme.CoinflowTheme

@Composable
internal fun SaveRecurringExpenseButton(
    label: String,
    enabled: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Button(
        onClick = onClick,
        enabled = enabled,
        shape = RecurringExpenseFormDimensions.SaveButtonShape,
        modifier = modifier
            .fillMaxWidth()
            .height(RecurringExpenseFormDimensions.SaveButtonHeight),
    ) {
        Icon(
            imageVector = CoinflowIcons.Check,
            contentDescription = null,
            modifier = Modifier.size(RecurringExpenseFormDimensions.IconSize),
        )
        Spacer(modifier = Modifier.width(8.dp))
        Text(
            text = label,
            style = MaterialTheme.typography.titleSmall.copy(fontSize = 16.sp, fontWeight = FontWeight.SemiBold),
        )
    }
}

@PreviewLightDark
@Composable
private fun SaveRecurringExpenseButtonPreview() {
    CoinflowTheme {
        Surface(color = MaterialTheme.colorScheme.background) {
            SaveRecurringExpenseButton(
                label = "Guardar gasto fijo",
                enabled = true,
                onClick = {},
                modifier = Modifier.padding(16.dp),
            )
        }
    }
}
