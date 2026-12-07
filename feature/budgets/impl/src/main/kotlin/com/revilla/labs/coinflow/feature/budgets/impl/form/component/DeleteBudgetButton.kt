package com.revilla.labs.coinflow.feature.budgets.impl.form.component

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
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
import com.revilla.labs.coinflow.feature.budgets.impl.R

@Composable
internal fun DeleteBudgetButton(onClick: () -> Unit, modifier: Modifier = Modifier) {
    OutlinedButton(
        onClick = onClick,
        shape = BudgetFormDimensions.ButtonShape,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.error),
        colors = ButtonDefaults.outlinedButtonColors(contentColor = MaterialTheme.colorScheme.error),
        modifier = modifier
            .fillMaxWidth()
            .height(BudgetFormDimensions.ButtonHeight),
    ) {
        Text(text = stringResource(R.string.budget_form_delete), style = MaterialTheme.typography.titleSmall)
    }
}

@PreviewLightDark
@Composable
private fun DeleteBudgetButtonPreview() {
    CoinflowTheme {
        Surface(color = MaterialTheme.colorScheme.background) {
            DeleteBudgetButton(onClick = {}, modifier = Modifier.padding(16.dp))
        }
    }
}
