package com.revilla.labs.coinflow.feature.budgets.impl.form

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier

@Composable
fun BudgetFormScreen(
    uiState: BudgetFormUiState,
    onAction: (BudgetFormAction) -> Unit,
    modifier: Modifier = Modifier,
) {
    Box(modifier = modifier.fillMaxSize())
}
