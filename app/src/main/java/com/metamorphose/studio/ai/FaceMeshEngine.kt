package com.metamorphose.studio.ai

import android.content.Context
import android.graphics.Bitmap
import com.google.mediapipe.framework.image.BitmapImageBuilder
import com.google.mediapipe.tasks.core.BaseOptions
import com.google.mediapipe.tasks.vision.core.RunningMode
import com.google.mediapipe.tasks.vision.facelandmarker.FaceLandmarker
import com.google.mediapipe.tasks.vision.facelandmarker.FaceLandmarkerResult

/**
 * MediaPipe Face Landmarker: 478 3D landmarks and facial blendshapes.
 * Call detectVideoFrame from a background executor. Timestamps must increase.
 */
class FaceMeshEngine(context: Context) : AutoCloseable {
    private val landmarker: FaceLandmarker

    init {
        val base = BaseOptions.builder()
            .setModelAssetPath("face_landmarker.task")
            .build()
        val options = FaceLandmarker.FaceLandmarkerOptions.builder()
            .setBaseOptions(base)
            .setRunningMode(RunningMode.VIDEO)
            .setNumFaces(1)
            .setOutputFaceBlendshapes(true)
            .setOutputFacialTransformationMatrixes(true)
            .build()
        landmarker = FaceLandmarker.createFromOptions(context.applicationContext, options)
    }

    fun detectVideoFrame(bitmap: Bitmap, timestampMs: Long): FaceLandmarkerResult {
        require(timestampMs >= 0L) { "Timestamp must be non-negative" }
        val image = BitmapImageBuilder(bitmap).build()
        return try {
            landmarker.detectForVideo(image, timestampMs)
        } finally {
            image.close()
        }
    }

    override fun close() = landmarker.close()
}
