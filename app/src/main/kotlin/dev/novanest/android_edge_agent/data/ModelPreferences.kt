package dev.novanest.android_edge_agent.data

import android.content.Context
import androidx.core.content.edit
import dagger.hilt.android.qualifiers.ApplicationContext
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class ModelPreferences @Inject constructor(
    @ApplicationContext context: Context,
) {
    private val prefs = context.getSharedPreferences("model_prefs", Context.MODE_PRIVATE)

    var modelPath: String?
        get() = prefs.getString(KEY_MODEL_PATH, DEFAULT_MODEL_PATH)
        set(value) = prefs.edit { putString(KEY_MODEL_PATH, value) }

    companion object {
        private const val KEY_MODEL_PATH = "model_path"
        private const val DEFAULT_MODEL_PATH = "/data/local/tmp/gemma-2b-it-cpu-int4.bin"
    }
}
