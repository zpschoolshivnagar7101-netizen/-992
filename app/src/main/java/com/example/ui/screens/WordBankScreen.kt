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
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AutoFixHigh
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.VolumeUp
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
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
import com.example.data.MarathiSyllableSplitter
import com.example.data.MarathiVisuals
import com.example.data.VachanaiData
import com.example.data.WordCategory
import com.example.ui.ProgressSnapshot
import com.example.ui.components.BouncyAudioButton
import com.example.ui.components.ScreenHeaderBar
import com.example.ui.components.toMarathiDigits
import com.example.ui.theme.AccentAmber
import com.example.ui.theme.AccentCoral
import com.example.ui.theme.AccentGreen
import com.example.ui.theme.AccentIndigo
import com.example.ui.theme.AccentOrange
import com.example.ui.theme.AccentPink
import com.example.ui.theme.AccentPurple
import com.example.ui.theme.AccentTeal
import com.example.ui.theme.NotoDevanagariFontFamily

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
fun WordBankScreen(
    data: VachanaiData,
    progress: ProgressSnapshot,
    isSpeaking: Boolean,
    onBack: () -> Unit,
    onSpeak: (String) -> Unit,
    onWordPracticed: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    var showSpecialSection by remember { mutableStateOf(false) }
    val vowelCategories = remember(data) { data.wordCategories.filter { !it.isSpecial } }
    val specialCategories = remember(data) { data.wordCategories.filter { it.isSpecial } }
    val activeList = if (showSpecialSection) specialCategories else vowelCategories

    var selectedCategoryId by remember { mutableStateOf(vowelCategories.first().id) }
    val activeCategory: WordCategory = activeList.find { it.id == selectedCategoryId } ?: activeList.first()

    var searchQuery by remember { mutableStateOf("") }
    var splitWord by remember { mutableStateOf<String?>(null) }

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
    ) {
        ScreenHeaderBar(
            title = "शब्द भांडार",
            subtitle = "स्वरांनुसार शब्द, जोडाक्षरे आणि शब्द फोड",
            stars = progress.totalStars,
            onBack = onBack
        )

        // Toggle between स्वरानुसार (अ–ऑ) and जोडाक्षरे व विशेष शब्द
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 4.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            listOf(
                false to "स्वरांनुसार (अ–ऑ)",
                true to "जोडाक्षरे व विशेष"
            ).forEach { (isSpecial, label) ->
                val selected = showSpecialSection == isSpecial
                val accent = if (isSpecial) AccentPurple else AccentTeal
                Surface(
                    modifier = Modifier
                        .weight(1f)
                        .defaultMinSize(minHeight = 48.dp)
                        .clip(RoundedCornerShape(16.dp))
                        .clickable {
                            showSpecialSection = isSpecial
                            selectedCategoryId = (if (isSpecial) specialCategories else vowelCategories).first().id
                        }
                        .testTag(if (isSpecial) "words_special_toggle" else "words_vowels_toggle"),
                    color = if (selected) accent else MaterialTheme.colorScheme.surface,
                    shape = RoundedCornerShape(16.dp),
                    border = BorderStroke(1.5.dp, if (selected) accent else MaterialTheme.colorScheme.outline)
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

        // Category tabs (scrollable row)
        LazyRow(
            contentPadding = PaddingValues(horizontal = 16.dp, vertical = 8.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            items(activeList, key = { it.id }) { cat ->
                val selected = cat.id == activeCategory.id
                val accent = if (cat.isSpecial) AccentPurple else AccentTeal
                Surface(
                    modifier = Modifier
                        .defaultMinSize(minWidth = 54.dp, minHeight = 48.dp)
                        .clip(RoundedCornerShape(16.dp))
                        .clickable { selectedCategoryId = cat.id }
                        .testTag("word_cat_${cat.id}"),
                    color = if (selected) accent else MaterialTheme.colorScheme.surface,
                    shape = RoundedCornerShape(16.dp),
                    border = BorderStroke(1.5.dp, if (selected) accent else MaterialTheme.colorScheme.outline)
                ) {
                    Box(
                        contentAlignment = Alignment.Center,
                        modifier = Modifier.padding(horizontal = 16.dp, vertical = 10.dp)
                    ) {
                        Text(
                            text = cat.title,
                            style = MaterialTheme.typography.titleMedium.copy(
                                fontWeight = FontWeight.Bold,
                                color = if (selected) Color.White else MaterialTheme.colorScheme.onSurface
                            )
                        )
                    }
                }
            }
        }

        // Search input
        OutlinedTextField(
            value = searchQuery,
            onValueChange = { searchQuery = it },
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 2.dp)
                .testTag("word_search_input"),
            placeholder = { Text("शब्द शोधा… (उदा. सूर्यास्त, कमळ)") },
            leadingIcon = { Icon(Icons.Rounded.Search, contentDescription = "शोधा") },
            trailingIcon = {
                if (searchQuery.isNotEmpty()) {
                    IconButton(onClick = { searchQuery = "" }) {
                        Icon(Icons.Rounded.Close, contentDescription = "शोध पुसा")
                    }
                }
            },
            singleLine = true,
            shape = RoundedCornerShape(18.dp),
            colors = OutlinedTextFieldDefaults.colors(
                focusedContainerColor = MaterialTheme.colorScheme.surface,
                unfocusedContainerColor = MaterialTheme.colorScheme.surface
            )
        )

        // Filtered word groups
        val query = searchQuery.trim()
        val displayGroups = remember(activeCategory, query, data.wordCategories) {
            if (query.isEmpty()) {
                activeCategory.groups
            } else {
                data.wordCategories.flatMap { cat ->
                    cat.groups.mapNotNull { g ->
                        val matched = g.words.filter { it.contains(query) }
                        if (matched.isEmpty()) null
                        else g.copy(label = "${cat.title} • ${g.label}", words = matched)
                    }
                }
            }
        }

        LazyColumn(
            modifier = Modifier.weight(1f),
            contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 16.dp, bottom = 92.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            if (query.isEmpty()) {
                item {
                    Surface(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(20.dp),
                        color = (if (activeCategory.isSpecial) AccentPurple else AccentTeal).copy(alpha = 0.12f)
                    ) {
                        Row(
                            modifier = Modifier.padding(14.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.AutoFixHigh,
                                contentDescription = null,
                                tint = if (activeCategory.isSpecial) AccentPurple else AccentTeal
                            )
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = activeCategory.subtitle,
                                    style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                                    color = MaterialTheme.colorScheme.onBackground
                                )
                                Text(
                                    text = "कोणत्याही शब्दावर क्लिक करून तो फोडून (Syllable Split) वाचा व ऐका!",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }
                    }
                }
            }

            if (displayGroups.isEmpty()) {
                item {
                    Surface(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(22.dp),
                        color = MaterialTheme.colorScheme.surface
                    ) {
                        Text(
                            text = "'$query' साठी शब्द सापडला नाही. वेगळा शब्द शोधा!",
                            modifier = Modifier.padding(24.dp),
                            style = MaterialTheme.typography.bodyLarge,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            } else {
                items(displayGroups) { group ->
                    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Text(
                                text = group.label,
                                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                                color = if (activeCategory.isSpecial) AccentPurple else AccentTeal
                            )
                            Surface(
                                shape = RoundedCornerShape(50),
                                color = MaterialTheme.colorScheme.surfaceVariant
                            ) {
                                Text(
                                    text = "${toMarathiDigits(group.words.size)} शब्द",
                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 2.dp),
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }
                        FlowRow(
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            group.words.forEach { word ->
                                val done = "word:$word" in progress.completedKeys
                                val wordEmoji = remember(word, activeCategory.id) {
                                    MarathiVisuals.emojiForWord(word, activeCategory.id)
                                }
                                Surface(
                                    modifier = Modifier
                                        .defaultMinSize(minHeight = 48.dp)
                                        .clip(RoundedCornerShape(20.dp))
                                        .clickable {
                                            splitWord = word
                                            onSpeak(word)
                                            onWordPracticed(word)
                                        },
                                    shape = RoundedCornerShape(20.dp),
                                    color = if (done) AccentTeal.copy(alpha = 0.14f) else MaterialTheme.colorScheme.surface,
                                    border = BorderStroke(
                                        1.2.dp,
                                        if (done) AccentTeal.copy(alpha = 0.65f) else MaterialTheme.colorScheme.outline
                                    ),
                                    shadowElevation = 2.dp
                                ) {
                                    Row(
                                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                                    ) {
                                        Text(
                                            text = wordEmoji,
                                            fontSize = 18.sp
                                        )
                                        Text(
                                            text = word,
                                            style = MaterialTheme.typography.bodyLarge.copy(
                                                fontFamily = NotoDevanagariFontFamily,
                                                fontSize = 18.sp,
                                                fontWeight = FontWeight.SemiBold
                                            ),
                                            color = MaterialTheme.colorScheme.onSurface
                                        )
                                        if (done) {
                                            Icon(
                                                imageVector = Icons.Rounded.CheckCircle,
                                                contentDescription = "सराव पूर्ण",
                                                tint = AccentGreen,
                                                modifier = Modifier.size(16.dp)
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }
            item { Spacer(Modifier.height(18.dp)) }
        }
    }

    // Syllable Split Bottom Sheet
    splitWord?.let { word ->
        SyllableSplitSheet(
            word = word,
            isSpeaking = isSpeaking,
            categoryId = activeCategory.id,
            onDismiss = { splitWord = null },
            onSpeak = onSpeak
        )
    }
}

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
fun SyllableSplitSheet(
    word: String,
    isSpeaking: Boolean,
    categoryId: String? = null,
    onDismiss: () -> Unit,
    onSpeak: (String) -> Unit
) {
    val syllables = remember(word) { MarathiSyllableSplitter.split(word) }
    val wordEmoji = remember(word, categoryId) { MarathiVisuals.emojiForWord(word, categoryId) }
    val chipColors = listOf(AccentOrange, AccentTeal, AccentIndigo, AccentPink, AccentPurple, AccentCoral, AccentAmber)

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        containerColor = MaterialTheme.colorScheme.surface,
        shape = RoundedCornerShape(topStart = 32.dp, topEnd = 32.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 24.dp)
                .padding(bottom = 32.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            Text(
                text = "शब्द फोड आणि उच्चार",
                style = MaterialTheme.typography.titleMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            Surface(
                modifier = Modifier.size(84.dp),
                shape = CircleShape,
                color = AccentTeal.copy(alpha = 0.14f),
                border = BorderStroke(2.dp, AccentTeal.copy(alpha = 0.4f)),
                shadowElevation = 4.dp
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Text(text = wordEmoji, fontSize = 44.sp)
                }
            }
            Text(
                text = word,
                style = MaterialTheme.typography.displayMedium.copy(
                    fontFamily = NotoDevanagariFontFamily,
                    fontWeight = FontWeight.Bold,
                    fontSize = 40.sp
                ),
                color = MaterialTheme.colorScheme.onBackground
            )

            // Syllable breakdown with '+' signs
            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(8.dp, Alignment.CenterHorizontally),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                syllables.forEachIndexed { idx, part ->
                    val color = chipColors[idx % chipColors.size]
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Surface(
                            modifier = Modifier
                                .defaultMinSize(minWidth = 56.dp, minHeight = 56.dp)
                                .clip(RoundedCornerShape(18.dp))
                                .clickable { onSpeak(part) },
                            shape = RoundedCornerShape(18.dp),
                            color = color.copy(alpha = 0.16f),
                            border = BorderStroke(2.dp, color)
                        ) {
                            Box(
                                contentAlignment = Alignment.Center,
                                modifier = Modifier.padding(horizontal = 16.dp, vertical = 10.dp)
                            ) {
                                Text(
                                    text = part,
                                    style = MaterialTheme.typography.headlineMedium.copy(
                                        fontFamily = NotoDevanagariFontFamily,
                                        fontWeight = FontWeight.Bold,
                                        color = color
                                    )
                                )
                            }
                        }
                        if (idx < syllables.lastIndex) {
                            Text(
                                text = "+",
                                style = MaterialTheme.typography.headlineMedium.copy(
                                    fontWeight = FontWeight.Bold,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            )
                        }
                    }
                }
            }

            Text(
                text = "प्रत्येक तुकड्यावर टॅप करून त्याचा उच्चार ऐका!",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )

            Row(
                horizontalArrangement = Arrangement.spacedBy(12.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                BouncyAudioButton(
                    isSpeaking = isSpeaking,
                    label = "पूर्ण शब्द ऐका",
                    containerColor = AccentTeal,
                    onClick = { onSpeak(word) }
                )
                Surface(
                    modifier = Modifier
                        .defaultMinSize(minHeight = 48.dp)
                        .clip(RoundedCornerShape(50))
                        .clickable {
                            onSpeak(syllables.joinToString(" . ") + " . " + word)
                        },
                    shape = RoundedCornerShape(50),
                    color = MaterialTheme.colorScheme.surfaceVariant
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 16.dp, vertical = 10.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Icon(Icons.Rounded.VolumeUp, null, tint = AccentIndigo, modifier = Modifier.size(18.dp))
                        Text("फोडून ऐका", style = MaterialTheme.typography.labelLarge, color = AccentIndigo)
                    }
                }
            }
        }
    }
}
