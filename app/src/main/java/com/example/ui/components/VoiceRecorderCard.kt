package com.example.ui.components

import android.Manifest
import android.content.pm.PackageManager
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.Mic
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.RecordVoiceOver
import androidx.compose.material.icons.rounded.Stop
import androidx.compose.material.icons.rounded.VolumeUp
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.core.content.ContextCompat
import com.example.audio.RecorderState
import com.example.audio.SpeechState
import com.example.audio.VoiceRecorderHelper
import com.example.ui.theme.AccentAmber
import com.example.ui.theme.AccentCoral
import com.example.ui.theme.AccentGreen
import com.example.ui.theme.AccentIndigo
import com.example.ui.theme.AccentTeal
import kotlin.math.abs

/**
 * Compact status pill showing the active Marathi (mr-IN) speech voice.
 * If mr-IN voice data is missing, tapping opens Android's TTS install/settings screen.
 */
@Composable
fun MarathiVoiceBadge(
    speechState: SpeechState,
    onOpenSettings: () -> Unit,
    modifier: Modifier = Modifier
) {
    val isMr = speechState.isMarathiVoiceAvailable
    val accent = if (isMr) AccentGreen else AccentAmber
    Surface(
        modifier = modifier
            .defaultMinSize(minHeight = 40.dp)
            .clip(RoundedCornerShape(50))
            .clickable { if (!isMr) onOpenSettings() }
            .testTag("marathi_voice_badge"),
        shape = RoundedCornerShape(50),
        color = accent.copy(alpha = 0.14f),
        border = BorderStroke(1.dp, accent.copy(alpha = 0.55f))
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            Icon(
                imageVector = Icons.Rounded.RecordVoiceOver,
                contentDescription = "सक्रिय आवाज भाषा",
                tint = accent,
                modifier = Modifier.size(16.dp)
            )
            Text(
                text = if (isMr) {
                    "आवाज: ${speechState.activeLocaleLabel}"
                } else {
                    "आवाज: ${speechState.activeLocaleLabel} • सेट करा"
                },
                style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                color = accent
            )
        }
    }
}

/**
 * Reusable child-friendly Voice Recorder card with:
 * - Runtime RECORD_AUDIO permission handling
 * - Live microphone amplitude soundwave bars
 * - Elapsed recording timer in Marathi digits
 * - Playback with live progress bar & delete/re-record button
 * - Optional "उच्चार तुलना" button to compare with clear mr-IN model reading
 */
@Composable
fun VoiceRecorderCard(
    clipKey: String,
    title: String = "तुझा आवाज रेकॉर्ड कर आणि ऐक!",
    recorderState: RecorderState,
    recorderHelper: VoiceRecorderHelper,
    onStopTts: () -> Unit,
    onCompareWithModel: (() -> Unit)? = null,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    var permissionMessage by remember { mutableStateOf<String?>(null) }

    val safeKey = remember(clipKey) { clipKey.replace(Regex("[^a-zA-Z0-9_-]"), "_") }
    val isRecordingThis = recorderState.isRecording && recorderState.activeClipKey == safeKey
    val isPlayingThis = recorderState.isPlaying && recorderState.activeClipKey == safeKey
    val hasSavedClip = recorderState.hasRecording(safeKey)

    val audioPermissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { granted ->
        if (granted) {
            permissionMessage = null
            recorderHelper.startRecording(safeKey)
        } else {
            permissionMessage = "आवाज रेकॉर्ड करण्यासाठी मायक्रोफोनची परवानगी आवश्यक आहे."
        }
    }

    val pulseTransition = rememberInfiniteTransition(label = "rec_pulse")
    val pulseScale by pulseTransition.animateFloat(
        initialValue = 1f,
        targetValue = 1.07f,
        animationSpec = infiniteRepeatable(tween(520, easing = FastOutSlowInEasing), RepeatMode.Reverse),
        label = "rec_pulse_scale"
    )

    val accent = when {
        isRecordingThis -> AccentCoral
        isPlayingThis -> AccentIndigo
        else -> AccentTeal
    }

    Surface(
        modifier = modifier
            .fillMaxWidth()
            .testTag("voice_recorder_card"),
        shape = RoundedCornerShape(24.dp),
        color = accent.copy(alpha = 0.09f),
        border = BorderStroke(1.5.dp, accent.copy(alpha = 0.45f))
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            // Header row with live status & Marathi timer
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text(
                    text = title,
                    style = MaterialTheme.typography.titleMedium.copy(
                        color = accent,
                        fontWeight = FontWeight.Bold
                    ),
                    modifier = Modifier.weight(1f)
                )
                val badgeText = when {
                    isRecordingThis -> "● ${formatMarathiTimer(recorderState.elapsedMs)}"
                    isPlayingThis -> "▶ ${formatMarathiTimer(recorderState.playbackPositionMs)}"
                    hasSavedClip -> "✓ जतन झाले"
                    else -> "तयार"
                }
                Surface(
                    shape = RoundedCornerShape(50),
                    color = accent.copy(alpha = 0.16f)
                ) {
                    Text(
                        text = badgeText,
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
                        style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                        color = accent
                    )
                }
            }

            // Live Soundwave Visualizer when recording or playing
            AnimatedVisibility(visible = isRecordingThis || isPlayingThis) {
                LiveSoundWaveBars(
                    level = if (isRecordingThis) recorderState.amplitudeLevel else 0.55f,
                    isAnimating = isRecordingThis || isPlayingThis,
                    color = accent
                )
            }

            // Playback progress bar when playing own recording
            AnimatedVisibility(visible = isPlayingThis) {
                LinearProgressIndicator(
                    progress = { recorderState.playbackProgress },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(6.dp)
                        .clip(RoundedCornerShape(50)),
                    color = AccentIndigo,
                    trackColor = AccentIndigo.copy(alpha = 0.2f)
                )
            }

            // Primary controls: Record/Stop + Play/Stop + Delete
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Surface(
                    modifier = Modifier
                        .weight(1f)
                        .scale(if (isRecordingThis) pulseScale else 1f)
                        .defaultMinSize(minHeight = 52.dp)
                        .clip(RoundedCornerShape(50))
                        .clickable {
                            onStopTts()
                            if (isRecordingThis) {
                                recorderHelper.stopRecording(safeKey)
                            } else {
                                val granted = ContextCompat.checkSelfPermission(
                                    context,
                                    Manifest.permission.RECORD_AUDIO
                                ) == PackageManager.PERMISSION_GRANTED
                                if (granted) {
                                    permissionMessage = null
                                    recorderHelper.startRecording(safeKey)
                                } else {
                                    audioPermissionLauncher.launch(Manifest.permission.RECORD_AUDIO)
                                }
                            }
                        }
                        .testTag("voice_record_button"),
                    shape = RoundedCornerShape(50),
                    color = if (isRecordingThis) AccentCoral else AccentTeal,
                    shadowElevation = 2.dp
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 14.dp, vertical = 12.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.Center
                    ) {
                        Icon(
                            imageVector = if (isRecordingThis) Icons.Rounded.Stop else Icons.Rounded.Mic,
                            contentDescription = if (isRecordingThis) "रेकॉर्डिंग थांबवा" else "वाचन रेकॉर्ड करा",
                            tint = Color.White,
                            modifier = Modifier.size(20.dp)
                        )
                        Spacer(Modifier.width(6.dp))
                        Text(
                            text = when {
                                isRecordingThis -> "थांबवा"
                                hasSavedClip -> "पुन्हा रेकॉर्ड"
                                else -> "रेकॉर्ड करा"
                            },
                            style = MaterialTheme.typography.labelLarge,
                            color = Color.White
                        )
                    }
                }

                if (hasSavedClip && !isRecordingThis) {
                    Surface(
                        modifier = Modifier
                            .defaultMinSize(minHeight = 52.dp)
                            .clip(RoundedCornerShape(50))
                            .clickable {
                                onStopTts()
                                if (isPlayingThis) recorderHelper.stopPlayback()
                                else recorderHelper.playRecording(safeKey)
                            }
                            .testTag("play_recording_button"),
                        shape = RoundedCornerShape(50),
                        color = if (isPlayingThis) AccentIndigo else MaterialTheme.colorScheme.surface,
                        border = BorderStroke(1.5.dp, AccentIndigo)
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 14.dp, vertical = 12.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(5.dp)
                        ) {
                            Icon(
                                imageVector = if (isPlayingThis) Icons.Rounded.Stop else Icons.Rounded.PlayArrow,
                                contentDescription = "रेकॉर्ड केलेला आवाज ऐका",
                                tint = if (isPlayingThis) Color.White else AccentIndigo,
                                modifier = Modifier.size(20.dp)
                            )
                            Text(
                                text = if (isPlayingThis) "थांबा" else "माझे ऐका",
                                style = MaterialTheme.typography.labelLarge,
                                color = if (isPlayingThis) Color.White else AccentIndigo
                            )
                        }
                    }

                    IconButton(
                        onClick = { recorderHelper.deleteRecording(safeKey) },
                        modifier = Modifier.testTag("delete_recording_button")
                    ) {
                        Surface(
                            shape = CircleShape,
                            color = MaterialTheme.colorScheme.surface,
                            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline)
                        ) {
                            Box(modifier = Modifier.size(40.dp), contentAlignment = Alignment.Center) {
                                Icon(
                                    imageVector = Icons.Rounded.DeleteOutline,
                                    contentDescription = "रेकॉर्डिंग हटवा",
                                    tint = AccentCoral,
                                    modifier = Modifier.size(20.dp)
                                )
                            }
                        }
                    }
                }
            }

            // Optional compare button so child hears model mr-IN reading right beside their own clip
            if (hasSavedClip && !isRecordingThis && onCompareWithModel != null) {
                Surface(
                    modifier = Modifier
                        .fillMaxWidth()
                        .defaultMinSize(minHeight = 48.dp)
                        .clip(RoundedCornerShape(16.dp))
                        .clickable {
                            recorderHelper.stopPlayback()
                            onCompareWithModel()
                        }
                        .testTag("compare_pronunciation_button"),
                    shape = RoundedCornerShape(16.dp),
                    color = MaterialTheme.colorScheme.surface,
                    border = BorderStroke(1.dp, AccentTeal.copy(alpha = 0.45f))
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.Center
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.VolumeUp,
                            contentDescription = "अचूक मराठी उच्चार ऐका",
                            tint = AccentTeal,
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(Modifier.width(6.dp))
                        Text(
                            text = "अचूक मराठी उच्चाराशी तुलना करा (mr-IN)",
                            style = MaterialTheme.typography.labelLarge,
                            color = AccentTeal
                        )
                    }
                }
            }

            (permissionMessage ?: recorderState.errorMessage)?.let { err ->
                Text(
                    text = err,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.error
                )
            }
        }
    }
}

@Composable
private fun LiveSoundWaveBars(
    level: Float,
    isAnimating: Boolean,
    color: Color
) {
    val weights = remember { listOf(0.45f, 0.72f, 1.0f, 0.65f, 0.9f, 0.55f, 0.85f, 0.6f, 0.95f, 0.5f, 0.78f, 0.42f) }
    val waveTransition = rememberInfiniteTransition(label = "wave_bars")
    val phase by waveTransition.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(tween(700, easing = FastOutSlowInEasing), RepeatMode.Reverse),
        label = "wave_phase"
    )
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .height(34.dp)
            .clip(RoundedCornerShape(14.dp))
            .background(color.copy(alpha = 0.08f))
            .padding(horizontal = 12.dp, vertical = 5.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceEvenly
    ) {
        weights.forEachIndexed { idx, baseWeight ->
            val alt = abs(((idx % 3) * 0.35f) - phase).coerceIn(0.2f, 1f)
            val targetHeight = if (isAnimating) {
                (6f + 20f * (level * baseWeight * 0.75f + alt * 0.35f)).coerceIn(5f, 24f)
            } else 5f
            val smoothHeight by animateFloatAsState(
                targetValue = targetHeight,
                animationSpec = tween(100),
                label = "bar_$idx"
            )
            Box(
                modifier = Modifier
                    .width(5.dp)
                    .height(smoothHeight.dp)
                    .clip(RoundedCornerShape(50))
                    .background(color)
            )
        }
    }
}

private fun formatMarathiTimer(ms: Long): String {
    val totalSec = (ms / 1000L).toInt().coerceAtLeast(0)
    val min = totalSec / 60
    val sec = totalSec % 60
    val secStr = sec.toString().padStart(2, '0')
    val mStr = toMarathiDigits(min)
    val sStr = secStr.map { ch ->
        if (ch in '0'..'9') charArrayOf('०', '१', '२', '३', '४', '५', '६', '७', '८', '९')[ch - '0'] else ch
    }.joinToString("")
    return "$mStr:$sStr"
}
