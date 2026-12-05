package com.revilla.labs.coinflow.core.ui.event

import androidx.compose.ui.test.junit4.createComposeRule
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.receiveAsFlow
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test

class ObserveEventsTest {

    @get:Rule
    val composeRule = createComposeRule()

    @Test
    fun everyEventIsDeliveredOnceInOrder() {
        val events = Channel<String>(Channel.BUFFERED)
        val received = mutableListOf<String>()
        composeRule.setContent {
            ObserveEvents(events.receiveAsFlow()) { event -> received += event }
        }

        events.trySend("navigate back")
        events.trySend("show error")
        composeRule.waitForIdle()

        assertEquals(listOf("navigate back", "show error"), received)
    }
}
