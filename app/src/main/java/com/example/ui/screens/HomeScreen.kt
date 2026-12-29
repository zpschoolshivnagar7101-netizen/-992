package com.example.ui.screens

import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AutoStories
import androidx.compose.material.icons.rounded.EmojiEvents
import androidx.compose.material.icons.rounded.MenuBook
import androidx.compose.material.icons.rounded.RecordVoiceOver
import androidx.compose.material.icons.rounded.Star
import androidx.compose.material.icons.rounded.TextFields
import androidx.compose.material.icons.rounded.VolumeOff
import androidx.compose.material.icons.rounded.VolumeUp
import androidx.compose.material3.ElevatedCard
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.data.VachanaiData
import com.example.ui.ProgressSnapshot
import com.example.ui.components.PlayfulModuleCard
import com.example.ui.components.StarCounterPill
import com.example.ui.components.StoryIllustrationImage
import com.example.ui.components.toMarathiDigits
import com.example.ui.theme.Baloo2FontFamily
import com.example.ui.theme.GameRedAccent
import com.example.ui.theme.IndigoTertiary
import com.example.ui.theme.ModuleBgGames
import com.example.ui.theme.ModuleBgPassages
import com.example.ui.theme.ModuleBgSentences
import com.example.ui.theme.ModuleBgSwar
import com.example.ui.theme.ModuleBgWords
import com.example.ui.theme.ParrotGreen
import com.example.ui.theme.SaffronPrimary
import com.example.ui.theme.SkyWordAccent
import com.example.ui.theme.StarGold
import com.example.ui.theme.StoryPinkAccent
import com.example.ui.theme.TealSecondary

enum class AppDestination(val route: String, val labelMr: String) {
    HOME("home", "मुखपृष्ठ"),
    BARAKHADI("barakhadi", "बाराखडी"),
    WORDS("words", "शब्द"),
    SENTENCES("sentences", "वाक्ये"),
    PASSAGES("passages", "उतारे"),
    GAMES("games", "खेळ")
}

@Composable
fun HomeScreen(
    data: VachanaiData,
    progress: ProgressSnapshot,
    onNavigate: (AppDestination) -> Unit,
    onToggleSound: () -> Unit,
    onSpeakGreeting: () -> Unit,
    modifier: Modifier = Modifier
) {
    val totalWords = data.wordCategories.sumOf { cat -> cat.groups.sumOf { it.words.size } }
    val nextBadge = data.badges.firstOrNull { progress.totalStars < it.requiredStars }
    val overallFraction = (progress.totalStars / 75f).coerceIn(0f, 1f)

    LazyColumn(
        modifier = modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background),
        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 14.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        // Cheerful header with app name, sound toggle, and star counter
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "वाचनाई",
                        style = MaterialTheme.typography.displayMedium.copy(
                            fontFamily = Baloo2FontFamily,
                            fontWeight = FontWeight.ExtraBold
                        ),
                        color = SaffronPrimary
                    )
                    Text(
                        text = "मराठी वाचन मित्र • इयत्ता १ ली ते ५ वी",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                IconButton(
                    onClick = onToggleSound,
                    modifier = Modifier.testTag("sound_toggle_button")
                ) {
                    Surface(
                        shape = CircleShape,
                        color = MaterialTheme.colorScheme.surface,
                        border = BorderStroke(1.5.dp, MaterialTheme.colorScheme.outline),
                        shadowElevation = 3.dp
                    ) {
                        Box(modifier = Modifier.size(40.dp), contentAlignment = Alignment.Center) {
                            Icon(
                                imageVector = if (progress.soundEnabled) Icons.Rounded.VolumeUp else Icons.Rounded.VolumeOff,
                                contentDescription = if (progress.soundEnabled) "आवाज बंद करा" else "आवाज सुरू करा",
                                tint = if (progress.soundEnabled) TealSecondary else MaterialTheme.colorScheme.onSurfaceVariant,
                                modifier = Modifier.size(20.dp)
                            )
                        }
                    }
                }
                Spacer(Modifier.width(6.dp))
                StarCounterPill(
                    stars = progress.totalStars,
                    onClick = { onNavigate(AppDestination.GAMES) }
                )
            }
        }

        // Illustrated Cartoon Hero Banner with kids reading happily under a mango tree
        item {
            val interactionSource = remember { MutableInteractionSource() }
            val pressed by interactionSource.collectIsPressedAsState()
            val scale by animateFloatAsState(
                targetValue = if (pressed) 0.97f else 1f,
                animationSpec = spring(dampingRatio = Spring.DampingRatioLowBouncy),
                label = "hero_scale"
            )
            ElevatedCard(
                modifier = Modifier
                    .fillMaxWidth()
                    .scale(scale)
                    .clip(RoundedCornerShape(32.dp))
                    .clickable(interactionSource = interactionSource, indication = androidx.compose.material3.ripple()) {
                        onSpeakGreeting()
                    }
                    .testTag("hero_greeting_card"),
                shape = RoundedCornerShape(32.dp),
                elevation = CardDefaults.elevatedCardElevation(defaultElevation = 8.dp)
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .aspectRatio(16f / 10f)
                ) {
                    StoryIllustrationImage(
                        drawableRes = R.drawable.img_hero_kids_reading,
                        contentDescription = "आनंदाने पुस्तक वाचणारी मुले, शाळा आणि निसर्ग चित्र",
                        modifier = Modifier.fillMaxSize(),
                        contentScale = ContentScale.Crop
                    )
                    // Gentle bottom gradient scrim so Marathi greeting text pops cleanly
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .background(
                                Brush.verticalGradient(
                                    colorStops = arrayOf(
                                        0.0f to Color.Transparent,
                                        0.48f to Color.Transparent,
                                        1.0f to Color(0xD81D3557)
                                    )
                                )
                            )
                    )
                    // Top-right star goal ring floating neatly
                    Surface(
                        modifier = Modifier
                            .align(Alignment.TopEnd)
                            .padding(12.dp)
                            .size(60.dp),
                        shape = CircleShape,
                        color = Color.White.copy(alpha = 0.9f),
                        shadowElevation = 4.dp
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Canvas(modifier = Modifier.fillMaxSize().padding(4.dp)) {
                                val stroke = Stroke(width = 6.dp.toPx(), cap = StrokeCap.Round)
                                drawArc(
                                    color = StarGold.copy(alpha = 0.28f),
                                    startAngle = 0f,
                                    sweepAngle = 360f,
                                    useCenter = false,
                                    style = stroke
                                )
                                drawArc(
                                    color = SaffronPrimary,
                                    startAngle = -90f,
                                    sweepAngle = 360f * overallFraction.coerceAtLeast(0.08f),
                                    useCenter = false,
                                    style = stroke
                                )
                            }
                            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                Icon(Icons.Rounded.Star, null, tint = StarGold, modifier = Modifier.size(16.dp))
                                Text(
                                    text = toMarathiDigits(progress.totalStars),
                                    style = MaterialTheme.typography.labelLarge.copy(
                                        fontWeight = FontWeight.ExtraBold,
                                        fontSize = 13.sp
                                    ),
                                    color = MaterialTheme.colorScheme.onBackground
                                )
                            }
                        }
                    }

                    // Friendly bottom greeting caption
                    Column(
                        modifier = Modifier
                            .align(Alignment.BottomStart)
                            .fillMaxWidth()
                            .padding(horizontal = 18.dp, vertical = 14.dp)
                    ) {
                        Text(
                            text = "नमस्कार मित्रा! चला आनंदाने वाचूया",
                            style = MaterialTheme.typography.headlineMedium.copy(
                                fontWeight = FontWeight.ExtraBold,
                                color = Color.White
                            )
                        )
                        val tip = if (nextBadge != null) {
                            "पुढचा बॅज '${nextBadge.title}' साठी अजून ${toMarathiDigits((nextBadge.requiredStars - progress.totalStars).coerceAtLeast(1))} स्टार्स • आवाजासाठी टॅप करा"
                        } else {
                            "शाब्बास! तू 'वाचनाई तारा' बनला आहेस! ⭐"
                        }
                        Text(
                            text = tip,
                            style = MaterialTheme.typography.bodySmall.copy(
                                color = Color.White.copy(alpha = 0.96f),
                                fontWeight = FontWeight.Medium
                            ),
                            maxLines = 2
                        )
                    }
                }
            }
        }

        // Quick Stats Strip with playful emojis
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                MiniStatChip("📚", toMarathiDigits(totalWords), "शब्द", TealSecondary, Modifier.weight(1f))
                MiniStatChip("📝", toMarathiDigits(data.sentences.size), "वाक्ये", ParrotGreen, Modifier.weight(1f))
                MiniStatChip("📖", toMarathiDigits(data.passages.size), "उतारे", IndigoTertiary, Modifier.weight(1f))
            }
        }

        item {
            Text(
                text = "तुझे रंगीत वाचन विभाग",
                style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold),
                color = MaterialTheme.colorScheme.onBackground,
                modifier = Modifier.padding(top = 2.dp)
            )
        }

        // 5 Color-Coded Modules matching user's exact palette
        item {
            PlayfulModuleCard(
                title = "१. स्वर व बाराखडी",
                subtitle = "अ ते अः, ॲ, ऑ, उच्चार व बोटाने अक्षर गिरवणे",
                badgeLabel = "🎨 गिरवा व ऐका",
                backgroundColor = ModuleBgSwar,
                accentColor = SaffronPrimary,
                icon = Icons.Rounded.TextFields,
                progressFraction = progress.swarDone / data.vowels.size.toFloat().coerceAtLeast(1f),
                progressText = "${toMarathiDigits(progress.swarDone)}/${toMarathiDigits(data.vowels.size)}",
                onClick = { onNavigate(AppDestination.BARAKHADI) },
                testTagName = "module_barakhadi_card",
                modifier = Modifier.fillMaxWidth()
            )
        }

        item {
            PlayfulModuleCard(
                title = "२. शब्द भांडार",
                subtitle = "चित्रांसह फ्लॅशकार्ड्स, जोडाक्षरे व शब्द फोड",
                badgeLabel = "🖼️ ${toMarathiDigits(totalWords)}+ शब्द",
                backgroundColor = ModuleBgWords,
                accentColor = SkyWordAccent,
                icon = Icons.Rounded.MenuBook,
                progressFraction = progress.wordsDone / 30f,
                progressText = "${toMarathiDigits(progress.wordsDone)} सराव",
                onClick = { onNavigate(AppDestination.WORDS) },
                testTagName = "module_words_card",
                modifier = Modifier.fillMaxWidth()
            )
        }

        item {
            PlayfulModuleCard(
                title = "३. वाक्य वाचन",
                subtitle = "२ ते ५ शब्दांची २०० वाक्ये • कराओके हायलाइट",
                badgeLabel = "🎤 २०० वाक्ये",
                backgroundColor = ModuleBgSentences,
                accentColor = ParrotGreen,
                icon = Icons.Rounded.RecordVoiceOver,
                progressFraction = progress.sentencesDone / data.sentences.size.toFloat().coerceAtLeast(1f),
                progressText = "${toMarathiDigits(progress.sentencesDone)}/${toMarathiDigits(data.sentences.size)}",
                onClick = { onNavigate(AppDestination.SENTENCES) },
                testTagName = "module_sentences_card",
                modifier = Modifier.fillMaxWidth()
            )
        }

        item {
            PlayfulModuleCard(
                title = "४. उतारा वाचन",
                subtitle = "कथा चित्रांसह ३ स्तर, वेग नियंत्रण व रेकॉर्डर",
                badgeLabel = "📖 १०० उतारे",
                backgroundColor = ModuleBgPassages,
                accentColor = IndigoTertiary,
                icon = Icons.Rounded.AutoStories,
                progressFraction = progress.passagesDone / data.passages.size.toFloat().coerceAtLeast(1f),
                progressText = "${toMarathiDigits(progress.passagesDone)}/${toMarathiDigits(data.passages.size)}",
                onClick = { onNavigate(AppDestination.PASSAGES) },
                testTagName = "module_passages_card",
                modifier = Modifier.fillMaxWidth()
            )
        }

        item {
            PlayfulModuleCard(
                title = "५. खेळ व प्रगती अहवाल",
                subtitle = "अक्षरे जुळवा, रिकाम्या जागा, प्रश्नमंजुषा व बॅजेस",
                badgeLabel = "🏆 स्टार्स व बॅजेस",
                backgroundColor = ModuleBgGames,
                accentColor = GameRedAccent,
                icon = Icons.Rounded.EmojiEvents,
                progressFraction = progress.gamesDone / 20f,
                progressText = "${toMarathiDigits(progress.gamesDone)} गुण",
                onClick = { onNavigate(AppDestination.GAMES) },
                testTagName = "module_games_card",
                modifier = Modifier.fillMaxWidth()
            )
        }

        item { Spacer(Modifier.height(74.dp)) } // Breathing room for floating parrot mascot
    }
}

@Composable
private fun MiniStatChip(
    emoji: String,
    count: String,
    label: String,
    color: Color,
    modifier: Modifier = Modifier
) {
    Surface(
        modifier = modifier,
        shape = RoundedCornerShape(24.dp),
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(1.5.dp, color.copy(alpha = 0.28f)),
        shadowElevation = 4.dp
    ) {
        Column(
            modifier = Modifier.padding(vertical = 10.dp, horizontal = 8.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(2.dp)
        ) {
            Text(text = emoji, fontSize = 22.sp)
            Text(
                text = count,
                style = MaterialTheme.typography.titleLarge.copy(
                    fontWeight = FontWeight.ExtraBold,
                    color = color
                )
            )
            Text(
                text = label,
                style = MaterialTheme.typography.labelMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}
