package com.revilla.labs.coinflow.feature.budgets.impl.budgets.component

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.tooling.preview.PreviewLightDark
import androidx.compose.ui.unit.dp
import com.revilla.labs.coinflow.core.designsystem.icon.CoinflowIcons
import com.revilla.labs.coinflow.core.designsystem.theme.CoinflowTheme
import com.revilla.labs.coinflow.feature.budgets.impl.R

private val ButtonShape = RoundedCornerShape(14.dp)

@Composable
internal fun BudgetsHeader(onAddBudget: () -> Unit, modifier: Modifier = Modifier) {
    Row(
        modifier = modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Text(
            text = stringResource(R.string.budgets_title),
            style = MaterialTheme.typography.headlineSmall,
            color = MaterialTheme.colorScheme.onBackground,
            modifier = Modifier.semantics { heading() },
        )
        IconButton(
            onClick = onAddBudget,
            modifier = Modifier
                .size(BudgetsDimensions.HeaderButtonSize)
                .clip(ButtonShape)
                .background(MaterialTheme.colorScheme.primary),
        ) {
            Icon(
                imageVector = CoinflowIcons.Plus,
                contentDescription = stringResource(R.string.budgets_add),
                tint = MaterialTheme.colorScheme.onPrimary,
            )
        }
    }
}

@PreviewLightDark
@Composable
private fun BudgetsHeaderPreview() {
    CoinflowTheme {
        Surface(color = MaterialTheme.colorScheme.background) {
            BudgetsHeader(onAddBudget = {}, modifier = Modifier.padding(16.dp))
        }
    }
}
