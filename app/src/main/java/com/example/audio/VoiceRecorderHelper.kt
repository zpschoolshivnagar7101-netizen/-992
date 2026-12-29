package com.example.audio

import android.content.Context
import android.media.MediaPlayer
import android.media.MediaRecorder
import android.os.Build
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import java.io.File
import kotlin.math.min

data class RecorderState(
    val isRecording: Boolean = false,
    val isPlaying: Boolean = false,
    val activeClipKey: String? = null,
    val recordedClipKeys: Set<String> = emptySet(),
    val elapsedMs: Long = 0L,
    val playbackPositionMs: Long = 0L,
    val playbackDurationMs: Long = 0L,
    val amplitudeLevel: Float = 0f, // 0f..1f for live soundwave visualization
    val errorMessage: String? = null
) {
    val playbackProgress: Float
        get() = if (playbackDurationMs > 0L) {
            (playbackPositionMs.toFloat() / playbackDurationMs.toFloat()).coerceIn(0f, 1f)
        } else 0f

    fun hasRecording(clipKey: String): Boolean = clipKey in recordedClipKeys
}

/**
 * Full-featured on-device Voice Recorder for Vachanai reading practice.
 * Supports recording by clipKey (e.g., "passage_1", "sentence_s2_01"), live sound amplitude
 * sampling for waveform animation, elapsed timer, playback progress, and safe deletion.
 */
class VoiceRecorderHelper(private val context: Context) {
    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.Main.immediate)

    private val _state = MutableStateFlow(RecorderState(recordedClipKeys = scanExistingClips()))
    val state: StateFlow<RecorderState> = _state.asStateFlow()

    private var recorder: MediaRecorder? = null
    private var player: MediaPlayer? = null
    private var currentFile: File? = null
    private var meterJob: Job? = null
    private var playbackJob: Job? = null

    private fun clipFile(clipKey: String): File {
        val safeKey = clipKey.replace(Regex("[^a-zA-Z0-9_-]"), "_")
        return File(context.cacheDir, "vachanai_clip_$safeKey.m4a")
    }

    private fun scanExistingClips(): Set<String> {
        return try {
            context.cacheDir.listFiles()
                ?.filter { it.name.startsWith("vachanai_clip_") && it.name.endsWith(".m4a") && it.length() > 0L }
                ?.map { it.name.removePrefix("vachanai_clip_").removeSuffix(".m4a") }
                ?.toSet()
                .orEmpty()
        } catch (_: Throwable) {
            emptySet()
        }
    }

    fun startRecording(clipKey: String): Boolean {
        stopPlayback()
        stopRecording()
        val safeKey = clipKey.replace(Regex("[^a-zA-Z0-9_-]"), "_")
        return try {
            val outFile = clipFile(safeKey)
            currentFile = outFile
            val mediaRecorder = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
                MediaRecorder(context)
            } else {
                @Suppress("DEPRECATION")
                MediaRecorder()
            }
            mediaRecorder.apply {
                setAudioSource(MediaRecorder.AudioSource.MIC)
                setOutputFormat(MediaRecorder.OutputFormat.MPEG_4)
                setAudioEncoder(MediaRecorder.AudioEncoder.AAC)
                setAudioSamplingRate(44100)
                setAudioEncodingBitRate(96000)
                setOutputFile(outFile.absolutePath)
                prepare()
                start()
            }
            recorder = mediaRecorder
            _state.value = _state.value.copy(
                isRecording = true,
                isPlaying = false,
                activeClipKey = safeKey,
                elapsedMs = 0L,
                amplitudeLevel = 0.08f,
                errorMessage = null
            )
            startMeterLoop()
            true
        } catch (_: Throwable) {
            releaseRecorder()
            _state.value = _state.value.copy(
                isRecording = false,
                activeClipKey = null,
                amplitudeLevel = 0f,
                errorMessage = "रेकॉर्डिंग सुरू करता आले नाही. मायक्रोफोन तपासा."
            )
            false
        }
    }

    private fun startMeterLoop() {
        meterJob?.cancel()
        val startedAt = System.currentTimeMillis()
        meterJob = scope.launch {
            while (_state.value.isRecording && recorder != null) {
                val rawAmp = try {
                    recorder?.maxAmplitude ?: 0
                } catch (_: Throwable) {
                    0
                }
                val normalized = min(1f, rawAmp / 18000f).coerceAtLeast(0.06f)
                val elapsed = System.currentTimeMillis() - startedAt
                _state.value = _state.value.copy(
                    elapsedMs = elapsed,
                    amplitudeLevel = normalized
                )
                delay(110L)
            }
        }
    }

    fun stopRecording(clipKey: String? = null) {
        val wasRecording = _state.value.isRecording
        val key = (clipKey ?: _state.value.activeClipKey)?.replace(Regex("[^a-zA-Z0-9_-]"), "_")
        meterJob?.cancel()
        meterJob = null

        if (recorder != null) {
            try {
                recorder?.stop()
            } catch (_: Throwable) {
                currentFile?.delete()
                currentFile = null
            }
            releaseRecorder()
        }

        if (wasRecording && key != null) {
            val file = clipFile(key)
            val valid = file.exists() && file.length() > 200L
            val updatedKeys = if (valid) {
                _state.value.recordedClipKeys + key
            } else {
                file.delete()
                _state.value.recordedClipKeys - key
            }
            _state.value = _state.value.copy(
                isRecording = false,
                activeClipKey = if (valid) key else null,
                recordedClipKeys = updatedKeys,
                amplitudeLevel = 0f,
                errorMessage = if (!valid) "रेकॉर्डिंग खूप लहान होते. पुन्हा बोलून पहा!" else null
            )
        } else {
            _state.value = _state.value.copy(
                isRecording = false,
                amplitudeLevel = 0f
            )
        }
    }

    fun playRecording(clipKey: String) {
        val safeKey = clipKey.replace(Regex("[^a-zA-Z0-9_-]"), "_")
        stopRecording()
        stopPlayback()
        val file = clipFile(safeKey)
        if (!file.exists() || file.length() == 0L) {
            _state.value = _state.value.copy(errorMessage = "प्रथम आपले वाचन रेकॉर्ड करा.")
            return
        }
        try {
            val mp = MediaPlayer().apply {
                setDataSource(file.absolutePath)
                setOnCompletionListener {
                    stopPlayback()
                }
                setOnErrorListener { _, _, _ ->
                    stopPlayback()
                    _state.value = _state.value.copy(errorMessage = "रेकॉर्डिंग ऐकवता आले नाही.")
                    true
                }
                prepare()
                start()
            }
            player = mp
            val totalMs = mp.duration.toLong().coerceAtLeast(1L)
            _state.value = _state.value.copy(
                isPlaying = true,
                activeClipKey = safeKey,
                playbackPositionMs = 0L,
                playbackDurationMs = totalMs,
                errorMessage = null
            )
            startPlaybackProgressLoop()
        } catch (_: Throwable) {
            stopPlayback()
            _state.value = _state.value.copy(errorMessage = "रेकॉर्डिंग ऐकवता आले नाही.")
        }
    }

    private fun startPlaybackProgressLoop() {
        playbackJob?.cancel()
        playbackJob = scope.launch {
            while (_state.value.isPlaying && player != null) {
                val pos = try {
                    player?.currentPosition?.toLong() ?: 0L
                } catch (_: Throwable) {
                    0L
                }
                val dur = try {
                    player?.duration?.toLong() ?: _state.value.playbackDurationMs
                } catch (_: Throwable) {
                    _state.value.playbackDurationMs
                }
                _state.value = _state.value.copy(
                    playbackPositionMs = pos.coerceAtLeast(0L),
                    playbackDurationMs = dur.coerceAtLeast(1L)
                )
                delay(100L)
            }
        }
    }

    fun deleteRecording(clipKey: String) {
        val safeKey = clipKey.replace(Regex("[^a-zA-Z0-9_-]"), "_")
        if (_state.value.activeClipKey == safeKey) {
            stopRecording()
            stopPlayback()
        }
        try {
            clipFile(safeKey).delete()
        } catch (_: Throwable) {
        }
        _state.value = _state.value.copy(
            recordedClipKeys = _state.value.recordedClipKeys - safeKey,
            playbackPositionMs = 0L,
            playbackDurationMs = 0L,
            elapsedMs = 0L,
            errorMessage = null
        )
    }

    fun hasRecording(clipKey: String): Boolean {
        val safeKey = clipKey.replace(Regex("[^a-zA-Z0-9_-]"), "_")
        val file = clipFile(safeKey)
        return file.exists() && file.length() > 200L
    }

    fun stopPlayback() {
        playbackJob?.cancel()
        playbackJob = null
        try {
            player?.stop()
        } catch (_: Throwable) {
        }
        try {
            player?.release()
        } catch (_: Throwable) {
        }
        player = null
        _state.value = _state.value.copy(
            isPlaying = false,
            playbackPositionMs = 0L
        )
    }

    fun clearError() {
        _state.value = _state.value.copy(errorMessage = null)
    }

    private fun releaseRecorder() {
        try {
            recorder?.release()
        } catch (_: Throwable) {
        }
        recorder = null
    }

    fun release() {
        stopPlayback()
        stopRecording()
    }
}
