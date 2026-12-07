package com.revilla.labs.coinflow.feature.expense.impl.edit.component

import androidx.compose.material3.AlertDialog
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.PreviewLightDark
import com.revilla.labs.coinflow.core.designsystem.theme.CoinflowTheme
import com.revilla.labs.coinflow.feature.expense.impl.R

@Composable
internal fun DeleteExpenseDialog(
    onConfirm: () -> Unit,
    onDismiss: () -> Unit,
    modifier: Modifier = Modifier,
) {
    AlertDialog(
        onDismissRequest = onDismiss,
        modifier = modifier,
        title = { Text(stringResource(R.string.edit_expense_delete_title)) },
        text = { Text(stringResource(R.string.edit_expense_delete_message)) },
        confirmButton = {
            TextButton(onClick = onConfirm) {
                Text(
                    text = stringResource(R.string.edit_expense_delete_confirm),
                    color = MaterialTheme.colorScheme.error,
                )
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text(stringResource(R.string.edit_expense_delete_cancel))
            }
        },
    )
}

@PreviewLightDark
@Composable
private fun DeleteExpenseDialogPreview() {
    CoinflowTheme {
        DeleteExpenseDialog(onConfirm = {}, onDismiss = {})
    }
}
