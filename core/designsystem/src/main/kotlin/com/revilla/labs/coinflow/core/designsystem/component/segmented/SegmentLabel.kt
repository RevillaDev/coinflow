package com.revilla.labs.coinflow.core.designsystem.component.segmented

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.selection.selectable
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.PreviewLightDark
import androidx.compose.ui.unit.dp
import com.revilla.labs.coinflow.core.designsystem.theme.CoinflowTheme

private const val LABEL_COLOR_DURATION_MILLIS = 250

@Composable
internal fun SegmentLabel(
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
            .height(SegmentedControlDimensions.SegmentHeight)
            .clip(SegmentedControlDimensions.IndicatorShape)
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
private fun SegmentLabelPreview() {
    CoinflowTheme {
        Surface(color = MaterialTheme.colorScheme.surfaceVariant) {
            SegmentLabel(
                label = "Tarjeta",
                isSelected = true,
                onClick = {},
                modifier = Modifier
                    .padding(16.dp)
                    .width(120.dp),
            )
        }
    }
}
