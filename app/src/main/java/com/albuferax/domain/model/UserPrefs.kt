package com.albuferax.domain.model

data class UserPrefs(
    val depotSize: Double = 0.0,
    val riskPercent: Double = 1.0,
    val depotProfile: DepotProfile = DepotProfile.DEFAULT
)
