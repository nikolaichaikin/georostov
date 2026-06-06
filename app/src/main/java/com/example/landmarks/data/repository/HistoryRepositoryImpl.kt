package com.example.landmarks.data.repository

import android.content.Context
import android.net.Uri
import com.example.landmarks.data.local.assets.LandmarkMetadataProvider
import com.example.landmarks.data.local.db.dao.HistoryAlternativesDao
import com.example.landmarks.data.local.db.dao.HistoryDao
import com.example.landmarks.data.local.db.entity.HistoryAlternativeEntity
import com.example.landmarks.data.local.db.entity.HistoryEntity
import com.example.landmarks.domain.model.HistoryItem
import com.example.landmarks.domain.model.RecognitionResult
import com.example.landmarks.domain.repository.HistoryRepository
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import java.io.File
import java.util.UUID
import javax.inject.Inject

class HistoryRepositoryImpl @Inject constructor(
    private val historyDao: HistoryDao,
    private val historyAlternativesDao: HistoryAlternativesDao,
    private val metadataProvider: LandmarkMetadataProvider,
    @ApplicationContext private val context: Context
) : HistoryRepository {

    override fun getAllHistory(): Flow<List<HistoryItem>> {
        return historyDao.getAllHistory().map { entities ->
            entities.map { mapToHistoryItem(it) }
        }
    }

    override suspend fun getHistoryItemById(id: Long): HistoryItem? {
        val entity = historyDao.getHistoryById(id) ?: return null
        return mapToHistoryItem(entity)
    }

    private fun mapToHistoryItem(entity: HistoryEntity): HistoryItem {
        val meta = metadataProvider.metadata[entity.label]
        return HistoryItem(
            id = entity.id,
            label = entity.label,
            displayName = meta?.formattedCoordinate ?: "Unknown",
            confidence = entity.confidence,
            photoUri = entity.photoUri,
            timestamp = entity.timestamp
        )
    }

    override suspend fun getAlternatives(historyId: Long): List<RecognitionResult> {
        return historyAlternativesDao.getAlternativesForHistory(historyId).map { alt ->
            val meta = metadataProvider.metadata[alt.label]
            RecognitionResult(
                label = alt.label,
                displayName = meta?.formattedCoordinate ?: "Unknown",
                confidence = alt.confidence
            )
        }
    }

    override suspend fun saveHistory(
        topResult: RecognitionResult,
        alternatives: List<RecognitionResult>,
        photoUri: String?,
        timestamp: Long
    ): Long {
        val internalUri = copyToInternalStorage(photoUri)

        val historyEntity = HistoryEntity(
            label = topResult.label,
            confidence = topResult.confidence,
            photoUri = internalUri,
            timestamp = timestamp
        )
        val id = historyDao.insertHistory(historyEntity)

        if (alternatives.isNotEmpty()) {
            val altEntities = alternatives.mapIndexed { index, rec ->
                HistoryAlternativeEntity(
                    historyId = id,
                    label = rec.label,
                    confidence = rec.confidence,
                    rank = index + 2
                )
            }
            historyAlternativesDao.insertAlternatives(altEntities)
        }
        return id
    }

    override suspend fun deleteHistory(id: Long) {
        val photoUri = historyDao.getPhotoUriById(id)
        photoUri?.let { deleteInternalFile(it) }
        historyDao.deleteHistoryById(id)
    }

    override suspend fun clearHistory() {
        val items = historyDao.getAllHistory()
        clearHistoryImagesDir()
        historyDao.clearHistory()
    }

    private fun copyToInternalStorage(originalUriString: String?): String? {
        if (originalUriString == null) return null
        try {
            val originalUri = Uri.parse(originalUriString)
            if (originalUri.scheme == "file" && originalUri.path?.contains("history_images") == true) {
                return originalUriString
            }

            val inputStream = context.contentResolver.openInputStream(originalUri) ?: return null
            val dir = File(context.filesDir, "history_images")
            if (!dir.exists()) dir.mkdirs()

            val fileName = "img_${UUID.randomUUID()}.jpg"
            val file = File(dir, fileName)
            file.outputStream().use { output ->
                inputStream.copyTo(output)
            }
            return Uri.fromFile(file).toString()
        } catch (_: Exception) {
            return null
        }
    }

    private fun deleteInternalFile(uriString: String) {
        try {
            val uri = Uri.parse(uriString)
            if (uri.scheme == "file") {
                val file = File(uri.path!!)
                if (file.exists()) file.delete()
            }
        } catch (_: Exception) {
        }
    }

    private fun clearHistoryImagesDir() {
        val dir = File(context.filesDir, "history_images")
        if (dir.exists() && dir.isDirectory) {
            dir.listFiles()?.forEach { it.delete() }
        }
    }
}
