package com.example.landmarks.domain.usecase

import com.example.landmarks.domain.repository.HistoryRepository
import javax.inject.Inject

class DeleteHistoryItemUseCase @Inject constructor(
    private val repository: HistoryRepository
) {
    suspend operator fun invoke(id: Long) {
        repository.deleteHistory(id)
    }
}
