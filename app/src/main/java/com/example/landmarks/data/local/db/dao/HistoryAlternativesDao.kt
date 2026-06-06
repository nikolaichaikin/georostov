package com.example.landmarks.data.local.db.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import com.example.landmarks.data.local.db.entity.HistoryAlternativeEntity

@Dao
interface HistoryAlternativesDao {
    @Query("SELECT * FROM history_alternatives WHERE history_id = :historyId ORDER BY rank ASC")
    suspend fun getAlternativesForHistory(historyId: Long): List<HistoryAlternativeEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAlternatives(alternatives: List<HistoryAlternativeEntity>)
}
