package com.revilla.labs.coinflow.feature.recurring.impl.list.component

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.PreviewLightDark
import androidx.compose.ui.unit.dp
import com.revilla.labs.coinflow.core.designsystem.icon.CoinflowIcons
import com.revilla.labs.coinflow.core.designsystem.theme.CoinflowTheme
import com.revilla.labs.coinflow.feature.recurring.impl.R

@Composable
internal fun RecurringEmptyCard(onAdd: () -> Unit, modifier: Modifier = Modifier) {
    Column(
        modifier = modifier
            .fillMaxWidth()
            .clip(RecurringExpensesDimensions.ListShape)
            .background(MaterialTheme.colorScheme.surface)
            .padding(
                horizontal = RecurringExpensesDimensions.EmptyCardHorizontalPadding,
                vertical = RecurringExpensesDimensions.EmptyCardVerticalPadding,
            ),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(RecurringExpensesDimensions.EmptyCardSpacing),
    ) {
        Box(
            modifier = Modifier
                .size(RecurringExpensesDimensions.EmptyTileSize)
                .clip(RecurringExpensesDimensions.EmptyTileShape)
                .background(MaterialTheme.colorScheme.secondaryContainer),
            contentAlignment = Alignment.Center,
        ) {
            Icon(
                imageVector = CoinflowIcons.Recurring,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.onSecondaryContainer,
                modifier = Modifier.size(RecurringExpensesDimensions.EmptyTileIconSize),
            )
        }
        Text(
            text = stringResource(R.string.recurring_empty_title),
            style = MaterialTheme.typography.titleSmall,
            color = MaterialTheme.colorScheme.onSurface,
            textAlign = TextAlign.Center,
            modifier = Modifier.padding(top = 6.dp),
        )
        Text(
            text = stringResource(R.string.recurring_empty_message),
            style = MaterialTheme.typography.bodySmall.copy(
                lineHeight = RecurringExpensesDimensions.EmptyMessageLineHeight,
            ),
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            textAlign = TextAlign.Center,
        )
        Button(
            onClick = onAdd,
            shape = RecurringExpensesDimensions.EmptyButtonShape,
            colors = ButtonDefaults.buttonColors(
                containerColor = MaterialTheme.colorScheme.secondaryContainer,
                contentColor = MaterialTheme.colorScheme.onSecondaryContainer,
            ),
            contentPadding = PaddingValues(horizontal = RecurringExpensesDimensions.EmptyButtonHorizontalPadding),
            modifier = Modifier
                .padding(top = 8.dp)
                .height(RecurringExpensesDimensions.EmptyButtonHeight),
        ) {
            Icon(
                imageVector = CoinflowIcons.Plus,
                contentDescription = null,
                modifier = Modifier.size(RecurringExpensesDimensions.EmptyButtonIconSize),
            )
            Spacer(modifier = Modifier.width(8.dp))
            Text(
                text = stringResource(R.string.recurring_add),
                style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.SemiBold),
            )
        }
    }
}

@PreviewLightDark
@Composable
private fun RecurringEmptyCardPreview() {
    CoinflowTheme {
        Surface(color = MaterialTheme.colorScheme.background) {
            RecurringEmptyCard(onAdd = {}, modifier = Modifier.padding(16.dp))
        }
    }
}
