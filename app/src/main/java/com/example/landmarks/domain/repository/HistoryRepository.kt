package com.example.landmarks.domain.repository

import com.example.landmarks.domain.model.HistoryItem
import com.example.landmarks.domain.model.RecognitionResult
import kotlinx.coroutines.flow.Flow

interface HistoryRepository {
    fun getAllHistory(): Flow<List<HistoryItem>>
    suspend fun getHistoryItemById(id: Long): HistoryItem?
    suspend fun getAlternatives(historyId: Long): List<RecognitionResult>
    suspend fun saveHistory(
        topResult: RecognitionResult,
        alternatives: List<RecognitionResult>,
        photoUri: String?,
        timestamp: Long
    ): Long
    suspend fun deleteHistory(id: Long)
    suspend fun clearHistory()
}
