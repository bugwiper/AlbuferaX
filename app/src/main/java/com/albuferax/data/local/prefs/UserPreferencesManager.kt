package com.albuferax.data.local.prefs

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.doublePreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.preferencesDataStore
import com.albuferax.domain.model.UserPrefs
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import javax.inject.Inject
import javax.inject.Singleton

private val Context.dataStore: DataStore<Preferences> by preferencesDataStore(name = "user_prefs")

@Singleton
class UserPreferencesManager @Inject constructor(
    @ApplicationContext private val context: Context
) : IUserPreferencesManager {
    private object Keys {
        val DEPOT_SIZE = doublePreferencesKey("depot_size")
        val RISK_PERCENT = doublePreferencesKey("risk_percent")
    }

    override val prefsFlow: Flow<UserPrefs> = context.dataStore.data.map { prefs ->
        UserPrefs(
            depotSize = prefs[Keys.DEPOT_SIZE] ?: 0.0,
            riskPercent = prefs[Keys.RISK_PERCENT] ?: 1.0
        )
    }

    override suspend fun save(userPrefs: UserPrefs) {
        context.dataStore.edit { prefs ->
            prefs[Keys.DEPOT_SIZE] = userPrefs.depotSize
            prefs[Keys.RISK_PERCENT] = userPrefs.riskPercent
        }
    }
}
