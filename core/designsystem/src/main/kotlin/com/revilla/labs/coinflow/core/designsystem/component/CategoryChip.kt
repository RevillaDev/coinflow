package com.revilla.labs.coinflow.core.designsystem.component

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.PreviewLightDark
import androidx.compose.ui.unit.dp
import com.revilla.labs.coinflow.core.designsystem.icon.CoinflowIcons
import com.revilla.labs.coinflow.core.designsystem.theme.CategoryColors
import com.revilla.labs.coinflow.core.designsystem.theme.CoinflowTheme

private val ChipShape = RoundedCornerShape(16.dp)
private val IconShape = RoundedCornerShape(11.dp)
private val IconContainerSize = 36.dp
private val IconSize = 20.dp
private val SelectedBorderWidth = 2.dp
private const val SELECTED_SCALE = 1.03f
private const val BORDER_COLOR_DURATION_MILLIS = 220

@Composable
fun CategoryChip(
    label: String,
    icon: ImageVector,
    colors: CategoryColors,
    selected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val scale by animateFloatAsState(
        targetValue = if (selected) SELECTED_SCALE else 1f,
        animationSpec = spring(dampingRatio = Spring.DampingRatioMediumBouncy),
        label = "categoryChipScale",
    )
    val borderColor by animateColorAsState(
        targetValue = if (selected) MaterialTheme.colorScheme.primary else Color.Transparent,
        animationSpec = tween(durationMillis = BORDER_COLOR_DURATION_MILLIS),
        label = "categoryChipBorder",
    )

    Column(
        modifier = modifier
            .graphicsLayer {
                scaleX = scale
                scaleY = scale
            }
            .clip(ChipShape)
            .background(MaterialTheme.colorScheme.surface)
            .border(width = SelectedBorderWidth, color = borderColor, shape = ChipShape)
            .selectable(selected = selected, role = Role.RadioButton, onClick = onClick)
            .padding(vertical = 14.dp, horizontal = 8.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        Box(
            modifier = Modifier
                .size(IconContainerSize)
                .clip(IconShape)
                .background(colors.container),
            contentAlignment = Alignment.Center,
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = colors.content,
                modifier = Modifier.size(IconSize),
            )
        }
        Text(
            text = label,
            style = MaterialTheme.typography.labelMedium,
            fontWeight = FontWeight.SemiBold,
            color = MaterialTheme.colorScheme.onSurface,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
        )
    }
}

@PreviewLightDark
@Composable
private fun CategoryChipPreview() {
    CoinflowTheme {
        Surface(color = MaterialTheme.colorScheme.background) {
            val categories = CoinflowTheme.extendedColors.categories
            Row(
                modifier = Modifier.padding(16.dp),
                horizontalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                CategoryChip(
                    label = "Comida",
                    icon = CoinflowIcons.Food,
                    colors = categories.food,
                    selected = true,
                    onClick = {},
                    modifier = Modifier.width(104.dp),
                )
                CategoryChip(
                    label = "Transporte",
                    icon = CoinflowIcons.Transport,
                    colors = categories.transport,
                    selected = false,
                    onClick = {},
                    modifier = Modifier.width(104.dp),
                )
                CategoryChip(
                    label = "Servicios",
                    icon = CoinflowIcons.Utilities,
                    colors = categories.utilities,
                    selected = false,
                    onClick = {},
                    modifier = Modifier.width(104.dp),
                )
            }
        }
    }
}
