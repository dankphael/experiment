# Qwen3 Chat

A personal AI assistant that runs entirely on your Android device. The app downloads a quantized Qwen3.5-4B model on first launch and runs inference locally — no cloud, no API keys, fully private.

## Features

- Lightweight APK (~5MB) — the model downloads automatically on first launch
- Runs fully offline after initial setup
- Private by design — no data leaves your device
- Clean Material Design chat interface
- Supports download resume if interrupted

## How It Works

1. Install the APK
2. On first launch, the app downloads the quantized model (~2.5GB) from Hugging Face
3. Once downloaded, everything runs locally on-device
4. The model is cached — subsequent launches are instant

## Project Structure

```
qwen3-android-app/
├── app/src/main/
│   ├── java/com/example/qwen3chat/
│   │   ├── MainActivity.kt      # Chat UI and download flow
│   │   ├── ChatAdapter.kt       # RecyclerView adapter
│   │   ├── ChatMessage.kt       # Message data class
│   │   └── QwenModel.kt         # Model download and inference
│   ├── res/                     # Layouts, drawables, themes
│   └── AndroidManifest.xml
├── build.gradle.kts
└── settings.gradle.kts
```

## Building & Installing

### Prerequisites
- Android Studio (or just the Android SDK command-line tools)
- JDK 17+

### Build the APK

```bash
cd qwen3-android-app
./gradlew assembleDebug
```

The APK will be at `app/build/outputs/apk/debug/app-debug.apk`.

### Install on your phone

**Option A: USB with ADB**
```bash
adb install app/build/outputs/apk/debug/app-debug.apk
```

**Option B: Transfer manually**
1. Copy the APK to your phone (USB, Google Drive, email it to yourself, etc.)
2. On your phone, go to **Settings > Security** and enable **Install from Unknown Sources**
3. Open the APK file and tap **Install**

**Option C: Android Studio**
1. Open the project in Android Studio
2. Connect your phone via USB (enable USB Debugging in Developer Options)
3. Click the **Run** button

### First launch
The app will download the model (~2.5GB) over WiFi on first launch. After that it works fully offline.

## Model

Uses [Qwen3.5-4B-Claude-4.6-Opus-Reasoning-Distilled](https://huggingface.co/Jackrong/Qwen3.5-4B-Claude-4.6-Opus-Reasoning-Distilled-GGUF) in Q4_K_M quantization (GGUF format). Downloaded to the app's internal storage on first launch.

## Next Steps

The app currently has a placeholder for inference. To enable actual model execution, integrate one of:

1. **MLC LLM** — Best mobile performance, supports GGUF ([mlc.ai/mlc-llm](https://mlc.ai/mlc-llm/))
2. **llama.cpp** — Mature and well-tested, requires NDK ([github.com/ggerganov/llama.cpp](https://github.com/ggerganov/llama.cpp))
3. **MediaPipe LLM Inference** — Google's official solution, easy integration

## Troubleshooting

### Download fails or stalls
- Check your internet connection — the model is ~2.5GB
- Restart the app to resume the download from where it left off

### App crashes on launch
- Ensure at least 4GB of free storage on your device
- Check logcat for `QwenModel` errors

### Out of memory during inference
- Close other apps to free RAM
- Devices with 6GB+ RAM recommended

## License

MIT License
