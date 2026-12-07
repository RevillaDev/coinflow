package com.revilla.labs.coinflow.feature.home.impl.home.component

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.PreviewLightDark
import androidx.compose.ui.unit.dp
import com.revilla.labs.coinflow.core.designsystem.icon.CoinflowIcons
import com.revilla.labs.coinflow.core.designsystem.theme.CoinflowTheme
import com.revilla.labs.coinflow.feature.home.impl.R
import java.time.Month
import java.time.YearMonth

private const val MONTH_COLUMNS = 3

@Composable
internal fun MonthPickerDialog(
    selectedMonth: YearMonth,
    currentMonth: YearMonth,
    onMonthSelected: (YearMonth) -> Unit,
    onDismiss: () -> Unit,
    modifier: Modifier = Modifier,
) {
    var displayedYear by rememberSaveable { mutableIntStateOf(selectedMonth.year) }

    AlertDialog(
        onDismissRequest = onDismiss,
        modifier = modifier,
        confirmButton = {},
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text(stringResource(R.string.home_month_picker_cancel))
            }
        },
        title = {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                IconButton(onClick = { displayedYear -= 1 }) {
                    Icon(
                        imageVector = CoinflowIcons.Back,
                        contentDescription = stringResource(R.string.home_month_picker_previous_year),
                    )
                }
                Text(text = displayedYear.toString(), style = MaterialTheme.typography.headlineSmall)
                IconButton(onClick = { displayedYear += 1 }, enabled = displayedYear < currentMonth.year) {
                    Icon(
                        imageVector = CoinflowIcons.Forward,
                        contentDescription = stringResource(R.string.home_month_picker_next_year),
                    )
                }
            }
        },
        text = {
            Column(
                modifier = Modifier.selectableGroup(),
                verticalArrangement = Arrangement.spacedBy(4.dp),
            ) {
                Month.entries.chunked(MONTH_COLUMNS).forEach { row ->
                    Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                        row.forEach { month ->
                            val yearMonth = YearMonth.of(displayedYear, month)
                            MonthCell(
                                label = month.shortName(),
                                isSelected = yearMonth == selectedMonth,
                                isEnabled = !yearMonth.isAfter(currentMonth),
                                onClick = { onMonthSelected(yearMonth) },
                                modifier = Modifier.weight(1f),
                            )
                        }
                    }
                }
            }
        },
    )
}

@PreviewLightDark
@Composable
private fun MonthPickerDialogPreview() {
    CoinflowTheme {
        MonthPickerDialog(
            selectedMonth = YearMonth.of(2026, 11),
            currentMonth = YearMonth.of(2026, 12),
            onMonthSelected = {},
            onDismiss = {},
        )
    }
}
