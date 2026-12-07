package com.revilla.labs.coinflow.core.designsystem.component.liquid

import com.revilla.labs.coinflow.core.designsystem.component.BottomBarItem
import com.revilla.labs.coinflow.core.designsystem.icon.CoinflowIcons

internal object PreviewBottomBarItems {
    val tabs = listOf(
        BottomBarItem(value = 0, label = "Inicio", icon = CoinflowIcons.Home),
        BottomBarItem(value = 1, label = "Movimientos", icon = CoinflowIcons.Transactions),
        BottomBarItem(value = 2, label = "Estadísticas", icon = CoinflowIcons.Statistics),
        BottomBarItem(value = 3, label = "Presupuestos", icon = CoinflowIcons.Budgets),
    )
    val quickActions = listOf(
        BottomBarItem(value = 0, label = "Nuevo gasto", icon = CoinflowIcons.NewExpense),
        BottomBarItem(value = 1, label = "Presupuesto", icon = CoinflowIcons.NewBudget),
    )
}
