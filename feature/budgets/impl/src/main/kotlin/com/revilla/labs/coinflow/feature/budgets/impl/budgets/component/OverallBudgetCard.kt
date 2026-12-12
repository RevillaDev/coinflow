package com.revilla.labs.coinflow.feature.budgets.impl.budgets.component

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.PreviewLightDark
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.revilla.labs.coinflow.core.designsystem.theme.CoinflowTheme
import com.revilla.labs.coinflow.core.model.Budget
import com.revilla.labs.coinflow.core.model.BudgetProgress
import com.revilla.labs.coinflow.core.model.BudgetScope
import com.revilla.labs.coinflow.core.model.Money
import com.revilla.labs.coinflow.core.ui.format.AmountFormatter
import com.revilla.labs.coinflow.feature.budgets.impl.R
import java.time.YearMonth

private val CardShape = RoundedCornerShape(22.dp)

private val AmountFontSize = 26.sp
private val AmountLineHeight = 32.sp

@Composable
internal fun OverallBudgetCard(
    month: YearMonth,
    overall: BudgetProgress?,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val colors = CoinflowTheme.extendedColors.summaryCard
    Column(
        modifier = modifier
            .fillMaxWidth()
            .clip(CardShape)
            .background(colors.container)
            .clickable(role = Role.Button, onClick = onClick)
            .padding(horizontal = 18.dp, vertical = 16.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp),
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Text(
                text = stringResource(R.string.budgets_overall_title, month.monthName()),
                style = MaterialTheme.typography.bodySmall,
                color = colors.secondaryContent,
            )
            if (overall != null) {
                Text(
                    text = stringResource(R.string.budgets_used, overall.usedPercentage),
                    style = MaterialTheme.typography.bodySmall,
                    fontWeight = FontWeight.SemiBold,
                    color = colors.accent,
                )
            }
        }
        if (overall == null) {
            Text(
                text = stringResource(R.string.budgets_no_overall),
                style = MaterialTheme.typography.titleSmall,
                color = colors.content,
            )
            Text(
                text = stringResource(R.string.budgets_no_overall_hint),
                style = MaterialTheme.typography.bodySmall,
                color = colors.secondaryContent,
            )
        } else {
            Row(verticalAlignment = Alignment.Bottom, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                Text(
                    text = AmountFormatter.format(overall.spent),
                    style = MaterialTheme.typography.headlineSmall.copy(fontSize = AmountFontSize, lineHeight = AmountLineHeight),
                    color = colors.content,
                )
                Text(
                    text = stringResource(R.string.budgets_overall_of, AmountFormatter.format(overall.budget.limit)),
                    style = MaterialTheme.typography.bodySmall,
                    color = colors.secondaryContent,
                    modifier = Modifier.padding(bottom = 3.dp),
                )
            }
            BudgetProgressBar(
                progress = overall.share,
                color = colors.accent,
                trackColor = colors.track,
                height = 8.dp,
            )
        }
    }
}

@PreviewLightDark
@Composable
private fun OverallBudgetCardPreview() {
    CoinflowTheme {
        Surface(color = MaterialTheme.colorScheme.background) {
            OverallBudgetCard(
                month = YearMonth.of(2026, 12),
                overall = BudgetProgress(
                    Budget(id = 1, month = YearMonth.of(2026, 12), scope = BudgetScope.Overall, limit = Money(300_000)),
                    Money(218_450),
                ),
                onClick = {},
                modifier = Modifier.padding(16.dp),
            )
        }
    }
}

@PreviewLightDark
@Composable
private fun OverallBudgetCardEmptyPreview() {
    CoinflowTheme {
        Surface(color = MaterialTheme.colorScheme.background) {
            OverallBudgetCard(month = YearMonth.of(2026, 12), overall = null, onClick = {}, modifier = Modifier.padding(16.dp))
        }
    }
}
