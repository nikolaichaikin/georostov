package com.example.landmarks.presentation.camera

import android.graphics.Bitmap
import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.landmarks.domain.model.RecognitionResult
import com.example.landmarks.domain.usecase.RecognizeLandmarkUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

data class CameraUiState(
    val liveResult: List<RecognitionResult> = emptyList(),
    val cameraPermissionGranted: Boolean = false
)

@HiltViewModel
class CameraViewModel @Inject constructor(
    private val recognizeLandmarkUseCase: RecognizeLandmarkUseCase
) : ViewModel() {

    private val _uiState = MutableStateFlow(CameraUiState())
    val uiState: StateFlow<CameraUiState> = _uiState.asStateFlow()

    private var isCurrentlyAnalyzing = false

    fun onPermissionResult(granted: Boolean) {
        _uiState.update { it.copy(cameraPermissionGranted = granted) }
    }

    fun analyzeLiveFrame(bitmap: Bitmap, rotation: Int, confidenceThreshold: Float) {
        if (isCurrentlyAnalyzing) {
            bitmap.recycle()
            return
        }

        isCurrentlyAnalyzing = true

        viewModelScope.launch(Dispatchers.Default) {
            try {
                val results = recognizeLandmarkUseCase(bitmap, rotation)
                val top = results.firstOrNull()
                val liveList =
                    if (top != null && top.confidence >= confidenceThreshold) {
                        results.take(1)
                    } else {
                        emptyList()
                    }
                _uiState.update { state ->
                    if (state.liveResult == liveList) state
                    else state.copy(liveResult = liveList)
                }
            } catch (e: Exception) {
                Log.e("CameraViewModel", "Classification error", e)
            } finally {
                bitmap.recycle()
                isCurrentlyAnalyzing = false
            }
        }
    }
}
