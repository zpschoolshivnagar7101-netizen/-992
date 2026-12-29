package com.example.audio

import android.media.AudioManager
import android.media.ToneGenerator
import android.os.Handler
import android.os.Looper
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

/**
 * Playful subtle sound effects using ToneGenerator so every button tap,
 * star award, and quiz answer feels rewarding without bundled audio files.
 */
class SoundEffects {
    private var enabled: Boolean = true
    private val scope = CoroutineScope(Dispatchers.Default)

    private val toneGenerator: ToneGenerator? = try {
        ToneGenerator(AudioManager.STREAM_MUSIC, 42)
    } catch (_: Throwable) {
        null
    }

    fun setEnabled(isEnabled: Boolean) {
        enabled = isEnabled
    }

    fun isEnabled(): Boolean = enabled

    fun playTap() {
        if (!enabled) return
        try {
            toneGenerator?.startTone(ToneGenerator.TONE_PROP_BEEP, 55)
        } catch (_: Throwable) {
        }
    }

    fun playSuccess() {
        if (!enabled) return
        scope.launch {
            try {
                toneGenerator?.startTone(ToneGenerator.TONE_DTMF_1, 80)
                delay(95)
                toneGenerator?.startTone(ToneGenerator.TONE_DTMF_5, 80)
                delay(95)
                toneGenerator?.startTone(ToneGenerator.TONE_DTMF_9, 160)
            } catch (_: Throwable) {
            }
        }
    }

    fun playStar() {
        if (!enabled) return
        scope.launch {
            try {
                toneGenerator?.startTone(ToneGenerator.TONE_PROP_ACK, 120)
                delay(110)
                toneGenerator?.startTone(ToneGenerator.TONE_PROP_BEEP2, 160)
            } catch (_: Throwable) {
            }
        }
    }

    fun playGentleTryAgain() {
        if (!enabled) return
        Handler(Looper.getMainLooper()).post {
            try {
                toneGenerator?.startTone(ToneGenerator.TONE_PROP_NACK, 140)
            } catch (_: Throwable) {
            }
        }
    }

    fun release() {
        try {
            toneGenerator?.release()
        } catch (_: Throwable) {
        }
    }
}
