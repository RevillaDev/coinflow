package com.revilla.labs.coinflow.core.designsystem.icon

import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.graphics.vector.addPathNodes
import androidx.compose.ui.unit.dp

object CoinflowIcons {

    val Food: ImageVector by lazy {
        strokeIcon("Food", "M7 3v8a2 2 0 0 0 4 0V3M9 13v8M17 3c-2 1-3 3-3 6v3h3v9")
    }

    val Transport: ImageVector by lazy {
        strokeIcon("Transport", "M5 16V9l2-4h10l2 4v7zM5 11h14M7 19v-3M17 19v-3")
    }

    val Utilities: ImageVector by lazy {
        strokeIcon("Utilities", "M13 2 4 14h7l-1 8 9-12h-7z")
    }

    val Shopping: ImageVector by lazy {
        strokeIcon("Shopping", "M5 8h14l-1 12H6zM9 8V6a3 3 0 0 1 6 0v2")
    }

    val Health: ImageVector by lazy {
        strokeIcon("Health", "M12 20s-7-4.5-7-10a4 4 0 0 1 7-2.6A4 4 0 0 1 19 10c0 5.5-7 10-7 10z")
    }

    val Leisure: ImageVector by lazy {
        strokeIcon("Leisure", "M4 6h16v4a2 2 0 0 0 0 4v4H4v-4a2 2 0 0 0 0-4z")
    }

    val Home: ImageVector by lazy {
        strokeIcon("Home", "M3 10.5 12 3l9 7.5V20a1 1 0 0 1-1 1h-5v-6H9v6H4a1 1 0 0 1-1-1z")
    }

    val Transactions: ImageVector by lazy {
        strokeIcon("Transactions", "M8 6h13M8 12h13M8 18h13M3 6h.01M3 12h.01M3 18h.01")
    }

    val Statistics: ImageVector by lazy {
        strokeIcon("Statistics", "M21 12A9 9 0 1 1 12 3v9zM15 3.5A9 9 0 0 1 20.5 9H15z")
    }

    val Budgets: ImageVector by lazy {
        strokeIcon("Budgets", "M3 8a2 2 0 0 1 2-2h14a2 2 0 0 1 2 2v10a2 2 0 0 1-2 2H5a2 2 0 0 1-2-2zM3 10h18M16 15h2")
    }

    val Plus: ImageVector by lazy {
        strokeIcon("Plus", "M12 5v14M5 12h14")
    }

    val NewExpense: ImageVector by lazy {
        strokeIcon("NewExpense", "M6 3h12v18l-3-2-3 2-3-2-3 2zM9 8h6M9 12h6")
    }

    val NewBudget: ImageVector by lazy {
        strokeIcon("NewBudget", "M12 3a9 9 0 1 0 9 9M12 7a5 5 0 1 0 5 5M12 12l8-8M16 4h4v4")
    }

    val Back: ImageVector by lazy {
        strokeIcon("Back", "m15 18-6-6 6-6")
    }

    val Forward: ImageVector by lazy {
        strokeIcon("Forward", "m9 18 6-6-6-6")
    }

    val Trend: ImageVector by lazy {
        strokeIcon("Trend", "M4 7l6 6 4-4 6 6M20 10v5h-5")
    }

    val Search: ImageVector by lazy {
        strokeIcon("Search", "M11 4a7 7 0 1 0 0 14a7 7 0 1 0 0-14zM20 20l-3.5-3.5")
    }

    val Calendar: ImageVector by lazy {
        strokeIcon("Calendar", "M5 5h14a2 2 0 0 1 2 2v12a2 2 0 0 1-2 2H5a2 2 0 0 1-2-2V7a2 2 0 0 1 2-2zM3 10h18M8 3v4M16 3v4")
    }

    val Note: ImageVector by lazy {
        strokeIcon("Note", "M5 4h14v16H5zM9 9h6M9 13h6M9 17h3")
    }

    val Settings: ImageVector by lazy {
        strokeIcon(
            "Settings",
            "M12 15a3 3 0 1 0 0-6 3 3 0 0 0 0 6zM19.4 15a1.7 1.7 0 0 0 .3 1.8l.1.1a2 2 0 1 1-2.8 2.8l-.1-.1a1.7 1.7 0 0 0-1.8-.3 " +
                "1.7 1.7 0 0 0-1 1.5V21a2 2 0 1 1-4 0v-.1a1.7 1.7 0 0 0-1.1-1.5 1.7 1.7 0 0 0-1.8.3l-.1.1a2 2 0 1 1-2.8-2.8l.1-.1" +
                "a1.7 1.7 0 0 0 .3-1.8 1.7 1.7 0 0 0-1.5-1H3a2 2 0 1 1 0-4h.1a1.7 1.7 0 0 0 1.5-1.1 1.7 1.7 0 0 0-.3-1.8l-.1-.1" +
                "a2 2 0 1 1 2.8-2.8l.1.1a1.7 1.7 0 0 0 1.8.3H9a1.7 1.7 0 0 0 1-1.5V3a2 2 0 1 1 4 0v.1a1.7 1.7 0 0 0 1 1.5 " +
                "1.7 1.7 0 0 0 1.8-.3l.1-.1a2 2 0 1 1 2.8 2.8l-.1.1a1.7 1.7 0 0 0-.3 1.8V9a1.7 1.7 0 0 0 1.5 1H21a2 2 0 1 1 0 4" +
                "h-.1a1.7 1.7 0 0 0-1.5 1z",
        )
    }

    val Recurring: ImageVector by lazy {
        strokeIcon("Recurring", "M17 2l4 4-4 4M3 11V9a3 3 0 0 1 3-3h15M7 22l-4-4 4-4M21 13v2a3 3 0 0 1-3 3H3")
    }

    val Pause: ImageVector by lazy {
        strokeIcon("Pause", "M9 6v12M15 6v12")
    }

    val Info: ImageVector by lazy {
        strokeIcon("Info", "M12 16v-4M12 8h.01M3 12a9 9 0 1 0 18 0 9 9 0 1 0-18 0")
    }

    val Card: ImageVector by lazy {
        strokeIcon("Card", "M5 6h14a2 2 0 0 1 2 2v9a2 2 0 0 1-2 2H5a2 2 0 0 1-2-2V8a2 2 0 0 1 2-2zM3 10h18M7 15h3")
    }

    val Trash: ImageVector by lazy {
        strokeIcon("Trash", "M4 7h16M9 7V4h6v3M6 7l1 13h10l1-13")
    }

    val Play: ImageVector by lazy {
        strokeIcon("Play", "M8 5v14l11-7z")
    }

    val Shield: ImageVector by lazy {
        strokeIcon("Shield", "M12 3 5 6v5c0 4.5 3 8 7 10 4-2 7-5.5 7-10V6z")
    }

    val Check: ImageVector by lazy {
        strokeIcon("Check", "m5 12 5 5 9-10")
    }
}

private const val ICON_SIZE = 24f
private const val STROKE_WIDTH = 1.8f

private fun strokeIcon(name: String, pathData: String): ImageVector =
    ImageVector.Builder(
        name = name,
        defaultWidth = ICON_SIZE.dp,
        defaultHeight = ICON_SIZE.dp,
        viewportWidth = ICON_SIZE,
        viewportHeight = ICON_SIZE,
    ).addPath(
        pathData = addPathNodes(pathData),
        stroke = SolidColor(Color.Black),
        strokeLineWidth = STROKE_WIDTH,
        strokeLineCap = StrokeCap.Round,
        strokeLineJoin = StrokeJoin.Round,
    ).build()
