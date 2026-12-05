package com.revilla.labs.coinflow.core.designsystem.theme

import androidx.compose.ui.graphics.Color
import org.junit.Assert.assertEquals
import org.junit.Test

class ContrastRatioTest {

    @Test
    fun `black against white has the maximum contrast`() {
        assertEquals(21.0, Color.Black.contrastRatioAgainst(Color.White), TOLERANCE)
    }

    @Test
    fun `a color against itself has no contrast`() {
        val indigo = Color(0xFF4B4CED)

        assertEquals(1.0, indigo.contrastRatioAgainst(indigo), TOLERANCE)
    }

    @Test
    fun `contrast is the same whichever color is the foreground`() {
        val indigo = Color(0xFF4B4CED)

        val indigoOnWhite = indigo.contrastRatioAgainst(Color.White)
        val whiteOnIndigo = Color.White.contrastRatioAgainst(indigo)

        assertEquals(5.906, indigoOnWhite, TOLERANCE)
        assertEquals(indigoOnWhite, whiteOnIndigo, 0.0)
    }

    private companion object {
        const val TOLERANCE = 0.01
    }
}
