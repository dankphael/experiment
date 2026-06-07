package com.example.qwen3chat

import android.content.Context
import android.util.Log
import okhttp3.OkHttpClient
import okhttp3.Request
import java.io.File
import java.io.FileOutputStream
import java.util.concurrent.TimeUnit

class QwenModel(private val context: Context) {

    companion object {
        private const val TAG = "QwenModel"
        private const val MODEL_FILE_NAME = "qwen3.5-4b-q4_k_m.gguf"

        private const val MODEL_DOWNLOAD_URL = "https://huggingface.co/Jackrong/Qwen3.5-4B-Claude-4.6-Opus-Reasoning-Distilled-GGUF/resolve/main/Qwen3.5-4B-Claude-4.6-Opus-Reasoning-Distilled-Q4_K_M.gguf"
    }

    private var modelLoaded = false
    private var modelPath: String? = null

    fun isModelDownloaded(): Boolean {
        val modelFile = File(context.filesDir, MODEL_FILE_NAME)
        return modelFile.exists() && modelFile.length() > 0
    }

    fun loadModel() {
        val modelFile = File(context.filesDir, MODEL_FILE_NAME)
        if (!modelFile.exists()) {
            Log.e(TAG, "Model file not found. Call downloadModel() first.")
            return
        }
        modelPath = modelFile.absolutePath
        modelLoaded = true
        Log.i(TAG, "Model loaded successfully from: $modelPath")
    }

    fun downloadModel(onProgress: (bytesDownloaded: Long, totalBytes: Long) -> Unit) {
        val modelFile = File(context.filesDir, MODEL_FILE_NAME)
        val partialFile = File(context.filesDir, "$MODEL_FILE_NAME.part")

        val client = OkHttpClient.Builder()
            .connectTimeout(30, TimeUnit.SECONDS)
            .readTimeout(5, TimeUnit.MINUTES)
            .build()

        val requestBuilder = Request.Builder().url(MODEL_DOWNLOAD_URL)

        // Support resuming a partial download
        if (partialFile.exists() && partialFile.length() > 0) {
            requestBuilder.header("Range", "bytes=${partialFile.length()}-")
            Log.i(TAG, "Resuming download from ${partialFile.length()} bytes")
        }

        val response = client.newCall(requestBuilder.build()).execute()

        if (!response.isSuccessful && response.code != 206) {
            throw RuntimeException("Download failed: HTTP ${response.code}")
        }

        val body = response.body ?: throw RuntimeException("Empty response body")

        val isResuming = response.code == 206
        val contentLength = body.contentLength()
        val resumedBytes = if (isResuming) partialFile.length() else 0L
        val totalBytes = if (contentLength > 0) contentLength + resumedBytes else -1L

        FileOutputStream(partialFile, isResuming).use { output ->
            val buffer = ByteArray(8192)
            var bytesRead: Int
            var downloaded = resumedBytes

            body.byteStream().use { input ->
                while (input.read(buffer).also { bytesRead = it } != -1) {
                    output.write(buffer, 0, bytesRead)
                    downloaded += bytesRead
                    onProgress(downloaded, totalBytes)
                }
            }
        }

        partialFile.renameTo(modelFile)
        Log.i(TAG, "Model downloaded successfully")
    }

    fun generate(prompt: String): String {
        if (!modelLoaded) {
            return "Model not loaded. Please wait for the download to complete."
        }

        try {
            val formattedPrompt = formatPrompt(prompt)

            return generatePlaceholderResponse(prompt)
        } catch (e: Exception) {
            Log.e(TAG, "Error generating response", e)
            return "Error: ${e.message}"
        }
    }

    private fun formatPrompt(userMessage: String): String {
        return """<|im_start|>system
You are Qwen3-4B, a helpful AI assistant.<|im_end|>
<|im_start|>user
$userMessage<|im_end|>
<|im_start|>assistant
""".trimIndent()
    }

    private fun generatePlaceholderResponse(prompt: String): String {
        return """This is a placeholder response. To enable actual Qwen3-4B inference:

1. Integrate with an inference engine:
   - Option A: MLC LLM (recommended for mobile) - https://mlc.ai/mlc-llm/
   - Option B: llama.cpp with Android NDK
   - Option C: MediaPipe LLM Inference API

2. Implement native methods in C++ and expose via JNI

Your message was: "$prompt"

The model has been downloaded. Next step: integrate a GGUF inference engine!""".trimIndent()
    }
}
