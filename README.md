# Qwen3 Chat — Personal On-Device AI

A personal AI assistant that runs entirely on your Android device. Install the APK, the model downloads automatically on first launch, and you're chatting — no cloud, no API keys, fully private.

Powered by [Qwen3.5-4B](https://huggingface.co/Jackrong/Qwen3.5-4B-Claude-4.6-Opus-Reasoning-Distilled-GGUF) (Q4_K_M quantization) running locally via [llama.cpp](https://github.com/ggerganov/llama.cpp).

## Quick Start

```bash
git clone --recurse-submodules https://github.com/dankphael/experiment.git
cd experiment/qwen3-android-app
./gradlew assembleDebug
adb install app/build/outputs/apk/debug/app-debug.apk
```

See [qwen3-android-app/README.md](qwen3-android-app/README.md) for full build instructions, requirements, and troubleshooting.

## License

MIT License
