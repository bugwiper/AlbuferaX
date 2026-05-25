package com.albuferax.domain.strategy

import com.albuferax.domain.model.CalculationInput
import com.albuferax.domain.model.CalculationResult

interface CalculationStrategy {
    val id: String
    val displayName: String
    fun calculate(input: CalculationInput): CalculationResult
}
