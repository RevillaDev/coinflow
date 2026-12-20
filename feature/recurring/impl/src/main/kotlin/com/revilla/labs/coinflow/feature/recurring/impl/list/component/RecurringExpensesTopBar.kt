package com.revilla.labs.coinflow.feature.recurring.impl.list.component

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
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
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.PreviewLightDark
import androidx.compose.ui.unit.dp
import com.revilla.labs.coinflow.core.designsystem.icon.CoinflowIcons
import com.revilla.labs.coinflow.core.designsystem.theme.CoinflowTheme
import com.revilla.labs.coinflow.feature.recurring.impl.R

@Composable
internal fun RecurringExpensesTopBar(onBack: () -> Unit, onAdd: () -> Unit, modifier: Modifier = Modifier) {
    Row(
        modifier = modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        IconButton(
            onClick = onBack,
            modifier = Modifier
                .size(RecurringExpensesDimensions.TopBarButtonSize)
                .clip(RecurringExpensesDimensions.TopBarButtonShape)
                .background(MaterialTheme.colorScheme.surface)
                .border(1.dp, MaterialTheme.colorScheme.outline, RecurringExpensesDimensions.TopBarButtonShape),
        ) {
            Icon(
                imageVector = CoinflowIcons.Back,
                contentDescription = stringResource(R.string.recurring_back),
                tint = MaterialTheme.colorScheme.onSurface,
            )
        }
        Text(
            text = stringResource(R.string.recurring_title),
            style = MaterialTheme.typography.headlineSmall.copy(
                fontSize = RecurringExpensesDimensions.TopBarTitleFontSize,
                lineHeight = RecurringExpensesDimensions.TopBarTitleLineHeight,
            ),
            color = MaterialTheme.colorScheme.onBackground,
            textAlign = TextAlign.Center,
            modifier = Modifier
                .semantics { heading() }
                .weight(1f),
        )
        IconButton(
            onClick = onAdd,
            modifier = Modifier
                .size(RecurringExpensesDimensions.TopBarButtonSize)
                .clip(RecurringExpensesDimensions.TopBarButtonShape)
                .background(MaterialTheme.colorScheme.primary),
        ) {
            Icon(
                imageVector = CoinflowIcons.Plus,
                contentDescription = stringResource(R.string.recurring_add),
                tint = MaterialTheme.colorScheme.onPrimary,
            )
        }
    }
}

@PreviewLightDark
@Composable
private fun RecurringExpensesTopBarPreview() {
    CoinflowTheme {
        Surface(color = MaterialTheme.colorScheme.background) {
            RecurringExpensesTopBar(onBack = {}, onAdd = {}, modifier = Modifier.padding(16.dp))
        }
    }
}
