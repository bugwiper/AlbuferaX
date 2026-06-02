package com.albuferax.data.repository

import com.albuferax.data.local.db.SavedCalculationDao
import com.albuferax.data.local.db.SavedCalculationEntity
import com.albuferax.data.local.db.toEntity
import com.albuferax.data.local.prefs.UserPreferencesManager
import com.albuferax.domain.model.CalculationInput
import com.albuferax.domain.model.CalculationResult
import com.albuferax.domain.model.UserPrefs
import kotlinx.coroutines.flow.Flow
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class CalculationRepository @Inject constructor(
    private val dao: SavedCalculationDao,
    private val prefsManager: UserPreferencesManager
) : ICalculationRepository {
    // --- Saved Calculations ---

    override fun getAllSaved(): Flow<List<SavedCalculationEntity>> = dao.getAll()

    override suspend fun saveCalculation(
        name: String,
        input: CalculationInput,
        result: CalculationResult.Success,
        symbol: String?,
        depotProfile: String?
    ): Long = dao.insert(result.toEntity(name, input, symbol, depotProfile = depotProfile))

    override suspend fun deleteById(id: Long) = dao.deleteById(id)

    override suspend fun getById(id: Long): SavedCalculationEntity? = dao.getById(id)

    override suspend fun update(entity: SavedCalculationEntity) = dao.update(entity)

    // --- User Preferences (last-used depot size + risk %) ---

    val userPrefsFlow: Flow<UserPrefs> = prefsManager.prefsFlow

    suspend fun saveUserPrefs(prefs: UserPrefs) = prefsManager.save(prefs)
}
