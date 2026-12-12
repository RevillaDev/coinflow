package com.revilla.labs.coinflow.feature.statistics.impl.statistics.component

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.tooling.preview.PreviewLightDark
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.revilla.labs.coinflow.core.designsystem.theme.CoinflowTheme
import com.revilla.labs.coinflow.core.model.Category
import com.revilla.labs.coinflow.core.model.CategoryShare
import com.revilla.labs.coinflow.core.model.Money
import com.revilla.labs.coinflow.core.ui.presentation.colorsFor
import com.revilla.labs.coinflow.feature.statistics.impl.R

private val DonutSize = 140.dp
private val RingWidth = 20.dp
private val TotalFontSize = 17.sp
private val TotalLineHeight = 22.sp
private const val START_ANGLE_DEGREES = -90f
private const val FULL_CIRCLE_DEGREES = 360f
private const val GAP_DEGREES = 1.5f

@Composable
internal fun DonutChart(
    shares: List<CategoryShare>,
    total: Money,
    description: String,
    modifier: Modifier = Modifier,
) {
    val palette = CoinflowTheme.extendedColors.categories
    val trackColor = MaterialTheme.colorScheme.surfaceVariant
    val colors = shares.map { share -> palette.colorsFor(share.category).chart }
    Box(
        modifier = modifier
            .size(DonutSize)
            .semantics { contentDescription = description },
        contentAlignment = Alignment.Center,
    ) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            val ringWidth = RingWidth.toPx()
            val arcSize = Size(size.width - ringWidth, size.height - ringWidth)
            val topLeft = Offset(ringWidth / 2, ringWidth / 2)
            val stroke = Stroke(width = ringWidth)
            if (total.minorUnits <= 0L) {
                drawArc(trackColor, 0f, FULL_CIRCLE_DEGREES, useCenter = false, topLeft = topLeft, size = arcSize, style = stroke)
                return@Canvas
            }
            var startAngle = START_ANGLE_DEGREES
            shares.forEachIndexed { index, share ->
                val sweep = FULL_CIRCLE_DEGREES * share.amount.minorUnits / total.minorUnits
                val gap = if (shares.size > 1) GAP_DEGREES else 0f
                drawArc(
                    color = colors[index],
                    startAngle = startAngle,
                    sweepAngle = (sweep - gap).coerceAtLeast(0f),
                    useCenter = false,
                    topLeft = topLeft,
                    size = arcSize,
                    style = stroke,
                )
                startAngle += sweep
            }
        }
        Column(horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(2.dp)) {
            Text(
                text = stringResource(R.string.statistics_total),
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
            Text(
                text = stringResource(R.string.statistics_whole_amount, total.wholeSoles()),
                style = MaterialTheme.typography.headlineSmall.copy(fontSize = TotalFontSize, lineHeight = TotalLineHeight),
                color = MaterialTheme.colorScheme.onSurface,
            )
        }
    }
}

@PreviewLightDark
@Composable
private fun DonutChartPreview() {
    CoinflowTheme {
        Surface(color = MaterialTheme.colorScheme.surface) {
            DonutChart(
                shares = listOf(
                    CategoryShare(Category.FOOD, Money(74_273), 34),
                    CategoryShare(Category.TRANSPORT, Money(41_506), 19),
                    CategoryShare(Category.UTILITIES, Money(39_321), 18),
                    CategoryShare(Category.SHOPPING, Money(32_768), 15),
                    CategoryShare(Category.HEALTH, Money(17_476), 8),
                    CategoryShare(Category.LEISURE, Money(13_106), 6),
                ),
                total = Money(218_450),
                description = "",
                modifier = Modifier.padding(16.dp),
            )
        }
    }
}
