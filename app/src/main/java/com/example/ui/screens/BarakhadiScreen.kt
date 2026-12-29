package com.example.ui.screens

import androidx.compose.animation.animateColorAsState
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectDragGestures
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
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Brush
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.Undo
import androidx.compose.material.icons.rounded.VolumeUp
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.MarathiSyllableSplitter
import com.example.data.MarathiVisuals
import com.example.data.VachanaiData
import com.example.data.VowelItem
import com.example.ui.ProgressSnapshot
import com.example.ui.components.BouncyAudioButton
import com.example.ui.components.ScreenHeaderBar
import com.example.ui.theme.AccentCoral
import com.example.ui.theme.AccentGreen
import com.example.ui.theme.AccentIndigo
import com.example.ui.theme.AccentOrange
import com.example.ui.theme.AccentTeal
import com.example.ui.theme.Baloo2FontFamily
import com.example.ui.theme.NotoDevanagariFontFamily
import com.example.ui.theme.SaffronPrimary
import com.example.ui.theme.matraColorByName

private data class TraceStroke(val points: List<Offset>, val color: Color)

@Composable
fun BarakhadiScreen(
    data: VachanaiData,
    progress: ProgressSnapshot,
    isSpeaking: Boolean,
    onBack: () -> Unit,
    onSpeak: (String) -> Unit,
    onMarkVowelDone: (VowelItem) -> Unit,
    modifier: Modifier = Modifier
) {
    var selectedTab by remember { mutableStateOf(0) } // 0 = स्वर, 1 = बाराखडी, 2 = गिरवणे
    var selectedVowel by remember { mutableStateOf(data.vowels.first()) }
    var selectedConsonant by remember { mutableStateOf(data.consonants.first()) }
    var traceLetter by remember { mutableStateOf(data.vowels.first().letter) }

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
    ) {
        ScreenHeaderBar(
            title = "स्वर व बाराखडी",
            subtitle = "अ ते अः, ॲ, ऑ व अक्षर गिरवणे",
            stars = progress.totalStars,
            onBack = onBack
        )

        // Sub-mode tabs
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 6.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            listOf("स्वर (१५)", "चौदाखडी", "गिरवा पाटी").forEachIndexed { idx, label ->
                val selected = selectedTab == idx
                val bg by animateColorAsState(
                    if (selected) SaffronPrimary else MaterialTheme.colorScheme.surface,
                    label = "tab_bg"
                )
                Surface(
                    modifier = Modifier
                        .weight(1f)
                        .defaultMinSize(minHeight = 48.dp)
                        .clip(RoundedCornerShape(16.dp))
                        .clickable { selectedTab = idx }
                        .testTag("barakhadi_tab_$idx"),
                    color = bg,
                    shape = RoundedCornerShape(16.dp),
                    border = BorderStroke(
                        1.dp,
                        if (selected) SaffronPrimary else MaterialTheme.colorScheme.outline
                    )
                ) {
                    Box(contentAlignment = Alignment.Center, modifier = Modifier.padding(vertical = 10.dp)) {
                        Text(
                            text = label,
                            style = MaterialTheme.typography.labelLarge,
                            color = if (selected) Color.White else MaterialTheme.colorScheme.onSurface
                        )
                    }
                }
            }
        }

        when (selectedTab) {
            0 -> VowelsTabContent(
                vowels = data.vowels,
                selectedVowel = selectedVowel,
                completedKeys = progress.completedKeys,
                isSpeaking = isSpeaking,
                onSelectVowel = { vowel ->
                    selectedVowel = vowel
                    traceLetter = vowel.letter
                    onSpeak(vowel.soundText)
                    onMarkVowelDone(vowel)
                },
                onOpenTrace = { letter ->
                    traceLetter = letter
                    selectedTab = 2
                }
            )
            1 -> BarakhadiGridContent(
                vowels = data.vowels,
                consonants = data.consonants,
                selectedConsonant = selectedConsonant,
                onSelectConsonant = { c ->
                    selectedConsonant = c
                    onSpeak(c)
                },
                onTapCell = { text ->
                    traceLetter = text
                    onSpeak(text)
                },
                onOpenTrace = { letter ->
                    traceLetter = letter
                    selectedTab = 2
                }
            )
            2 -> TracingCanvasContent(
                letter = traceLetter,
                quickLetters = data.vowels.map { it.letter } + data.consonants.take(12),
                onPickLetter = { letter ->
                    traceLetter = letter
                    onSpeak(letter)
                },
                onSpeak = { onSpeak(traceLetter) },
                onPracticeDone = { onMarkVowelDone(selectedVowel) }
            )
        }
    }
}

@Composable
private fun VowelsTabContent(
    vowels: List<VowelItem>,
    selectedVowel: VowelItem,
    completedKeys: Set<String>,
    isSpeaking: Boolean,
    onSelectVowel: (VowelItem) -> Unit,
    onOpenTrace: (String) -> Unit
) {
    val activeColor = matraColorByName(selectedVowel.color)
    LazyColumn(
        contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 16.dp, bottom = 92.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        // Spotlight card for selected vowel
        item {
            val vowelEmoji = MarathiVisuals.vowelEmoji(selectedVowel.id)
            Surface(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(30.dp),
                color = activeColor.copy(alpha = 0.14f),
                border = BorderStroke(2.dp, activeColor.copy(alpha = 0.55f)),
                shadowElevation = 5.dp
            ) {
                Row(
                    modifier = Modifier.padding(18.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(16.dp)
                ) {
                    Surface(
                        modifier = Modifier.size(96.dp),
                        shape = RoundedCornerShape(26.dp),
                        color = activeColor,
                        shadowElevation = 6.dp
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Text(
                                text = selectedVowel.letter,
                                style = MaterialTheme.typography.displayLarge.copy(
                                    color = Color.White,
                                    fontSize = 48.sp
                                )
                            )
                            Text(
                                text = vowelEmoji,
                                fontSize = 20.sp,
                                modifier = Modifier
                                    .align(Alignment.TopEnd)
                                    .padding(6.dp)
                            )
                        }
                    }
                    Column(
                        modifier = Modifier.weight(1f),
                        verticalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        Text(
                            text = selectedVowel.matraName,
                            style = MaterialTheme.typography.titleLarge.copy(
                                color = activeColor,
                                fontWeight = FontWeight.Bold
                            )
                        )
                        val symbolText = if (selectedVowel.matra.isEmpty()) {
                            "स्वतंत्र स्वर"
                        } else {
                            "चिन्ह:  क + ${selectedVowel.matra} = क${selectedVowel.matra}"
                        }
                        Text(
                            text = symbolText,
                            style = MaterialTheme.typography.titleMedium,
                            color = MaterialTheme.colorScheme.onBackground
                        )
                        Text(
                            text = "उदाहरण: ${selectedVowel.exampleWord}",
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        Spacer(Modifier.height(4.dp))
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            BouncyAudioButton(
                                isSpeaking = isSpeaking,
                                label = "उच्चार",
                                containerColor = activeColor,
                                onClick = { onSelectVowel(selectedVowel) }
                            )
                            Surface(
                                modifier = Modifier
                                    .defaultMinSize(minHeight = 48.dp)
                                    .clip(RoundedCornerShape(50))
                                    .clickable { onOpenTrace(selectedVowel.letter) }
                                    .testTag("trace_selected_vowel_button"),
                                shape = RoundedCornerShape(50),
                                color = MaterialTheme.colorScheme.surface,
                                border = BorderStroke(1.5.dp, activeColor)
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                                ) {
                                    Icon(
                                        imageVector = Icons.Rounded.Brush,
                                        contentDescription = "अक्षर गिरवा",
                                        tint = activeColor,
                                        modifier = Modifier.size(18.dp)
                                    )
                                    Text(
                                        text = "गिरवा",
                                        style = MaterialTheme.typography.labelLarge,
                                        color = activeColor
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }

        // Colorful grid of all 15 vowels (3 per row)
        items(vowels.chunked(3)) { rowItems ->
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                rowItems.forEach { vowel ->
                    val color = matraColorByName(vowel.color)
                    val isSelected = vowel.id == selectedVowel.id
                    val done = "swar:${vowel.id}" in completedKeys
                    Surface(
                        modifier = Modifier
                            .weight(1f)
                            .defaultMinSize(minHeight = 112.dp)
                            .clip(RoundedCornerShape(26.dp))
                            .clickable { onSelectVowel(vowel) }
                            .testTag("vowel_tile_${vowel.id}"),
                        shape = RoundedCornerShape(26.dp),
                        color = if (isSelected) color else MaterialTheme.colorScheme.surface,
                        border = BorderStroke(
                            width = if (isSelected) 2.5.dp else 1.5.dp,
                            color = color.copy(alpha = if (isSelected) 1f else 0.4f)
                        ),
                        shadowElevation = if (isSelected) 6.dp else 3.dp
                    ) {
                        Box(modifier = Modifier.padding(10.dp)) {
                            Text(
                                text = MarathiVisuals.vowelEmoji(vowel.id),
                                fontSize = 18.sp,
                                modifier = Modifier.align(Alignment.TopStart)
                            )
                            if (done) {
                                Icon(
                                    imageVector = Icons.Rounded.CheckCircle,
                                    contentDescription = "पूर्ण झाले",
                                    tint = if (isSelected) Color.White else AccentGreen,
                                    modifier = Modifier
                                        .size(18.dp)
                                        .align(Alignment.TopEnd)
                                )
                            }
                            Column(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(top = 8.dp),
                                horizontalAlignment = Alignment.CenterHorizontally,
                                verticalArrangement = Arrangement.spacedBy(2.dp)
                            ) {
                                Text(
                                    text = vowel.letter,
                                    style = MaterialTheme.typography.displayMedium.copy(
                                        fontFamily = Baloo2FontFamily,
                                        color = if (isSelected) Color.White else color
                                    )
                                )
                                Text(
                                    text = vowel.matraName,
                                    style = MaterialTheme.typography.labelSmall.copy(
                                        fontWeight = FontWeight.SemiBold
                                    ),
                                    color = if (isSelected) Color.White.copy(alpha = 0.92f) else MaterialTheme.colorScheme.onSurfaceVariant,
                                    textAlign = TextAlign.Center,
                                    maxLines = 2
                                )
                            }
                        }
                    }
                }
                repeat(3 - rowItems.size) { Spacer(Modifier.weight(1f)) }
            }
        }
    }
}

@Composable
private fun BarakhadiGridContent(
    vowels: List<VowelItem>,
    consonants: List<String>,
    selectedConsonant: String,
    onSelectConsonant: (String) -> Unit,
    onTapCell: (String) -> Unit,
    onOpenTrace: (String) -> Unit
) {
    val cells = remember(selectedConsonant, vowels) {
        MarathiSyllableSplitter.buildBarakhadi(selectedConsonant, vowels.filter { it.id != "ru" })
    }

    LazyColumn(
        contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 16.dp, bottom = 92.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            Text(
                text = "व्यंजन निवडा (क ते ज्ञ):",
                style = MaterialTheme.typography.titleMedium,
                color = MaterialTheme.colorScheme.onBackground
            )
            Spacer(Modifier.height(8.dp))
            LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                items(consonants) { c ->
                    val selected = c == selectedConsonant
                    Surface(
                        modifier = Modifier
                            .defaultMinSize(minWidth = 52.dp, minHeight = 52.dp)
                            .clip(RoundedCornerShape(16.dp))
                            .clickable { onSelectConsonant(c) },
                        shape = RoundedCornerShape(16.dp),
                        color = if (selected) AccentTeal else MaterialTheme.colorScheme.surface,
                        border = BorderStroke(1.5.dp, if (selected) AccentTeal else MaterialTheme.colorScheme.outline)
                    ) {
                        Box(contentAlignment = Alignment.Center, modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp)) {
                            Text(
                                text = c,
                                style = MaterialTheme.typography.headlineMedium.copy(
                                    fontFamily = Baloo2FontFamily,
                                    color = if (selected) Color.White else MaterialTheme.colorScheme.onSurface
                                )
                            )
                        }
                    }
                }
            }
        }

        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text(
                    text = "'$selectedConsonant' ची चौदाखडी",
                    style = MaterialTheme.typography.titleLarge,
                    color = AccentTeal
                )
                Surface(
                    modifier = Modifier
                        .defaultMinSize(minHeight = 48.dp)
                        .clip(RoundedCornerShape(50))
                        .clickable { onOpenTrace(selectedConsonant) },
                    shape = RoundedCornerShape(50),
                    color = SaffronPrimary.copy(alpha = 0.14f)
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 14.dp, vertical = 8.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        Icon(Icons.Rounded.Brush, null, tint = SaffronPrimary, modifier = Modifier.size(18.dp))
                        Text("'$selectedConsonant' गिरवा", style = MaterialTheme.typography.labelLarge, color = SaffronPrimary)
                    }
                }
            }
        }

        items(cells.chunked(3)) { row ->
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                row.forEach { cell ->
                    val color = matraColorByName(cell.color)
                    Surface(
                        modifier = Modifier
                            .weight(1f)
                            .defaultMinSize(minHeight = 96.dp)
                            .clip(RoundedCornerShape(22.dp))
                            .clickable { onTapCell(cell.combined) },
                        shape = RoundedCornerShape(22.dp),
                        color = color.copy(alpha = 0.12f),
                        border = BorderStroke(1.5.dp, color.copy(alpha = 0.5f))
                    ) {
                        Column(
                            modifier = Modifier.padding(10.dp),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.Center
                        ) {
                            Text(
                                text = cell.combined,
                                style = MaterialTheme.typography.displayMedium.copy(
                                    fontFamily = NotoDevanagariFontFamily,
                                    fontWeight = FontWeight.Bold,
                                    color = color
                                )
                            )
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(3.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.VolumeUp,
                                    contentDescription = null,
                                    tint = color,
                                    modifier = Modifier.size(14.dp)
                                )
                                Text(
                                    text = cell.vowelLetter,
                                    style = MaterialTheme.typography.labelMedium,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }
                    }
                }
                repeat(3 - row.size) { Spacer(Modifier.weight(1f)) }
            }
        }
    }
}

@Composable
private fun TracingCanvasContent(
    letter: String,
    quickLetters: List<String>,
    onPickLetter: (String) -> Unit,
    onSpeak: () -> Unit,
    onPracticeDone: () -> Unit
) {
    val strokes = remember(letter) { mutableStateListOf<TraceStroke>() }
    var activePoints by remember(letter) { mutableStateOf<List<Offset>>(emptyList()) }
    var brushColor by remember { mutableStateOf(SaffronPrimary) }
    val palette = listOf(SaffronPrimary, AccentTeal, AccentIndigo, AccentCoral, AccentGreen)

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = 16.dp, vertical = 8.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        // Quick letter chooser
        LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            items(quickLetters) { item ->
                val selected = item == letter
                Surface(
                    modifier = Modifier
                        .defaultMinSize(minWidth = 48.dp, minHeight = 48.dp)
                        .clip(RoundedCornerShape(14.dp))
                        .clickable { onPickLetter(item) },
                    color = if (selected) AccentOrange else MaterialTheme.colorScheme.surface,
                    shape = RoundedCornerShape(14.dp),
                    border = BorderStroke(1.dp, if (selected) AccentOrange else MaterialTheme.colorScheme.outline)
                ) {
                    Box(contentAlignment = Alignment.Center, modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp)) {
                        Text(
                            text = item,
                            style = MaterialTheme.typography.titleLarge.copy(
                                color = if (selected) Color.White else MaterialTheme.colorScheme.onSurface
                            )
                        )
                    }
                }
            }
        }

        // Interactive Tracing Slate
        Surface(
            modifier = Modifier
                .fillMaxWidth()
                .weight(1f),
            shape = RoundedCornerShape(28.dp),
            color = MaterialTheme.colorScheme.surface,
            border = BorderStroke(3.dp, MaterialTheme.colorScheme.outline),
            shadowElevation = 4.dp
        ) {
            Box(modifier = Modifier.fillMaxSize()) {
                // Dotted notebook guide lines
                val guideColor = MaterialTheme.colorScheme.outline.copy(alpha = 0.55f)
                Canvas(modifier = Modifier.fillMaxSize()) {
                    val midY = size.height / 2f
                    val topY = size.height * 0.25f
                    val botY = size.height * 0.75f
                    drawLine(guideColor, Offset(24f, topY), Offset(size.width - 24f, topY), strokeWidth = 2f)
                    drawLine(guideColor, Offset(24f, midY), Offset(size.width - 24f, midY), strokeWidth = 2f)
                    drawLine(guideColor, Offset(24f, botY), Offset(size.width - 24f, botY), strokeWidth = 2f)
                }
                // Faint watermark Devanagari letter to trace over
                Text(
                    text = letter,
                    modifier = Modifier.align(Alignment.Center),
                    style = MaterialTheme.typography.displayLarge.copy(
                        fontFamily = NotoDevanagariFontFamily,
                        fontSize = 190.sp,
                        lineHeight = 220.sp,
                        fontWeight = FontWeight.Bold
                    ),
                    color = MaterialTheme.colorScheme.primary.copy(alpha = 0.16f)
                )
                // User finger strokes
                Canvas(
                    modifier = Modifier
                        .fillMaxSize()
                        .testTag("tracing_canvas")
                        .pointerInput(letter, brushColor) {
                            detectDragGestures(
                                onDragStart = { offset ->
                                    activePoints = listOf(offset)
                                },
                                onDrag = { change, _ ->
                                    change.consume()
                                    activePoints = activePoints + change.position
                                },
                                onDragEnd = {
                                    if (activePoints.isNotEmpty()) {
                                        strokes.add(TraceStroke(activePoints, brushColor))
                                    }
                                    activePoints = emptyList()
                                },
                                onDragCancel = { activePoints = emptyList() }
                            )
                        }
                ) {
                    val strokeStyle = Stroke(
                        width = 18.dp.toPx(),
                        cap = StrokeCap.Round,
                        join = StrokeJoin.Round
                    )
                    strokes.forEach { stroke ->
                        drawSmoothPath(stroke.points, stroke.color, strokeStyle)
                    }
                    if (activePoints.isNotEmpty()) {
                        drawSmoothPath(activePoints, brushColor, strokeStyle)
                    }
                }
                Surface(
                    modifier = Modifier
                        .align(Alignment.TopStart)
                        .padding(14.dp),
                    shape = RoundedCornerShape(50),
                    color = MaterialTheme.colorScheme.surfaceVariant
                ) {
                    Text(
                        text = "बोटाने '$letter' अक्षर गिरवा",
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        }

        // Color picker & controls row
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Row(horizontalArrangement = Arrangement.spacedBy(4.dp), verticalAlignment = Alignment.CenterVertically) {
                palette.forEach { col ->
                    val selected = col == brushColor
                    Box(
                        modifier = Modifier
                            .defaultMinSize(minWidth = 48.dp, minHeight = 48.dp)
                            .clip(CircleShape)
                            .clickable { brushColor = col },
                        contentAlignment = Alignment.Center
                    ) {
                        Box(
                            modifier = Modifier
                                .size(if (selected) 34.dp else 26.dp)
                                .clip(CircleShape)
                                .background(col)
                        )
                    }
                }
            }
            Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                OutlinedButton(
                    onClick = { if (strokes.isNotEmpty()) strokes.removeAt(strokes.lastIndex) },
                    modifier = Modifier.defaultMinSize(minHeight = 48.dp),
                    contentPadding = PaddingValues(horizontal = 12.dp)
                ) {
                    Icon(Icons.Rounded.Undo, contentDescription = "मागील रेषा काढा", modifier = Modifier.size(18.dp))
                }
                OutlinedButton(
                    onClick = { strokes.clear() },
                    modifier = Modifier
                        .defaultMinSize(minHeight = 48.dp)
                        .testTag("clear_canvas_button"),
                    contentPadding = PaddingValues(horizontal = 12.dp)
                ) {
                    Icon(Icons.Rounded.DeleteOutline, contentDescription = "पाटी पुसा", modifier = Modifier.size(18.dp))
                }
            }
        }

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            BouncyAudioButton(
                isSpeaking = false,
                label = "उच्चार ऐका",
                containerColor = AccentTeal,
                onClick = onSpeak,
                modifier = Modifier.weight(1f)
            )
            Button(
                onClick = onPracticeDone,
                enabled = strokes.isNotEmpty(),
                modifier = Modifier
                    .weight(1f)
                    .defaultMinSize(minHeight = 48.dp)
                    .testTag("tracing_done_button"),
                colors = ButtonDefaults.buttonColors(containerColor = SaffronPrimary)
            ) {
                Icon(Icons.Rounded.CheckCircle, null, modifier = Modifier.size(18.dp))
                Spacer(Modifier.width(6.dp))
                Text("पूर्ण झाले!")
            }
        }
        Spacer(Modifier.height(74.dp))
    }
}

private fun androidx.compose.ui.graphics.drawscope.DrawScope.drawSmoothPath(
    points: List<Offset>,
    color: Color,
    style: Stroke
) {
    if (points.size == 1) {
        drawCircle(color = color, radius = style.width / 2f, center = points.first())
        return
    }
    val path = Path().apply {
        moveTo(points.first().x, points.first().y)
        for (i in 1 until points.size) {
            lineTo(points[i].x, points[i].y)
        }
    }
    drawPath(path = path, color = color, style = style)
}
