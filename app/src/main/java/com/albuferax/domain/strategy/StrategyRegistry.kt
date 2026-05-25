package com.albuferax.domain.strategy

object StrategyRegistry {
    private val strategies: Map<String, CalculationStrategy> = mapOf(
        "position_sizing_v1" to PositionSizingStrategy()
        // Future strategies: "kelly_criterion_v1" to KellyCriterionStrategy()
    )

    fun get(id: String): CalculationStrategy =
        strategies[id] ?: error("Unknown strategy: $id")

    fun all(): List<CalculationStrategy> = strategies.values.toList()
}
