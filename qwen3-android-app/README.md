# Qwen3-4B Android Chat App

A native Android app that runs a quantized Qwen3-4B model locally on your device. The model is bundled directly inside the APK for one-step installation.

## Features

- 📱 Native Android app (Kotlin)
- 🤖 Runs quantized Qwen3-4B model locally (no internet required after install)
- 💬 Clean chat interface with Material Design
- 📦 Model bundled inside APK - single file installation
- ⚡ Optimized for mobile with GGUF quantization (Q4_K_M)

## Project Structure

```
qwen3-android-app/
├── app/
│   ├── src/main/
│   │   ├── java/com/example/qwen3chat/
│   │   │   ├── MainActivity.kt      # Main chat UI
│   │   │   ├── ChatAdapter.kt        # RecyclerView adapter for messages
│   │   │   ├── ChatMessage.kt        # Data class for chat messages
│   │   │   └── QwenModel.kt          # Model loading & inference wrapper
│   │   ├── assets/                   # Place model file here
│   │   │   └── qwen3-4b-q4_k_m.gguf  # Quantized model (you add this)
│   │   ├── res/                      # UI resources
│   │   └── AndroidManifest.xml
│   └── build.gradle.kts
└── build.gradle.kts
```

## Setup Instructions

### Step 1: Download the Quantized Model

Download the Qwen3-4B model in GGUF format (Q4_K_M quantization recommended):

```bash
# Example: Download from HuggingFace
wget https://huggingface.co/[USER]/Qwen3-4B-GGUF/resolve/main/qwen3-4b-q4_k_m.gguf
```

**Note:** Replace with the actual HuggingFace repository URL for Qwen3-4B GGUF models.

### Step 2: Add Model to Assets

Copy the downloaded model file to the assets folder:

```bash
cp qwen3-4b-q4_k_m.gguf /workspace/qwen3-android-app/app/src/main/assets/
```

The model should be ~2.3GB for Q4_K_M quantization.

### Step 3: Build the APK

Open the project in Android Studio or build via command line:

```bash
cd /workspace/qwen3-android-app
./gradlew assembleDebug
```

The APK will be generated at: `app/build/outputs/apk/debug/app-debug.apk`

**Important:** The final APK size will be ~2.5GB (app + model).

### Step 4: Install on Android Device

1. Transfer the APK to your Android device
2. Enable "Install from Unknown Sources" in settings
3. Tap the APK to install
4. Open the app and start chatting!

On first launch, the app will automatically copy the model from assets to internal storage.

## Technical Details

### Model Configuration

- **Format:** GGUF (llama.cpp format)
- **Quantization:** Q4_K_M (4-bit, best quality/size balance)
- **Size:** ~2.3GB compressed
- **Location:** Bundled in APK assets, copied to `/data/data/com.example.qwen3chat/files/` on first launch

### Build Configuration

The `build.gradle.kts` includes special configuration for large model files:

```kotlin
aaptOptions {
    noCompress("gguf")  // Disable compression for GGUF files
}
```

This prevents Android's build tools from compressing the model file, which:
- Speeds up first-launch copying
- Reduces memory usage during loading
- Is required for files >100MB

### Inference Engine Integration

The current code has a placeholder for inference. To enable actual model execution, integrate one of these engines:

1. **MLC LLM** (Recommended)
   - Best performance on mobile
   - https://mlc.ai/mlc-llm/
   - Supports GGUF models

2. **llama.cpp Android**
   - Mature, well-tested
   - Requires NDK integration
   - https://github.com/ggerganov/llama.cpp

3. **MediaPipe LLM Inference**
   - Google's official solution
   - Easy integration
   - Limited model support

## Next Steps

1. Add the model file to `app/src/main/assets/`
2. Integrate a GGUF inference engine (see above)
3. Implement JNI bindings for native inference
4. Build and test on device

## Troubleshooting

### APK Build Fails with "File too large"
- Ensure `noCompress("gguf")` is in build.gradle.kts
- Use Android Gradle Plugin 7.0+

### App Crashes on First Launch
- Check logcat for "Model not found" errors
- Verify model file exists in `app/src/main/assets/`
- Ensure sufficient storage space on device (~3GB free)

### Out of Memory Errors
- Use a more aggressive quantization (Q3_K_S)
- Increase heap size in AndroidManifest.xml
- Close other apps before running

## License

MIT License - Feel free to modify and distribute.
