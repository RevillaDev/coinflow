package com.revilla.labs.coinflow.feature.recurring.impl.form.component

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
internal fun RecurringExpenseFormTopBar(title: String, onBack: () -> Unit, modifier: Modifier = Modifier) {
    Row(
        modifier = modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        IconButton(
            onClick = onBack,
            modifier = Modifier
                .size(RecurringExpenseFormDimensions.TopBarButtonSize)
                .clip(RecurringExpenseFormDimensions.TopBarButtonShape)
                .background(MaterialTheme.colorScheme.surface)
                .border(1.dp, MaterialTheme.colorScheme.outline, RecurringExpenseFormDimensions.TopBarButtonShape),
        ) {
            Icon(
                imageVector = CoinflowIcons.Back,
                contentDescription = stringResource(R.string.recurring_back),
                tint = MaterialTheme.colorScheme.onSurface,
            )
        }
        Text(
            text = title,
            style = MaterialTheme.typography.headlineSmall.copy(
                fontSize = RecurringExpenseFormDimensions.TopBarTitleFontSize,
                lineHeight = RecurringExpenseFormDimensions.TopBarTitleLineHeight,
            ),
            color = MaterialTheme.colorScheme.onBackground,
            textAlign = TextAlign.Center,
            modifier = Modifier
                .semantics { heading() }
                .weight(1f)
                .padding(end = RecurringExpenseFormDimensions.TopBarButtonSize),
        )
    }
}

@PreviewLightDark
@Composable
private fun RecurringExpenseFormTopBarPreview() {
    CoinflowTheme {
        Surface(color = MaterialTheme.colorScheme.background) {
            RecurringExpenseFormTopBar(title = "Nuevo gasto fijo", onBack = {}, modifier = Modifier.padding(16.dp))
        }
    }
}
