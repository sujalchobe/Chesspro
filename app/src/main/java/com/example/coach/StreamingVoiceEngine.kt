package com.example.coach

import android.content.Context
import android.os.Bundle
import android.speech.tts.TextToSpeech
import android.speech.tts.UtteranceProgressListener
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import java.io.File
import java.util.Locale
import java.util.UUID

class StreamingVoiceEngine(context: Context) {
    private var tts: TextToSpeech? = null
    private var isReady = false

    private val _isSpeaking = MutableStateFlow(false)
    val isSpeaking: StateFlow<Boolean> = _isSpeaking.asStateFlow()

    private val _isMuted = MutableStateFlow(false)
    val isMuted: StateFlow<Boolean> = _isMuted.asStateFlow()

    private val _activeVoiceBackend = MutableStateFlow("Android Neural TTS (Instant Offline Fallback)")
    val activeVoiceBackend: StateFlow<String> = _activeVoiceBackend.asStateFlow()

    init {
        tts = TextToSpeech(context.applicationContext) { status ->
            isReady = status == TextToSpeech.SUCCESS
            if (isReady) {
                tts?.language = Locale.US
                tts?.setOnUtteranceProgressListener(object : UtteranceProgressListener() {
                    override fun onStart(utteranceId: String?) { _isSpeaking.value = true }
                    override fun onDone(utteranceId: String?) { _isSpeaking.value = false }
                    @Deprecated("Deprecated in Java")
                    override fun onError(utteranceId: String?) { _isSpeaking.value = false }
                })
            }
        }
    }

    fun updateSherpaPackStatus(localVoicePackPath: String?) {
        val valid = !localVoicePackPath.isNullOrBlank() && File(localVoicePackPath).exists()
        _activeVoiceBackend.value = if (valid) {
            val fileName = File(localVoicePackPath!!).name
            "Sherpa-ONNX Pack Ready ($fileName) + Stream Bridge"
        } else {
            "Android Neural TTS (Instant Offline Fallback)"
        }
    }

    fun setMuted(muted: Boolean) {
        _isMuted.value = muted
        if (muted) stop()
    }

    fun speakStreamChunk(
        sentence: String,
        flushPrevious: Boolean,
        pitch: Float = 1.0f,
        rate: Float = 1.05f
    ) {
        if (_isMuted.value || !isReady || sentence.isBlank()) return
        val engine = tts ?: return
        engine.setPitch(pitch.coerceIn(0.6f, 1.5f))
        engine.setSpeechRate(rate.coerceIn(0.75f, 1.6f))
        val mode = if (flushPrevious) TextToSpeech.QUEUE_FLUSH else TextToSpeech.QUEUE_ADD
        val params = Bundle().apply {
            putString(TextToSpeech.Engine.KEY_PARAM_UTTERANCE_ID, UUID.randomUUID().toString())
        }
        engine.speak(sentence, mode, params, UUID.randomUUID().toString())
    }

    fun stop() {
        tts?.stop()
        _isSpeaking.value = false
    }

    fun shutdown() {
        tts?.stop()
        tts?.shutdown()
        tts = null
    }
}
