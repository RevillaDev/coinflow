package com.revilla.labs.coinflow.core.designsystem.component.liquid

import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.tween
import androidx.compose.animation.core.updateTransition
import androidx.compose.runtime.Composable
import androidx.compose.runtime.Immutable

@Immutable
internal data class LiquidMenuMotion(
    val isVisible: Boolean,
    val scrimProgress: Float,
    val menuButtonProgress: Float,
    val actionProgress: List<Float>,
    val actionContentAlpha: List<Float>,
)

@Composable
internal fun liquidMenuMotion(isMenuExpanded: Boolean, actionCount: Int): LiquidMenuMotion {
    val transition = updateTransition(targetState = isMenuExpanded, label = "liquidMenu")
    val scrim = transition.animateFloat(
        transitionSpec = { tween(LiquidMotion.SCRIM_FADE_MILLIS, easing = LiquidMotion.CssEase) },
        label = "liquidMenuScrim",
    ) { expanded -> if (expanded) 1f else 0f }
    val menuButton = transition.animateFloat(
        transitionSpec = { tween(LiquidMotion.MENU_BUTTON_MILLIS, easing = LiquidMotion.LiquidEasing) },
        label = "liquidMenuButton",
    ) { expanded -> if (expanded) 1f else 0f }
    val actions = List(actionCount) { index ->
        transition.animateFloat(
            transitionSpec = {
                tween(
                    durationMillis = LiquidMotion.BUBBLE_MOVE_MILLIS,
                    delayMillis = LiquidMotion.actionDelayMillis(index, actionCount, isOpening = targetState),
                    easing = LiquidMotion.LiquidEasing,
                )
            },
            label = "liquidMenuAction$index",
        ) { expanded -> if (expanded) 1f else 0f }
    }
    val contents = List(actionCount) { index ->
        transition.animateFloat(
            transitionSpec = {
                tween(
                    durationMillis = LiquidMotion.CONTENT_FADE_MILLIS,
                    delayMillis = LiquidMotion.contentFadeDelayMillis(index, actionCount, isOpening = targetState),
                    easing = LiquidMotion.CssEase,
                )
            },
            label = "liquidMenuActionContent$index",
        ) { expanded -> if (expanded) 1f else 0f }
    }
    return LiquidMenuMotion(
        isVisible = transition.currentState || transition.targetState,
        scrimProgress = scrim.value,
        menuButtonProgress = menuButton.value,
        actionProgress = actions.map { action -> action.value },
        actionContentAlpha = contents.map { content -> content.value.coerceIn(0f, 1f) },
    )
}
