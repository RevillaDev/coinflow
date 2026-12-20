package com.revilla.labs.coinflow.feature.recurring.impl.form.component

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.selection.selectable
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.PreviewLightDark
import androidx.compose.ui.unit.dp
import com.revilla.labs.coinflow.core.designsystem.theme.CoinflowTheme
import com.revilla.labs.coinflow.core.model.Category
import com.revilla.labs.coinflow.core.ui.presentation.colorsFor
import com.revilla.labs.coinflow.core.ui.presentation.icon
import com.revilla.labs.coinflow.core.ui.presentation.labelRes

@Composable
internal fun RecurringCategoryPill(
    category: Category,
    selected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val categoryColors = CoinflowTheme.extendedColors.categories.colorsFor(category)
    val borderColor = if (selected) MaterialTheme.colorScheme.primary else Color.Transparent
    Row(
        modifier = modifier
            .height(RecurringExpenseFormDimensions.PillHeight)
            .clip(RecurringExpenseFormDimensions.PillShape)
            .background(MaterialTheme.colorScheme.surface)
            .border(
                width = RecurringExpenseFormDimensions.PillBorderWidth,
                color = borderColor,
                shape = RecurringExpenseFormDimensions.PillShape,
            )
            .selectable(selected = selected, role = Role.RadioButton, onClick = onClick)
            .padding(
                start = RecurringExpenseFormDimensions.PillStartPadding,
                end = RecurringExpenseFormDimensions.PillEndPadding,
            ),
        horizontalArrangement = Arrangement.spacedBy(RecurringExpenseFormDimensions.PillSpacing),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Box(
            modifier = Modifier
                .size(RecurringExpenseFormDimensions.PillTileSize)
                .clip(RecurringExpenseFormDimensions.PillTileShape)
                .background(categoryColors.container),
            contentAlignment = Alignment.Center,
        ) {
            Icon(
                imageVector = category.icon,
                contentDescription = null,
                tint = categoryColors.content,
                modifier = Modifier.size(RecurringExpenseFormDimensions.PillTileIconSize),
            )
        }
        Text(
            text = stringResource(category.labelRes),
            style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.SemiBold),
            color = MaterialTheme.colorScheme.onSurface,
        )
    }
}

@PreviewLightDark
@Composable
private fun RecurringCategoryPillPreview() {
    CoinflowTheme {
        Surface(color = MaterialTheme.colorScheme.background) {
            Row(modifier = Modifier.padding(16.dp), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                RecurringCategoryPill(category = Category.LEISURE, selected = true, onClick = {})
                RecurringCategoryPill(category = Category.FOOD, selected = false, onClick = {})
            }
        }
    }
}
