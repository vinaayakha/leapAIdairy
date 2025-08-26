package com.theflyy.leapaidairy.model

import android.content.Context
import ai.liquid.leap.LeapClient
import ai.liquid.leap.ModelRunner
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import android.util.Log
import java.io.File

object LocalModelManager {
    private const val TAG = "LocalModelManager"

    // Put your asset name in ONE place
    const val MODEL_ASSET_NAME = "LFM2-350M-8da4w_output_8da8w-seq_4096.bundle"

    private val _runner = MutableStateFlow<ModelRunner?>(null)
    val runner: StateFlow<ModelRunner?> = _runner

    @Volatile var lastError: String? = null
        private set

    suspend fun ensureLoaded(context: Context, assetName: String): ModelRunner {
        _runner.value?.let { return it } // already loaded

        Log.d(TAG, "Loading model... $assetName")
        return withContext(Dispatchers.IO) {
            try {
                val path = copyAssetOnce(context, MODEL_ASSET_NAME)
                Log.d(TAG, "Loading model from: $path")
                val loaded = LeapClient.loadModel(path) // returns ModelRunner
                _runner.value = loaded
                lastError = null
                Log.d(TAG, "✅ Model loaded")
                loaded
            } catch (e: Exception) {
                lastError = e.message ?: e::class.java.simpleName
                Log.e(TAG, "❌ Failed to load model: $lastError", e)
                throw e
            }
        }
    }
    fun getRunnerOrNull(): ModelRunner? = _runner.value

    private fun copyAssetOnce(context: Context, assetName: String): String {
        val all = context.assets.list("")?.toList().orEmpty()
        require(all.contains(assetName)) {
            "Asset '$assetName' not found under src/main/assets. Found: $all"
        }

        val outDir = File(context.filesDir, "leap")
        if (!outDir.exists()) outDir.mkdirs()
        val outFile = File(outDir, assetName)
        if (!outFile.exists()) {
            context.assets.open(assetName).use { input ->
                outFile.outputStream().use { output -> input.copyTo(output) }
            }
        }
        return outFile.absolutePath
    }
}
