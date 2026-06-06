package com.example.landmarks.data.local.db.entity

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "history")
data class HistoryEntity(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0,
    val label: Int,
    val confidence: Float,
    val photoUri: String?,
    val timestamp: Long
)
