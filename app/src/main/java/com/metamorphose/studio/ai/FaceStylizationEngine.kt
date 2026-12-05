package com.metamorphose.studio.ai

import android.content.Context
import android.graphics.Bitmap
import com.google.mediapipe.framework.image.BitmapImageBuilder
import com.google.mediapipe.framework.image.BitmapExtractor
import com.google.mediapipe.tasks.core.BaseOptions
import com.google.mediapipe.tasks.vision.core.RunningMode
import com.google.mediapipe.tasks.vision.facestylizer.FaceStylizer
import java.io.Closeable

enum class FaceStyleModel(val asset: String, val label: String) {
    COLOR_SKETCH("face_stylizer_color_sketch.task", "Croquis couleur"),
    COLOR_INK("face_stylizer_color_ink.task", "Encre couleur"),
    OIL_PAINTING("face_stylizer_oil_painting.task", "Peinture à l'huile")
}

/** Real MediaPipe neural face stylization. This does not replace identity. */
class FaceStylizationEngine(context: Context, model: FaceStyleModel) : Closeable {
    private val stylizer: FaceStylizer

    init {
        val options = FaceStylizer.FaceStylizerOptions.builder()
            .setBaseOptions(BaseOptions.builder().setModelAssetPath(model.asset).build())
            .setRunningMode(RunningMode.IMAGE)
            .build()
        stylizer = FaceStylizer.createFromOptions(context.applicationContext, options)
    }

    fun stylize(input: Bitmap): Bitmap? {
        require(!input.isRecycled) { "Input bitmap has already been recycled" }
        val inputImage = BitmapImageBuilder(input).build()
        try {
            val result = stylizer.stylize(inputImage)
            val output = result.stylizedImage().orElse(null) ?: return null
            try {
                BitmapExtractor.extract(output).copy(Bitmap.Config.ARGB_8888, false)
            } finally {
                output.close()
            }
        } finally {
            inputImage.close()
        }
    }

    override fun close() = stylizer.close()
}
