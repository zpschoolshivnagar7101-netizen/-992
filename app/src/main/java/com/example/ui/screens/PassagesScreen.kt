package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Quiz
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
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
import androidx.compose.ui.graphics.Brush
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
import com.example.data.PassageItem
import com.example.data.VachanaiData
import com.example.ui.ProgressSnapshot
import com.example.ui.components.BouncyAudioButton
import com.example.ui.components.KaraokeText
import com.example.ui.components.MarathiVoiceBadge
import com.example.ui.components.ScreenHeaderBar
import com.example.ui.components.SpeedSelectorRow
import com.example.ui.components.StoryIllustrationImage
import com.example.ui.components.VoiceRecorderCard
import com.example.ui.components.toMarathiDigits
import com.example.ui.theme.AccentAmber
import com.example.ui.theme.AccentGreen
import com.example.ui.theme.AccentIndigo
import com.example.ui.theme.AccentPink
import com.example.ui.theme.AccentPurple
import com.example.ui.theme.InkDark

@Composable
fun PassagesScreen(
    data: VachanaiData,
    progress: ProgressSnapshot,
    speechState: SpeechState,
    recorderState: RecorderState,
    recorderHelper: VoiceRecorderHelper,
    onBack: () -> Unit,
    onSpeakPassage: (PassageItem) -> Unit,
    onSpeakWord: (String) -> Unit,
    onStopSpeaking: () -> Unit,
    onSpeedChange: (SpeechSpeed) -> Unit,
    onOpenTtsSettings: () -> Unit,
    onMarkPassageRead: (PassageItem) -> Unit,
    onOpenQuiz: (Int) -> Unit,
    modifier: Modifier = Modifier
) {
    var selectedLevel by remember { mutableStateOf(1) }
    var activePassage by remember { mutableStateOf<PassageItem?>(null) }

    if (activePassage != null) {
        val currentId = activePassage!!.id
        BackHandler {
            onStopSpeaking()
            recorderHelper.stopPlayback()
            recorderHelper.stopRecording("passage_$currentId")
            activePassage = null
        }
        val passage = activePassage!!
        val hasQuiz = remember(passage.id, data.games.passageQuizzes) {
            data.games.passageQuizzes.any { it.passageId == passage.id }
        }
        PassageReaderDetail(
            passage = passage,
            isDone = "pass:${passage.id}" in progress.completedKeys,
            stars = progress.totalStars,
            speechState = speechState,
            recorderState = recorderState,
            recorderHelper = recorderHelper,
            hasQuiz = hasQuiz,
            onBack = {
                onStopSpeaking()
                recorderHelper.stopPlayback()
                recorderHelper.stopRecording("passage_${passage.id}")
                activePassage = null
            },
            onSpeak = { onSpeakPassage(passage) },
            onSpeakWord = onSpeakWord,
            onStopSpeaking = onStopSpeaking,
            onSpeedChange = onSpeedChange,
            onOpenTtsSettings = onOpenTtsSettings,
            onMarkDone = { onMarkPassageRead(passage) },
            onOpenQuiz = { onOpenQuiz(passage.id) }
        )
        return
    }

    val filteredPassages = remember(data.passages, selectedLevel) {
        data.passages.filter { it.level == selectedLevel }
    }

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
    ) {
        ScreenHeaderBar(
            title = "उतारा वाचन",
            subtitle = "१०० सुंदर मराठी उतारे • ३ स्तर",
            stars = progress.totalStars,
            onBack = onBack
        )

        // Level filter tabs
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 6.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            listOf(
                Triple(1, "स्तर १", "साधे (५-६)"),
                Triple(2, "स्तर २", "मध्यम (७-१०)"),
                Triple(3, "स्तर ३", "मोठे (११-१५)")
            ).forEach { (lv, title, sub) ->
                val selected = selectedLevel == lv
                val color = when (lv) {
                    1 -> AccentGreen
                    2 -> AccentAmber
                    else -> AccentPink
                }
                Surface(
                    modifier = Modifier
                        .weight(1f)
                        .defaultMinSize(minHeight = 56.dp)
                        .clip(RoundedCornerShape(18.dp))
                        .clickable { selectedLevel = lv }
                        .testTag("passage_level_$lv"),
                    color = if (selected) color else MaterialTheme.colorScheme.surface,
                    shape = RoundedCornerShape(18.dp),
                    border = BorderStroke(1.5.dp, if (selected) color else MaterialTheme.colorScheme.outline)
                ) {
                    Column(
                        modifier = Modifier.padding(vertical = 8.dp, horizontal = 6.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Text(
                            text = title,
                            style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                            color = if (selected) Color.White else color
                        )
                        Text(
                            text = sub,
                            style = MaterialTheme.typography.labelSmall,
                            color = if (selected) Color.White.copy(alpha = 0.9f) else MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }
        }

        LazyColumn(
            modifier = Modifier.weight(1f),
            contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 16.dp, bottom = 92.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            items(filteredPassages, key = { it.id }) { passage ->
                val done = "pass:${passage.id}" in progress.completedKeys
                val accent = when (passage.level) {
                    1 -> AccentGreen
                    2 -> AccentAmber
                    else -> AccentPink
                }
                val passageEmoji = remember(passage.title, passage.level) {
                    MarathiVisuals.emojiForPassage(passage.title, passage.level)
                }
                val hasQuiz = data.games.passageQuizzes.any { it.passageId == passage.id }
                Surface(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(26.dp))
                        .clickable { activePassage = passage }
                        .testTag("passage_card_${passage.id}"),
                    shape = RoundedCornerShape(26.dp),
                    color = MaterialTheme.colorScheme.surface,
                    border = BorderStroke(1.2.dp, if (done) AccentGreen.copy(alpha = 0.55f) else MaterialTheme.colorScheme.outline),
                    shadowElevation = 3.dp
                ) {
                    Row(
                        modifier = Modifier.padding(14.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Surface(
                            modifier = Modifier.size(52.dp),
                            shape = RoundedCornerShape(18.dp),
                            color = accent.copy(alpha = 0.16f)
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Text(text = passageEmoji, fontSize = 26.sp)
                            }
                        }
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "${toMarathiDigits(passage.id)}. ${passage.title}",
                                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                                color = MaterialTheme.colorScheme.onBackground
                            )
                            Text(
                                text = passage.text.take(54) + "…",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                maxLines = 1
                            )
                        }
                        if (hasQuiz) {
                            Surface(
                                shape = RoundedCornerShape(50),
                                color = AccentIndigo.copy(alpha = 0.12f)
                            ) {
                                Text(
                                    text = "प्रश्न",
                                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                                    style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                                    color = AccentIndigo
                                )
                            }
                        }
                        if (done) {
                            Icon(Icons.Rounded.CheckCircle, "पूर्ण झाले", tint = AccentGreen, modifier = Modifier.size(22.dp))
                        }
                    }
                }
            }
            item { Spacer(Modifier.height(14.dp)) }
        }
    }
}

@Composable
private fun PassageReaderDetail(
    passage: PassageItem,
    isDone: Boolean,
    stars: Int,
    speechState: SpeechState,
    recorderState: RecorderState,
    recorderHelper: VoiceRecorderHelper,
    hasQuiz: Boolean,
    onBack: () -> Unit,
    onSpeak: () -> Unit,
    onSpeakWord: (String) -> Unit,
    onStopSpeaking: () -> Unit,
    onSpeedChange: (SpeechSpeed) -> Unit,
    onOpenTtsSettings: () -> Unit,
    onMarkDone: () -> Unit,
    onOpenQuiz: () -> Unit
) {
    var tappedWord by remember { mutableStateOf<String?>(null) }

    val tokens = remember(passage.text) { MarathiTtsManager.splitIntoTokens(passage.text) }
    val isSpeakingThis = speechState.isSpeaking &&
        speechState.activeUtteranceId?.startsWith("pass_${passage.id}_") == true

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
    ) {
        ScreenHeaderBar(
            title = "उतारा ${toMarathiDigits(passage.id)}",
            subtitle = "स्तर ${toMarathiDigits(passage.level)}",
            stars = stars,
            onBack = onBack
        )

        Column(
            modifier = Modifier
                .weight(1f)
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 16.dp, vertical = 8.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            val bannerRes = remember(passage.title, passage.text) {
                MarathiVisuals.storyBannerRes(passage.title, passage.text)
            }
            val passageEmoji = remember(passage.title, passage.level) {
                MarathiVisuals.emojiForPassage(passage.title, passage.level)
            }

            // Story Header Illustration Card matching passage theme
            Surface(
                modifier = Modifier
                    .fillMaxWidth()
                    .aspectRatio(16f / 9f),
                shape = RoundedCornerShape(30.dp),
                color = AccentPurple.copy(alpha = 0.12f),
                shadowElevation = 6.dp
            ) {
                Box(modifier = Modifier.fillMaxSize()) {
                    StoryIllustrationImage(
                        drawableRes = bannerRes,
                        contentDescription = passage.title,
                        modifier = Modifier.fillMaxSize()
                    )
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .background(
                                Brush.verticalGradient(
                                    colors = listOf(
                                        Color.Transparent,
                                        InkDark.copy(alpha = 0.18f),
                                        InkDark.copy(alpha = 0.80f)
                                    )
                                )
                            )
                    )
                    Row(
                        modifier = Modifier
                            .align(Alignment.BottomStart)
                            .padding(16.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Surface(
                            modifier = Modifier.size(44.dp),
                            shape = RoundedCornerShape(14.dp),
                            color = Color.White.copy(alpha = 0.92f)
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Text(text = passageEmoji, fontSize = 24.sp)
                            }
                        }
                        Column {
                            Text(
                                text = "उतारा ${toMarathiDigits(passage.id)} • स्तर ${toMarathiDigits(passage.level)}",
                                style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                                color = Color.White.copy(alpha = 0.9f)
                            )
                            Text(
                                text = passage.title,
                                style = MaterialTheme.typography.headlineSmall.copy(
                                    color = Color.White,
                                    fontWeight = FontWeight.ExtraBold
                                )
                            )
                        }
                    }
                }
            }

            // Speed control & Audio Playback bar
            Surface(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(26.dp),
                color = MaterialTheme.colorScheme.surface,
                border = BorderStroke(1.2.dp, MaterialTheme.colorScheme.outline),
                shadowElevation = 3.dp
            ) {
                Column(
                    modifier = Modifier.padding(14.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    MarathiVoiceBadge(
                        speechState = speechState,
                        onOpenSettings = onOpenTtsSettings
                    )
                    SpeedSelectorRow(
                        selectedSpeed = speechState.speed,
                        onSpeedSelected = onSpeedChange
                    )
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        BouncyAudioButton(
                            isSpeaking = isSpeakingThis,
                            label = "उतारा वाचून ऐका",
                            containerColor = AccentPink,
                            onClick = { if (isSpeakingThis) onStopSpeaking() else onSpeak() },
                            modifier = Modifier.weight(1f)
                        )
                        if (hasQuiz) {
                            Surface(
                                modifier = Modifier
                                    .defaultMinSize(minHeight = 48.dp)
                                    .clip(RoundedCornerShape(50))
                                    .clickable { onOpenQuiz() }
                                    .testTag("open_passage_quiz_button"),
                                shape = RoundedCornerShape(50),
                                color = AccentPurple
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(5.dp)
                                ) {
                                    Icon(Icons.Rounded.Quiz, null, tint = Color.White, modifier = Modifier.size(18.dp))
                                    Text("प्रश्न", style = MaterialTheme.typography.labelLarge, color = Color.White)
                                }
                            }
                        }
                    }
                }
            }

            // Passage Card with Karaoke Highlight & Tap-to-Split Word
            Surface(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(28.dp),
                color = MaterialTheme.colorScheme.surface,
                border = BorderStroke(1.5.dp, AccentPurple.copy(alpha = 0.35f)),
                shadowElevation = 4.dp
            ) {
                Column(
                    modifier = Modifier.padding(20.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Text(
                        text = passage.title,
                        style = MaterialTheme.typography.headlineMedium.copy(
                            color = AccentPurple,
                            fontWeight = FontWeight.Bold
                        )
                    )
                    KaraokeText(
                        words = tokens,
                        activeWordIndex = if (isSpeakingThis) speechState.activeWordIndex else -1,
                        fontSize = 21.sp,
                        lineSpacing = 12.sp,
                        onWordTap = { word ->
                            tappedWord = word
                            onSpeakWord(word)
                        }
                    )
                    Text(
                        text = "टीप: कोणत्याही कठीण शब्दावर क्लिक करून त्याचा उच्चार व फोड पहा.",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }

            // Upgraded reusable Voice Recorder Card with live amplitude bars & playback progress
            VoiceRecorderCard(
                clipKey = "passage_${passage.id}",
                title = "तुझा आवाज रेकॉर्ड कर आणि ऐक!",
                recorderState = recorderState,
                recorderHelper = recorderHelper,
                onStopTts = onStopSpeaking,
                onCompareWithModel = onSpeak
            )

            Button(
                onClick = onMarkDone,
                modifier = Modifier
                    .fillMaxWidth()
                    .defaultMinSize(minHeight = 56.dp)
                    .testTag("mark_passage_read_button"),
                colors = ButtonDefaults.buttonColors(
                    containerColor = if (isDone) AccentGreen else AccentPink
                ),
                shape = RoundedCornerShape(24.dp)
            ) {
                Icon(Icons.Rounded.CheckCircle, null, modifier = Modifier.size(20.dp))
                Spacer(Modifier.width(8.dp))
                Text(
                    text = if (isDone) "छान! हा उतारा पूर्ण झाला आहे" else "मी हा उतारा वाचला! (+३ स्टार्स)",
                    style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold)
                )
            }
            Spacer(Modifier.height(84.dp))
        }
    }

    tappedWord?.let { word ->
        SyllableSplitSheet(
            word = word,
            isSpeaking = speechState.isSpeaking,
            onDismiss = { tappedWord = null },
            onSpeak = onSpeakWord
        )
    }
}
