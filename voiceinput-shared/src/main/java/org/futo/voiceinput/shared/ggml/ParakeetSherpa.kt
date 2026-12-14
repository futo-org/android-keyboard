package org.futo.voiceinput.shared.ggml

import com.k2fsa.sherpa.onnx.OfflineModelConfig
import com.k2fsa.sherpa.onnx.OfflineRecognizer
import com.k2fsa.sherpa.onnx.OfflineRecognizerConfig
import com.k2fsa.sherpa.onnx.OfflineTransducerModelConfig
import androidx.annotation.Keep
import kotlinx.coroutines.DelicateCoroutinesApi
import kotlinx.coroutines.newSingleThreadContext
import kotlinx.coroutines.withContext
import org.futo.voiceinput.shared.types.SpeechModel
import java.io.File

@OptIn(DelicateCoroutinesApi::class)
private val parakeetContext = newSingleThreadContext("parakeet-sherpa-inference")

private const val SAMPLE_RATE = 16000

@Keep
class ParakeetSherpa(dir: File) : SpeechModel {
    @Volatile
    private var cancelled = false
    private var recognizer: OfflineRecognizer? = OfflineRecognizer(
        null,
        OfflineRecognizerConfig(
            modelConfig = OfflineModelConfig(
                transducer = OfflineTransducerModelConfig(
                    encoder = File(dir, "encoder.int8.onnx").absolutePath,
                    decoder = File(dir, "decoder.int8.onnx").absolutePath,
                    joiner = File(dir, "joiner.int8.onnx").absolutePath,
                ),
                tokens = File(dir, "tokens.txt").absolutePath,
                modelType = "nemo_transducer",
                numThreads = 4,
            ),
            decodingMethod = "greedy_search",
        )
    )

    override suspend fun infer(
        samples: FloatArray,
        prompt: String,
        languages: Array<String>,
        bailLanguages: Array<String>,
        decodingMode: DecodingMode,
        suppressNonSpeechTokens: Boolean,
        partialResultCallback: (String) -> Unit
    ): String = withContext(parakeetContext) {
        val recognizer = recognizer
            ?: throw IllegalStateException("ParakeetSherpa has already been closed, cannot infer")

        if (cancelled) throw InferenceCancelledException()
        val stream = recognizer.createStream()
        val text = try {
            stream.acceptWaveform(samples, SAMPLE_RATE)
            recognizer.decode(stream)
            recognizer.getResult(stream).text.trim()
        } finally {
            stream.release()
        }

        if (cancelled) throw InferenceCancelledException()
        text
    }

    override fun cancel() {
        cancelled = true
    }

    override suspend fun close() = withContext(parakeetContext) {
        recognizer?.release()
        recognizer = null
        purgeNative()
    }

    // The allocator keeps freed model memory resident unless told to return it.
    private external fun purgeNative()
}
