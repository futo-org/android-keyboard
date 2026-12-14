package org.futo.voiceinput.shared.types

import org.futo.voiceinput.shared.ggml.BailLanguageException
import org.futo.voiceinput.shared.ggml.DecodingMode
import org.futo.voiceinput.shared.ggml.InferenceCancelledException

interface SpeechModel {
    // An engine ignores the parameters it cannot use.
    @Throws(BailLanguageException::class, InferenceCancelledException::class)
    suspend fun infer(
        samples: FloatArray, // 16 kHz mono
        prompt: String,
        languages: Array<String>,
        bailLanguages: Array<String>,
        decodingMode: DecodingMode,
        suppressNonSpeechTokens: Boolean,
        partialResultCallback: (String) -> Unit
    ): String

    fun cancel()
    suspend fun close()
}

enum class Residency {
    // Stays in memory for the life of the ModelManager.
    KeepLoaded,

    // Closed as soon as a dictation ends.
    ReleaseAfterUse
}
