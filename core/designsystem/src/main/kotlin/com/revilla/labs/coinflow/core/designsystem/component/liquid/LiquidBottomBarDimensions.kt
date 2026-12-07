package com.revilla.labs.coinflow.core.designsystem.component.liquid

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.ui.unit.dp

internal object LiquidBottomBarDimensions {
    val BarHeight = 68.dp
    val BarOuterPadding = 16.dp
    val BarShape = RoundedCornerShape(26.dp)
    val TabWidth = 52.dp
    val TabHeight = 44.dp
    val TabShape = RoundedCornerShape(16.dp)
    val CenterGap = 84.dp
    val MenuButtonSize = 64.dp
    val MenuIconSize = 28.dp
    val QuickActionSize = 52.dp
    val QuickActionIconSize = 22.dp
    val QuickActionRadius = 110.dp
    val MenuAreaWidth = 300.dp
    val MenuAreaHeight = 230.dp
    val LabelShape = RoundedCornerShape(10.dp)
    val MenuButtonBottomPadding = BarOuterPadding + BarHeight - MenuButtonSize / 2
    val BubbleCenterOffset = (MenuButtonSize - QuickActionSize) / 2
}
