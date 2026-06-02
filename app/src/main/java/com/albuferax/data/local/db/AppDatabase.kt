package com.albuferax.data.local.db

import androidx.room.Database
import androidx.room.RoomDatabase
import androidx.room.migration.Migration
import androidx.sqlite.db.SupportSQLiteDatabase

@Database(
    entities = [SavedCalculationEntity::class],
    version = 3,
    exportSchema = true
)
abstract class AppDatabase : RoomDatabase() {
    abstract fun savedCalculationDao(): SavedCalculationDao

    companion object {
        val MIGRATION_1_2 = object : Migration(1, 2) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL("ALTER TABLE saved_calculations ADD COLUMN symbol TEXT")
                db.execSQL("ALTER TABLE saved_calculations ADD COLUMN priceTimestamp INTEGER")
            }
        }

        // v2 -> v3: add the per-calculation depot profile id (DEPOT-05, D-06).
        // Nullable TEXT with no default, so existing rows keep depotProfile = NULL
        // and render as "Freie Eingabe" via DepotProfile.fromId. Non-destructive
        // ADD COLUMN, never paired with a destructive fallback (threat T-06-03).
        val MIGRATION_2_3 = object : Migration(2, 3) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL("ALTER TABLE saved_calculations ADD COLUMN depotProfile TEXT")
            }
        }
    }
}
