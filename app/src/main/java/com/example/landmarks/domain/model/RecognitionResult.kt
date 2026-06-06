package com.example.landmarks.domain.model

data class RecognitionResult(
    val label: Int,
    val displayName: String,
    val confidence: Float
)
