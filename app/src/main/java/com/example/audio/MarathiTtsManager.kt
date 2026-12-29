package com.example.audio

import android.content.Context
import android.content.Intent
import android.os.Build
import android.speech.tts.TextToSpeech
import android.speech.tts.UtteranceProgressListener
import android.speech.tts.Voice
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import java.util.Locale
import java.util.UUID

enum class SpeechSpeed(val rate: Float, val labelMr: String) {
    SLOW(0.65f, "धीमा"),
    NORMAL(0.95f, "सामान्य"),
    FAST(1.28f, "वेगवान")
}

data class SpeechState(
    val isReady: Boolean = false,
    val isSpeaking: Boolean = false,
    val activeUtteranceId: String? = null,
    val activeWordIndex: Int = -1,
    val speed: SpeechSpeed = SpeechSpeed.NORMAL,
    val isMarathiVoiceAvailable: Boolean = true,
    val activeLocaleLabel: String = "मराठी (mr-IN)",
    val activeVoiceName: String = "",
    val lastError: String? = null
)

/**
 * Android native equivalent of Web Speech API (mr-IN).
 * Selects the clearest available Marathi (mr-IN) voice, supports slow/normal/fast speed control,
 * syllable-by-syllable pronunciation, and karaoke word-by-word highlight tracking.
 */
class MarathiTtsManager(context: Context) {
    private val appContext = context.applicationContext
    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.Main.immediate)

    private val _state = MutableStateFlow(SpeechState())
    val state: StateFlow<SpeechState> = _state.asStateFlow()

    private var tts: TextToSpeech? = null
    private var karaokeJob: Job? = null
    private var syllableJob: Job? = null
    private var currentTokenRanges: List<IntRange> = emptyList()
    private var receivedRangeCallback: Boolean = false

    init {
        tts = TextToSpeech(appContext) { status ->
            if (status == TextToSpeech.SUCCESS) {
                configureLocale()
            } else {
                _state.value = _state.value.copy(
                    isReady = false,
                    isMarathiVoiceAvailable = false,
                    activeLocaleLabel = "आवाज उपलब्ध नाही",
                    lastError = "उच्चार सुरू करता आले नाही. कृपया डिव्हाइसच्या TTS सेटिंग्ज तपासा."
                )
            }
        }
    }

    private fun configureLocale() {
        val engine = tts ?: return
        val marathiLocale = Locale.forLanguageTag("mr-IN")
        val hindiLocale = Locale.forLanguageTag("hi-IN")
        var mrAvailable = false
        var localeLabel = "डीफॉल्ट आवाज"
        var chosenVoiceName = ""

        // 1. Prefer best explicit mr-IN / mr voice from engine.voices
        val bestMrVoice = pickBestVoice(engine, languageCode = "mr")
        if (bestMrVoice != null) {
            engine.voice = bestMrVoice
            mrAvailable = true
            localeLabel = "मराठी (mr-IN)"
            chosenVoiceName = bestMrVoice.name
        } else {
            val resultMr = engine.setLanguage(marathiLocale)
            if (resultMr != TextToSpeech.LANG_MISSING_DATA && resultMr != TextToSpeech.LANG_NOT_SUPPORTED) {
                mrAvailable = true
                localeLabel = "मराठी (mr-IN)"
            } else {
                // 2. Fallback to Hindi Devanagari voice (reads Devanagari accurately)
                val bestHiVoice = pickBestVoice(engine, languageCode = "hi")
                if (bestHiVoice != null) {
                    engine.voice = bestHiVoice
                    localeLabel = "हिंदी देवनागरी (hi-IN)"
                    chosenVoiceName = bestHiVoice.name
                } else {
                    val resultHi = engine.setLanguage(hindiLocale)
                    if (resultHi != TextToSpeech.LANG_MISSING_DATA && resultHi != TextToSpeech.LANG_NOT_SUPPORTED) {
                        localeLabel = "हिंदी देवनागरी (hi-IN)"
                    } else {
                        engine.language = Locale.getDefault()
                        localeLabel = Locale.getDefault().displayLanguage.ifBlank { "डीफॉल्ट" }
                    }
                }
            }
        }

        engine.setPitch(1.05f) // Warm, cheerful pitch suited for primary school kids
        engine.setSpeechRate(_state.value.speed.rate)

        engine.setOnUtteranceProgressListener(object : UtteranceProgressListener() {
            override fun onStart(utteranceId: String?) {
                scope.launch {
                    if (_state.value.activeUtteranceId == utteranceId) {
                        _state.value = _state.value.copy(
                            isSpeaking = true,
                            activeWordIndex = 0,
                            lastError = null
                        )
                    }
                }
            }

            override fun onDone(utteranceId: String?) {
                scope.launch {
                    if (_state.value.activeUtteranceId == utteranceId) {
                        karaokeJob?.cancel()
                        _state.value = _state.value.copy(
                            isSpeaking = false,
                            activeWordIndex = -1,
                            activeUtteranceId = null
                        )
                    }
                }
            }

            @Deprecated("Deprecated in Java")
            override fun onError(utteranceId: String?) {
                scope.launch {
                    if (_state.value.activeUtteranceId == utteranceId) {
                        karaokeJob?.cancel()
                        _state.value = _state.value.copy(
                            isSpeaking = false,
                            activeWordIndex = -1,
                            activeUtteranceId = null,
                            lastError = "हा शब्द सध्या वाचता आला नाही. पुन्हा प्रयत्न करा."
                        )
                    }
                }
            }

            override fun onRangeStart(utteranceId: String?, start: Int, end: Int, frame: Int) {
                scope.launch {
                    if (_state.value.activeUtteranceId == utteranceId && currentTokenRanges.isNotEmpty()) {
                        receivedRangeCallback = true
                        karaokeJob?.cancel()
                        val idx = currentTokenRanges.indexOfFirst {
                            start in it || (start >= it.first && start <= it.last + 1)
                        }
                        if (idx >= 0) {
                            _state.value = _state.value.copy(activeWordIndex = idx)
                        }
                    }
                }
            }
        })

        _state.value = _state.value.copy(
            isReady = true,
            isMarathiVoiceAvailable = mrAvailable,
            activeLocaleLabel = localeLabel,
            activeVoiceName = chosenVoiceName,
            lastError = null
        )
    }

    private fun pickBestVoice(engine: TextToSpeech, languageCode: String): Voice? {
        return try {
            val candidates = engine.voices.orEmpty()
                .filter { it.locale?.language.equals(languageCode, ignoreCase = true) }
            // Prefer installed offline voice with highest quality, then IN country code
            candidates.maxWithOrNull(
                compareBy<Voice>(
                    { !it.isNetworkConnectionRequired },
                    { it.locale?.country.equals("IN", ignoreCase = true) },
                    { it.quality }
                )
            )
        } catch (_: Throwable) {
            null
        }
    }

    fun setSpeed(speed: SpeechSpeed) {
        _state.value = _state.value.copy(speed = speed)
        tts?.setSpeechRate(speed.rate)
    }

    /** Speak a single Marathi letter/vowel slightly slower for crystal-clear phonics. */
    fun speakLetter(letter: String, tag: String = "letter") {
        speak(text = letter, tag = tag, rateOverride = (_state.value.speed.rate * 0.85f).coerceAtLeast(0.55f))
    }

    /** Speak a word broken into syllables one-by-one with a gentle pause, then the full word. */
    fun speakSyllables(word: String, syllables: List<String>, tag: String = "syllables") {
        stop()
        if (syllables.isEmpty()) {
            speak(word, tag)
            return
        }
        syllableJob = scope.launch {
            for (part in syllables) {
                speakInternal(part, "${tag}_part", rateOverride = 0.78f, enableKaraoke = false)
                delay(520L)
            }
            delay(180L)
            speakInternal(word, "${tag}_full", rateOverride = _state.value.speed.rate, enableKaraoke = false)
        }
    }

    fun speak(text: String, tag: String = "plain", rateOverride: Float? = null) {
        stop()
        speakInternal(text, tag, rateOverride = rateOverride, enableKaraoke = true)
    }

    private fun speakInternal(
        text: String,
        tag: String,
        rateOverride: Float?,
        enableKaraoke: Boolean
    ) {
        val trimmed = text.trim()
        if (trimmed.isEmpty()) return

        val utteranceId = "${tag}_${UUID.randomUUID()}"
        val words = splitIntoTokens(trimmed)
        currentTokenRanges = buildRanges(trimmed, words)
        receivedRangeCallback = false

        _state.value = _state.value.copy(
            isSpeaking = true,
            activeUtteranceId = utteranceId,
            activeWordIndex = if (enableKaraoke) 0 else -1,
            lastError = null
        )

        val engine = tts
        val effectiveRate = rateOverride ?: _state.value.speed.rate
        val canSpeak = engine != null && _state.value.isReady
        if (canSpeak) {
            engine?.setSpeechRate(effectiveRate)
            engine?.speak(trimmed, TextToSpeech.QUEUE_FLUSH, null, utteranceId)
        }

        if (enableKaraoke) {
            startKaraokeFallback(
                utteranceId = utteranceId,
                words = words,
                rate = effectiveRate,
                fallbackOnly = canSpeak && Build.VERSION.SDK_INT >= Build.VERSION_CODES.O
            )
        }
    }

    private fun startKaraokeFallback(
        utteranceId: String,
        words: List<String>,
        rate: Float,
        fallbackOnly: Boolean
    ) {
        karaokeJob?.cancel()
        karaokeJob = scope.launch {
            if (fallbackOnly) {
                delay(420)
                if (receivedRangeCallback) return@launch
            }
            for (index in words.indices) {
                if (_state.value.activeUtteranceId != utteranceId) return@launch
                _state.value = _state.value.copy(activeWordIndex = index)
                val wordLen = words[index].length.coerceIn(2, 12)
                val baseMs = (240L + wordLen * 58L) / rate
                val pauseMs = if (
                    words[index].endsWith(".") ||
                    words[index].endsWith("?") ||
                    words[index].endsWith("!")
                ) 220L else 0L
                delay(baseMs.toLong() + pauseMs)
            }
            if (!fallbackOnly) {
                _state.value = _state.value.copy(
                    isSpeaking = false,
                    activeWordIndex = -1,
                    activeUtteranceId = null
                )
            }
        }
    }

    fun clearError() {
        _state.value = _state.value.copy(lastError = null)
    }

    /** Opens Android's TTS settings so parents/teachers can download the mr-IN voice pack if missing. */
    fun openVoiceInstallSettings(context: Context) {
        try {
            val intent = Intent(TextToSpeech.Engine.ACTION_INSTALL_TTS_DATA).apply {
                addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            }
            context.startActivity(intent)
        } catch (_: Throwable) {
            try {
                val fallback = Intent("com.android.settings.TTS_SETTINGS").apply {
                    addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                }
                context.startActivity(fallback)
            } catch (_: Throwable) {
            }
        }
    }

    fun stop() {
        syllableJob?.cancel()
        karaokeJob?.cancel()
        try {
            tts?.stop()
        } catch (_: Throwable) {
        }
        _state.value = _state.value.copy(
            isSpeaking = false,
            activeWordIndex = -1,
            activeUtteranceId = null
        )
    }

    fun shutdown() {
        stop()
        try {
            tts?.shutdown()
        } catch (_: Throwable) {
        }
        tts = null
    }

    companion object {
        fun splitIntoTokens(text: String): List<String> =
            text.trim().split(Regex("\\s+")).filter { it.isNotBlank() }

        private fun buildRanges(text: String, tokens: List<String>): List<IntRange> {
            val ranges = mutableListOf<IntRange>()
            var cursor = 0
            for (token in tokens) {
                val idx = text.indexOf(token, cursor)
                if (idx >= 0) {
                    ranges.add(idx until (idx + token.length))
                    cursor = idx + token.length
                } else {
                    ranges.add(cursor until cursor)
                }
            }
            return ranges
        }
    }
}
