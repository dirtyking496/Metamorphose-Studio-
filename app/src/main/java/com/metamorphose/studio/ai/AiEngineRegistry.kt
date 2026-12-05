package com.metamorphose.studio.ai

import android.content.Context
import ai.onnxruntime.OrtEnvironment
import ai.onnxruntime.OrtSession
import java.io.Closeable

enum class AiEngine(val assetName: String, val label: String) {
    FACE_STYLE("face_style.onnx", "Transformation du visage"),
    VOICE_CONVERSION("voice_conversion.onnx", "Conversion vocale"),
    LIP_SYNC("lip_sync.onnx", "Synchronisation labiale")
}

data class EngineState(
    val engine: AiEngine,
    val ready: Boolean,
    val detail: String
)

/**
 * Loads local ONNX models from app/src/main/assets/models.
 * Model files are intentionally not bundled until their provenance,
 * input/output tensor contract and redistribution licence are verified.
 */
class AiEngineRegistry(context: Context) : Closeable {
    private val appContext = context.applicationContext
    private val environment: OrtEnvironment = OrtEnvironment.getEnvironment()
    private val sessions = mutableMapOf<AiEngine, OrtSession>()

    fun initialize(): List<EngineState> = AiEngine.values().map { engine ->
        try {
            val bytes = appContext.assets.open("models/${engine.assetName}").use { it.readBytes() }
            val options = OrtSession.SessionOptions()
            val session = try {
                environment.createSession(bytes, options)
            } finally {
                options.close()
            }
            sessions.remove(engine)?.close()
            sessions[engine] = session
            EngineState(engine, true, "Modèle ONNX chargé • entrées : ${session.inputNames.joinToString()}")
        } catch (error: Exception) {
            EngineState(engine, false, "Modèle absent ou incompatible : ${error.javaClass.simpleName}")
        }
    }

    fun isLoaded(engine: AiEngine): Boolean = sessions.containsKey(engine)

    override fun close() {
        sessions.values.forEach { runCatching { it.close() } }
        sessions.clear()
    }
}
