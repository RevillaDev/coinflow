package com.revilla.labs.coinflow.feature.recurring.impl.form.component

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.PreviewLightDark
import androidx.compose.ui.window.Dialog
import com.revilla.labs.coinflow.core.designsystem.theme.CoinflowTheme
import com.revilla.labs.coinflow.feature.recurring.impl.R

private val DaysOfMonth = 1..31

@Composable
internal fun DayOfMonthPickerDialog(
    selectedDay: Int,
    onDaySelected: (Int) -> Unit,
    onDismiss: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Dialog(onDismissRequest = onDismiss) {
        Column(
            modifier = modifier
                .fillMaxWidth()
                .clip(RecurringExpenseFormDimensions.DialogShape)
                .background(MaterialTheme.colorScheme.surface)
                .padding(
                    start = RecurringExpenseFormDimensions.DialogPadding,
                    end = RecurringExpenseFormDimensions.DialogPadding,
                    top = RecurringExpenseFormDimensions.DialogTopPadding,
                    bottom = RecurringExpenseFormDimensions.DialogBottomPadding,
                ),
            verticalArrangement = Arrangement.spacedBy(RecurringExpenseFormDimensions.DialogSpacing),
        ) {
            Column(modifier = Modifier.padding(horizontal = RecurringExpenseFormDimensions.DialogTextPadding)) {
                Text(
                    text = stringResource(R.string.recurring_day_picker_title),
                    style = MaterialTheme.typography.headlineSmall.copy(
                        fontSize = RecurringExpenseFormDimensions.TopBarTitleFontSize,
                        lineHeight = RecurringExpenseFormDimensions.TopBarTitleLineHeight,
                    ),
                    color = MaterialTheme.colorScheme.onSurface,
                    modifier = Modifier.semantics { heading() },
                )
                Text(
                    text = stringResource(R.string.recurring_day_picker_subtitle),
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
            Column(verticalArrangement = Arrangement.spacedBy(RecurringExpenseFormDimensions.DayRowSpacing)) {
                DaysOfMonth.chunked(RecurringExpenseFormDimensions.DayColumns).forEach { week ->
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                        week.forEach { day ->
                            DayOfMonthCell(day = day, selected = day == selectedDay, onClick = { onDaySelected(day) })
                        }
                        repeat(RecurringExpenseFormDimensions.DayColumns - week.size) {
                            Box(modifier = Modifier.size(RecurringExpenseFormDimensions.DayCellSize))
                        }
                    }
                }
            }
            RecurringFormNote(
                text = stringResource(R.string.recurring_day_picker_note),
                modifier = Modifier.padding(horizontal = RecurringExpenseFormDimensions.DialogTextPadding),
            )
            TextButton(onClick = onDismiss, modifier = Modifier.align(Alignment.End)) {
                Text(
                    text = stringResource(R.string.recurring_form_cancel),
                    style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.SemiBold),
                )
            }
        }
    }
}

@PreviewLightDark
@Composable
private fun DayOfMonthPickerDialogPreview() {
    CoinflowTheme {
        DayOfMonthPickerDialog(selectedDay = 10, onDaySelected = {}, onDismiss = {})
    }
}
