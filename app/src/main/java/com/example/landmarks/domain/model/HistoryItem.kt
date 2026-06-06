package com.example.landmarks.domain.model

data class HistoryItem(
    val id: Long,
    val label: Int,
    val displayName: String,
    val confidence: Float,
    val photoUri: String?,
    val timestamp: Long
)
