package com.example.landmarks.domain.usecase

import com.example.landmarks.domain.model.RecognitionResult
import com.example.landmarks.domain.repository.HistoryRepository
import javax.inject.Inject

class SaveHistoryItemUseCase @Inject constructor(
    private val repository: HistoryRepository
) {
    suspend operator fun invoke(
        results: List<RecognitionResult>,
        photoUri: String?,
        timestamp: Long
    ): Long? {
        if (results.isEmpty()) return null
        
        val topResult = results.first()
        val alternatives = if (results.size > 1) results.drop(1) else emptyList()
        
        return repository.saveHistory(
            topResult = topResult,
            alternatives = alternatives,
            photoUri = photoUri,
            timestamp = timestamp
        )
    }
}
