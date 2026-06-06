package com.example.landmarks.domain.usecase

import com.example.landmarks.domain.model.HistoryItem
import com.example.landmarks.domain.repository.HistoryRepository
import kotlinx.coroutines.flow.Flow
import javax.inject.Inject

class GetHistoryUseCase @Inject constructor(
    private val repository: HistoryRepository
) {
    operator fun invoke(): Flow<List<HistoryItem>> {
        return repository.getAllHistory()
    }
}
