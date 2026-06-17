package com.example.landmarks.ml

import android.content.Context
import android.graphics.Bitmap
import android.graphics.Matrix
import android.util.Log
import com.example.landmarks.data.local.assets.LandmarkMetadataProvider
import com.example.landmarks.domain.model.RecognitionResult
import dagger.hilt.android.qualifiers.ApplicationContext
import org.tensorflow.lite.Interpreter
import org.tensorflow.lite.support.common.FileUtil
import java.nio.ByteBuffer
import javax.inject.Inject
import kotlin.jvm.Volatile
import kotlin.math.pow

class LandmarkClassifier @Inject constructor(
    @ApplicationContext private val context: Context,
    private val metadataProvider: LandmarkMetadataProvider
) {
    companion object {
        private const val TAG = "LandmarkClassifier"
        private const val OPTIMAL_TEMPERATURE = 0.6492f
        const val MODEL_FILE = "model_int8.tflite"
        const val INPUT_SIZE = 300
        const val NUM_THREADS = 4
        const val TOP_K = 3
    }

    @Volatile
    private var interpreter: Interpreter? = null
    private var outputSize: Int = 285

    private val inferenceLock = Any()
    private var inputBuffer: ByteBuffer? = null
    private val pixelBuffer = IntArray(INPUT_SIZE * INPUT_SIZE)

    fun warmup() {
        synchronized(inferenceLock) {
            if (interpreter != null) return
            try {
                val options = Interpreter.Options().apply {
                    numThreads = NUM_THREADS
                }
                val modelBuffer = FileUtil.loadMappedFile(context, MODEL_FILE)
                val interp = Interpreter(modelBuffer, options)
                interpreter = interp

                val outShape = interp.getOutputTensor(0).shape()
                outputSize = when (outShape.size) {
                    1 -> outShape[0]
                    2 -> outShape[1]
                    else -> outShape.last()
                }
                inputBuffer = ByteBuffer.allocateDirect(INPUT_SIZE * INPUT_SIZE * 3 * 4).apply {
                    order(java.nio.ByteOrder.nativeOrder())
                }
            } catch (e: Exception) {
                Log.e(TAG, "Failed to load model", e)
            }
        }
    }

    fun classify(bitmap: Bitmap, rotationDegrees: Int): List<RecognitionResult> {
        warmup()
        val currentInterpreter = interpreter ?: run {
            Log.e(TAG, "Interpreter is null after warmup")
            return emptyList()
        }
        val buffer = inputBuffer ?: return emptyList()

        val rotated = rotateBitmap(bitmap, rotationDegrees)
        val argbBitmap = if (rotated.config != Bitmap.Config.ARGB_8888) {
            rotated.copy(Bitmap.Config.ARGB_8888, false)
        } else {
            rotated
        }

        val scaledBitmap = Bitmap.createScaledBitmap(argbBitmap, INPUT_SIZE, INPUT_SIZE, true)
        scaledBitmap.getPixels(pixelBuffer, 0, INPUT_SIZE, 0, 0, INPUT_SIZE, INPUT_SIZE)
        if (scaledBitmap !== argbBitmap) {
            scaledBitmap.recycle()
        }

        buffer.clear()
        var pixel = 0
        for (i in 0 until INPUT_SIZE * INPUT_SIZE) {
            val argb = pixelBuffer[pixel++]
            buffer.putFloat(((argb shr 16) and 0xFF).toFloat())
            buffer.putFloat(((argb shr 8) and 0xFF).toFloat())
            buffer.putFloat((argb and 0xFF).toFloat())
        }
        buffer.rewind()

        val outShape = currentInterpreter.getOutputTensor(0).shape()

        val rawProbabilities = synchronized(inferenceLock) {
            runInference(currentInterpreter, buffer, outShape)
        }

        val calibratedProbabilities = applyTemperatureScaling(rawProbabilities)

        return topKResults(calibratedProbabilities, TOP_K)
    }

    private fun applyTemperatureScaling(rawProbabilities: FloatArray): FloatArray {
        if (OPTIMAL_TEMPERATURE == 1.0f) return rawProbabilities

        val alpha = 1.0f / OPTIMAL_TEMPERATURE
        val scaledProbs = FloatArray(rawProbabilities.size)
        var sum = 0.0f

        for (i in rawProbabilities.indices) {
            val p = maxOf(rawProbabilities[i], 1e-7f)
            scaledProbs[i] = p.toDouble().pow(alpha.toDouble()).toFloat()
            sum += scaledProbs[i]
        }

        if (sum > 0) {
            for (i in scaledProbs.indices) {
                scaledProbs[i] /= sum
            }
        }

        return scaledProbs
    }

    private fun topKResults(logits: FloatArray, k: Int): List<RecognitionResult> {
        val topLabels = IntArray(k) { -1 }
        val topConfs = FloatArray(k) { Float.NEGATIVE_INFINITY }

        for (label in logits.indices) {
            val conf = logits[label]
            for (i in 0 until k) {
                if (conf > topConfs[i]) {
                    for (j in k - 1 downTo i + 1) {
                        topLabels[j] = topLabels[j - 1]
                        topConfs[j] = topConfs[j - 1]
                    }
                    topLabels[i] = label
                    topConfs[i] = conf
                    break
                }
            }
        }

        return List(k) { i ->
            val label = topLabels[i]
            val meta = metadataProvider.metadata[label]
            RecognitionResult(
                label = label,
                displayName = meta?.formattedCoordinate ?: "Unknown ($label)",
                confidence = topConfs[i]
            )
        }
    }

    private fun runInference(
        interp: Interpreter,
        input: ByteBuffer,
        outShape: IntArray
    ): FloatArray {
        return when {
            outShape.size == 1 -> {
                val out = FloatArray(outShape[0])
                interp.run(input, out)
                out
            }
            outShape.size == 2 && outShape[0] == 1 -> {
                val out = Array(1) { FloatArray(outShape[1]) }
                interp.run(input, out)
                out[0]
            }
            outShape.size == 2 -> {
                val out = Array(outShape[0]) { FloatArray(outShape[1]) }
                interp.run(input, out)
                out.flatMap { it.toList() }.toFloatArray()
            }
            else -> {
                val flat = FloatArray(outputSize)
                interp.run(input, flat)
                flat
            }
        }
    }

    private fun rotateBitmap(bitmap: Bitmap, rotationDegrees: Int): Bitmap {
        if (rotationDegrees == 0) return bitmap
        val matrix = Matrix().apply { postRotate(rotationDegrees.toFloat()) }
        return Bitmap.createBitmap(bitmap, 0, 0, bitmap.width, bitmap.height, matrix, true)
    }
}
