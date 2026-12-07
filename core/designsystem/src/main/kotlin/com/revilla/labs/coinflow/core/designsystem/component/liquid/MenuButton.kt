package com.revilla.labs.coinflow.core.designsystem.component.liquid

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.tooling.preview.PreviewLightDark
import androidx.compose.ui.unit.dp
import com.revilla.labs.coinflow.core.designsystem.icon.CoinflowIcons
import com.revilla.labs.coinflow.core.designsystem.theme.CoinflowTheme

@Composable
internal fun BoxScope.MenuButton(
    isMenuExpanded: Boolean,
    menuProgress: Float,
    expandMenuLabel: String,
    collapseMenuLabel: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Box(
        modifier = modifier
            .align(Alignment.BottomCenter)
            .size(LiquidBottomBarDimensions.MenuButtonSize)
            .clip(CircleShape)
            .clickable(role = Role.Button, onClick = onClick),
        contentAlignment = Alignment.Center,
    ) {
        Icon(
            imageVector = CoinflowIcons.Plus,
            contentDescription = if (isMenuExpanded) collapseMenuLabel else expandMenuLabel,
            tint = Color.White,
            modifier = Modifier
                .size(LiquidBottomBarDimensions.MenuIconSize)
                .graphicsLayer { rotationZ = LiquidMotion.MENU_ICON_ROTATION_DEGREES * menuProgress },
        )
    }
}

@PreviewLightDark
@Composable
private fun MenuButtonPreview() {
    CoinflowTheme {
        val gradient = CoinflowTheme.extendedColors.brandGradient
        Box(
            modifier = Modifier
                .size(96.dp)
                .background(MaterialTheme.colorScheme.background),
        ) {
            Box(
                modifier = Modifier
                    .align(Alignment.BottomCenter)
                    .size(LiquidBottomBarDimensions.MenuButtonSize)
                    .background(Brush.linearGradient(listOf(gradient.start, gradient.end)), CircleShape),
            )
            MenuButton(
                isMenuExpanded = false,
                menuProgress = 0f,
                expandMenuLabel = "Abrir accesos rápidos",
                collapseMenuLabel = "Cerrar accesos rápidos",
                onClick = {},
            )
        }
    }
}
