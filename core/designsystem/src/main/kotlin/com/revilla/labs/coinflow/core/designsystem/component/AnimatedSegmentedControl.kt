package com.revilla.labs.coinflow.core.designsystem.component

import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier

data class SegmentedOption<T>(
    val value: T,
    val label: String,
)

@Composable
fun <T> AnimatedSegmentedControl(
    options: List<SegmentedOption<T>>,
    selected: T,
    onSelected: (T) -> Unit,
    modifier: Modifier = Modifier,
) {
}
