package com.example.landmarks.presentation.result

import android.content.Context
import android.net.Uri
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.landmarks.data.local.assets.LandmarkMetadataProvider
import com.example.landmarks.domain.model.LandmarkMeta
import com.example.landmarks.domain.model.RecognitionResult
import com.example.landmarks.domain.repository.HistoryRepository
import com.example.landmarks.domain.usecase.RecognizeLandmarkUseCase
import com.example.landmarks.domain.usecase.SaveHistoryItemUseCase
import com.example.landmarks.presentation.settings.SettingsViewModel
import com.example.landmarks.util.decodeBitmapFromUri
import dagger.hilt.android.lifecycle.HiltViewModel
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

sealed class ResultUiState {
    object Loading : ResultUiState()
    data class Success(
        val topResult: RecognitionResult,
        val alternatives: List<RecognitionResult>,
        val landmarkMeta: LandmarkMeta?,
        val isSaved: Boolean,
        val photoUri: String?,
        val canSaveToHistory: Boolean
    ) : ResultUiState()
    data class NotRecognized(val photoUri: String?) : ResultUiState()
    data class Error(val message: String) : ResultUiState()
}

sealed class ResultEntryMode {
    data class NewRecognition(val photoUri: String) : ResultEntryMode()
    data class FromHistory(val historyId: Long) : ResultEntryMode()
}

@HiltViewModel
class ResultViewModel @Inject constructor(
    @ApplicationContext private val context: Context,
    private val recognizeLandmarkUseCase: RecognizeLandmarkUseCase,
    private val saveHistoryItemUseCase: SaveHistoryItemUseCase,
    private val historyRepository: HistoryRepository,
    private val metadataProvider: LandmarkMetadataProvider,
    private val dataStore: DataStore<Preferences>
) : ViewModel() {

    private val _uiState = MutableStateFlow<ResultUiState>(ResultUiState.Loading)
    val uiState: StateFlow<ResultUiState> = _uiState

    private var entryMode: ResultEntryMode? = null

    fun initialize(entryModeStr: String) {
        if (entryMode != null) return

        if (entryModeStr.startsWith("new_")) {
            val base64Uri = entryModeStr.removePrefix("new_")
            val uri = com.example.landmarks.presentation.UriEncoder.decode(base64Uri)
            entryMode = ResultEntryMode.NewRecognition(uri)
            processNewRecognition(uri)
        } else if (entryModeStr.startsWith("history_")) {
            val idStr = entryModeStr.removePrefix("history_")
            val id = idStr.toLongOrNull() ?: return
            entryMode = ResultEntryMode.FromHistory(id)
            processFromHistory(id)
        }
    }

    private fun processNewRecognition(photoUriString: String) {
        viewModelScope.launch {
            _uiState.update { ResultUiState.Loading }
            try {
                val uri = Uri.parse(photoUriString)
                val decoded = decodeBitmapFromUri(context, uri)
                val bitmap = decoded?.first
                val exifRotation = decoded?.second ?: 0

                if (bitmap == null) {
                    _uiState.update { ResultUiState.Error("Не удалось загрузить изображение") }
                    return@launch
                }

                val prefs = dataStore.data.first()
                val threshold = prefs[SettingsViewModel.THRESHOLD_KEY] ?: 0.10f
                val autoSave = prefs[SettingsViewModel.AUTOSAVE_KEY] ?: false

                val results = recognizeLandmarkUseCase(bitmap, exifRotation)

                if (results.isEmpty()) {
                    _uiState.update { ResultUiState.NotRecognized(photoUriString) }
                    return@launch
                }

                val topResult = results.first()
                if (topResult.confidence < threshold) {
                    _uiState.update { ResultUiState.NotRecognized(photoUriString) }
                    return@launch
                }
                val alternatives = if (results.size > 1) results.drop(1) else emptyList()
                val meta = metadataProvider.metadata[topResult.label]

                var savedLocally = false
                if (autoSave) {
                    saveHistoryItemUseCase(results, photoUriString, System.currentTimeMillis())
                    savedLocally = true
                }

                _uiState.update {
                    ResultUiState.Success(
                        topResult = topResult,
                        alternatives = alternatives,
                        landmarkMeta = meta,
                        isSaved = savedLocally,
                        photoUri = photoUriString,
                        canSaveToHistory = true
                    )
                }
            } catch (e: Exception) {
                _uiState.update { ResultUiState.Error(e.message ?: "Unknown error") }
            }
        }
    }

    private fun processFromHistory(historyId: Long) {
        viewModelScope.launch {
            _uiState.update { ResultUiState.Loading }
            try {
                val historyItem = historyRepository.getHistoryItemById(historyId)
                if (historyItem == null) {
                    _uiState.update { ResultUiState.Error("Record not found") }
                    return@launch
                }

                val alternatives = historyRepository.getAlternatives(historyId)
                val meta = metadataProvider.metadata[historyItem.label]

                val topResult = RecognitionResult(
                    historyItem.label, historyItem.displayName, historyItem.confidence
                )

                _uiState.update {
                    ResultUiState.Success(
                        topResult = topResult,
                        alternatives = alternatives,
                        landmarkMeta = meta,
                        isSaved = true,
                        photoUri = historyItem.photoUri,
                        canSaveToHistory = false
                    )
                }
            } catch (e: Exception) {
                _uiState.update { ResultUiState.Error(e.message ?: "Unknown error") }
            }
        }
    }

    fun selectAlternative(alternative: RecognitionResult) {
        val currentState = _uiState.value as? ResultUiState.Success ?: return
        val allResults = listOf(currentState.topResult) + currentState.alternatives
        val newAlternatives = allResults
            .filter { it.label != alternative.label }
            .sortedByDescending { it.confidence }
        val meta = metadataProvider.metadata[alternative.label]

        _uiState.update {
            currentState.copy(
                topResult = alternative,
                alternatives = newAlternatives,
                landmarkMeta = meta
            )
        }
    }

    fun saveToHistory() {
        if (entryMode is ResultEntryMode.NewRecognition) {
            val currentState = _uiState.value as? ResultUiState.Success ?: return
            viewModelScope.launch {
                val results = mutableListOf(currentState.topResult).apply { addAll(currentState.alternatives) }
                saveHistoryItemUseCase(results, currentState.photoUri, System.currentTimeMillis())
                _uiState.update { currentState.copy(isSaved = true) }
            }
        }
    }
}
