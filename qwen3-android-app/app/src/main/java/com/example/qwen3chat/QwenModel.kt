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

    private var modelPtr: Long = 0

    val isReady: Boolean get() = modelPtr != 0L

    fun isModelDownloaded(): Boolean {
        val modelFile = File(context.filesDir, MODEL_FILE_NAME)
        return modelFile.exists() && modelFile.length() > 0
    }

    fun downloadModel(onProgress: (bytesDownloaded: Long, totalBytes: Long) -> Unit) {
        val modelFile = File(context.filesDir, MODEL_FILE_NAME)
        val partialFile = File(context.filesDir, "$MODEL_FILE_NAME.part")

        val client = OkHttpClient.Builder()
            .connectTimeout(30, TimeUnit.SECONDS)
            .readTimeout(5, TimeUnit.MINUTES)
            .build()

        val requestBuilder = Request.Builder().url(MODEL_DOWNLOAD_URL)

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

    fun loadModel() {
        val modelFile = File(context.filesDir, MODEL_FILE_NAME)
        if (!modelFile.exists()) {
            throw IllegalStateException("Model file not found. Call downloadModel() first.")
        }

        LlamaEngine.nativeInit()
        modelPtr = LlamaEngine.nativeLoadModel(modelFile.absolutePath)

        if (modelPtr == 0L) {
            throw RuntimeException("Failed to load model into memory")
        }

        Log.i(TAG, "Model loaded into memory successfully")
    }

    fun generate(messages: List<ChatMessage>): String {
        if (modelPtr == 0L) {
            return "Model not loaded."
        }

        val prompt = buildPrompt(messages)
        return LlamaEngine.nativeGenerate(modelPtr, prompt, 1024, 0.7f)
    }

    private fun buildPrompt(messages: List<ChatMessage>): String {
        val sb = StringBuilder()
        sb.append("<|im_start|>system\nYou are a helpful AI assistant.<|im_end|>\n")
        for (msg in messages) {
            val role = if (msg.isUser) "user" else "assistant"
            sb.append("<|im_start|>$role\n${msg.text}<|im_end|>\n")
        }
        sb.append("<|im_start|>assistant\n")
        return sb.toString()
    }

    fun close() {
        if (modelPtr != 0L) {
            LlamaEngine.nativeFreeModel(modelPtr)
            modelPtr = 0
        }
        LlamaEngine.nativeCleanup()
    }
}
