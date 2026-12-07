package com.revilla.labs.coinflow.feature.statistics.impl.statistics.component

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.PreviewLightDark
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.revilla.labs.coinflow.core.designsystem.theme.CoinflowTheme
import com.revilla.labs.coinflow.core.model.MonthSpending
import com.revilla.labs.coinflow.core.model.Money
import java.time.YearMonth

private val BarShape = RoundedCornerShape(topStart = 8.dp, topEnd = 8.dp, bottomStart = 4.dp, bottomEnd = 4.dp)
private val MinimumBarHeight = 4.dp
private const val PAST_MONTH_ALPHA = 0.35f

@Composable
internal fun MonthBar(
    spending: MonthSpending,
    fraction: Float,
    maxBarHeight: Dp,
    isCurrentMonth: Boolean,
    modifier: Modifier = Modifier,
) {
    val primary = MaterialTheme.colorScheme.primary
    Column(
        modifier = modifier,
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(6.dp, Alignment.Bottom),
    ) {
        Text(
            text = spending.amount.wholeSoles(),
            style = MaterialTheme.typography.labelSmall,
            fontWeight = if (isCurrentMonth) FontWeight.SemiBold else FontWeight.Normal,
            color = if (isCurrentMonth) MaterialTheme.colorScheme.onSurface else MaterialTheme.colorScheme.onSurfaceVariant,
        )
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height((maxBarHeight * fraction.coerceIn(0f, 1f)).coerceAtLeast(MinimumBarHeight))
                .background(if (isCurrentMonth) primary else primary.copy(alpha = PAST_MONTH_ALPHA), BarShape),
        )
        Text(
            text = spending.month.shortName(),
            style = MaterialTheme.typography.labelSmall,
            fontWeight = if (isCurrentMonth) FontWeight.SemiBold else FontWeight.Normal,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
    }
}

@PreviewLightDark
@Composable
private fun MonthBarPreview() {
    CoinflowTheme {
        Surface(color = MaterialTheme.colorScheme.surface) {
            MonthBar(
                spending = MonthSpending(YearMonth.of(2026, 12), Money(218_450)),
                fraction = 0.8f,
                maxBarHeight = 100.dp,
                isCurrentMonth = true,
                modifier = Modifier
                    .padding(16.dp)
                    .width(48.dp),
            )
        }
    }
}
