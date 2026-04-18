#include <jni.h>
#include <string>
#include <android/log.h>

#define LOG_TAG "EdgeAgentLLM"
#define LOGI(...) __android_log_print(ANDROID_LOG_INFO, LOG_TAG, __VA_ARGS__)

/**
 * JNI bridge stub for LiteRT-LM C++ integration.
 *
 * TODO: Implement the following functions once the LiteRT-LM C++ SDK is available:
 * Reference: https://developers.google.com/ai-edge/litert/inference
 *
 * Integration checklist:
 * 1. Include LiteRT-LM headers (litert_lm/litert_lm_inference.h)
 * 2. Implement nativeInit() to load the model from the given file path
 * 3. Implement nativeGenerate() to run inference and return token strings
 * 4. Implement nativeClose() to free model resources
 * 5. Update CMakeLists.txt to link against the LiteRT-LM shared library
 */

extern "C" {

/**
 * Initialize the LiteRT-LM model from a file path.
 * TODO: Replace stub with actual LiteRT-LM model loading.
 */
JNIEXPORT jlong JNICALL
Java_dev_novanest_edgeagent_llmengine_GemmaInferenceEngine_nativeInit(
        JNIEnv* env,
        jobject /* this */,
        jstring modelPath) {
    const char* path = env->GetStringUTFChars(modelPath, nullptr);
    LOGI("nativeInit: stub called with path=%s", path);
    env->ReleaseStringUTFChars(modelPath, path);
    // TODO: Create and return a pointer to the LiteRT-LM inference session.
    return 0L;
}

/**
 * Generate a response token string from a prompt.
 * TODO: Replace stub with LiteRT-LM inference call.
 */
JNIEXPORT jstring JNICALL
Java_dev_novanest_edgeagent_llmengine_GemmaInferenceEngine_nativeGenerate(
        JNIEnv* env,
        jobject /* this */,
        jlong sessionPtr,
        jstring prompt) {
    LOGI("nativeGenerate: stub called (session=%ld)", (long)sessionPtr);
    // TODO: Call LiteRT-LM session to generate tokens from the prompt.
    return env->NewStringUTF("[stub]");
}

/**
 * Release the LiteRT-LM inference session and free memory.
 * TODO: Call the LiteRT-LM session destructor here.
 */
JNIEXPORT void JNICALL
Java_dev_novanest_edgeagent_llmengine_GemmaInferenceEngine_nativeClose(
        JNIEnv* env,
        jobject /* this */,
        jlong sessionPtr) {
    LOGI("nativeClose: stub called (session=%ld)", (long)sessionPtr);
    // TODO: Delete the LiteRT-LM inference session object.
}

} // extern "C"
