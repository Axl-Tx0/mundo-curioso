package com.example.services

import android.content.Context
import android.speech.tts.TextToSpeech
import android.speech.tts.UtteranceProgressListener
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import java.util.Locale

class TtsHelper(context: Context) {

    private val _isAvailable = MutableStateFlow(false)
    val isAvailable: StateFlow<Boolean> = _isAvailable.asStateFlow()

    private val _isSpeaking = MutableStateFlow(false)
    val isSpeaking: StateFlow<Boolean> = _isSpeaking.asStateFlow()

    private var tts: TextToSpeech? = null

    init {
        runCatching {
            tts = TextToSpeech(context.applicationContext) { status ->
                if (status == TextToSpeech.SUCCESS) {
                    val engine = tts ?: return@TextToSpeech
                    val latam = Locale("es", "419")
                    val mx = Locale("es", "MX")
                    val es = Locale("es")
                    val res = runCatching {
                        when {
                            engine.isLanguageAvailable(latam) >= TextToSpeech.LANG_AVAILABLE -> engine.setLanguage(latam)
                            engine.isLanguageAvailable(mx) >= TextToSpeech.LANG_AVAILABLE -> engine.setLanguage(mx)
                            engine.isLanguageAvailable(es) >= TextToSpeech.LANG_AVAILABLE -> engine.setLanguage(es)
                            else -> TextToSpeech.LANG_NOT_SUPPORTED
                        }
                    }.getOrDefault(TextToSpeech.LANG_NOT_SUPPORTED)
                    _isAvailable.value = res >= TextToSpeech.LANG_AVAILABLE
                    runCatching { engine.setSpeechRate(0.92f) }
                    engine.setOnUtteranceProgressListener(object : UtteranceProgressListener() {
                        override fun onStart(utteranceId: String?) {
                            _isSpeaking.value = true
                        }

                        override fun onDone(utteranceId: String?) {
                            _isSpeaking.value = false
                        }

                        @Deprecated("Deprecated in Java")
                        override fun onError(utteranceId: String?) {
                            _isSpeaking.value = false
                        }
                    })
                } else {
                    _isAvailable.value = false
                }
            }
        }.onFailure {
            _isAvailable.value = false
        }
    }

    fun speak(text: String) {
        val engine = tts ?: return
        if (!_isAvailable.value) return
        _isSpeaking.value = true
        runCatching {
            engine.speak(text, TextToSpeech.QUEUE_FLUSH, null, "mundo_curioso_${System.currentTimeMillis()}")
        }.onFailure {
            _isSpeaking.value = false
        }
    }

    fun stop() {
        runCatching { tts?.stop() }
        _isSpeaking.value = false
    }

    fun shutdown() {
        runCatching {
            tts?.stop()
            tts?.shutdown()
        }
        tts = null
        _isSpeaking.value = false
    }
}
