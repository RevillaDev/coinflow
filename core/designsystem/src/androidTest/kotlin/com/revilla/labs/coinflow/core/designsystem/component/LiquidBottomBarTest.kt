package com.revilla.labs.coinflow.core.designsystem.component

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.assertIsNotSelected
import androidx.compose.ui.test.assertIsSelected
import androidx.compose.ui.test.getUnclippedBoundsInRoot
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.unit.DpOffset
import androidx.compose.ui.unit.dp
import com.revilla.labs.coinflow.core.designsystem.theme.CoinflowTheme
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test

class LiquidBottomBarTest {

    @get:Rule
    val composeRule = createComposeRule()

    private val emptyIcon = ImageVector.Builder(
        name = "Empty",
        defaultWidth = 24.dp,
        defaultHeight = 24.dp,
        viewportWidth = 24f,
        viewportHeight = 24f,
    ).build()

    private val tabs = listOf(
        BottomBarItem(value = "home", label = "Inicio", icon = emptyIcon),
        BottomBarItem(value = "transactions", label = "Movimientos", icon = emptyIcon),
        BottomBarItem(value = "statistics", label = "Estadísticas", icon = emptyIcon),
        BottomBarItem(value = "budgets", label = "Presupuestos", icon = emptyIcon),
    )

    private val quickActions = listOf(
        BottomBarItem(value = "new_expense", label = "Nuevo gasto", icon = emptyIcon),
        BottomBarItem(value = "new_budget", label = "Presupuesto", icon = emptyIcon),
    )

    @Test
    fun everyTabIsShownWithItsLabel() {
        showBar()

        tabs.forEach { tab -> composeRule.onNodeWithContentDescription(tab.label).assertIsDisplayed() }
    }

    @Test
    fun onlyTheSelectedTabIsMarkedAsSelected() {
        showBar(selectedTab = "statistics")

        composeRule.onNodeWithContentDescription("Estadísticas").assertIsSelected()
        composeRule.onNodeWithContentDescription("Inicio").assertIsNotSelected()
        composeRule.onNodeWithContentDescription("Movimientos").assertIsNotSelected()
        composeRule.onNodeWithContentDescription("Presupuestos").assertIsNotSelected()
    }

    @Test
    fun noTabIsSelectedWhenTheCurrentScreenIsNotATab() {
        showBar(selectedTab = null)

        tabs.forEach { tab -> composeRule.onNodeWithContentDescription(tab.label).assertIsNotSelected() }
    }

    @Test
    fun clickingATabReportsIt() {
        var reportedTab: String? = null
        showBar(onTabSelected = { tab -> reportedTab = tab })

        composeRule.onNodeWithContentDescription("Presupuestos").performClick()

        assertEquals("budgets", reportedTab)
    }

    @Test
    fun theMenuButtonOffersToOpenTheMenuWhileCollapsed() {
        showBar(isMenuExpanded = false)

        composeRule.onNodeWithContentDescription(EXPAND_LABEL).assertIsDisplayed()
    }

    @Test
    fun quickActionsAreHiddenWhileTheMenuIsCollapsed() {
        showBar(isMenuExpanded = false)

        quickActions.forEach { action -> composeRule.onNodeWithText(action.label).assertDoesNotExist() }
    }

    @Test
    fun clickingTheMenuButtonReportsTheToggle() {
        var toggles = 0
        showBar(onMenuToggle = { toggles++ })

        composeRule.onNodeWithContentDescription(EXPAND_LABEL).performClick()

        assertEquals(1, toggles)
    }

    @Test
    fun quickActionsAreShownWhileTheMenuIsExpanded() {
        showBar(isMenuExpanded = true)

        quickActions.forEach { action -> composeRule.onNodeWithText(action.label).assertIsDisplayed() }
    }

    @Test
    fun theMenuButtonOffersToCloseTheMenuWhileExpanded() {
        showBar(isMenuExpanded = true)

        composeRule.onNodeWithContentDescription(COLLAPSE_LABEL).assertIsDisplayed()
    }

    @Test
    fun clickingAQuickActionReportsIt() {
        var reportedAction: String? = null
        showBar(isMenuExpanded = true, onQuickActionSelected = { action -> reportedAction = action })

        composeRule.onNodeWithText("Nuevo gasto").performClick()

        assertEquals("new_expense", reportedAction)
    }

    @Test
    fun quickActionsSettleInTheDesignSlots() {
        showBar(isMenuExpanded = true)

        val menuButton = composeRule.onNodeWithContentDescription(COLLAPSE_LABEL).getUnclippedBoundsInRoot()
        val menuCenterX = (menuButton.left + menuButton.right) / 2
        val menuCenterY = (menuButton.top + menuButton.bottom) / 2

        listOf("Nuevo gasto" to DpOffset((-104).dp, (-62).dp), "Presupuesto" to DpOffset(104.dp, (-62).dp))
            .forEach { (label, slot) ->
                val action = composeRule.onNodeWithText(label).getUnclippedBoundsInRoot()
                val bubbleCenterX = (action.left + action.right) / 2
                val bubbleCenterY = action.bottom - QUICK_ACTION_SIZE / 2

                assertEquals(slot.x.value, (bubbleCenterX - menuCenterX).value, TOLERANCE_DP)
                assertEquals(slot.y.value, (bubbleCenterY - menuCenterY).value, TOLERANCE_DP)
            }
    }

    @Test
    fun closingTheMenuAnimatesTheQuickActionsAway() {
        var isMenuExpanded by mutableStateOf(true)
        composeRule.setContent {
            CoinflowTheme {
                LiquidBottomBar(
                    tabs = tabs,
                    selectedTab = "home",
                    onTabSelected = {},
                    quickActions = quickActions,
                    isMenuExpanded = isMenuExpanded,
                    onMenuToggle = {},
                    onQuickActionSelected = {},
                    expandMenuLabel = EXPAND_LABEL,
                    collapseMenuLabel = COLLAPSE_LABEL,
                )
            }
        }

        composeRule.mainClock.autoAdvance = false
        isMenuExpanded = false
        composeRule.mainClock.advanceTimeBy(SHORT_WAIT_MILLIS)

        composeRule.onNodeWithText("Nuevo gasto").assertExists()
    }

    private fun showBar(
        selectedTab: String? = "home",
        isMenuExpanded: Boolean = false,
        onTabSelected: (String) -> Unit = {},
        onMenuToggle: () -> Unit = {},
        onQuickActionSelected: (String) -> Unit = {},
    ) {
        composeRule.setContent {
            CoinflowTheme {
                LiquidBottomBar(
                    tabs = tabs,
                    selectedTab = selectedTab,
                    onTabSelected = onTabSelected,
                    quickActions = quickActions,
                    isMenuExpanded = isMenuExpanded,
                    onMenuToggle = onMenuToggle,
                    onQuickActionSelected = onQuickActionSelected,
                    expandMenuLabel = EXPAND_LABEL,
                    collapseMenuLabel = COLLAPSE_LABEL,
                )
            }
        }
    }

    private companion object {
        const val EXPAND_LABEL = "Abrir acciones rápidas"
        const val COLLAPSE_LABEL = "Cerrar acciones rápidas"
        const val SHORT_WAIT_MILLIS = 100L
        const val TOLERANCE_DP = 1f
        val QUICK_ACTION_SIZE = 52.dp
    }
}
