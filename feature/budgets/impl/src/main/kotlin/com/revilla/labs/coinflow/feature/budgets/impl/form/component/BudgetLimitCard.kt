package com.revilla.labs.coinflow.feature.budgets.impl.form.component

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
import com.revilla.labs.coinflow.feature.budgets.impl.R

private val CardShape = RoundedCornerShape(24.dp)
private val FieldWidth = 170.dp
private val LimitFontSize = 44.sp
private val CurrencyFontSize = 28.sp
private val CurrencyLineHeight = 34.sp
private val LabelFontSize = 13.sp
private const val CURRENCY_SYMBOL = "S/"
private const val LIMIT_PLACEHOLDER = "0.00"

@Composable
internal fun BudgetLimitCard(
    limit: String,
    @StringRes errorRes: Int?,
    onLimitChange: (String) -> Unit,
    modifier: Modifier = Modifier,
) {
    val colors = CoinflowTheme.extendedColors.summaryCard
    val limitLabel = stringResource(R.string.budget_form_limit)
    val limitStyle = MaterialTheme.typography.displaySmall.copy(fontSize = LimitFontSize)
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
                text = limitLabel,
                style = MaterialTheme.typography.bodyMedium.copy(fontSize = LabelFontSize),
                color = colors.secondaryContent,
            )
            Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                Text(
                    text = CURRENCY_SYMBOL,
                    style = currencyStyle,
                    color = colors.accent,
                    modifier = Modifier.alignByBaseline(),
                )
                BasicTextField(
                    value = limit,
                    onValueChange = onLimitChange,
                    singleLine = true,
                    textStyle = limitStyle.copy(color = colors.content),
                    cursorBrush = SolidColor(colors.accent),
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal, imeAction = ImeAction.Done),
                    modifier = Modifier
                        .alignByBaseline()
                        .width(FieldWidth)
                        .semantics { contentDescription = limitLabel },
                    decorationBox = { field ->
                        if (limit.isEmpty()) {
                            Text(text = LIMIT_PLACEHOLDER, style = limitStyle, color = colors.secondaryContent)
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
private fun BudgetLimitCardPreview() {
    CoinflowTheme {
        Surface(color = MaterialTheme.colorScheme.background) {
            BudgetLimitCard(limit = "400.00", errorRes = null, onLimitChange = {}, modifier = Modifier.padding(16.dp))
        }
    }
}
