package com.revilla.labs.coinflow.feature.expense.impl.form.component

import androidx.annotation.StringRes
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.tooling.preview.PreviewLightDark
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.revilla.labs.coinflow.core.designsystem.theme.CoinflowTheme
import com.revilla.labs.coinflow.feature.expense.impl.R

private val CardShape = RoundedCornerShape(24.dp)
private val FieldWidth = 170.dp
private val AmountFontSize = 48.sp
private val CurrencyFontSize = 28.sp
private val CurrencyLineHeight = 34.sp
private val LabelFontSize = 13.sp
private const val CURRENCY_SYMBOL = "S/"
private const val AMOUNT_PLACEHOLDER = "0.00"

@Composable
internal fun AmountCard(
    amount: String,
    @StringRes errorRes: Int?,
    onAmountChange: (String) -> Unit,
    modifier: Modifier = Modifier,
) {
    val colors = CoinflowTheme.extendedColors.summaryCard
    val amountLabel = stringResource(R.string.expense_form_amount)
    val amountStyle = MaterialTheme.typography.displaySmall.copy(fontSize = AmountFontSize)
    val currencyStyle = MaterialTheme.typography.headlineSmall.copy(
        fontSize = CurrencyFontSize,
        lineHeight = CurrencyLineHeight,
        fontWeight = FontWeight.Medium,
    )

    Column(modifier = modifier, verticalArrangement = Arrangement.spacedBy(8.dp)) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .clip(CardShape)
                .background(colors.container)
                .padding(20.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(6.dp),
        ) {
            Text(
                text = amountLabel,
                style = MaterialTheme.typography.bodyMedium.copy(fontSize = LabelFontSize),
                color = colors.secondaryContent
            )
            Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                Text(
                    text = CURRENCY_SYMBOL,
                    style = currencyStyle,
                    color = colors.accent,
                    modifier = Modifier.alignByBaseline(),
                )
                BasicTextField(
                    value = amount,
                    onValueChange = onAmountChange,
                    singleLine = true,
                    textStyle = amountStyle.copy(color = colors.content),
                    cursorBrush = SolidColor(colors.accent),
                    keyboardOptions = KeyboardOptions(
                        keyboardType = KeyboardType.Decimal,
                        imeAction = ImeAction.Next
                    ),
                    modifier = Modifier
                        .alignByBaseline()
                        .width(FieldWidth)
                        .semantics { contentDescription = amountLabel },
                    decorationBox = { field ->
                        if (amount.isEmpty()) {
                            Text(
                                text = AMOUNT_PLACEHOLDER,
                                style = amountStyle,
                                color = colors.secondaryContent
                            )
                        }
                        field()
                    },
                )
            }
        }
        if (errorRes != null) {
            Text(
                text = stringResource(errorRes),
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.error,
                modifier = Modifier.padding(horizontal = 4.dp),
            )
        }
    }
}

@PreviewLightDark
@Composable
private fun AmountCardPreview() {
    CoinflowTheme {
        Surface(color = MaterialTheme.colorScheme.background) {
            AmountCard(
                amount = "35.90",
                errorRes = null,
                onAmountChange = {},
                modifier = Modifier.padding(16.dp)
            )
        }
    }
}

@PreviewLightDark
@Composable
private fun AmountCardErrorPreview() {
    CoinflowTheme {
        Surface(color = MaterialTheme.colorScheme.background) {
            AmountCard(
                amount = "0",
                errorRes = R.string.expense_form_error_amount_zero,
                onAmountChange = {},
                modifier = Modifier.padding(16.dp),
            )
        }
    }
}
