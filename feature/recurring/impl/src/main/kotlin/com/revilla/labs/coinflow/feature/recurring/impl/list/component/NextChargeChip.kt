package com.revilla.labs.coinflow.feature.recurring.impl.list.component

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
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
import androidx.compose.ui.tooling.preview.PreviewLightDark
import androidx.compose.ui.unit.dp
import com.revilla.labs.coinflow.core.designsystem.icon.CoinflowIcons
import com.revilla.labs.coinflow.core.designsystem.theme.CoinflowTheme
import com.revilla.labs.coinflow.feature.recurring.impl.R
import java.time.LocalDate

@Composable
internal fun NextChargeChip(nextChargeDate: LocalDate, isPaused: Boolean, modifier: Modifier = Modifier) {
    val colors = MaterialTheme.colorScheme
    val container = if (isPaused) colors.surfaceVariant else colors.secondaryContainer
    val content = if (isPaused) CoinflowTheme.extendedColors.mutedContent else colors.onSecondaryContainer
    Row(
        modifier = modifier
            .clip(RecurringExpensesDimensions.ChipShape)
            .background(container)
            .padding(
                horizontal = RecurringExpensesDimensions.ChipHorizontalPadding,
                vertical = RecurringExpensesDimensions.ChipVerticalPadding,
            ),
        horizontalArrangement = Arrangement.spacedBy(RecurringExpensesDimensions.ChipSpacing),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        if (isPaused) {
            Icon(
                imageVector = CoinflowIcons.Pause,
                contentDescription = null,
                tint = content,
                modifier = Modifier.size(RecurringExpensesDimensions.ChipIconSize),
            )
        }
        Text(
            text = if (isPaused) stringResource(R.string.recurring_paused) else nextChargeDate.dayAndMonthLabel(),
            style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.SemiBold),
            color = content,
        )
    }
}

@PreviewLightDark
@Composable
private fun NextChargeChipPreview() {
    CoinflowTheme {
        Surface(color = MaterialTheme.colorScheme.surface) {
            Row(modifier = Modifier.padding(16.dp), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                NextChargeChip(nextChargeDate = LocalDate.of(2026, 12, 10), isPaused = false)
                NextChargeChip(nextChargeDate = LocalDate.of(2026, 12, 3), isPaused = true)
            }
        }
    }
}
