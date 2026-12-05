package com.revilla.labs.coinflow.core.ui.component

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.LocalContentColor
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.tooling.preview.PreviewLightDark
import androidx.compose.ui.unit.dp
import com.revilla.labs.coinflow.core.designsystem.theme.CoinflowTheme
import com.revilla.labs.coinflow.core.model.Money
import com.revilla.labs.coinflow.core.ui.R
import com.revilla.labs.coinflow.core.ui.format.AmountFormatter

@Composable
fun AmountText(
    amount: Money,
    modifier: Modifier = Modifier,
    style: TextStyle = MaterialTheme.typography.displaySmall,
    color: Color = LocalContentColor.current,
) {
    val digits = AmountFormatter.formatDigits(amount)
    val spokenAmount = if (amount < Money.ZERO) {
        stringResource(R.string.amount_spoken_negative, digits)
    } else {
        stringResource(R.string.amount_spoken, digits)
    }
    Text(
        text = AmountFormatter.format(amount),
        modifier = modifier.semantics { contentDescription = spokenAmount },
        style = style,
        color = color,
    )
}

@PreviewLightDark
@Composable
private fun AmountTextPreview() {
    CoinflowTheme {
        Surface(color = MaterialTheme.colorScheme.background) {
            Column(modifier = Modifier.padding(16.dp)) {
                AmountText(amount = Money(218_450))
                AmountText(amount = Money(-1_200), style = MaterialTheme.typography.titleSmall)
            }
        }
    }
}
