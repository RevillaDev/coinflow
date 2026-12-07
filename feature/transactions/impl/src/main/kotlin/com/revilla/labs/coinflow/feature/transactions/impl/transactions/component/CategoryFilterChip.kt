package com.revilla.labs.coinflow.feature.transactions.impl.transactions.component

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.tooling.preview.PreviewLightDark
import androidx.compose.ui.unit.dp
import com.revilla.labs.coinflow.core.designsystem.theme.CoinflowTheme

private val ChipShape = RoundedCornerShape(19.dp)
private val ChipHeight = 38.dp
private const val COLOR_DURATION_MILLIS = 250

@Composable
internal fun CategoryFilterChip(
    label: String,
    selected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val summaryColors = CoinflowTheme.extendedColors.summaryCard
    val colors = MaterialTheme.colorScheme
    val background by animateColorAsState(
        targetValue = if (selected) summaryColors.container else colors.surface,
        animationSpec = tween(COLOR_DURATION_MILLIS),
        label = "filterChipBackground",
    )
    val content by animateColorAsState(
        targetValue = if (selected) summaryColors.accent else colors.onSurfaceVariant,
        animationSpec = tween(COLOR_DURATION_MILLIS),
        label = "filterChipContent",
    )
    Box(
        modifier = modifier
            .height(ChipHeight)
            .clip(ChipShape)
            .background(background)
            .border(1.dp, if (selected) summaryColors.container else colors.outlineVariant, ChipShape)
            .selectable(selected = selected, role = Role.RadioButton, onClick = onClick)
            .padding(horizontal = 16.dp),
        contentAlignment = Alignment.Center,
    ) {
        Text(text = label, style = MaterialTheme.typography.labelLarge, color = content)
    }
}

@PreviewLightDark
@Composable
private fun CategoryFilterChipPreview() {
    CoinflowTheme {
        Surface(color = MaterialTheme.colorScheme.background) {
            CategoryFilterChip(label = "Comida", selected = true, onClick = {}, modifier = Modifier.padding(16.dp))
        }
    }
}
