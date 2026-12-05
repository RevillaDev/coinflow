package com.revilla.labs.coinflow.core.designsystem.component

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.PreviewLightDark
import androidx.compose.ui.unit.dp
import com.revilla.labs.coinflow.core.designsystem.theme.CoinflowTheme

data class SegmentedOption<T>(
    val value: T,
    val label: String,
)

private val TrackShape = RoundedCornerShape(14.dp)
private val IndicatorShape = RoundedCornerShape(11.dp)
private val TrackPadding = 4.dp
private val SegmentHeight = 48.dp
private const val LABEL_COLOR_DURATION_MILLIS = 250

@Composable
fun <T> AnimatedSegmentedControl(
    options: List<SegmentedOption<T>>,
    selected: T,
    onSelected: (T) -> Unit,
    modifier: Modifier = Modifier,
) {
    val selectedIndex = options.indexOfFirst { option -> option.value == selected }.coerceAtLeast(0)

    BoxWithConstraints(
        modifier = modifier
            .fillMaxWidth()
            .clip(TrackShape)
            .background(MaterialTheme.colorScheme.surfaceVariant)
            .padding(TrackPadding),
    ) {
        val segmentWidth = maxWidth / options.size
        val indicatorOffset by animateDpAsState(
            targetValue = segmentWidth * selectedIndex,
            animationSpec = spring(
                dampingRatio = Spring.DampingRatioMediumBouncy,
                stiffness = Spring.StiffnessMediumLow,
            ),
            label = "segmentIndicatorOffset",
        )

        Box(
            modifier = Modifier
                .offset(x = indicatorOffset)
                .width(segmentWidth)
                .height(SegmentHeight)
                .shadow(elevation = 1.dp, shape = IndicatorShape)
                .background(MaterialTheme.colorScheme.surface, IndicatorShape),
        )

        Row(modifier = Modifier.fillMaxWidth().selectableGroup()) {
            options.forEachIndexed { index, option ->
                SegmentLabel(
                    label = option.label,
                    isSelected = index == selectedIndex,
                    onClick = { onSelected(option.value) },
                    modifier = Modifier.weight(1f),
                )
            }
        }
    }
}

@Composable
private fun SegmentLabel(
    label: String,
    isSelected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val labelColor by animateColorAsState(
        targetValue = if (isSelected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant,
        animationSpec = tween(durationMillis = LABEL_COLOR_DURATION_MILLIS),
        label = "segmentLabelColor",
    )
    Box(
        modifier = modifier
            .height(SegmentHeight)
            .clip(IndicatorShape)
            .selectable(selected = isSelected, role = Role.Tab, onClick = onClick),
        contentAlignment = Alignment.Center,
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.labelLarge,
            fontWeight = FontWeight.SemiBold,
            color = labelColor,
        )
    }
}

@PreviewLightDark
@Composable
private fun AnimatedSegmentedControlPreview() {
    CoinflowTheme {
        Surface(color = MaterialTheme.colorScheme.background) {
            AnimatedSegmentedControl(
                options = listOf(
                    SegmentedOption(value = 0, label = "Efectivo"),
                    SegmentedOption(value = 1, label = "Tarjeta"),
                    SegmentedOption(value = 2, label = "Yape / Plin"),
                ),
                selected = 2,
                onSelected = {},
                modifier = Modifier.padding(16.dp),
            )
        }
    }
}
