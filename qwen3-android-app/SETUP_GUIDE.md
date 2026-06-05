# Quick Setup Guide: Bundle Model in APK

## Yes, you can bundle the model directly in the APK!

The app is now configured to automatically include the quantized model file inside the APK. Here's how:

## Step-by-Step

### 1. Download the Model
```bash
# Example: Download from HuggingFace (replace with actual URL)
wget https://huggingface.co/YOUR_MODEL/qwen3-4b-q4_k_m.gguf
```

### 2. Place in Assets Folder
```bash
# Copy to the assets directory
cp qwen3-4b-q4_k_m.gguf /workspace/qwen3-android-app/app/src/main/assets/
```

### 3. Build the APK
```bash
cd /workspace/qwen3-android-app
./gradlew assembleDebug
```

### 4. Install & Run
```bash
adb install app/build/outputs/apk/debug/app-debug.apk
```

**That's it!** On first launch, the app will:
1. Check if the model exists in internal storage
2. If not, automatically copy it from assets (bundled in APK)
3. Load the model for inference

## Important Notes

### APK Size
- Your APK will be: **Model size (~2.5GB for Q4_K_M) + ~50MB app** = ~2.55GB
- This is a large file! Make sure you have enough space.

### Large File Support
The `build.gradle.kts` already includes:
```kotlin
aaptOptions {
    noCompress("gguf")
}
```
This allows files >100MB in the APK without compression issues.

### Installation Methods
Since the APK is large:
- Use `adb install` directly (recommended)
- Transfer via USB and install manually
- Host on a server and download via browser

## Alternative: Download on First Launch

If bundling makes the APK too large, you can modify `QwenModel.kt` to download the model from a URL on first run instead. This keeps the APK small but requires internet for first setup.

## Troubleshooting

### "File too large" error during build
- Ensure `noCompress("gguf")` is in build.gradle.kts ✓ (already added)

### App crashes on startup
- Check LogCat for errors
- Verify model file name matches: `qwen3-4b-q4_k_m.gguf`
- Ensure sufficient storage space on device

### Out of memory during inference
- Use more aggressive quantization (Q3_K_M)
- Close other apps
- Newer devices with more RAM perform better
