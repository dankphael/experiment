# Qwen3-4B Android Chat App

A basic Android application that allows you to chat with a quantized version of Qwen3-4B locally on your device.

## Features

- Clean, modern Material Design UI
- Local inference (no internet required after setup)
- Support for quantized GGUF models (Q4_K_M recommended)
- Chat history in session

## Prerequisites

1. **Android Studio** (Arctic Fox or newer)
2. **Android SDK** (API 34)
3. **Quantized Qwen3-4B model** in GGUF format

## Setup Instructions

### Step 1: Download the Quantized Model

Download a quantized Qwen3-4B model in GGUF format from HuggingFace:
- Recommended: `qwen3-4b-q4_k_m.gguf` (Q4_K_M quantization)
- Alternative: `qwen3-4b-q5_k_m.gguf` (better quality, larger size)

Example sources:
- TheBloke's quantizations on HuggingFace
- Official Qwen repository

### Step 2: Place the Model File

After installing the app, place the model file in:
```
/sdcard/Android/data/com.example.qwen3chat/files/qwen3-4b-q4_k_m.gguf
```

You can do this via:
- ADB: `adb push qwen3-4b-q4_k_m.gguf /sdcard/Android/data/com.example.qwen3chat/files/`
- File manager on your device
- MTP connection to your computer

### Step 3: Integrate Inference Engine (Required for Actual Inference)

This project provides the UI and structure. To enable actual inference, you need to integrate one of these engines:

#### Option A: MLC LLM (Recommended)
- Visit: https://mlc.ai/mlc-llm/
- Follow their Android deployment guide
- Add their library as a dependency

#### Option B: llama.cpp Android Bindings
- Clone: https://github.com/ggerganov/llama.cpp
- Build for Android with NDK
- Create JNI bindings

#### Option C: MediaPipe LLM Inference
- Use Google's MediaPipe LLM Inference API
- Good for supported models

### Step 4: Build the APK

```bash
# Navigate to project directory
cd qwen3-android-app

# Build debug APK
./gradlew assembleDebug

# Build release APK (requires signing)
./gradlew assembleRelease
```

The APK will be in:
- Debug: `app/build/outputs/apk/debug/app-debug.apk`
- Release: `app/build/outputs/apk/release/app-release.apk`

### Step 5: Install on Device

```bash
adb install app/build/outputs/apk/debug/app-debug.apk
```

Or transfer the APK to your device and install manually.

## Project Structure

```
app/
├── src/main/
│   ├── java/com/example/qwen3chat/
│   │   ├── MainActivity.kt      # Main chat UI
│   │   ├── ChatAdapter.kt        # RecyclerView adapter
│   │   ├── ChatMessage.kt        # Message data class
│   │   └── QwenModel.kt          # Model wrapper (integrate inference here)
│   ├── res/
│   │   ├── layout/               # UI layouts
│   │   ├── drawable/             # Background drawables
│   │   └── values/               # Colors, strings, themes
│   └── AndroidManifest.xml
├── build.gradle.kts
└── proguard-rules.pro
```

## Customization

### Change Model Path
Edit `QwenModel.kt`:
```kotlin
private const val MODEL_FILE_NAME = "your-model-name.gguf"
```

### Adjust Generation Parameters
In `QwenModel.generate()`, modify:
- `maxTokens`: Maximum response length
- `temperature`: Creativity vs determinism

### Modify UI
Edit layouts in `res/layout/` and themes in `res/values/`

## Troubleshooting

### Model Not Loading
- Verify file path is correct
- Check file permissions
- Ensure sufficient storage space

### Out of Memory
- Use a more aggressive quantization (Q3_K_M)
- Close other apps
- Restart device

### Slow Inference
- Newer devices perform better
- Reduce maxTokens parameter
- Use Q4_K_M instead of Q5_K_M

## License

This project is provided as-is for educational purposes.

## Resources

- [Qwen3 Model](https://huggingface.co/Qwen)
- [GGUF Format](https://github.com/ggerganov/ggml/blob/master/docs/gguf.md)
- [MLC LLM](https://mlc.ai/mlc-llm/)
- [llama.cpp](https://github.com/ggerganov/llama.cpp)
