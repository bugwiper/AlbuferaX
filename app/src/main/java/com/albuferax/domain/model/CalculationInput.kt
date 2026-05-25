package com.albuferax.domain.model

data class CalculationInput(
    val currentPrice: Double,
    val stopPrice: Double,
    val depotSize: Double,
    val riskPercent: Double
)
