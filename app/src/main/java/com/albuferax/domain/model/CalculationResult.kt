package com.albuferax.domain.model

sealed class CalculationResult {
    data class Success(
        val shares: Double,
        val riskAmount: Double,
        val positionValue: Double
    ) : CalculationResult()

    data class Error(val message: String) : CalculationResult()
}
