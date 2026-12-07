package com.revilla.labs.coinflow.feature.expense.impl.edit.component

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.PreviewLightDark
import androidx.compose.ui.unit.dp
import com.revilla.labs.coinflow.core.designsystem.theme.CoinflowTheme
import com.revilla.labs.coinflow.feature.expense.impl.R

private val ButtonShape = RoundedCornerShape(18.dp)
private val ButtonHeight = 56.dp

@Composable
internal fun DeleteExpenseButton(onClick: () -> Unit, modifier: Modifier = Modifier) {
    OutlinedButton(
        onClick = onClick,
        shape = ButtonShape,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.error),
        colors = ButtonDefaults.outlinedButtonColors(contentColor = MaterialTheme.colorScheme.error),
        modifier = modifier
            .fillMaxWidth()
            .height(ButtonHeight),
    ) {
        Text(text = stringResource(R.string.edit_expense_delete), style = MaterialTheme.typography.titleSmall)
    }
}

@PreviewLightDark
@Composable
private fun DeleteExpenseButtonPreview() {
    CoinflowTheme {
        Surface(color = MaterialTheme.colorScheme.background) {
            DeleteExpenseButton(onClick = {}, modifier = Modifier.padding(16.dp))
        }
    }
}
