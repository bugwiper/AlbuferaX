package com.albuferax.domain.strategy

import com.albuferax.domain.model.CalculationInput
import com.albuferax.domain.model.CalculationResult

import javax.inject.Inject

class PositionSizingStrategy @Inject constructor() : CalculationStrategy {
    override val id = "position_sizing_v1"
    override val displayName = "Positionsgröße (Risiko / Delta)"

    override fun calculate(input: CalculationInput): CalculationResult {
        val delta = input.currentPrice - input.stopPrice
        if (delta <= 0.0) {
            return CalculationResult.Error("Stop muss unter dem aktuellen Kurs liegen")
        }
        val riskAmount = input.depotSize * (input.riskPercent / 100.0)
        val shares = riskAmount / delta
        val positionValue = shares * input.currentPrice
        return CalculationResult.Success(
            shares = shares,
            riskAmount = riskAmount,
            positionValue = positionValue
        )
    }
}
