package com.revilla.labs.coinflow.feature.home.impl.home.component

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.PreviewLightDark
import androidx.compose.ui.unit.dp
import com.revilla.labs.coinflow.core.designsystem.theme.CoinflowTheme

private val CellHeight = 48.dp
private val CellShape = RoundedCornerShape(12.dp)
private const val DISABLED_ALPHA = 0.38f

@Composable
internal fun MonthCell(
    label: String,
    isSelected: Boolean,
    isEnabled: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val colors = MaterialTheme.colorScheme
    val textColor = when {
        !isEnabled -> colors.onSurface.copy(alpha = DISABLED_ALPHA)
        isSelected -> colors.onPrimary
        else -> colors.onSurface
    }
    Box(
        modifier = modifier
            .height(CellHeight)
            .clip(CellShape)
            .background(if (isSelected) colors.primary else Color.Transparent)
            .selectable(selected = isSelected, enabled = isEnabled, role = Role.RadioButton, onClick = onClick),
        contentAlignment = Alignment.Center,
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.labelLarge,
            fontWeight = if (isSelected) FontWeight.SemiBold else FontWeight.Normal,
            color = textColor,
        )
    }
}

@PreviewLightDark
@Composable
private fun MonthCellPreview() {
    CoinflowTheme {
        Surface(color = MaterialTheme.colorScheme.surface) {
            MonthCell(
                label = "Dic",
                isSelected = true,
                isEnabled = true,
                onClick = {},
                modifier = Modifier
                    .padding(16.dp)
                    .width(80.dp),
            )
        }
    }
}
