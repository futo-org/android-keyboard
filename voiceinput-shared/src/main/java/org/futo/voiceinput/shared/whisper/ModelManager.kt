package org.futo.voiceinput.shared.whisper

import android.content.Context
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.launch
import org.futo.voiceinput.shared.types.ModelLoader
import org.futo.voiceinput.shared.types.Residency
import org.futo.voiceinput.shared.types.SpeechModel
import java.util.concurrent.ConcurrentHashMap


class ModelManager(
    val context: Context
) {
    private class Loaded(val model: SpeechModel, val residency: Residency)

    // Only loading takes loadLock. cancelAll and releaseAfterUse run on the main thread
    // from AudioRecognizer.reset() and must not wait out a multi-second model load.
    private val loadedModels = ConcurrentHashMap<Any, Loaded>()
    private val loadLock = Any()
    private val closeScope = CoroutineScope(SupervisorJob() + Dispatchers.Default)

    fun obtainModel(model: ModelLoader): SpeechModel {
        val key = model.key(context)
        loadedModels[key]?.let { return it.model }

        synchronized(loadLock) {
            return loadedModels.getOrPut(key) {
                Loaded(model.load(context), model.residency)
            }.model
        }
    }

    fun cancelAll() {
        loadedModels.values.forEach { it.model.cancel() }
    }

    // Closes every ReleaseAfterUse model. Safe to call when none are loaded, and from a cancelled coroutine.
    // A load still in flight is released by its caller once it finishes (see AudioRecognizer.startRecording).
    fun releaseAfterUse() {
        for ((key, entry) in loadedModels) {
            if (entry.residency != Residency.ReleaseAfterUse || !loadedModels.remove(key, entry)) continue
            entry.model.cancel()
            closeScope.launch { entry.model.close() }
        }
    }

    suspend fun cleanUp() {
        val models = loadedModels.keys.mapNotNull { loadedModels.remove(it) }

        for (entry in models) {
            entry.model.cancel()
            entry.model.close()
        }
    }
}
