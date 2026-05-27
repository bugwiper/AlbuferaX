package com.albuferax.di

import com.albuferax.data.repository.CalculationRepository
import com.albuferax.data.repository.ICalculationRepository
import com.albuferax.data.local.prefs.IUserPreferencesManager
import com.albuferax.data.local.prefs.UserPreferencesManager
import com.albuferax.domain.strategy.CalculationStrategy
import com.albuferax.domain.strategy.PositionSizingStrategy
import dagger.Binds
import dagger.Module
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
abstract class StrategyModule {

    @Binds
    abstract fun bindCalculationStrategy(impl: PositionSizingStrategy): CalculationStrategy

    @Binds
    @Singleton
    abstract fun bindUserPreferencesManager(impl: UserPreferencesManager): IUserPreferencesManager

    @Binds
    @Singleton
    abstract fun bindCalculationRepository(impl: CalculationRepository): ICalculationRepository
}
