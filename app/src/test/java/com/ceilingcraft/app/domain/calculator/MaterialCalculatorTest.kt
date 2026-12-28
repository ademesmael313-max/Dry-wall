package com.ceilingcraft.app.domain.calculator

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class MaterialCalculatorTest {

    @Test
    fun `returns null for zero or negative dimensions`() {
        assertNull(MaterialCalculator.calculate(0.0, 4.0))
        assertNull(MaterialCalculator.calculate(4.0, -2.0))
        assertNull(MaterialCalculator.calculate(Double.NaN, 3.0))
    }

    @Test
    fun `calculates accurate metric estimate with zero waste`() {
        val result = MaterialCalculator.calculate(lengthMeters = 5.0, widthMeters = 3.0, wastePercent = 0)
        assertNotNull(result)
        result!!
        assertEquals(15.0, result.areaSqM, 0.001)
        assertEquals(16.0, result.perimeterM, 0.001)
        // 15 m² / 3.0 m² per board = 5 boards
        assertEquals(5, result.gypsumBoards)
        // perimeter 16m / 3.0m = 5.33 -> 6 tracks
        assertEquals(6, result.udTracks3m)
        // 15 * 1.2 = 18 hangers
        assertEquals(18, result.hangers)
        // 15 * 18 = 270 screws
        assertEquals(270, result.screws)
        // 15 * 0.45 = 6.75 -> 7 kg compound
        assertEquals(7, result.jointCompoundKg)
    }

    @Test
    fun `higher waste percentage increases required quantities`() {
        val low = MaterialCalculator.calculate(6.0, 4.0, wastePercent = 5)!!
        val high = MaterialCalculator.calculate(6.0, 4.0, wastePercent = 20)!!

        assertTrue(high.gypsumBoards >= low.gypsumBoards)
        assertTrue(high.cdProfiles3m >= low.cdProfiles3m)
        assertTrue(high.screws > low.screws)
        assertTrue(high.jointCompoundKg >= low.jointCompoundKg)
    }
}
