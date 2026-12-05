package com.revilla.labs.coinflow.core.designsystem.component

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.PreviewLightDark
import androidx.compose.ui.unit.dp
import com.revilla.labs.coinflow.core.designsystem.theme.CoinflowTheme

private val CardShape = RoundedCornerShape(24.dp)
private val ProgressShape = RoundedCornerShape(8.dp)
private val ProgressHeight = 8.dp
private const val PROGRESS_ANIMATION_MILLIS = 600

@Composable
fun SummaryCard(
    title: String,
    amount: String,
    budgetDescription: String,
    progress: Float,
    remaining: String,
    daysLeft: String,
    modifier: Modifier = Modifier,
) {
    val colors = CoinflowTheme.extendedColors.summaryCard
    val displayedProgress by animateFloatAsState(
        targetValue = progress.coerceIn(0f, 1f),
        animationSpec = tween(durationMillis = PROGRESS_ANIMATION_MILLIS),
        label = "summaryCardProgress",
    )

    Column(
        modifier = modifier
            .fillMaxWidth()
            .clip(CardShape)
            .background(colors.container)
            .padding(20.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        Text(text = title, style = MaterialTheme.typography.bodyMedium, color = colors.secondaryContent)
        Text(text = amount, style = MaterialTheme.typography.displaySmall, color = colors.content)
        Text(text = budgetDescription, style = MaterialTheme.typography.bodyMedium, color = colors.secondaryContent)
        LinearProgressIndicator(
            progress = { displayedProgress },
            modifier = Modifier
                .fillMaxWidth()
                .height(ProgressHeight)
                .clip(ProgressShape),
            color = colors.accent,
            trackColor = colors.track,
            strokeCap = StrokeCap.Round,
            gapSize = 0.dp,
            drawStopIndicator = {},
        )
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
        ) {
            Text(
                text = remaining,
                style = MaterialTheme.typography.bodyMedium,
                fontWeight = FontWeight.SemiBold,
                color = colors.accent,
            )
            Text(text = daysLeft, style = MaterialTheme.typography.bodyMedium, color = colors.secondaryContent)
        }
    }
}

@PreviewLightDark
@Composable
private fun SummaryCardPreview() {
    CoinflowTheme {
        Surface(color = MaterialTheme.colorScheme.background) {
            SummaryCard(
                title = "Gastado este mes",
                amount = "S/ 2,184.50",
                budgetDescription = "de S/ 3,000.00 presupuestados",
                progress = 0.73f,
                remaining = "Te quedan S/ 815.50",
                daysLeft = "Quedan 8 días",
                modifier = Modifier.padding(16.dp),
            )
        }
    }
}
