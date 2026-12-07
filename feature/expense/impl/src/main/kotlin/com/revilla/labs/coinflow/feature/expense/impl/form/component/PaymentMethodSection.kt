package com.revilla.labs.coinflow.feature.expense.impl.form.component

import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.PreviewLightDark
import androidx.compose.ui.unit.dp
import com.revilla.labs.coinflow.core.designsystem.component.AnimatedSegmentedControl
import com.revilla.labs.coinflow.core.designsystem.component.SegmentedOption
import com.revilla.labs.coinflow.core.designsystem.theme.CoinflowTheme
import com.revilla.labs.coinflow.core.model.PaymentMethod
import com.revilla.labs.coinflow.core.ui.presentation.labelRes
import com.revilla.labs.coinflow.feature.expense.impl.R

@Composable
internal fun PaymentMethodSection(
    selected: PaymentMethod,
    onPaymentMethodSelected: (PaymentMethod) -> Unit,
    modifier: Modifier = Modifier,
) {
    FormSection(title = stringResource(R.string.expense_form_payment_method), modifier = modifier) {
        AnimatedSegmentedControl(
            options = PaymentMethod.entries.map { paymentMethod ->
                SegmentedOption(paymentMethod, stringResource(paymentMethod.labelRes))
            },
            selected = selected,
            onSelected = onPaymentMethodSelected,
        )
    }
}

@PreviewLightDark
@Composable
private fun PaymentMethodSectionPreview() {
    CoinflowTheme {
        Surface(color = MaterialTheme.colorScheme.background) {
            PaymentMethodSection(
                selected = PaymentMethod.MOBILE_WALLET,
                onPaymentMethodSelected = {},
                modifier = Modifier.padding(16.dp),
            )
        }
    }
}
