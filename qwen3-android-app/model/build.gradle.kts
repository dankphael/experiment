plugins {
    id("com.android.asset-pack")
}

android {
    namespace = "com.example.qwen3chat.model"
    compileSdk = 34
    
    defaultConfig {
        minSdk = 26
    }
    
    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_17
        targetCompatibility = JavaVersion.VERSION_17
    }
    
    // Configure asset pack delivery type
    // "install-time": Downloaded during app installation (recommended for essential models)
    // "fast-follow": Downloaded immediately after install (for large optional content)
    // "on-demand": Downloaded when needed (best for very large models)
    assetPackName = "model"
    deliveryType = "install-time"
}
