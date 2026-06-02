package com.albuferax.data.repository

import com.albuferax.data.local.db.SavedCalculationEntity
import com.albuferax.domain.model.CalculationInput
import com.albuferax.domain.model.CalculationResult
import kotlinx.coroutines.flow.Flow

interface ICalculationRepository {
    fun getAllSaved(): Flow<List<SavedCalculationEntity>>
    suspend fun saveCalculation(name: String, input: CalculationInput, result: CalculationResult.Success, symbol: String? = null, depotProfile: String? = null): Long
    suspend fun deleteById(id: Long)
    suspend fun getById(id: Long): SavedCalculationEntity?
    suspend fun update(entity: SavedCalculationEntity)
}
