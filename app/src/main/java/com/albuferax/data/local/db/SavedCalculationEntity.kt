package com.albuferax.data.local.db

import androidx.room.Entity
import androidx.room.PrimaryKey
import com.albuferax.domain.model.CalculationInput
import com.albuferax.domain.model.CalculationResult

@Entity(tableName = "saved_calculations")
data class SavedCalculationEntity(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0,
    val name: String,
    val currentPrice: Double,
    val stopPrice: Double,
    val depotSize: Double,
    val riskPercent: Double,
    val shares: Double,
    val riskAmount: Double,
    val positionValue: Double,
    val savedAt: Long = System.currentTimeMillis(),
    val symbol: String? = null,
    val priceTimestamp: Long? = null,
    val depotProfile: String? = null,
)

// Mapper: entity → domain (used in Repository)
fun SavedCalculationEntity.toDomain(): Pair<String, CalculationResult.Success> =
    name to CalculationResult.Success(
        shares = shares,
        riskAmount = riskAmount,
        positionValue = positionValue
    )

// Mapper: domain → entity (used in Repository when saving)
fun CalculationResult.Success.toEntity(
    name: String,
    input: CalculationInput,
    symbol: String? = null,
    priceTimestamp: Long? = null,
    depotProfile: String? = null
): SavedCalculationEntity = SavedCalculationEntity(
    name = name,
    currentPrice = input.currentPrice,
    stopPrice = input.stopPrice,
    depotSize = input.depotSize,
    riskPercent = input.riskPercent,
    shares = shares,
    riskAmount = riskAmount,
    positionValue = positionValue,
    symbol = symbol,
    priceTimestamp = priceTimestamp,
    depotProfile = depotProfile,
)
