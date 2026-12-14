package org.futo.voiceinput.shared.whisper

import android.content.Context
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.launch
import org.futo.voiceinput.shared.types.ModelLoader
import org.futo.voiceinput.shared.types.Residency
import org.futo.voiceinput.shared.types.SpeechModel


class ModelManager(
    val context: Context
) {
    private class Loaded(val model: SpeechModel, val residency: Residency)

    private val loadedModels: HashMap<Any, Loaded> = hashMapOf()
    private val closeScope = CoroutineScope(SupervisorJob() + Dispatchers.Default)

    @Synchronized
    fun obtainModel(model: ModelLoader): SpeechModel {
        val key = model.key(context)
        return loadedModels.getOrPut(key) {
            Loaded(model.load(context), model.residency)
        }.model
    }

    @Synchronized
    fun cancelAll() {
        loadedModels.forEach {
            it.value.model.cancel()
        }
    }

    // Closes every ReleaseAfterUse model. Safe to call when none are loaded, and from a cancelled coroutine.
    @Synchronized
    fun releaseAfterUse() {
        val released = loadedModels.filterValues { it.residency == Residency.ReleaseAfterUse }
        loadedModels.keys.removeAll(released.keys)

        for (entry in released.values) {
            entry.model.cancel()
            closeScope.launch { entry.model.close() }
        }
    }

    suspend fun cleanUp() {
        val models = synchronized(this) {
            loadedModels.values.toList().also { loadedModels.clear() }
        }

        for (entry in models) {
            entry.model.cancel()
            entry.model.close()
        }
    }
}
