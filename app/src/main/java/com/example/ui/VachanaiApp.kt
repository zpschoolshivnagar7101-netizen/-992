package com.example.ui

import androidx.compose.animation.Crossfade
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.AutoStories
import androidx.compose.material.icons.outlined.EmojiEvents
import androidx.compose.material.icons.outlined.Home
import androidx.compose.material.icons.outlined.MenuBook
import androidx.compose.material.icons.outlined.RecordVoiceOver
import androidx.compose.material.icons.outlined.TextFields
import androidx.compose.material.icons.rounded.AutoStories
import androidx.compose.material.icons.rounded.EmojiEvents
import androidx.compose.material.icons.rounded.Home
import androidx.compose.material.icons.rounded.MenuBook
import androidx.compose.material.icons.rounded.RecordVoiceOver
import androidx.compose.material.icons.rounded.Star
import androidx.compose.material.icons.rounded.TextFields
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.NavigationRail
import androidx.compose.material3.NavigationRailItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Snackbar
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.Button
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import com.example.ui.components.FloatingParrotMascot
import com.example.ui.components.toMarathiDigits
import com.example.ui.screens.AppDestination
import com.example.ui.screens.BarakhadiScreen
import com.example.ui.screens.GamesProgressScreen
import com.example.ui.screens.HomeScreen
import com.example.ui.screens.PassagesScreen
import com.example.ui.screens.SentencesScreen
import com.example.ui.screens.SplashScreen
import com.example.ui.screens.WordBankScreen
import com.example.ui.theme.GameRedAccent
import com.example.ui.theme.IndigoTertiary
import com.example.ui.theme.ParrotGreen
import com.example.ui.theme.SaffronContainer
import com.example.ui.theme.SaffronPrimary
import com.example.ui.theme.SkyWordAccent
import com.example.ui.theme.StarGold
import com.example.ui.theme.StarGoldSoft

private data class NavTab(
    val dest: AppDestination,
    val selectedIcon: ImageVector,
    val unselectedIcon: ImageVector
)

private val mainTabs = listOf(
    NavTab(AppDestination.HOME, Icons.Rounded.Home, Icons.Outlined.Home),
    NavTab(AppDestination.BARAKHADI, Icons.Rounded.TextFields, Icons.Outlined.TextFields),
    NavTab(AppDestination.WORDS, Icons.Rounded.MenuBook, Icons.Outlined.MenuBook),
    NavTab(AppDestination.SENTENCES, Icons.Rounded.RecordVoiceOver, Icons.Outlined.RecordVoiceOver),
    NavTab(AppDestination.PASSAGES, Icons.Rounded.AutoStories, Icons.Outlined.AutoStories),
    NavTab(AppDestination.GAMES, Icons.Rounded.EmojiEvents, Icons.Outlined.EmojiEvents)
)

@Composable
fun VachanaiApp(viewModel: VachanaiViewModel) {
    val dataState by viewModel.dataState.collectAsStateWithLifecycle()
    val progress by viewModel.progress.collectAsStateWithLifecycle()
    val speechState by viewModel.speechState.collectAsStateWithLifecycle()
    val recorderState by viewModel.recorderState.collectAsStateWithLifecycle()
    val pendingQuizId by viewModel.pendingQuizPassageId.collectAsStateWithLifecycle()
    val splashCompleted by viewModel.splashCompleted.collectAsStateWithLifecycle()

    val navController = rememberNavController()
    val navBackStackEntry by navController.currentBackStackEntryAsState()
    val currentRoute = navBackStackEntry?.destination?.route ?: AppDestination.HOME.route

    val snackbarHostState = remember { SnackbarHostState() }
    var mascotMessage by remember { mutableStateOf<String?>(null) }

    LaunchedEffect(Unit) {
        viewModel.rewardToast.collect { reward ->
            mascotMessage = "⭐ +${toMarathiDigits(reward.starsAdded)} स्टार्स! ${reward.message}"
        }
    }

    val navigateTo: (AppDestination) -> Unit = { dest ->
        viewModel.stopSpeaking()
        viewModel.playTap()
        if (currentRoute != dest.route) {
            navController.navigate(dest.route) {
                popUpTo(AppDestination.HOME.route) { saveState = true }
                launchSingleTop = true
                restoreState = true
            }
        }
    }

    Crossfade(
        targetState = splashCompleted,
        animationSpec = tween(durationMillis = 450),
        label = "splash_to_home"
    ) { showMainApp ->
        if (!showMainApp) {
            SplashScreen(
                soundEnabled = progress.soundEnabled,
                onFinished = { viewModel.markSplashCompleted() }
            )
            return@Crossfade
        }

    BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
        val isExpanded = maxWidth >= 680.dp

        Scaffold(
            contentWindowInsets = WindowInsets.safeDrawing,
            containerColor = MaterialTheme.colorScheme.background,
            snackbarHost = {
                SnackbarHost(snackbarHostState) { snackbarData ->
                    Surface(
                        modifier = Modifier.padding(16.dp),
                        shape = RoundedCornerShape(50),
                        color = StarGoldSoft,
                        shadowElevation = 6.dp
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 18.dp, vertical = 12.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Icon(Icons.Rounded.Star, null, tint = StarGold, modifier = Modifier.size(20.dp))
                            Text(
                                text = snackbarData.visuals.message,
                                style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                                color = MaterialTheme.colorScheme.onBackground
                            )
                        }
                    }
                }
            },
            bottomBar = {
                if (!isExpanded) {
                    NavigationBar(
                        containerColor = MaterialTheme.colorScheme.surface,
                        windowInsets = WindowInsets.navigationBars,
                        tonalElevation = 4.dp
                    ) {
                        mainTabs.forEach { tab ->
                            val selected = currentRoute == tab.dest.route
                            val tabAccent = when (tab.dest) {
                                AppDestination.HOME -> SaffronPrimary
                                AppDestination.BARAKHADI -> SaffronPrimary
                                AppDestination.WORDS -> SkyWordAccent
                                AppDestination.SENTENCES -> ParrotGreen
                                AppDestination.PASSAGES -> IndigoTertiary
                                AppDestination.GAMES -> GameRedAccent
                            }
                            NavigationBarItem(
                                selected = selected,
                                onClick = { navigateTo(tab.dest) },
                                icon = {
                                    Icon(
                                        imageVector = if (selected) tab.selectedIcon else tab.unselectedIcon,
                                        contentDescription = tab.dest.labelMr
                                    )
                                },
                                label = {
                                    Text(
                                        text = tab.dest.labelMr,
                                        maxLines = 1,
                                        style = MaterialTheme.typography.labelSmall.copy(
                                            fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium
                                        )
                                    )
                                },
                                colors = NavigationBarItemDefaults.colors(
                                    selectedIconColor = tabAccent,
                                    selectedTextColor = tabAccent,
                                    indicatorColor = tabAccent.copy(alpha = 0.16f)
                                ),
                                modifier = Modifier.testTag("nav_${tab.dest.route}")
                            )
                        }
                    }
                }
            }
        ) { innerPadding ->
            Row(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding)
            ) {
                if (isExpanded) {
                    NavigationRail(
                        containerColor = MaterialTheme.colorScheme.surface,
                        modifier = Modifier.fillMaxHeight()
                    ) {
                        Spacer(Modifier.height(12.dp))
                        mainTabs.forEach { tab ->
                            val selected = currentRoute == tab.dest.route
                            NavigationRailItem(
                                selected = selected,
                                onClick = { navigateTo(tab.dest) },
                                icon = {
                                    Icon(
                                        imageVector = if (selected) tab.selectedIcon else tab.unselectedIcon,
                                        contentDescription = tab.dest.labelMr
                                    )
                                },
                                label = { Text(tab.dest.labelMr, maxLines = 1) }
                            )
                        }
                    }
                }

                Box(
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxHeight(),
                    contentAlignment = Alignment.TopCenter
                ) {
                    when (val state = dataState) {
                        is DataUiState.Loading -> {
                            Column(
                                modifier = Modifier.fillMaxSize(),
                                horizontalAlignment = Alignment.CenterHorizontally,
                                verticalArrangement = Arrangement.Center
                            ) {
                                CircularProgressIndicator(color = SaffronPrimary)
                                Spacer(Modifier.height(12.dp))
                                Text("वाचनाई सुरू होत आहे…", style = MaterialTheme.typography.titleMedium)
                            }
                        }

                        is DataUiState.Error -> {
                            Column(
                                modifier = Modifier
                                    .fillMaxSize()
                                    .padding(24.dp),
                                horizontalAlignment = Alignment.CenterHorizontally,
                                verticalArrangement = Arrangement.Center
                            ) {
                                Text(state.message, color = MaterialTheme.colorScheme.error)
                                Spacer(Modifier.height(12.dp))
                                Button(onClick = { viewModel.loadData() }) {
                                    Text("पुन्हा प्रयत्न करा")
                                }
                            }
                        }

                        is DataUiState.Ready -> {
                            val data = state.data
                            NavHost(
                                navController = navController,
                                startDestination = AppDestination.HOME.route,
                                modifier = Modifier
                                    .fillMaxSize()
                                    .widthIn(max = 760.dp)
                            ) {
                                composable(AppDestination.HOME.route) {
                                    HomeScreen(
                                        data = data,
                                        progress = progress,
                                        onNavigate = navigateTo,
                                        onToggleSound = { viewModel.toggleSound() },
                                        onSpeakGreeting = {
                                            viewModel.speak(
                                                "नमस्कार! वाचनाई मध्ये तुझे स्वागत आहे. चला आनंदाने मराठी वाचूया!",
                                                tag = "greeting"
                                            )
                                        }
                                    )
                                }
                                composable(AppDestination.BARAKHADI.route) {
                                    BarakhadiScreen(
                                        data = data,
                                        progress = progress,
                                        isSpeaking = speechState.isSpeaking,
                                        onBack = { navigateTo(AppDestination.HOME) },
                                        onSpeak = { viewModel.speakLetter(it) },
                                        onMarkVowelDone = { vowel ->
                                            viewModel.markCompleted("swar:${vowel.id}", "swar", 1, "'${vowel.letter}' शिकलास!")
                                        }
                                    )
                                }
                                composable(AppDestination.WORDS.route) {
                                    WordBankScreen(
                                        data = data,
                                        progress = progress,
                                        isSpeaking = speechState.isSpeaking,
                                        onBack = { navigateTo(AppDestination.HOME) },
                                        onSpeak = { viewModel.speak(it, "word") },
                                        onWordPracticed = { word ->
                                            viewModel.markCompleted("word:$word", "word", 1, "'$word' वाचलास!")
                                        }
                                    )
                                }
                                composable(AppDestination.SENTENCES.route) {
                                    val ctx = androidx.compose.ui.platform.LocalContext.current
                                    SentencesScreen(
                                        data = data,
                                        progress = progress,
                                        speechState = speechState,
                                        recorderState = recorderState,
                                        recorderHelper = viewModel.recorder,
                                        onBack = { navigateTo(AppDestination.HOME) },
                                        onSpeakSentence = { sentence ->
                                            viewModel.speak(sentence.text, tag = sentence.id)
                                        },
                                        onSpeakWord = { viewModel.speak(it, "word") },
                                        onStopSpeaking = { viewModel.stopSpeaking() },
                                        onSpeedChange = { viewModel.setSpeed(it) },
                                        onOpenTtsSettings = { viewModel.openTtsSettings(ctx) },
                                        onMarkSentenceRead = { sentence ->
                                            viewModel.markCompleted("sent:${sentence.id}", "sentence", 2, "वाक्य पूर्ण झाले!")
                                        }
                                    )
                                }
                                composable(AppDestination.PASSAGES.route) {
                                    val ctx = androidx.compose.ui.platform.LocalContext.current
                                    PassagesScreen(
                                        data = data,
                                        progress = progress,
                                        speechState = speechState,
                                        recorderState = recorderState,
                                        recorderHelper = viewModel.recorder,
                                        onBack = { navigateTo(AppDestination.HOME) },
                                        onSpeakPassage = { passage ->
                                            viewModel.speak(passage.text, tag = "pass_${passage.id}")
                                        },
                                        onSpeakWord = { viewModel.speak(it, "word") },
                                        onStopSpeaking = { viewModel.stopSpeaking() },
                                        onSpeedChange = { viewModel.setSpeed(it) },
                                        onOpenTtsSettings = { viewModel.openTtsSettings(ctx) },
                                        onMarkPassageRead = { passage ->
                                            viewModel.markCompleted("pass:${passage.id}", "passage", 3, "उतारा पूर्ण झाला!")
                                        },
                                        onOpenQuiz = { passageId ->
                                            viewModel.requestPassageQuiz(passageId)
                                            navigateTo(AppDestination.GAMES)
                                        }
                                    )
                                }
                                composable(AppDestination.GAMES.route) {
                                    val quizId = remember(pendingQuizId) { viewModel.consumePendingQuizPassageId() }
                                    GamesProgressScreen(
                                        data = data,
                                        progress = progress,
                                        initialQuizPassageId = quizId,
                                        onBack = { navigateTo(AppDestination.HOME) },
                                        onSpeak = { viewModel.speak(it, "game") },
                                        onWrongSound = { viewModel.soundEffects.playGentleTryAgain() },
                                        onSuccessSound = { viewModel.soundEffects.playSuccess() },
                                        onAwardGameStar = { key, stars, label ->
                                            viewModel.markCompleted(key, "game", stars, label)
                                        },
                                        onResetProgress = { viewModel.resetProgress() }
                                    )
                                }
                            }
                        }
                    }

                    FloatingParrotMascot(
                        celebrationMessage = mascotMessage,
                        onTap = {
                            viewModel.soundEffects.playStar()
                            viewModel.speak("शाब्बास मित्रा! खूप छान वाचतोस!", tag = "mascot_cheer")
                        },
                        modifier = Modifier
                            .align(Alignment.BottomEnd)
                            .padding(end = 14.dp, bottom = 14.dp)
                    )
                }
            }
        }
    }
    }
}
