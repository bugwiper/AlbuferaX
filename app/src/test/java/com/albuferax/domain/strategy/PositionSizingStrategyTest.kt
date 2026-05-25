package com.albuferax.domain.strategy

import com.albuferax.domain.model.CalculationInput
import com.albuferax.domain.model.CalculationResult
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class PositionSizingStrategyTest {

    private val strategy = PositionSizingStrategy()

    @Test
    fun `calculate correct result returns success`() {
        val input = CalculationInput(
            currentPrice = 52.0,
            stopPrice = 50.0,
            depotSize = 10_000.0,
            riskPercent = 1.0
        )
        val result = strategy.calculate(input)
        assertTrue(result is CalculationResult.Success)
        val success = result as CalculationResult.Success
        assertEquals(50.0, success.shares, 0.001)
        assertEquals(100.0, success.riskAmount, 0.001)
        assertEquals(2600.0, success.positionValue, 0.001)
    }

    @Test
    fun `calculate stop above price returns error`() {
        val input = CalculationInput(
            currentPrice = 50.0,
            stopPrice = 52.0,
            depotSize = 10_000.0,
            riskPercent = 1.0
        )
        val result = strategy.calculate(input)
        assertTrue("Expected Error but got $result", result is CalculationResult.Error)
    }

    @Test
    fun `calculate stop equal to price returns error`() {
        val input = CalculationInput(
            currentPrice = 50.0,
            stopPrice = 50.0,
            depotSize = 10_000.0,
            riskPercent = 1.0
        )
        val result = strategy.calculate(input)
        assertTrue(result is CalculationResult.Error)
    }

    @Test
    fun `calculate zero depot returns zero shares`() {
        val input = CalculationInput(
            currentPrice = 52.0,
            stopPrice = 50.0,
            depotSize = 0.0,
            riskPercent = 1.0
        )
        val result = strategy.calculate(input)
        assertTrue(result is CalculationResult.Success)
        assertEquals(0.0, (result as CalculationResult.Success).shares, 0.001)
    }

    @Test
    fun `strategy registry returns position sizing strategy`() {
        val s = StrategyRegistry.get("position_sizing_v1")
        assertTrue(s is PositionSizingStrategy)
    }
}
