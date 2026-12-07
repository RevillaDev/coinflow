package com.revilla.labs.coinflow.feature.budgets.impl.budgets.component

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.PreviewLightDark
import androidx.compose.ui.unit.dp
import com.revilla.labs.coinflow.core.designsystem.theme.CoinflowTheme

private val ChipShape = RoundedCornerShape(10.dp)

@Composable
internal fun BudgetStatusChip(
    text: String,
    containerColor: Color,
    contentColor: Color,
    modifier: Modifier = Modifier,
) {
    Text(
        text = text,
        style = MaterialTheme.typography.labelMedium,
        fontWeight = FontWeight.SemiBold,
        color = contentColor,
        modifier = modifier
            .background(containerColor, ChipShape)
            .padding(horizontal = 10.dp, vertical = 6.dp),
    )
}

@PreviewLightDark
@Composable
private fun BudgetStatusChipPreview() {
    CoinflowTheme {
        Surface(color = MaterialTheme.colorScheme.background) {
            BudgetStatusChip(
                text = "1 excedido",
                containerColor = CoinflowTheme.extendedColors.errorContainer,
                contentColor = CoinflowTheme.extendedColors.onErrorContainer,
                modifier = Modifier.padding(16.dp),
            )
        }
    }
}
