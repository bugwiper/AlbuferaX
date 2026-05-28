package com.albuferax.data.local.db

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import kotlinx.coroutines.flow.Flow

@Dao
interface SavedCalculationDao {
    @Query("SELECT * FROM saved_calculations ORDER BY savedAt DESC")
    fun getAll(): Flow<List<SavedCalculationEntity>>

    @Query("SELECT * FROM saved_calculations WHERE id = :id")
    suspend fun getById(id: Long): SavedCalculationEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(entity: SavedCalculationEntity): Long

    @Query("DELETE FROM saved_calculations WHERE id = :id")
    suspend fun deleteById(id: Long)

    @Update
    suspend fun update(entity: SavedCalculationEntity)
}
