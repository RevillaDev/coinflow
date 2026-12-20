package com.revilla.labs.coinflow.feature.recurring.impl.form.component

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.tooling.preview.PreviewLightDark
import androidx.compose.ui.unit.dp
import com.revilla.labs.coinflow.core.designsystem.icon.CoinflowIcons
import com.revilla.labs.coinflow.core.designsystem.theme.CoinflowTheme
import com.revilla.labs.coinflow.core.model.PaymentMethod
import com.revilla.labs.coinflow.core.ui.presentation.labelRes
import com.revilla.labs.coinflow.feature.recurring.impl.R

@Composable
internal fun RecurringPaymentRow(
    paymentMethod: PaymentMethod,
    onPaymentMethodSelected: (PaymentMethod) -> Unit,
    modifier: Modifier = Modifier,
) {
    var isMenuExpanded by rememberSaveable { mutableStateOf(false) }
    Box(modifier = modifier) {
        RecurringFormRow(
            icon = CoinflowIcons.Card,
            label = stringResource(R.string.recurring_form_payment),
            modifier = Modifier
                .clip(RecurringExpenseFormDimensions.RowShape)
                .clickable(role = Role.Button) { isMenuExpanded = true },
        ) {
            RecurringFormRowValue(text = stringResource(paymentMethod.labelRes))
        }
        DropdownMenu(expanded = isMenuExpanded, onDismissRequest = { isMenuExpanded = false }) {
            PaymentMethod.entries.forEach { option ->
                DropdownMenuItem(
                    text = {
                        Text(text = stringResource(option.labelRes), style = MaterialTheme.typography.bodyMedium)
                    },
                    onClick = {
                        isMenuExpanded = false
                        onPaymentMethodSelected(option)
                    },
                )
            }
        }
    }
}

@PreviewLightDark
@Composable
private fun RecurringPaymentRowPreview() {
    CoinflowTheme {
        Surface(color = MaterialTheme.colorScheme.background) {
            RecurringPaymentRow(
                paymentMethod = PaymentMethod.CARD,
                onPaymentMethodSelected = {},
                modifier = Modifier.padding(16.dp),
            )
        }
    }
}
