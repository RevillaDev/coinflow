package com.revilla.labs.coinflow.core.designsystem.component

import androidx.compose.ui.graphics.vector.ImageVector

data class BottomBarItem<T>(
    val value: T,
    val label: String,
    val icon: ImageVector,
)
