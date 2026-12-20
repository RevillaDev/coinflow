package com.revilla.labs.coinflow.feature.recurring.impl.form

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.systemBarsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.PreviewLightDark
import com.revilla.labs.coinflow.core.designsystem.theme.CoinflowTheme
import com.revilla.labs.coinflow.core.model.Category
import com.revilla.labs.coinflow.core.model.PaymentMethod
import com.revilla.labs.coinflow.feature.recurring.impl.R
import com.revilla.labs.coinflow.feature.recurring.impl.form.component.DayOfMonthPickerDialog
import com.revilla.labs.coinflow.feature.recurring.impl.form.component.DeleteRecurringExpenseButton
import com.revilla.labs.coinflow.feature.recurring.impl.form.component.DeleteRecurringExpenseDialog
import com.revilla.labs.coinflow.feature.recurring.impl.form.component.PauseResumeButton
import com.revilla.labs.coinflow.feature.recurring.impl.form.component.RecurringAmountCard
import com.revilla.labs.coinflow.feature.recurring.impl.form.component.RecurringCategorySection
import com.revilla.labs.coinflow.feature.recurring.impl.form.component.RecurringDayRow
import com.revilla.labs.coinflow.feature.recurring.impl.form.component.RecurringExpenseFormDimensions
import com.revilla.labs.coinflow.feature.recurring.impl.form.component.RecurringExpenseFormTopBar
import com.revilla.labs.coinflow.feature.recurring.impl.form.component.RecurringFormNote
import com.revilla.labs.coinflow.feature.recurring.impl.form.component.RecurringNameRow
import com.revilla.labs.coinflow.feature.recurring.impl.form.component.RecurringPaymentRow
import com.revilla.labs.coinflow.feature.recurring.impl.form.component.SaveRecurringExpenseButton
import com.revilla.labs.coinflow.feature.recurring.impl.form.component.dayMonthAndYearLabel
import java.time.LocalDate

@Composable
fun RecurringExpenseFormScreen(
    uiState: RecurringExpenseFormUiState,
    onAction: (RecurringExpenseFormAction) -> Unit,
    modifier: Modifier = Modifier,
) {
    val horizontalPadding = PaddingValues(horizontal = RecurringExpenseFormDimensions.ScreenHorizontalPadding)
    Column(
        modifier = modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .systemBarsPadding()
            .imePadding(),
    ) {
        RecurringExpenseFormTopBar(
            title = stringResource(
                if (uiState.isEditing) R.string.recurring_form_edit_title else R.string.recurring_form_new_title,
            ),
            onBack = { onAction(RecurringExpenseFormAction.BackClicked) },
            modifier = Modifier
                .padding(horizontalPadding)
                .padding(top = RecurringExpenseFormDimensions.ScreenTopPadding),
        )
        if (!uiState.isLoading) {
            Column(
                modifier = Modifier
                    .weight(1f)
                    .verticalScroll(rememberScrollState())
                    .padding(vertical = RecurringExpenseFormDimensions.SectionSpacing),
                verticalArrangement = Arrangement.spacedBy(RecurringExpenseFormDimensions.SectionSpacing),
            ) {
                RecurringAmountCard(
                    amount = uiState.amount,
                    errorRes = uiState.amountErrorRes,
                    onAmountChange = { amount -> onAction(RecurringExpenseFormAction.AmountChanged(amount)) },
                    modifier = Modifier.padding(horizontalPadding),
                )
                RecurringCategorySection(
                    selected = uiState.category,
                    onCategorySelected = { category ->
                        onAction(RecurringExpenseFormAction.CategorySelected(category))
                    },
                    contentPadding = horizontalPadding,
                )
                Column(
                    modifier = Modifier.padding(horizontalPadding),
                    verticalArrangement = Arrangement.spacedBy(RecurringExpenseFormDimensions.ItemSpacing),
                ) {
                    RecurringNameRow(
                        name = uiState.name,
                        onNameChange = { name -> onAction(RecurringExpenseFormAction.NameChanged(name)) },
                    )
                    RecurringDayRow(
                        dayOfMonth = uiState.dayOfMonth,
                        onClick = { onAction(RecurringExpenseFormAction.DayClicked) },
                    )
                    RecurringPaymentRow(
                        paymentMethod = uiState.paymentMethod,
                        onPaymentMethodSelected = { method ->
                            onAction(RecurringExpenseFormAction.PaymentMethodSelected(method))
                        },
                    )
                }
                RecurringFormNote(text = noteText(uiState), modifier = Modifier.padding(horizontalPadding))
            }
            Column(
                modifier = Modifier
                    .padding(horizontalPadding)
                    .padding(bottom = RecurringExpenseFormDimensions.ScreenBottomPadding),
                verticalArrangement = Arrangement.spacedBy(RecurringExpenseFormDimensions.ItemSpacing),
            ) {
                SaveRecurringExpenseButton(
                    label = stringResource(
                        if (uiState.isEditing) R.string.recurring_form_save_changes else R.string.recurring_form_save,
                    ),
                    enabled = uiState.isSaveEnabled,
                    onClick = { onAction(RecurringExpenseFormAction.SaveClicked) },
                )
                if (uiState.isEditing) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(RecurringExpenseFormDimensions.ItemSpacing),
                    ) {
                        PauseResumeButton(
                            isPaused = uiState.isPaused,
                            onClick = {
                                onAction(
                                    if (uiState.isPaused) {
                                        RecurringExpenseFormAction.ResumeClicked
                                    } else {
                                        RecurringExpenseFormAction.PauseClicked
                                    },
                                )
                            },
                            modifier = Modifier.weight(1f),
                        )
                        DeleteRecurringExpenseButton(
                            onClick = { onAction(RecurringExpenseFormAction.DeleteClicked) },
                            modifier = Modifier.weight(1f),
                        )
                    }
                }
            }
        }
    }
    if (uiState.isDayPickerVisible) {
        DayOfMonthPickerDialog(
            selectedDay = uiState.dayOfMonth,
            onDaySelected = { day -> onAction(RecurringExpenseFormAction.DaySelected(day)) },
            onDismiss = { onAction(RecurringExpenseFormAction.DayPickerDismissed) },
        )
    }
    if (uiState.isDeleteConfirmationVisible) {
        DeleteRecurringExpenseDialog(
            onConfirm = { onAction(RecurringExpenseFormAction.DeleteConfirmed) },
            onDismiss = { onAction(RecurringExpenseFormAction.DeleteDismissed) },
        )
    }
}

@Composable
private fun noteText(uiState: RecurringExpenseFormUiState): String = when {
    uiState.isPaused -> stringResource(R.string.recurring_form_paused_note)
    uiState.isEditing ->
        stringResource(R.string.recurring_form_next_charge, uiState.nextChargeDate.dayMonthAndYearLabel())
    else -> stringResource(R.string.recurring_form_first_charge, uiState.nextChargeDate.dayMonthAndYearLabel())
}

@PreviewLightDark
@Composable
private fun RecurringExpenseFormScreenPreview() {
    CoinflowTheme {
        RecurringExpenseFormScreen(
            uiState = RecurringExpenseFormUiState(
                amount = "44.90",
                category = Category.LEISURE,
                name = "Streaming",
                dayOfMonth = 10,
                paymentMethod = PaymentMethod.CARD,
                nextChargeDate = LocalDate.of(2026, 12, 10),
                isLoading = false,
            ),
            onAction = {},
        )
    }
}

@PreviewLightDark
@Composable
private fun RecurringExpenseFormScreenEditPreview() {
    CoinflowTheme {
        RecurringExpenseFormScreen(
            uiState = RecurringExpenseFormUiState(
                isEditing = true,
                amount = "44.90",
                category = Category.LEISURE,
                name = "Streaming",
                dayOfMonth = 10,
                paymentMethod = PaymentMethod.CARD,
                nextChargeDate = LocalDate.of(2026, 12, 10),
                isLoading = false,
            ),
            onAction = {},
        )
    }
}
