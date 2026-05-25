package com.albuferax.di

import android.content.Context
import androidx.room.Room
import com.albuferax.data.local.db.AppDatabase
import com.albuferax.data.local.db.SavedCalculationDao
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
object AppModule {

    @Provides
    @Singleton
    fun provideAppDatabase(
        @ApplicationContext context: Context
    ): AppDatabase = Room.databaseBuilder(
        context.applicationContext,   // Always applicationContext — never Activity context
        AppDatabase::class.java,
        "albuferax.db"
    )
        .fallbackToDestructiveMigration() // DEV ONLY — replace with Migration() before Phase 3 delivery
        .build()

    @Provides
    @Singleton
    fun providesSavedCalculationDao(db: AppDatabase): SavedCalculationDao =
        db.savedCalculationDao()

    // UserPreferencesManager and CalculationRepository use @Inject constructor + @Singleton
    // so Hilt wires them automatically — no @Provides needed for those.
}
