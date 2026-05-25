package com.albuferax.data.local.prefs

import com.albuferax.domain.model.UserPrefs
import kotlinx.coroutines.flow.Flow

interface IUserPreferencesManager {
    val prefsFlow: Flow<UserPrefs>
    suspend fun save(userPrefs: UserPrefs)
}
