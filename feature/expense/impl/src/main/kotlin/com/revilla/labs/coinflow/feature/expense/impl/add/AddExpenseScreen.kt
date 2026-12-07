package com.revilla.labs.coinflow.feature.expense.impl.add

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier

@Composable
fun AddExpenseScreen(
    uiState: AddExpenseUiState,
    onAction: (AddExpenseAction) -> Unit,
    modifier: Modifier = Modifier,
) {
    Box(modifier = modifier.fillMaxSize())
}
