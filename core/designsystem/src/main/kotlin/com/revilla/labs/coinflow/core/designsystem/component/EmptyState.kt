package com.revilla.labs.coinflow.core.designsystem.component

import androidx.compose.foundation.layout.Box
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier

@Composable
fun EmptyState(
    message: String,
    hint: String,
    modifier: Modifier = Modifier,
) {
    Box(modifier = modifier)
}
