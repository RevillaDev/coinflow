package com.revilla.labs.coinflow.feature.expense.impl.form.component

import androidx.annotation.StringRes
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.PreviewLightDark
import androidx.compose.ui.unit.dp
import com.revilla.labs.coinflow.core.designsystem.theme.CoinflowTheme
import com.revilla.labs.coinflow.core.model.Category
import com.revilla.labs.coinflow.core.model.PaymentMethod
import java.time.LocalDate

@Composable
internal fun ExpenseFormFields(
    amount: String,
    @StringRes amountErrorRes: Int?,
    category: Category?,
    paymentMethod: PaymentMethod,
    date: LocalDate,
    isDateToday: Boolean,
    note: String,
    onAmountChange: (String) -> Unit,
    onCategorySelected: (Category) -> Unit,
    onPaymentMethodSelected: (PaymentMethod) -> Unit,
    onDateClick: () -> Unit,
    onNoteChange: (String) -> Unit,
    modifier: Modifier = Modifier,
) {
    Column(
        modifier = modifier,
        verticalArrangement = Arrangement.spacedBy(ExpenseFormDimensions.SectionSpacing),
    ) {
        AmountCard(amount = amount, errorRes = amountErrorRes, onAmountChange = onAmountChange)
        CategorySection(selected = category, onCategorySelected = onCategorySelected)
        PaymentMethodSection(selected = paymentMethod, onPaymentMethodSelected = onPaymentMethodSelected)
        DateRow(date = date, isToday = isDateToday, onClick = onDateClick)
        NoteRow(note = note, onNoteChange = onNoteChange)
    }
}

@PreviewLightDark
@Composable
private fun ExpenseFormFieldsPreview() {
    CoinflowTheme {
        Surface(color = MaterialTheme.colorScheme.background) {
            ExpenseFormFields(
                amount = "35.90",
                amountErrorRes = null,
                category = Category.FOOD,
                paymentMethod = PaymentMethod.MOBILE_WALLET,
                date = LocalDate.of(2026, 12, 5),
                isDateToday = true,
                note = "",
                onAmountChange = {},
                onCategorySelected = {},
                onPaymentMethodSelected = {},
                onDateClick = {},
                onNoteChange = {},
                modifier = Modifier.padding(16.dp),
            )
        }
    }
}
