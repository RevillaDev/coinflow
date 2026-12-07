package com.revilla.labs.coinflow.feature.expense.impl.add.component

import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.PreviewLightDark
import androidx.compose.ui.unit.dp
import com.revilla.labs.coinflow.core.designsystem.icon.CoinflowIcons
import com.revilla.labs.coinflow.core.designsystem.theme.CoinflowTheme
import com.revilla.labs.coinflow.feature.expense.impl.R

private val ButtonShape = RoundedCornerShape(18.dp)
private val ButtonHeight = 56.dp

@Composable
internal fun SaveExpenseButton(
    enabled: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Button(
        onClick = onClick,
        enabled = enabled,
        shape = ButtonShape,
        modifier = modifier
            .fillMaxWidth()
            .height(ButtonHeight),
    ) {
        Icon(
            imageVector = CoinflowIcons.Check,
            contentDescription = null,
            modifier = Modifier.size(AddExpenseDimensions.IconSize),
        )
        Spacer(modifier = Modifier.width(8.dp))
        Text(text = stringResource(R.string.add_expense_save), style = MaterialTheme.typography.titleSmall)
    }
}

@PreviewLightDark
@Composable
private fun SaveExpenseButtonPreview() {
    CoinflowTheme {
        Surface(color = MaterialTheme.colorScheme.background) {
            SaveExpenseButton(enabled = true, onClick = {}, modifier = Modifier.padding(16.dp))
        }
    }
}

@PreviewLightDark
@Composable
private fun SaveExpenseButtonDisabledPreview() {
    CoinflowTheme {
        Surface(color = MaterialTheme.colorScheme.background) {
            SaveExpenseButton(enabled = false, onClick = {}, modifier = Modifier.padding(16.dp))
        }
    }
}
