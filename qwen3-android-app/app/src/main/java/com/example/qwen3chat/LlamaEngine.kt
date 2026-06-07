package com.example.qwen3chat

object LlamaEngine {

    init {
        System.loadLibrary("llama-jni")
    }

    external fun nativeInit()
    external fun nativeLoadModel(path: String): Long
    external fun nativeGenerate(modelPtr: Long, prompt: String, maxTokens: Int, temperature: Float): String
    external fun nativeFreeModel(modelPtr: Long)
    external fun nativeCleanup()
}
