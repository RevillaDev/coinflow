package com.revilla.labs.coinflow.feature.expense.impl.edit

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier

@Composable
fun EditExpenseScreen(
    uiState: EditExpenseUiState,
    onAction: (EditExpenseAction) -> Unit,
    modifier: Modifier = Modifier,
) {
    Box(modifier = modifier.fillMaxSize())
}
