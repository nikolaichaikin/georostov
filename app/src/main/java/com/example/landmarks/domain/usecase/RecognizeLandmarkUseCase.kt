package com.example.landmarks.domain.usecase

import android.graphics.Bitmap
import com.example.landmarks.domain.model.RecognitionResult
import com.example.landmarks.ml.LandmarkClassifier
import javax.inject.Inject

class RecognizeLandmarkUseCase @Inject constructor(
    private val classifier: LandmarkClassifier
) {
    operator fun invoke(
        bitmap: Bitmap,
        rotationDegrees: Int
    ): List<RecognitionResult> {
        return classifier.classify(bitmap, rotationDegrees)
    }
}
