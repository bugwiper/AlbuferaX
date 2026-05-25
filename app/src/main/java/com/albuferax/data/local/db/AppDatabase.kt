package com.albuferax.data.local.db

import androidx.room.Database
import androidx.room.RoomDatabase

// IMPORTANT: Increment version on any schema change.
// fallbackToDestructiveMigration() is acceptable during development ONLY.
// Replace with explicit Migration() before distributing to real devices (end of Phase 3).
@Database(
    entities = [SavedCalculationEntity::class],
    version = 1,
    exportSchema = true
)
abstract class AppDatabase : RoomDatabase() {
    abstract fun savedCalculationDao(): SavedCalculationDao
}
