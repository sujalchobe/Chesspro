package com.example.coach

import android.content.Context
import android.net.Uri
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import okhttp3.OkHttpClient
import okhttp3.Request
import java.io.File
import java.io.FileOutputStream
import java.util.concurrent.ConcurrentHashMap
import java.util.concurrent.TimeUnit

enum class ModelCategory(val folderName: String, val label: String) {
    LLM_LITERT("llm", "LiteRT-LM (.litertlm)"),
    LLM_GGUF("llm", "llama.cpp (.gguf)"),
    TTS_SHERPA("tts", "Sherpa-ONNX (.onnx)")
}

data class ManagedModelSpec(
    val id: String,
    val title: String,
    val subtitle: String,
    val category: ModelCategory,
    val fileName: String,
    val downloadUrl: String,
    val approxSizeMb: Int,
    val license: String
)

data class ModelDownloadState(
    val modelId: String,
    val isDownloading: Boolean = false,
    val isInstalled: Boolean = false,
    val downloadedBytes: Long = 0L,
    val totalBytes: Long = 0L,
    val localPath: String = "",
    val errorMessage: String? = null
) {
    val progressFraction: Float
        get() = if (totalBytes > 0L) (downloadedBytes.toFloat() / totalBytes.toFloat()).coerceIn(0f, 1f) else 0f
}

class ModelAssetManager(
    private val context: Context,
    private val scope: CoroutineScope
) {
    private val client = OkHttpClient.Builder()
        .connectTimeout(15, TimeUnit.SECONDS)
        .readTimeout(60, TimeUnit.SECONDS)
        .followRedirects(true)
        .build()

    val catalog: List<ManagedModelSpec> = listOf(
        ManagedModelSpec(
            id = "lfm3_litertlm",
            title = "LiquidAI LFM3-1.7B (LiteRT-LM)",
            subtitle = "Primary GPU OpenCL / CPU 4-bit quantized local Chess Coach runtime",
            category = ModelCategory.LLM_LITERT,
            fileName = "LFM3-1.7B-Q4.litertlm",
            downloadUrl = "https://huggingface.co/LiquidAI/LFM3-1.7B/resolve/main/LFM3-1.7B-Q4.litertlm",
            approxSizeMb = 1020,
            license = "LFM Open License v1.0"
        ),
        ManagedModelSpec(
            id = "lfm3_gguf_q4km",
            title = "LiquidAI LFM3-1.7B (GGUF Q4_K_M)",
            subtitle = "Secondary Vulkan / ARM64 CPU quantization for llama.cpp backend",
            category = ModelCategory.LLM_GGUF,
            fileName = "LFM3-1.7B-Q4_K_M.gguf",
            downloadUrl = "https://huggingface.co/LiquidAI/LFM3-1.7B-GGUF/resolve/main/LFM3-1.7B-Q4_K_M.gguf",
            approxSizeMb = 1080,
            license = "LFM Open License v1.0"
        ),
        ManagedModelSpec(
            id = "sherpa_kokoro_82m",
            title = "Sherpa-ONNX Kokoro-82M Neural Voice",
            subtitle = "Multi-speaker high-fidelity offline neural TTS pack",
            category = ModelCategory.TTS_SHERPA,
            fileName = "kokoro-en-v0_19.onnx",
            downloadUrl = "https://github.com/k2-fsa/sherpa-onnx/releases/download/tts-models/kokoro-en-v0_19.tar.bz2",
            approxSizeMb = 310,
            license = "Apache-2.0"
        ),
        ManagedModelSpec(
            id = "sherpa_piper_lessac",
            title = "Sherpa-ONNX Piper Lessac (Fast)",
            subtitle = "Ultra-low-latency streaming voice for bullet & blitz alerts",
            category = ModelCategory.TTS_SHERPA,
            fileName = "vits-piper-en_US-lessac-medium.onnx",
            downloadUrl = "https://github.com/k2-fsa/sherpa-onnx/releases/download/tts-models/vits-piper-en_US-lessac-medium.tar.bz2",
            approxSizeMb = 64,
            license = "MIT / Apache-2.0"
        )
    )

    private val activeJobs = ConcurrentHashMap<String, Job>()
    private val _states = MutableStateFlow<Map<String, ModelDownloadState>>(emptyMap())
    val states: StateFlow<Map<String, ModelDownloadState>> = _states.asStateFlow()

    init {
        refreshInstalledStates()
    }

    fun refreshInstalledStates() {
        val map = LinkedHashMap<String, ModelDownloadState>()
        for (spec in catalog) {
            val file = targetFileFor(spec)
            val exists = file.exists() && file.length() > 0L
            map[spec.id] = ModelDownloadState(
                modelId = spec.id,
                isInstalled = exists,
                downloadedBytes = if (exists) file.length() else 0L,
                totalBytes = if (exists) file.length() else spec.approxSizeMb * 1024L * 1024L,
                localPath = if (exists) file.absolutePath else ""
            )
        }
        _states.value = map
    }

    fun startDownload(modelId: String, onCompleted: (String) -> Unit = {}) {
        val spec = catalog.firstOrNull { it.id == modelId } ?: return
        if (activeJobs[modelId]?.isActive == true) return

        val job = scope.launch(Dispatchers.IO) {
            val outFile = targetFileFor(spec)
            outFile.parentFile?.mkdirs()
            val partFile = File(outFile.parentFile, "${outFile.name}.part")

            updateState(modelId) { it.copy(isDownloading = true, errorMessage = null, downloadedBytes = 0L) }

            try {
                val request = Request.Builder()
                    .url(spec.downloadUrl)
                    .header("User-Agent", "ACAS-Mobile-Android/1.0")
                    .build()

                client.newCall(request).execute().use { response ->
                    if (!response.isSuccessful) {
                        throw IllegalStateException("HTTP ${response.code}: Use SAF Import or verify model URL access.")
                    }
                    val body = response.body ?: throw IllegalStateException("Empty response body")
                    val total = body.contentLength().takeIf { it > 0L } ?: (spec.approxSizeMb * 1024L * 1024L)

                    body.byteStream().use { input ->
                        FileOutputStream(partFile).use { output ->
                            val buffer = ByteArray(16 * 1024)
                            var copied = 0L
                            var lastReport = 0L
                            while (true) {
                                val read = input.read(buffer)
                                if (read == -1) break
                                output.write(buffer, 0, read)
                                copied += read
                                val now = System.currentTimeMillis()
                                if (now - lastReport > 200L) {
                                    lastReport = now
                                    updateState(modelId) {
                                        it.copy(isDownloading = true, downloadedBytes = copied, totalBytes = total)
                                    }
                                }
                            }
                        }
                    }

                    if (outFile.exists()) outFile.delete()
                    partFile.renameTo(outFile)
                    updateState(modelId) {
                        it.copy(
                            isDownloading = false,
                            isInstalled = true,
                            downloadedBytes = outFile.length(),
                            totalBytes = outFile.length(),
                            localPath = outFile.absolutePath,
                            errorMessage = null
                        )
                    }
                    onCompleted(outFile.absolutePath)
                }
            } catch (ce: CancellationException) {
                partFile.delete()
                updateState(modelId) { it.copy(isDownloading = false, errorMessage = "Download cancelled") }
                throw ce
            } catch (e: Exception) {
                partFile.delete()
                updateState(modelId) {
                    it.copy(isDownloading = false, errorMessage = e.message ?: "Download failed. Use SAF Import.")
                }
            } finally {
                activeJobs.remove(modelId)
            }
        }
        activeJobs[modelId] = job
    }

    fun cancelDownload(modelId: String) {
        activeJobs[modelId]?.cancel()
        activeJobs.remove(modelId)
    }

    fun deleteModel(modelId: String) {
        cancelDownload(modelId)
        val spec = catalog.firstOrNull { it.id == modelId }
        if (spec != null) targetFileFor(spec).delete()
        refreshInstalledStates()
    }

    suspend fun importLocalModelFromUri(
        uri: Uri,
        fileNameHint: String,
        targetCategory: ModelCategory
    ): Result<String> = withContext(Dispatchers.IO) {
        runCatching {
            val cleanName = fileNameHint.replace(Regex("[^a-zA-Z0-9._-]"), "_")
                .ifBlank { "imported_model_${System.currentTimeMillis()}.bin" }
            val dir = File(context.filesDir, "models/${targetCategory.folderName}")
            dir.mkdirs()
            val dest = File(dir, cleanName)
            context.contentResolver.openInputStream(uri)?.use { input ->
                FileOutputStream(dest).use { output -> input.copyTo(output, bufferSize = 32 * 1024) }
            } ?: throw IllegalStateException("Unable to open selected file")
            refreshInstalledStates()
            dest.absolutePath
        }
    }

    fun findBestInstalledLlmPath(): String? {
        val litert = targetFileFor(catalog[0])
        if (litert.exists() && litert.length() > 1024L) return litert.absolutePath
        val gguf = targetFileFor(catalog[1])
        if (gguf.exists() && gguf.length() > 1024L) return gguf.absolutePath
        val llmDir = File(context.filesDir, "models/llm")
        return llmDir.listFiles()?.firstOrNull {
            it.isFile && (it.name.endsWith(".litertlm") || it.name.endsWith(".gguf")) && it.length() > 1024L
        }?.absolutePath
    }

    fun findBestInstalledSherpaVoicePath(): String? {
        val ttsDir = File(context.filesDir, "models/tts")
        return ttsDir.listFiles()?.firstOrNull {
            it.isFile && (it.name.endsWith(".onnx") || it.name.endsWith(".tar.bz2")) && it.length() > 1024L
        }?.absolutePath
    }

    private fun targetFileFor(spec: ManagedModelSpec): File {
        return File(File(context.filesDir, "models/${spec.category.folderName}"), spec.fileName)
    }

    private fun updateState(modelId: String, transform: (ModelDownloadState) -> ModelDownloadState) {
        _states.update { current ->
            val prev = current[modelId] ?: ModelDownloadState(modelId = modelId)
            current + (modelId to transform(prev))
        }
    }
}
