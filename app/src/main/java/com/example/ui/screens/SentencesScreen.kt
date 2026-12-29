package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Mic
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Stop
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.audio.MarathiTtsManager
import com.example.audio.RecorderState
import com.example.audio.SpeechSpeed
import com.example.audio.SpeechState
import com.example.audio.VoiceRecorderHelper
import com.example.data.MarathiVisuals
import com.example.data.SentenceItem
import com.example.data.VachanaiData
import com.example.ui.ProgressSnapshot
import com.example.ui.components.KaraokeText
import com.example.ui.components.MarathiVoiceBadge
import com.example.ui.components.ScreenHeaderBar
import com.example.ui.components.SpeedSelectorRow
import com.example.ui.components.VoiceRecorderCard
import com.example.ui.components.toMarathiDigits
import com.example.ui.theme.AccentAmber
import com.example.ui.theme.AccentCoral
import com.example.ui.theme.AccentGreen
import com.example.ui.theme.AccentIndigo
import com.example.ui.theme.AccentTeal

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SentencesScreen(
    data: VachanaiData,
    progress: ProgressSnapshot,
    speechState: SpeechState,
    recorderState: RecorderState,
    recorderHelper: VoiceRecorderHelper,
    onBack: () -> Unit,
    onSpeakSentence: (SentenceItem) -> Unit,
    onSpeakWord: (String) -> Unit,
    onStopSpeaking: () -> Unit,
    onSpeedChange: (SpeechSpeed) -> Unit,
    onOpenTtsSettings: () -> Unit,
    onMarkSentenceRead: (SentenceItem) -> Unit,
    modifier: Modifier = Modifier
) {
    var selectedWordCount by remember { mutableStateOf(2) }
    var selectedDifficulty by remember { mutableStateOf("all") } // "all" | "easy" | "medium" | "hard"
    var activeSentenceId by remember { mutableStateOf<String?>(null) }
    var tappedWordForSplit by remember { mutableStateOf<String?>(null) }
    var sentenceToRecord by remember { mutableStateOf<SentenceItem?>(null) }

    val filtered = remember(data.sentences, selectedWordCount, selectedDifficulty) {
        data.sentences.filter { s ->
            s.wordCount == selectedWordCount &&
                (selectedDifficulty == "all" || s.difficulty == selectedDifficulty)
        }
    }

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
    ) {
        ScreenHeaderBar(
            title = "वाक्य वाचन",
            subtitle = "२०० वाक्ये • कराओके वाचन पद्धत",
            stars = progress.totalStars,
            onBack = onBack
        )

        // Word Count Selector (2, 3, 4, 5 words)
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 4.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            listOf(2, 3, 4, 5).forEach { count ->
                val selected = selectedWordCount == count
                Surface(
                    modifier = Modifier
                        .weight(1f)
                        .defaultMinSize(minHeight = 48.dp)
                        .clip(RoundedCornerShape(16.dp))
                        .clickable {
                            selectedWordCount = count
                            onStopSpeaking()
                        }
                        .testTag("sentence_count_$count"),
                    color = if (selected) AccentIndigo else MaterialTheme.colorScheme.surface,
                    shape = RoundedCornerShape(16.dp),
                    border = BorderStroke(1.5.dp, if (selected) AccentIndigo else MaterialTheme.colorScheme.outline)
                ) {
                    Box(contentAlignment = Alignment.Center, modifier = Modifier.padding(vertical = 8.dp)) {
                        Text(
                            text = "${toMarathiDigits(count)} शब्द",
                            style = MaterialTheme.typography.labelLarge,
                            color = if (selected) Color.White else MaterialTheme.colorScheme.onSurface
                        )
                    }
                }
            }
        }

        // Difficulty Filter Chips
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 6.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            listOf(
                Triple("all", "सर्व", AccentIndigo),
                Triple("easy", "साधी", AccentGreen),
                Triple("medium", "मध्यम", AccentAmber),
                Triple("hard", "कठीण", AccentCoral)
            ).forEach { (key, label, color) ->
                val selected = selectedDifficulty == key
                Surface(
                    modifier = Modifier
                        .weight(1f)
                        .defaultMinSize(minHeight = 48.dp)
                        .clip(RoundedCornerShape(14.dp))
                        .clickable { selectedDifficulty = key }
                        .testTag("sentence_diff_$key"),
                    color = if (selected) color.copy(alpha = 0.18f) else MaterialTheme.colorScheme.surface,
                    shape = RoundedCornerShape(14.dp),
                    border = BorderStroke(
                        width = if (selected) 2.dp else 1.dp,
                        color = if (selected) color else MaterialTheme.colorScheme.outline
                    )
                ) {
                    Box(contentAlignment = Alignment.Center, modifier = Modifier.padding(vertical = 8.dp)) {
                        Text(
                            text = label,
                            style = MaterialTheme.typography.labelLarge.copy(
                                fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium
                            ),
                            color = if (selected) color else MaterialTheme.colorScheme.onSurface
                        )
                    }
                }
            }
        }

        // Speed control bar + active mr-IN voice indicator
        Column(
            modifier = Modifier.padding(horizontal = 16.dp, vertical = 2.dp),
            verticalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            MarathiVoiceBadge(
                speechState = speechState,
                onOpenSettings = onOpenTtsSettings
            )
            SpeedSelectorRow(
                selectedSpeed = speechState.speed,
                onSpeedSelected = onSpeedChange
            )
        }

        // Sentences list with Karaoke Highlight
        LazyColumn(
            modifier = Modifier.weight(1f),
            contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 16.dp, bottom = 92.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            itemsIndexed(filtered, key = { _, s -> s.id }) { idx, sentence ->
                val isPlayingThis = speechState.isSpeaking &&
                    speechState.activeUtteranceId?.startsWith("${sentence.id}_") == true
                val tokens = remember(sentence.text) { MarathiTtsManager.splitIntoTokens(sentence.text) }
                val sentenceEmoji = remember(sentence.text) { MarathiVisuals.emojiForSentence(sentence.text) }
                val done = "sent:${sentence.id}" in progress.completedKeys
                val diffColor = when (sentence.difficulty) {
                    "easy" -> AccentGreen
                    "medium" -> AccentAmber
                    else -> AccentCoral
                }
                val diffLabel = when (sentence.difficulty) {
                    "easy" -> "साधी"
                    "medium" -> "मध्यम"
                    else -> "कठीण"
                }

                Surface(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(28.dp),
                    color = if (isPlayingThis) AccentIndigo.copy(alpha = 0.09f) else MaterialTheme.colorScheme.surface,
                    border = BorderStroke(
                        width = if (isPlayingThis) 2.2.dp else 1.2.dp,
                        color = if (isPlayingThis) AccentIndigo else MaterialTheme.colorScheme.outline
                    ),
                    shadowElevation = if (isPlayingThis) 6.dp else 3.dp
                ) {
                    Column(
                        modifier = Modifier.padding(18.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween,
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Surface(
                                    modifier = Modifier.size(38.dp),
                                    shape = RoundedCornerShape(14.dp),
                                    color = AccentIndigo.copy(alpha = 0.14f)
                                ) {
                                    Box(contentAlignment = Alignment.Center) {
                                        Text(text = sentenceEmoji, fontSize = 20.sp)
                                    }
                                }
                                Surface(
                                    shape = RoundedCornerShape(50),
                                    color = diffColor.copy(alpha = 0.14f)
                                ) {
                                    Text(
                                        text = "#${toMarathiDigits(idx + 1)} • $diffLabel",
                                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
                                        style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                                        color = diffColor
                                    )
                                }
                                if (done) {
                                    Icon(
                                        imageVector = Icons.Rounded.CheckCircle,
                                        contentDescription = "वाचून झाले",
                                        tint = AccentGreen,
                                        modifier = Modifier.size(18.dp)
                                    )
                                }
                            }
                            Text(
                                text = "शब्दावर टॅप करा",
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }

                        KaraokeText(
                            words = tokens,
                            activeWordIndex = if (isPlayingThis) speechState.activeWordIndex else -1,
                            fontSize = 23.sp,
                            onWordTap = { word ->
                                tappedWordForSplit = word
                                onSpeakWord(word)
                            }
                        )

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(10.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Surface(
                                modifier = Modifier
                                    .defaultMinSize(minHeight = 48.dp)
                                    .clip(RoundedCornerShape(50))
                                    .clickable {
                                        if (isPlayingThis) {
                                            onStopSpeaking()
                                            activeSentenceId = null
                                        } else {
                                            activeSentenceId = sentence.id
                                            onSpeakSentence(sentence)
                                        }
                                    }
                                    .testTag("play_sentence_${sentence.id}"),
                                shape = RoundedCornerShape(50),
                                color = if (isPlayingThis) AccentCoral else AccentIndigo
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 16.dp, vertical = 10.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                                ) {
                                    Icon(
                                        imageVector = if (isPlayingThis) Icons.Rounded.Stop else Icons.Rounded.PlayArrow,
                                        contentDescription = if (isPlayingThis) "थांबवा" else "वाचून दाखवा",
                                        tint = Color.White,
                                        modifier = Modifier.size(20.dp)
                                    )
                                    Text(
                                        text = if (isPlayingThis) "थांबा" else "ऐका",
                                        style = MaterialTheme.typography.labelLarge,
                                        color = Color.White
                                    )
                                }
                            }

                            Spacer(Modifier.width(4.dp))

                            Surface(
                                modifier = Modifier
                                    .defaultMinSize(minHeight = 48.dp)
                                    .clip(RoundedCornerShape(50))
                                    .clickable { onMarkSentenceRead(sentence) },
                                shape = RoundedCornerShape(50),
                                color = if (done) AccentGreen.copy(alpha = 0.14f) else AccentTeal.copy(alpha = 0.12f),
                                border = BorderStroke(1.dp, if (done) AccentGreen else AccentTeal)
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(5.dp)
                                ) {
                                    Icon(
                                        imageVector = Icons.Rounded.CheckCircle,
                                        contentDescription = "वाचले",
                                        tint = if (done) AccentGreen else AccentTeal,
                                        modifier = Modifier.size(18.dp)
                                    )
                                    Text(
                                        text = if (done) "वाचले!" else "मी वाचले",
                                        style = MaterialTheme.typography.labelLarge,
                                        color = if (done) AccentGreen else AccentTeal
                                    )
                                }
                            }
                            Spacer(Modifier.width(2.dp))

                            Surface(
                                modifier = Modifier
                                    .defaultMinSize(minHeight = 48.dp)
                                    .clip(RoundedCornerShape(50))
                                    .clickable {
                                        onStopSpeaking()
                                        sentenceToRecord = sentence
                                    }
                                    .testTag("record_sentence_${sentence.id}"),
                                shape = RoundedCornerShape(50),
                                color = AccentIndigo.copy(alpha = 0.12f),
                                border = BorderStroke(1.dp, AccentIndigo.copy(alpha = 0.6f))
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                                ) {
                                    Icon(
                                        imageVector = Icons.Rounded.Mic,
                                        contentDescription = "वाक्य रेकॉर्ड करा",
                                        tint = AccentIndigo,
                                        modifier = Modifier.size(18.dp)
                                    )
                                    Text(
                                        text = if (recorderState.hasRecording("sentence_${sentence.id}")) "ऐका" else "रेकॉर्ड",
                                        style = MaterialTheme.typography.labelLarge,
                                        color = AccentIndigo
                                    )
                                }
                            }
                        }
                    }
                }
            }
            item { Spacer(Modifier.height(16.dp)) }
        }
    }

    tappedWordForSplit?.let { w ->
        SyllableSplitSheet(
            word = w,
            isSpeaking = speechState.isSpeaking,
            onDismiss = { tappedWordForSplit = null },
            onSpeak = onSpeakWord
        )
    }

    sentenceToRecord?.let { sentence ->
        ModalBottomSheet(
            onDismissRequest = {
                recorderHelper.stopPlayback()
                recorderHelper.stopRecording("sentence_${sentence.id}")
                sentenceToRecord = null
            },
            containerColor = MaterialTheme.colorScheme.surface
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp)
                    .padding(bottom = 28.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                Text(
                    text = sentence.text,
                    style = MaterialTheme.typography.headlineMedium.copy(fontWeight = FontWeight.Bold),
                    color = MaterialTheme.colorScheme.onBackground
                )
                VoiceRecorderCard(
                    clipKey = "sentence_${sentence.id}",
                    title = "हे वाक्य मोठ्याने वाचून रेकॉर्ड कर!",
                    recorderState = recorderState,
                    recorderHelper = recorderHelper,
                    onStopTts = onStopSpeaking,
                    onCompareWithModel = { onSpeakSentence(sentence) }
                )
            }
        }
    }
}
