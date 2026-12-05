package com.revilla.labs.coinflow.core.designsystem.component

import android.graphics.ColorMatrixColorFilter
import android.graphics.Shader
import android.os.Build
import androidx.annotation.RequiresApi
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.RenderEffect
import androidx.compose.ui.graphics.asComposeRenderEffect
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.PreviewLightDark
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.DpOffset
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import com.revilla.labs.coinflow.core.designsystem.icon.CoinflowIcons
import com.revilla.labs.coinflow.core.designsystem.theme.CoinflowTheme
import kotlin.math.cos
import kotlin.math.sin

data class BottomBarItem<T>(
    val value: T,
    val label: String,
    val icon: ImageVector,
)

object LiquidBottomBarDefaults {
    val ContentBottomPadding: Dp = 108.dp
}

private val BarHeight = 68.dp
private val BarOuterPadding = 16.dp
private val BarShape = RoundedCornerShape(26.dp)
private val TabWidth = 52.dp
private val TabHeight = 44.dp
private val TabShape = RoundedCornerShape(16.dp)
private val CenterGap = 84.dp
private val MenuButtonSize = 64.dp
private val MenuIconSize = 28.dp
private val QuickActionSize = 52.dp
private val QuickActionIconSize = 22.dp
private val QuickActionRadius = 110.dp
private val MenuAreaWidth = 300.dp
private val MenuAreaHeight = 230.dp
private val LabelShape = RoundedCornerShape(10.dp)
private val MenuButtonBottomPadding = BarOuterPadding + BarHeight - MenuButtonSize / 2
private val BubbleCenterOffset = (MenuButtonSize - QuickActionSize) / 2

private const val FIRST_ACTION_ANGLE_DEGREES = 225.0
private const val LAST_ACTION_ANGLE_DEGREES = 315.0
private const val SINGLE_ACTION_ANGLE_DEGREES = 270.0
private const val ACTION_STAGGER = 0.12f
private const val MENU_ICON_ROTATION_DEGREES = 135f
private const val COLLAPSED_BUBBLE_SCALE = 0.4f
private const val PRESSED_MENU_BUTTON_SCALE = 0.9f
private const val SCRIM_MAX_ALPHA = 0.5f
private const val MENU_DAMPING_RATIO = 0.6f
private const val GOO_BLUR_RADIUS = 18f
private const val GOO_ALPHA_MULTIPLIER = 40f
private const val GOO_ALPHA_OFFSET = -4500f

@Composable
fun <T, A> LiquidBottomBar(
    tabs: List<BottomBarItem<T>>,
    selectedTab: T?,
    onTabSelected: (T) -> Unit,
    quickActions: List<BottomBarItem<A>>,
    isMenuExpanded: Boolean,
    onMenuToggle: () -> Unit,
    onQuickActionSelected: (A) -> Unit,
    expandMenuLabel: String,
    collapseMenuLabel: String,
    modifier: Modifier = Modifier,
) {
    val menuProgress by animateFloatAsState(
        targetValue = if (isMenuExpanded) 1f else 0f,
        animationSpec = spring(dampingRatio = MENU_DAMPING_RATIO, stiffness = Spring.StiffnessLow),
        label = "liquidMenuProgress",
    )
    val isMenuVisible = isMenuExpanded || menuProgress > 0f

    Box(modifier = modifier.fillMaxSize()) {
        FloatingBar(
            tabs = tabs,
            selectedTab = selectedTab,
            onTabSelected = onTabSelected,
            modifier = Modifier.align(Alignment.BottomCenter),
        )
        if (isMenuVisible) {
            MenuScrim(progress = menuProgress, onDismiss = onMenuToggle)
        }
        Box(
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .navigationBarsPadding()
                .padding(bottom = MenuButtonBottomPadding)
                .width(MenuAreaWidth)
                .height(MenuAreaHeight),
        ) {
            LiquidLayer(
                actionCount = quickActions.size,
                menuProgress = menuProgress,
                isMenuVisible = isMenuVisible,
            )
            if (isMenuVisible) {
                quickActions.forEachIndexed { index, action ->
                    val actionProgress = staggeredProgress(menuProgress, index)
                    QuickActionButton(
                        action = action,
                        progress = actionProgress,
                        offset = bubbleOffset(index, quickActions.size, actionProgress),
                        onClick = { onQuickActionSelected(action.value) },
                    )
                }
            }
            MenuButton(
                isMenuExpanded = isMenuExpanded,
                menuProgress = menuProgress,
                expandMenuLabel = expandMenuLabel,
                collapseMenuLabel = collapseMenuLabel,
                onClick = onMenuToggle,
            )
        }
    }
}

@Composable
private fun <T> FloatingBar(
    tabs: List<BottomBarItem<T>>,
    selectedTab: T?,
    onTabSelected: (T) -> Unit,
    modifier: Modifier = Modifier,
) {
    val leadingTabs = tabs.take((tabs.size + 1) / 2)
    val trailingTabs = tabs.drop(leadingTabs.size)

    Row(
        modifier = modifier
            .navigationBarsPadding()
            .padding(BarOuterPadding)
            .fillMaxWidth()
            .height(BarHeight)
            .shadow(elevation = 12.dp, shape = BarShape)
            .background(MaterialTheme.colorScheme.surface, BarShape)
            .border(width = 1.dp, color = MaterialTheme.colorScheme.outlineVariant, shape = BarShape)
            .selectableGroup(),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        TabGroup(leadingTabs, selectedTab, onTabSelected, Modifier.weight(1f))
        Spacer(modifier = Modifier.width(CenterGap))
        TabGroup(trailingTabs, selectedTab, onTabSelected, Modifier.weight(1f))
    }
}

@Composable
private fun <T> TabGroup(
    tabs: List<BottomBarItem<T>>,
    selectedTab: T?,
    onTabSelected: (T) -> Unit,
    modifier: Modifier = Modifier,
) {
    Row(
        modifier = modifier,
        horizontalArrangement = Arrangement.SpaceEvenly,
        verticalAlignment = Alignment.CenterVertically,
    ) {
        tabs.forEach { tab ->
            BottomBarTab(
                tab = tab,
                isSelected = tab.value == selectedTab,
                onClick = { onTabSelected(tab.value) },
            )
        }
    }
}

@Composable
private fun <T> BottomBarTab(
    tab: BottomBarItem<T>,
    isSelected: Boolean,
    onClick: () -> Unit,
) {
    val gradient = CoinflowTheme.extendedColors.brandGradient
    val selectionProgress by animateFloatAsState(
        targetValue = if (isSelected) 1f else 0f,
        animationSpec = spring(dampingRatio = Spring.DampingRatioMediumBouncy),
        label = "bottomBarTabSelection",
    )

    Box(
        modifier = Modifier
            .width(TabWidth)
            .height(TabHeight)
            .clip(TabShape)
            .selectable(selected = isSelected, role = Role.Tab, onClick = onClick),
        contentAlignment = Alignment.Center,
    ) {
        Box(
            modifier = Modifier
                .matchParentSize()
                .graphicsLayer {
                    scaleX = selectionProgress
                    scaleY = selectionProgress
                    alpha = selectionProgress.coerceIn(0f, 1f)
                }
                .background(Brush.linearGradient(listOf(gradient.start, gradient.end)), TabShape),
        )
        Icon(
            imageVector = tab.icon,
            contentDescription = tab.label,
            tint = if (isSelected) Color.White else MaterialTheme.colorScheme.onSurfaceVariant,
        )
    }
}

@Composable
private fun MenuScrim(progress: Float, onDismiss: () -> Unit) {
    Box(
        modifier = Modifier
            .fillMaxSize()
            .graphicsLayer { alpha = progress.coerceIn(0f, 1f) }
            .background(Color.Black.copy(alpha = SCRIM_MAX_ALPHA))
            .clickable(
                interactionSource = remember { MutableInteractionSource() },
                indication = null,
                onClick = onDismiss,
            )
            .clearAndSetSemantics {},
    )
}

@Composable
private fun BoxScope.LiquidLayer(actionCount: Int, menuProgress: Float, isMenuVisible: Boolean) {
    val gradient = CoinflowTheme.extendedColors.brandGradient
    val brush = Brush.linearGradient(listOf(gradient.start, gradient.end))
    val gooeyEffect = remember { gooeyRenderEffect() }

    Box(
        modifier = Modifier
            .matchParentSize()
            .graphicsLayer { renderEffect = gooeyEffect },
    ) {
        Box(
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .size(MenuButtonSize)
                .graphicsLayer {
                    val pressedScale = 1f - (1f - PRESSED_MENU_BUTTON_SCALE) * menuProgress.coerceIn(0f, 1f)
                    scaleX = pressedScale
                    scaleY = pressedScale
                }
                .background(brush, CircleShape),
        )
        if (isMenuVisible) {
            repeat(actionCount) { index ->
                val actionProgress = staggeredProgress(menuProgress, index)
                val offset = bubbleOffset(index, actionCount, actionProgress)
                Box(
                    modifier = Modifier
                        .align(Alignment.BottomCenter)
                        .offset { IntOffset(offset.x.roundToPx(), offset.y.roundToPx()) }
                        .size(QuickActionSize)
                        .graphicsLayer {
                            val scale = bubbleScale(actionProgress)
                            scaleX = scale
                            scaleY = scale
                        }
                        .background(brush, CircleShape),
                )
            }
        }
    }
}

@Composable
private fun <A> BoxScope.QuickActionButton(
    action: BottomBarItem<A>,
    progress: Float,
    offset: DpOffset,
    onClick: () -> Unit,
) {
    Column(
        modifier = Modifier
            .align(Alignment.BottomCenter)
            .offset { IntOffset(offset.x.roundToPx(), offset.y.roundToPx()) }
            .graphicsLayer { alpha = progress.coerceIn(0f, 1f) }
            .clickable(role = Role.Button, onClick = onClick),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(6.dp),
    ) {
        Text(
            text = action.label,
            style = MaterialTheme.typography.labelMedium,
            fontWeight = FontWeight.SemiBold,
            color = MaterialTheme.colorScheme.inverseOnSurface,
            modifier = Modifier
                .background(MaterialTheme.colorScheme.inverseSurface, LabelShape)
                .padding(horizontal = 10.dp, vertical = 6.dp),
        )
        Box(
            modifier = Modifier
                .size(QuickActionSize)
                .graphicsLayer {
                    val scale = bubbleScale(progress)
                    scaleX = scale
                    scaleY = scale
                },
            contentAlignment = Alignment.Center,
        ) {
            Icon(
                imageVector = action.icon,
                contentDescription = null,
                tint = Color.White,
                modifier = Modifier.size(QuickActionIconSize),
            )
        }
    }
}

@Composable
private fun BoxScope.MenuButton(
    isMenuExpanded: Boolean,
    menuProgress: Float,
    expandMenuLabel: String,
    collapseMenuLabel: String,
    onClick: () -> Unit,
) {
    Box(
        modifier = Modifier
            .align(Alignment.BottomCenter)
            .size(MenuButtonSize)
            .clip(CircleShape)
            .clickable(role = Role.Button, onClick = onClick),
        contentAlignment = Alignment.Center,
    ) {
        Icon(
            imageVector = CoinflowIcons.Plus,
            contentDescription = if (isMenuExpanded) collapseMenuLabel else expandMenuLabel,
            tint = Color.White,
            modifier = Modifier
                .size(MenuIconSize)
                .graphicsLayer { rotationZ = MENU_ICON_ROTATION_DEGREES * menuProgress },
        )
    }
}

private fun staggeredProgress(menuProgress: Float, index: Int): Float {
    val start = index * ACTION_STAGGER
    return ((menuProgress - start) / (1f - start)).coerceAtLeast(0f)
}

private fun bubbleScale(progress: Float): Float =
    COLLAPSED_BUBBLE_SCALE + (1f - COLLAPSED_BUBBLE_SCALE) * progress

private fun bubbleOffset(index: Int, count: Int, progress: Float): DpOffset {
    val angleDegrees = if (count == 1) {
        SINGLE_ACTION_ANGLE_DEGREES
    } else {
        FIRST_ACTION_ANGLE_DEGREES + (LAST_ACTION_ANGLE_DEGREES - FIRST_ACTION_ANGLE_DEGREES) * index / (count - 1)
    }
    val angleRadians = Math.toRadians(angleDegrees)
    return DpOffset(
        x = QuickActionRadius * (cos(angleRadians) * progress).toFloat(),
        y = QuickActionRadius * (sin(angleRadians) * progress).toFloat() - BubbleCenterOffset,
    )
}

private fun gooeyRenderEffect(): RenderEffect? =
    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) createGooeyRenderEffect() else null

@RequiresApi(Build.VERSION_CODES.S)
private fun createGooeyRenderEffect(): RenderEffect {
    val blur = android.graphics.RenderEffect.createBlurEffect(GOO_BLUR_RADIUS, GOO_BLUR_RADIUS, Shader.TileMode.DECAL)
    val alphaThreshold = android.graphics.RenderEffect.createColorFilterEffect(
        ColorMatrixColorFilter(
            floatArrayOf(
                1f, 0f, 0f, 0f, 0f,
                0f, 1f, 0f, 0f, 0f,
                0f, 0f, 1f, 0f, 0f,
                0f, 0f, 0f, GOO_ALPHA_MULTIPLIER, GOO_ALPHA_OFFSET,
            ),
        ),
    )
    return android.graphics.RenderEffect.createChainEffect(alphaThreshold, blur).asComposeRenderEffect()
}

@PreviewLightDark
@Composable
private fun LiquidBottomBarCollapsedPreview() {
    LiquidBottomBarPreviewContent(isMenuExpanded = false)
}

@PreviewLightDark
@Composable
private fun LiquidBottomBarExpandedPreview() {
    LiquidBottomBarPreviewContent(isMenuExpanded = true)
}

@Composable
private fun LiquidBottomBarPreviewContent(isMenuExpanded: Boolean) {
    CoinflowTheme {
        Box(
            modifier = Modifier
                .width(400.dp)
                .height(520.dp)
                .background(MaterialTheme.colorScheme.background),
        ) {
            LiquidBottomBar(
                tabs = listOf(
                    BottomBarItem(value = 0, label = "Inicio", icon = CoinflowIcons.Home),
                    BottomBarItem(value = 1, label = "Movimientos", icon = CoinflowIcons.Transactions),
                    BottomBarItem(value = 2, label = "Estadísticas", icon = CoinflowIcons.Statistics),
                    BottomBarItem(value = 3, label = "Presupuestos", icon = CoinflowIcons.Budgets),
                ),
                selectedTab = 0,
                onTabSelected = {},
                quickActions = listOf(
                    BottomBarItem(value = 0, label = "Nuevo gasto", icon = CoinflowIcons.NewExpense),
                    BottomBarItem(value = 1, label = "Presupuesto", icon = CoinflowIcons.NewBudget),
                ),
                isMenuExpanded = isMenuExpanded,
                onMenuToggle = {},
                onQuickActionSelected = {},
                expandMenuLabel = "Abrir acciones rápidas",
                collapseMenuLabel = "Cerrar acciones rápidas",
            )
        }
    }
}
