#include <jni.h>
#include <android/log.h>
#include <string>
#include <vector>
#include <thread>

#include "llama.h"

#define TAG "LlamaJNI"
#define LOGI(...) __android_log_print(ANDROID_LOG_INFO,  TAG, __VA_ARGS__)
#define LOGE(...) __android_log_print(ANDROID_LOG_ERROR, TAG, __VA_ARGS__)

extern "C" {

JNIEXPORT void JNICALL
Java_com_example_qwen3chat_LlamaEngine_nativeInit(JNIEnv *, jobject) {
    llama_backend_init();
    LOGI("llama backend initialized");
}

JNIEXPORT jlong JNICALL
Java_com_example_qwen3chat_LlamaEngine_nativeLoadModel(JNIEnv *env, jobject, jstring jpath) {
    const char *path = env->GetStringUTFChars(jpath, nullptr);

    auto params = llama_model_default_params();
    params.n_gpu_layers = 0;

    LOGI("Loading model from: %s", path);
    llama_model *model = llama_model_load_from_file(path, params);
    env->ReleaseStringUTFChars(jpath, path);

    if (!model) {
        LOGE("Failed to load model");
        return 0;
    }

    LOGI("Model loaded successfully");
    return reinterpret_cast<jlong>(model);
}

JNIEXPORT jstring JNICALL
Java_com_example_qwen3chat_LlamaEngine_nativeGenerate(
        JNIEnv *env, jobject, jlong model_ptr, jstring jprompt, jint max_tokens, jfloat temperature) {

    auto *model = reinterpret_cast<llama_model *>(model_ptr);
    const char *prompt = env->GetStringUTFChars(jprompt, nullptr);
    const int prompt_len = env->GetStringUTFLength(jprompt);

    const llama_vocab *vocab = llama_model_get_vocab(model);

    auto ctx_params = llama_context_default_params();
    ctx_params.n_ctx = 4096;
    ctx_params.n_batch = 512;

    int n_threads = (int) std::thread::hardware_concurrency();
    if (n_threads < 1) n_threads = 4;
    if (n_threads > 8) n_threads = 8;
    ctx_params.n_threads = n_threads;
    ctx_params.n_threads_batch = n_threads;

    llama_context *ctx = llama_init_from_model(model, ctx_params);
    if (!ctx) {
        env->ReleaseStringUTFChars(jprompt, prompt);
        LOGE("Failed to create context");
        return env->NewStringUTF("[Error: failed to create inference context]");
    }

    // Tokenize
    int n_tokens = -llama_tokenize(vocab, prompt, prompt_len, nullptr, 0, true, true);
    std::vector<llama_token> tokens(n_tokens);
    llama_tokenize(vocab, prompt, prompt_len, tokens.data(), tokens.size(), true, true);
    env->ReleaseStringUTFChars(jprompt, prompt);

    LOGI("Prompt tokenized: %d tokens", n_tokens);

    // Evaluate prompt
    if (llama_decode(ctx, llama_batch_get_one(tokens.data(), tokens.size())) != 0) {
        llama_free(ctx);
        LOGE("Failed to evaluate prompt");
        return env->NewStringUTF("[Error: failed to process prompt]");
    }

    // Set up sampler chain: top-k -> top-p -> temperature -> dist
    auto sparams = llama_sampler_chain_default_params();
    llama_sampler *sampler = llama_sampler_chain_init(sparams);
    llama_sampler_chain_add(sampler, llama_sampler_init_top_k(40));
    llama_sampler_chain_add(sampler, llama_sampler_init_top_p(0.95f, 1));
    llama_sampler_chain_add(sampler, llama_sampler_init_temp(temperature));
    llama_sampler_chain_add(sampler, llama_sampler_init_dist(LLAMA_DEFAULT_SEED));

    // Generate tokens
    std::string result;
    for (int i = 0; i < max_tokens; i++) {
        llama_token new_token = llama_sampler_sample(sampler, ctx, -1);

        if (llama_vocab_is_eog(vocab, new_token)) {
            break;
        }

        char buf[256];
        int n = llama_token_to_piece(vocab, new_token, buf, sizeof(buf), 0, false);
        if (n > 0) {
            result.append(buf, n);
        }

        if (llama_decode(ctx, llama_batch_get_one(&new_token, 1)) != 0) {
            LOGE("Failed to decode token at step %d", i);
            break;
        }
    }

    LOGI("Generated %zu chars", result.size());

    llama_sampler_free(sampler);
    llama_free(ctx);

    return env->NewStringUTF(result.c_str());
}

JNIEXPORT void JNICALL
Java_com_example_qwen3chat_LlamaEngine_nativeFreeModel(JNIEnv *, jobject, jlong model_ptr) {
    auto *model = reinterpret_cast<llama_model *>(model_ptr);
    if (model) {
        llama_model_free(model);
        LOGI("Model freed");
    }
}

JNIEXPORT void JNICALL
Java_com_example_qwen3chat_LlamaEngine_nativeCleanup(JNIEnv *, jobject) {
    llama_backend_free();
    LOGI("llama backend freed");
}

} // extern "C"
