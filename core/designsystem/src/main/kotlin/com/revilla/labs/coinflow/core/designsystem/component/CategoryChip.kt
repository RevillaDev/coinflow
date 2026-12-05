package com.revilla.labs.coinflow.core.designsystem.component

import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import com.revilla.labs.coinflow.core.designsystem.theme.CategoryColors

@Composable
fun CategoryChip(
    label: String,
    icon: ImageVector,
    colors: CategoryColors,
    selected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
}
