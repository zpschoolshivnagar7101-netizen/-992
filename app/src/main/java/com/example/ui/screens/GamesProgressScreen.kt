package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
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
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AutoStories
import androidx.compose.material.icons.rounded.Book
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.EmojiEvents
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.MenuBook
import androidx.compose.material.icons.rounded.RecordVoiceOver
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.Star
import androidx.compose.material.icons.rounded.VolumeUp
import androidx.compose.material.icons.rounded.WorkspacePremium
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.BadgeDefinition
import com.example.data.FillBlankQuestion
import com.example.data.MarathiVisuals
import com.example.data.PassageQuiz
import com.example.data.ScrambleWord
import com.example.data.VachanaiData
import com.example.ui.ProgressSnapshot
import com.example.ui.components.ScreenHeaderBar
import com.example.ui.components.toMarathiDigits
import com.example.ui.theme.AccentAmber
import com.example.ui.theme.AccentCoral
import com.example.ui.theme.AccentGreen
import com.example.ui.theme.AccentIndigo
import com.example.ui.theme.AccentOrange
import com.example.ui.theme.AccentPink
import com.example.ui.theme.AccentTeal
import com.example.ui.theme.ErrorCoralBg
import com.example.ui.theme.NotoDevanagariFontFamily
import com.example.ui.theme.SaffronPrimary
import com.example.ui.theme.StarGold
import com.example.ui.theme.StarGoldSoft
import com.example.ui.theme.SuccessGreen
import com.example.ui.theme.SuccessGreenBg

@Composable
fun GamesProgressScreen(
    data: VachanaiData,
    progress: ProgressSnapshot,
    initialQuizPassageId: Int?,
    onBack: () -> Unit,
    onSpeak: (String) -> Unit,
    onWrongSound: () -> Unit,
    onSuccessSound: () -> Unit,
    onAwardGameStar: (itemKey: String, stars: Int, labelMr: String) -> Unit,
    onResetProgress: () -> Unit,
    modifier: Modifier = Modifier
) {
    var selectedTab by remember { mutableStateOf(0) } // 0=अक्षरे जुळवा, 1=रिकाम्या जागा, 2=प्रश्नमंजुषा, 3=प्रगती
    var preselectedQuizIdx by remember { mutableStateOf(0) }

    LaunchedEffect(initialQuizPassageId) {
        if (initialQuizPassageId != null) {
            val found = data.games.passageQuizzes.indexOfFirst { it.passageId == initialQuizPassageId }
            if (found >= 0) {
                preselectedQuizIdx = found
                selectedTab = 2
            }
        }
    }

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
    ) {
        ScreenHeaderBar(
            title = "खेळ व प्रगती",
            subtitle = "स्टार्स आणि बॅजेस मिळवा!",
            stars = progress.totalStars,
            onBack = onBack
        )

        // Sub-tabs
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 12.dp, vertical = 6.dp),
            horizontalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            listOf("जुळवा", "रिकामा", "प्रश्न", "प्रगती").forEachIndexed { idx, label ->
                val selected = selectedTab == idx
                val color = when (idx) {
                    0 -> AccentOrange
                    1 -> AccentTeal
                    2 -> AccentIndigo
                    else -> AccentAmber
                }
                Surface(
                    modifier = Modifier
                        .weight(1f)
                        .defaultMinSize(minHeight = 48.dp)
                        .clip(RoundedCornerShape(14.dp))
                        .clickable { selectedTab = idx }
                        .testTag("game_tab_$idx"),
                    color = if (selected) color else MaterialTheme.colorScheme.surface,
                    shape = RoundedCornerShape(14.dp),
                    border = BorderStroke(1.5.dp, if (selected) color else MaterialTheme.colorScheme.outline)
                ) {
                    Box(contentAlignment = Alignment.Center, modifier = Modifier.padding(vertical = 8.dp)) {
                        Text(
                            text = label,
                            style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold),
                            color = if (selected) Color.White else MaterialTheme.colorScheme.onSurface
                        )
                    }
                }
            }
        }

        when (selectedTab) {
            0 -> WordScrambleGame(
                items = data.games.scrambleWords,
                completedKeys = progress.completedKeys,
                onSpeak = onSpeak,
                onWrong = onWrongSound,
                onCorrect = { idx, word ->
                    onSuccessSound()
                    onAwardGameStar("game:scramble:$idx", 3, "'$word' बरोबर जुळवला!")
                }
            )
            1 -> FillBlankGame(
                questions = data.games.fillBlanks,
                completedKeys = progress.completedKeys,
                onSpeak = onSpeak,
                onWrong = onWrongSound,
                onCorrect = { idx ->
                    onSuccessSound()
                    onAwardGameStar("game:fill:$idx", 2, "अचूक उत्तर!")
                }
            )
            2 -> PassageQuizGame(
                quizzes = data.games.passageQuizzes,
                initialIndex = preselectedQuizIdx,
                completedKeys = progress.completedKeys,
                onSpeak = onSpeak,
                onWrong = onWrongSound,
                onCorrect = { idx ->
                    onSuccessSound()
                    onAwardGameStar("game:quiz:$idx", 3, "छान! प्रश्न बरोबर!")
                }
            )
            3 -> ProgressAndBadgesView(
                data = data,
                progress = progress,
                onResetProgress = onResetProgress
            )
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun WordScrambleGame(
    items: List<ScrambleWord>,
    completedKeys: Set<String>,
    onSpeak: (String) -> Unit,
    onWrong: () -> Unit,
    onCorrect: (Int, String) -> Unit
) {
    var index by remember { mutableStateOf(0) }
    val current = items[index]

    // Deterministic shuffled order per word that differs from the solved order
    val shuffledOptions = remember(index, current.word) {
        val indexed = current.syllables.mapIndexed { i, s -> i to s }
        val rev = indexed.reversed()
        if (rev.map { it.second } == current.syllables && indexed.size >= 3) {
            listOf(indexed[1], indexed[2], indexed[0]) + indexed.drop(3)
        } else rev
    }

    val pickedIndices = remember(index) { mutableStateListOf<Int>() }
    var feedback by remember(index) { mutableStateOf<String?>(null) }
    var isCorrect by remember(index) { mutableStateOf(false) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Surface(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(30.dp),
            color = MaterialTheme.colorScheme.surface,
            border = BorderStroke(1.5.dp, AccentCoral.copy(alpha = 0.45f)),
            shadowElevation = 5.dp
        ) {
            Column(
                modifier = Modifier.padding(20.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Text(
                    text = "अक्षरे जोडून शब्द बनवा (${toMarathiDigits(index + 1)}/${toMarathiDigits(items.size)})",
                    style = MaterialTheme.typography.labelLarge,
                    color = AccentCoral
                )
                Surface(
                    modifier = Modifier.size(72.dp),
                    shape = CircleShape,
                    color = StarGoldSoft,
                    border = BorderStroke(2.dp, StarGold.copy(alpha = 0.7f)),
                    shadowElevation = 3.dp
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Text(
                            text = MarathiVisuals.emojiForWord(current.word),
                            fontSize = 36.sp
                        )
                    }
                }
                Text(
                    text = "इशारा: ${current.hint}",
                    style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold),
                    color = MaterialTheme.colorScheme.onBackground,
                    textAlign = TextAlign.Center
                )
                if ("game:scramble:$index" in completedKeys) {
                    Surface(shape = RoundedCornerShape(50), color = SuccessGreenBg) {
                        Row(
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            Icon(Icons.Rounded.CheckCircle, null, tint = SuccessGreen, modifier = Modifier.size(16.dp))
                            Text("पूर्ण झाले", style = MaterialTheme.typography.labelSmall, color = SuccessGreen)
                        }
                    }
                }

                // Answer slots
                Surface(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(20.dp),
                    color = when {
                        isCorrect -> SuccessGreenBg
                        feedback != null -> ErrorCoralBg
                        else -> MaterialTheme.colorScheme.surfaceVariant
                    }
                ) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .defaultMinSize(minHeight = 76.dp)
                            .padding(12.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        if (pickedIndices.isEmpty()) {
                            Text(
                                text = "खालील अक्षरांवर क्रमाने टॅप कर…",
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        } else {
                            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                pickedIndices.forEach { slotIdx ->
                                    val txt = shuffledOptions.first { it.first == slotIdx }.second
                                    Surface(
                                        modifier = Modifier
                                            .defaultMinSize(minWidth = 52.dp, minHeight = 52.dp)
                                            .clip(RoundedCornerShape(14.dp))
                                            .clickable(enabled = !isCorrect) {
                                                pickedIndices.remove(slotIdx)
                                                feedback = null
                                            },
                                        shape = RoundedCornerShape(14.dp),
                                        color = if (isCorrect) SuccessGreen else AccentOrange
                                    ) {
                                        Box(contentAlignment = Alignment.Center, modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp)) {
                                            Text(
                                                text = txt,
                                                style = MaterialTheme.typography.headlineMedium.copy(
                                                    fontFamily = NotoDevanagariFontFamily,
                                                    color = Color.White
                                                )
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    }
                }

                // Scrambled syllable chips
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(10.dp, Alignment.CenterHorizontally),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    shuffledOptions.forEach { (origIdx, syl) ->
                        val used = origIdx in pickedIndices
                        Surface(
                            modifier = Modifier
                                .defaultMinSize(minWidth = 60.dp, minHeight = 56.dp)
                                .clip(RoundedCornerShape(16.dp))
                                .clickable(enabled = !used && !isCorrect) {
                                    pickedIndices.add(origIdx)
                                    feedback = null
                                    onSpeak(syl)
                                    if (pickedIndices.size == current.syllables.size) {
                                        val attempt = pickedIndices.joinToString("") { id ->
                                            shuffledOptions.first { it.first == id }.second
                                        }
                                        if (attempt == current.word) {
                                            isCorrect = true
                                            feedback = "शाब्बास! '$attempt' अगदी बरोबर! +३ स्टार्स"
                                            onCorrect(index, current.word)
                                        } else {
                                            onWrong()
                                            feedback = "पुन्हा प्रयत्न कर मित्रा!"
                                        }
                                    }
                                },
                            shape = RoundedCornerShape(16.dp),
                            color = if (used) MaterialTheme.colorScheme.surfaceVariant else AccentTeal,
                            shadowElevation = if (used) 0.dp else 2.dp
                        ) {
                            Box(contentAlignment = Alignment.Center, modifier = Modifier.padding(horizontal = 18.dp, vertical = 12.dp)) {
                                Text(
                                    text = syl,
                                    style = MaterialTheme.typography.headlineMedium.copy(
                                        fontFamily = NotoDevanagariFontFamily,
                                        color = if (used) MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.45f) else Color.White
                                    )
                                )
                            }
                        }
                    }
                }

                feedback?.let { msg ->
                    Text(
                        text = msg,
                        style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                        color = if (isCorrect) SuccessGreen else AccentCoral,
                        textAlign = TextAlign.Center
                    )
                }

                Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    OutlinedButton(
                        onClick = {
                            pickedIndices.clear()
                            feedback = null
                        },
                        modifier = Modifier.defaultMinSize(minHeight = 48.dp)
                    ) {
                        Icon(Icons.Rounded.Refresh, null, modifier = Modifier.size(18.dp))
                        Spacer(Modifier.width(4.dp))
                        Text("पुन्हा")
                    }
                    Button(
                        onClick = {
                            index = (index + 1) % items.size
                        },
                        modifier = Modifier
                            .defaultMinSize(minHeight = 48.dp)
                            .testTag("scramble_next_button"),
                        colors = ButtonDefaults.buttonColors(containerColor = AccentOrange)
                    ) {
                        Text(if (isCorrect) "पुढचा शब्द →" else "पुढील")
                    }
                }
            }
        }
        Spacer(Modifier.height(84.dp))
    }
}

@Composable
private fun FillBlankGame(
    questions: List<FillBlankQuestion>,
    completedKeys: Set<String>,
    onSpeak: (String) -> Unit,
    onWrong: () -> Unit,
    onCorrect: (Int) -> Unit
) {
    var index by remember { mutableStateOf(0) }
    val q = questions[index]
    var selectedOption by remember(index) { mutableStateOf<String?>(null) }
    val isCorrect = selectedOption == q.answer

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        Surface(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(30.dp),
            color = MaterialTheme.colorScheme.surface,
            border = BorderStroke(1.5.dp, AccentTeal.copy(alpha = 0.45f)),
            shadowElevation = 5.dp
        ) {
            Column(
                modifier = Modifier.padding(20.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Text(
                    text = "रिकाम्या जागी योग्य शब्द भरा (${toMarathiDigits(index + 1)}/${toMarathiDigits(questions.size)})",
                    style = MaterialTheme.typography.labelLarge,
                    color = AccentTeal
                )
                val shownSentence = if (isCorrect) q.sentence.replace("____", q.answer) else q.sentence
                Text(
                    text = shownSentence,
                    style = MaterialTheme.typography.headlineMedium.copy(
                        fontFamily = NotoDevanagariFontFamily,
                        fontWeight = FontWeight.Bold
                    ),
                    color = MaterialTheme.colorScheme.onBackground,
                    textAlign = TextAlign.Center
                )
                if ("game:fill:$index" in completedKeys) {
                    Text("✓ हा प्रश्न पूर्ण झाला आहे", style = MaterialTheme.typography.labelSmall, color = SuccessGreen)
                }

                Column(verticalArrangement = Arrangement.spacedBy(10.dp), modifier = Modifier.fillMaxWidth()) {
                    q.options.forEach { option ->
                        val picked = selectedOption == option
                        val bg = when {
                            picked && option == q.answer -> SuccessGreenBg
                            picked && option != q.answer -> ErrorCoralBg
                            else -> MaterialTheme.colorScheme.surfaceVariant
                        }
                        val border = when {
                            picked && option == q.answer -> SuccessGreen
                            picked && option != q.answer -> AccentCoral
                            else -> MaterialTheme.colorScheme.outline
                        }
                        Surface(
                            modifier = Modifier
                                .fillMaxWidth()
                                .defaultMinSize(minHeight = 54.dp)
                                .clip(RoundedCornerShape(18.dp))
                                .clickable {
                                    selectedOption = option
                                    onSpeak(option)
                                    if (option == q.answer) {
                                        onCorrect(index)
                                    } else {
                                        onWrong()
                                    }
                                },
                            shape = RoundedCornerShape(18.dp),
                            color = bg,
                            border = BorderStroke(1.5.dp, border)
                        ) {
                            Box(contentAlignment = Alignment.Center, modifier = Modifier.padding(14.dp)) {
                                Text(
                                    text = option,
                                    style = MaterialTheme.typography.titleLarge.copy(fontFamily = NotoDevanagariFontFamily),
                                    color = MaterialTheme.colorScheme.onSurface
                                )
                            }
                        }
                    }
                }

                if (selectedOption != null) {
                    Text(
                        text = if (isCorrect) "छान! अगदी बरोबर उत्तर! +२ स्टार्स" else "थोडा विचार करून पुन्हा प्रयत्न कर!",
                        style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                        color = if (isCorrect) SuccessGreen else AccentCoral
                    )
                }

                Button(
                    onClick = { index = (index + 1) % questions.size },
                    colors = ButtonDefaults.buttonColors(containerColor = AccentTeal),
                    modifier = Modifier.defaultMinSize(minHeight = 48.dp)
                ) {
                    Text("पुढील वाक्य →")
                }
            }
        }
        Spacer(Modifier.height(84.dp))
    }
}

@Composable
private fun PassageQuizGame(
    quizzes: List<PassageQuiz>,
    initialIndex: Int,
    completedKeys: Set<String>,
    onSpeak: (String) -> Unit,
    onWrong: () -> Unit,
    onCorrect: (Int) -> Unit
) {
    var index by remember(initialIndex) { mutableStateOf(initialIndex.coerceIn(0, quizzes.lastIndex)) }
    val q = quizzes[index]
    var selectedIdx by remember(index) { mutableStateOf<Int?>(null) }
    val isCorrect = selectedIdx == q.correctIndex

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        Surface(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(30.dp),
            color = MaterialTheme.colorScheme.surface,
            border = BorderStroke(1.5.dp, AccentIndigo.copy(alpha = 0.45f)),
            shadowElevation = 5.dp
        ) {
            Column(
                modifier = Modifier.padding(20.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Surface(shape = RoundedCornerShape(50), color = AccentIndigo.copy(alpha = 0.14f)) {
                    Text(
                        text = "${MarathiVisuals.emojiForPassage(q.passageTitle, 2)} उतारा ${toMarathiDigits(q.passageId)}: ${q.passageTitle}",
                        modifier = Modifier.padding(horizontal = 14.dp, vertical = 6.dp),
                        style = MaterialTheme.typography.labelLarge,
                        color = AccentIndigo
                    )
                }
                Text(
                    text = q.question,
                    style = MaterialTheme.typography.headlineMedium.copy(
                        fontFamily = NotoDevanagariFontFamily,
                        fontWeight = FontWeight.Bold
                    ),
                    color = MaterialTheme.colorScheme.onBackground,
                    textAlign = TextAlign.Center
                )
                OutlinedButton(
                    onClick = { onSpeak(q.question) },
                    modifier = Modifier.defaultMinSize(minHeight = 48.dp)
                ) {
                    Icon(Icons.Rounded.VolumeUp, null, modifier = Modifier.size(18.dp))
                    Spacer(Modifier.width(6.dp))
                    Text("प्रश्न ऐका")
                }

                Column(verticalArrangement = Arrangement.spacedBy(10.dp), modifier = Modifier.fillMaxWidth()) {
                    q.options.forEachIndexed { optIdx, option ->
                        val picked = selectedIdx == optIdx
                        val bg = when {
                            picked && optIdx == q.correctIndex -> SuccessGreenBg
                            picked && optIdx != q.correctIndex -> ErrorCoralBg
                            else -> MaterialTheme.colorScheme.surfaceVariant
                        }
                        val border = when {
                            picked && optIdx == q.correctIndex -> SuccessGreen
                            picked && optIdx != q.correctIndex -> AccentCoral
                            else -> MaterialTheme.colorScheme.outline
                        }
                        Surface(
                            modifier = Modifier
                                .fillMaxWidth()
                                .defaultMinSize(minHeight = 54.dp)
                                .clip(RoundedCornerShape(18.dp))
                                .clickable {
                                    selectedIdx = optIdx
                                    onSpeak(option)
                                    if (optIdx == q.correctIndex) {
                                        onCorrect(index)
                                    } else {
                                        onWrong()
                                    }
                                },
                            shape = RoundedCornerShape(18.dp),
                            color = bg,
                            border = BorderStroke(1.5.dp, border)
                        ) {
                            Box(contentAlignment = Alignment.Center, modifier = Modifier.padding(14.dp)) {
                                Text(
                                    text = option,
                                    style = MaterialTheme.typography.titleLarge.copy(fontFamily = NotoDevanagariFontFamily),
                                    color = MaterialTheme.colorScheme.onSurface
                                )
                            }
                        }
                    }
                }

                if ("game:quiz:$index" in completedKeys) {
                    Text("✓ हा प्रश्न तू यापूर्वीच जिंकला आहेस!", style = MaterialTheme.typography.labelSmall, color = SuccessGreen)
                }

                if (selectedIdx != null) {
                    Text(
                        text = if (isCorrect) "अप्रतिम! बरोबर उत्तर! +३ स्टार्स" else "उतारा पुन्हा आठवून प्रयत्न कर!",
                        style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                        color = if (isCorrect) SuccessGreen else AccentCoral
                    )
                }

                Button(
                    onClick = { index = (index + 1) % quizzes.size },
                    colors = ButtonDefaults.buttonColors(containerColor = AccentIndigo),
                    modifier = Modifier.defaultMinSize(minHeight = 48.dp)
                ) {
                    Text("पुढील प्रश्न (${toMarathiDigits((index + 1) % quizzes.size + 1)}/${toMarathiDigits(quizzes.size)}) →")
                }
            }
        }
        Spacer(Modifier.height(84.dp))
    }
}

@Composable
private fun ProgressAndBadgesView(
    data: VachanaiData,
    progress: ProgressSnapshot,
    onResetProgress: () -> Unit
) {
    var confirmReset by remember { mutableStateOf(false) }

    LazyColumn(
        contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 16.dp, bottom = 92.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        item {
            Surface(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(26.dp),
                color = StarGoldSoft,
                border = BorderStroke(2.dp, StarGold.copy(alpha = 0.6f))
            ) {
                Row(
                    modifier = Modifier.padding(20.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(16.dp)
                ) {
                    Surface(
                        modifier = Modifier.size(64.dp),
                        shape = CircleShape,
                        color = StarGold
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Icon(Icons.Rounded.Star, null, tint = Color.White, modifier = Modifier.size(36.dp))
                        }
                    }
                    Column {
                        Text(
                            text = "${toMarathiDigits(progress.totalStars)} एकूण स्टार्स!",
                            style = MaterialTheme.typography.headlineMedium.copy(fontWeight = FontWeight.ExtraBold),
                            color = MaterialTheme.colorScheme.onBackground
                        )
                        Text(
                            text = "रोज थोडा सराव कर आणि सर्व बॅजेस जिंक!",
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }
        }

        // Category Progress Breakdown
        item {
            Surface(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(24.dp),
                color = MaterialTheme.colorScheme.surface,
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline)
            ) {
                Column(
                    modifier = Modifier.padding(18.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Text(
                        text = "तुझी प्रगती",
                        style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold),
                        color = MaterialTheme.colorScheme.onBackground
                    )
                    ProgressBarRow("स्वर व बाराखडी", progress.swarDone, data.vowels.size, AccentOrange)
                    ProgressBarRow("शब्द सराव", progress.wordsDone, 50, AccentTeal)
                    ProgressBarRow("वाक्य वाचन", progress.sentencesDone, data.sentences.size, AccentIndigo)
                    ProgressBarRow("उतारा वाचन", progress.passagesDone, data.passages.size, AccentPink)
                    ProgressBarRow("खेळ व प्रश्न", progress.gamesDone, 30, AccentAmber)
                }
            }
        }

        item {
            Text(
                text = "तुझे बॅजेस",
                style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold),
                color = MaterialTheme.colorScheme.onBackground
            )
        }

        items(data.badges.chunked(2)) { pair ->
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                pair.forEach { badge ->
                    val unlocked = progress.totalStars >= badge.requiredStars
                    BadgeCard(
                        badge = badge,
                        unlocked = unlocked,
                        modifier = Modifier.weight(1f)
                    )
                }
                if (pair.size == 1) Spacer(Modifier.weight(1f))
            }
        }

        item {
            OutlinedButton(
                onClick = { confirmReset = true },
                modifier = Modifier
                    .fillMaxWidth()
                    .defaultMinSize(minHeight = 48.dp)
                    .testTag("reset_progress_button")
            ) {
                Icon(Icons.Rounded.Refresh, null, modifier = Modifier.size(18.dp))
                Spacer(Modifier.width(6.dp))
                Text("प्रगती पुन्हा शून्यावरून सुरू करा")
            }
        }
        item { Spacer(Modifier.height(16.dp)) }
    }

    if (confirmReset) {
        AlertDialog(
            onDismissRequest = { confirmReset = false },
            title = { Text("प्रगती पुसायची का?") },
            text = { Text("तुझे सर्व मिळालेले स्टार्स आणि पूर्ण केलेले टप्पे पुन्हा शून्य होतील.") },
            confirmButton = {
                TextButton(onClick = {
                    confirmReset = false
                    onResetProgress()
                }) { Text("होय, पुसा", color = AccentCoral) }
            },
            dismissButton = {
                TextButton(onClick = { confirmReset = false }) { Text("नाही") }
            }
        )
    }
}

@Composable
private fun ProgressBarRow(
    label: String,
    done: Int,
    target: Int,
    color: Color
) {
    Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Text(label, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurface)
            Text(
                "${toMarathiDigits(done)} / ${toMarathiDigits(target)}",
                style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold),
                color = color
            )
        }
        LinearProgressIndicator(
            progress = { (done / target.toFloat().coerceAtLeast(1f)).coerceIn(0f, 1f) },
            modifier = Modifier
                .fillMaxWidth()
                .height(10.dp)
                .clip(RoundedCornerShape(50)),
            color = color,
            trackColor = color.copy(alpha = 0.16f)
        )
    }
}

@Composable
private fun BadgeCard(
    badge: BadgeDefinition,
    unlocked: Boolean,
    modifier: Modifier = Modifier
) {
    val icon: ImageVector = when (badge.icon) {
        "star" -> Icons.Rounded.Star
        "book" -> Icons.Rounded.Book
        "record_voice_over" -> Icons.Rounded.RecordVoiceOver
        "menu_book" -> Icons.Rounded.AutoStories
        "emoji_events" -> Icons.Rounded.EmojiEvents
        else -> Icons.Rounded.WorkspacePremium
    }
    Surface(
        modifier = modifier,
        shape = RoundedCornerShape(22.dp),
        color = if (unlocked) MaterialTheme.colorScheme.surface else MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.7f),
        border = BorderStroke(
            width = if (unlocked) 2.dp else 1.dp,
            color = if (unlocked) StarGold else MaterialTheme.colorScheme.outline
        )
    ) {
        Column(
            modifier = Modifier.padding(14.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            Box(
                modifier = Modifier
                    .size(54.dp)
                    .clip(CircleShape)
                    .background(if (unlocked) StarGold else MaterialTheme.colorScheme.outline.copy(alpha = 0.5f)),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = if (unlocked) icon else Icons.Rounded.Lock,
                    contentDescription = badge.title,
                    tint = Color.White,
                    modifier = Modifier.size(28.dp)
                )
            }
            Text(
                text = badge.title,
                style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                color = MaterialTheme.colorScheme.onSurface,
                textAlign = TextAlign.Center
            )
            Text(
                text = if (unlocked) "जिंकला!" else "${toMarathiDigits(badge.requiredStars)} स्टार्स",
                style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                color = if (unlocked) SuccessGreen else MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}
