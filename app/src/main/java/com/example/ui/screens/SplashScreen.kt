package com.example.ui.screens

import android.media.AudioAttributes
import android.media.MediaPlayer
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.School
import androidx.compose.material.icons.rounded.VolumeOff
import androidx.compose.material.icons.rounded.VolumeUp
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.draw.scale
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalInspectionMode
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import com.example.R
import com.example.ui.components.StoryIllustrationImage
import com.example.ui.theme.GameRedAccent
import com.example.ui.theme.IndigoContainer
import com.example.ui.theme.IndigoTertiary
import com.example.ui.theme.InkDark
import com.example.ui.theme.InkMuted
import com.example.ui.theme.LimeSentenceAccent
import com.example.ui.theme.ModuleBgGames
import com.example.ui.theme.ModuleBgPassages
import com.example.ui.theme.ModuleBgSentences
import com.example.ui.theme.ModuleBgWords
import com.example.ui.theme.NotoDevanagariFontFamily
import com.example.ui.theme.ParrotGreen
import com.example.ui.theme.SaffronContainer
import com.example.ui.theme.SaffronDark
import com.example.ui.theme.SaffronLight
import com.example.ui.theme.SaffronPrimary
import com.example.ui.theme.SkyWordAccent
import com.example.ui.theme.StarGold
import com.example.ui.theme.StarGoldSoft
import com.example.ui.theme.StoryPinkAccent
import com.example.ui.theme.SunlitBackground
import com.example.ui.theme.SunlitSurface
import com.example.ui.theme.SunlitSurfaceVariant
import com.example.ui.theme.TealContainer
import com.example.ui.theme.TealSecondary
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin

private const val SPLASH_DURATION_MS = 5000L

@Composable
fun SplashScreen(
    soundEnabled: Boolean,
    onFinished: () -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val lifecycleOwner = LocalLifecycleOwner.current
    val isPreview = LocalInspectionMode.current
    var isMusicMuted by remember { mutableStateOf(!soundEnabled) }
    var mediaPlayerRef by remember { mutableStateOf<MediaPlayer?>(null) }

    // Automatically play offline instrumental background music (res/raw/splash_melody.wav)
    DisposableEffect(context, isPreview) {
        if (isPreview) {
            return@DisposableEffect onDispose { }
        }
        val player = try {
            context.resources.openRawResourceFd(R.raw.splash_melody)?.use { afd ->
                MediaPlayer().apply {
                    setAudioAttributes(
                        AudioAttributes.Builder()
                            .setUsage(AudioAttributes.USAGE_MEDIA)
                            .setContentType(AudioAttributes.CONTENT_TYPE_MUSIC)
                            .build()
                    )
                    setDataSource(afd.fileDescriptor, afd.startOffset, afd.length)
                    isLooping = false
                    prepare()
                    val vol = if (isMusicMuted) 0f else 0.72f
                    setVolume(vol, vol)
                    start()
                }
            }
        } catch (_: Throwable) {
            null
        }
        mediaPlayerRef = player

        val observer = LifecycleEventObserver { _, event ->
            try {
                when (event) {
                    Lifecycle.Event.ON_PAUSE -> {
                        if (player?.isPlaying == true) player.pause()
                    }
                    Lifecycle.Event.ON_RESUME -> {
                        if (player != null && !player.isPlaying && !isMusicMuted) {
                            player.start()
                        }
                    }
                    else -> Unit
                }
            } catch (_: Throwable) {
            }
        }
        lifecycleOwner.lifecycle.addObserver(observer)

        onDispose {
            lifecycleOwner.lifecycle.removeObserver(observer)
            mediaPlayerRef = null
            try {
                if (player?.isPlaying == true) player.stop()
                player?.release()
            } catch (_: Throwable) {
            }
        }
    }

    LaunchedEffect(isMusicMuted, mediaPlayerRef) {
        try {
            val vol = if (isMusicMuted) 0f else 0.72f
            mediaPlayerRef?.setVolume(vol, vol)
        } catch (_: Throwable) {
        }
    }

    // Staggered fade-in and gentle slide-up animations for title, school name, and credits
    val artScale = remember { Animatable(0.86f) }
    val artAlpha = remember { Animatable(0f) }
    val titleAlpha = remember { Animatable(0f) }
    val titleOffsetY = remember { Animatable(22f) }
    val schoolAlpha = remember { Animatable(0f) }
    val schoolOffsetY = remember { Animatable(18f) }
    val creditAlpha = remember { Animatable(0f) }
    val progressAnim = remember { Animatable(0f) }

    LaunchedEffect(Unit) {
        launch {
            artAlpha.animateTo(1f, tween(650, easing = FastOutSlowInEasing))
        }
        launch {
            artScale.animateTo(1f, tween(800, easing = FastOutSlowInEasing))
        }
        launch {
            delay(220)
            launch { titleAlpha.animateTo(1f, tween(750, easing = FastOutSlowInEasing)) }
            launch { titleOffsetY.animateTo(0f, tween(750, easing = FastOutSlowInEasing)) }
        }
        launch {
            delay(650)
            launch { schoolAlpha.animateTo(1f, tween(750, easing = FastOutSlowInEasing)) }
            launch { schoolOffsetY.animateTo(0f, tween(750, easing = FastOutSlowInEasing)) }
        }
        launch {
            delay(950)
            creditAlpha.animateTo(1f, tween(750, easing = FastOutSlowInEasing))
        }
        launch {
            progressAnim.animateTo(
                targetValue = 1f,
                animationSpec = tween(durationMillis = SPLASH_DURATION_MS.toInt(), easing = LinearEasing)
            )
        }
        // Navigate to existing Home Screen after exactly 5 seconds
        delay(SPLASH_DURATION_MS)
        onFinished()
    }

    // Smooth continuous ambient motion for butterflies, stars, floating Marathi letters, and book pages
    val infinite = rememberInfiniteTransition(label = "splash_ambient")
    val wavePhase by infinite.animateFloat(
        initialValue = 0f,
        targetValue = (2 * PI).toFloat(),
        animationSpec = infiniteRepeatable(tween(4200, easing = LinearEasing), RepeatMode.Restart),
        label = "wave_phase"
    )
    val wingPhase by infinite.animateFloat(
        initialValue = 0f,
        targetValue = (2 * PI).toFloat(),
        animationSpec = infiniteRepeatable(tween(480, easing = LinearEasing), RepeatMode.Restart),
        label = "wing_phase"
    )
    val twinklePhase by infinite.animateFloat(
        initialValue = 0f,
        targetValue = (2 * PI).toFloat(),
        animationSpec = infiniteRepeatable(tween(2400, easing = LinearEasing), RepeatMode.Restart),
        label = "twinkle_phase"
    )
    val butterflyDrift by infinite.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(tween(5000, easing = FastOutSlowInEasing), RepeatMode.Reverse),
        label = "butterfly_drift"
    )

    val bgBrush = Brush.verticalGradient(
        colorStops = arrayOf(
            0.0f to TealContainer.copy(alpha = 0.85f),
            0.36f to SunlitSurfaceVariant,
            0.70f to SunlitBackground,
            1.0f to ModuleBgGames.copy(alpha = 0.78f)
        )
    )

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(bgBrush)
            .testTag("vachanai_splash_screen")
    ) {
        // Ambient sky clouds, sparkling stars, and animated colorful butterflies
        AmbientSplashCanvas(
            wavePhase = wavePhase,
            wingPhase = wingPhase,
            twinklePhase = twinklePhase,
            butterflyDrift = butterflyDrift,
            modifier = Modifier.fillMaxSize()
        )

        BoxWithConstraints(
            modifier = Modifier
                .fillMaxSize()
                .windowInsetsPadding(WindowInsets.safeDrawing)
                .padding(horizontal = 20.dp, vertical = 12.dp)
        ) {
            val availableWidth = maxWidth
            val availableHeight = maxHeight
            val isWideOrLandscape = availableWidth >= 600.dp || availableHeight < 560.dp
            val isCompactHeight = availableHeight < 660.dp

            // Subtle mute/unmute control for parents and teachers
            IconButton(
                onClick = { isMusicMuted = !isMusicMuted },
                modifier = Modifier
                    .align(Alignment.TopEnd)
                    .testTag("splash_sound_toggle")
            ) {
                Surface(
                    shape = CircleShape,
                    color = SunlitSurface.copy(alpha = 0.86f),
                    border = BorderStroke(1.5.dp, SaffronLight.copy(alpha = 0.8f)),
                    shadowElevation = 3.dp
                ) {
                    Box(modifier = Modifier.size(40.dp), contentAlignment = Alignment.Center) {
                        Icon(
                            imageVector = if (isMusicMuted) Icons.Rounded.VolumeOff else Icons.Rounded.VolumeUp,
                            contentDescription = stringResource(
                                if (isMusicMuted) R.string.splash_unmute_desc else R.string.splash_mute_desc
                            ),
                            tint = if (isMusicMuted) InkMuted else SaffronDark,
                            modifier = Modifier.size(20.dp)
                        )
                    }
                }
            }

            if (isWideOrLandscape) {
                // Tablet / desktop browser / landscape phone responsive layout
                Row(
                    modifier = Modifier
                        .align(Alignment.Center)
                        .fillMaxWidth()
                        .widthIn(max = 980.dp)
                        .fillMaxHeight()
                        .padding(vertical = 8.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(28.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .weight(1.05f)
                            .fillMaxHeight(),
                        contentAlignment = Alignment.Center
                    ) {
                        StorybookHeroShowcase(
                            artScale = artScale.value,
                            artAlpha = artAlpha.value,
                            wavePhase = wavePhase,
                            maxVisualWidth = 380.dp,
                            showCompact = availableHeight < 460.dp
                        )
                    }

                    Column(
                        modifier = Modifier
                            .weight(1f)
                            .fillMaxHeight(),
                        verticalArrangement = Arrangement.Center,
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        SplashMarathiTypography(
                            titleAlpha = titleAlpha.value,
                            titleOffsetY = titleOffsetY.value,
                            schoolAlpha = schoolAlpha.value,
                            schoolOffsetY = schoolOffsetY.value,
                            creditAlpha = creditAlpha.value,
                            isLarge = availableWidth >= 820.dp,
                            isCompactHeight = availableHeight < 480.dp
                        )
                        Spacer(Modifier.height(18.dp))
                        RainbowSplashProgressBar(
                            progress = progressAnim.value,
                            modifier = Modifier
                                .fillMaxWidth()
                                .widthIn(max = 320.dp)
                        )
                    }
                }
            } else {
                // Portrait phone responsive layout
                Column(
                    modifier = Modifier
                        .align(Alignment.Center)
                        .fillMaxSize()
                        .widthIn(max = 480.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.SpaceBetween
                ) {
                    Spacer(Modifier.height(if (isCompactHeight) 16.dp else 30.dp))

                    StorybookHeroShowcase(
                        artScale = artScale.value,
                        artAlpha = artAlpha.value,
                        wavePhase = wavePhase,
                        maxVisualWidth = if (isCompactHeight) 280.dp else 330.dp,
                        showCompact = isCompactHeight
                    )

                    SplashMarathiTypography(
                        titleAlpha = titleAlpha.value,
                        titleOffsetY = titleOffsetY.value,
                        schoolAlpha = schoolAlpha.value,
                        schoolOffsetY = schoolOffsetY.value,
                        creditAlpha = creditAlpha.value,
                        isLarge = false,
                        isCompactHeight = isCompactHeight
                    )

                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(bottom = if (isCompactHeight) 8.dp else 18.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        RainbowSplashProgressBar(
                            progress = progressAnim.value,
                            modifier = Modifier
                                .fillMaxWidth(0.68f)
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun StorybookHeroShowcase(
    artScale: Float,
    artAlpha: Float,
    wavePhase: Float,
    maxVisualWidth: Dp,
    showCompact: Boolean
) {
    val float1 = sin(wavePhase.toDouble()).toFloat() * 7f
    val float2 = sin(wavePhase.toDouble() + 1.5).toFloat() * 8f
    val float3 = sin(wavePhase.toDouble() + 3.0).toFloat() * 7f
    val float4 = sin(wavePhase.toDouble() + 4.5).toFloat() * 8f

    Box(
        modifier = Modifier
            .widthIn(max = maxVisualWidth)
            .fillMaxWidth()
            .scale(artScale)
            .alpha(artAlpha),
        contentAlignment = Alignment.Center
    ) {
        // Warm glowing halo behind the kids & open storybook
        Canvas(
            modifier = Modifier
                .fillMaxWidth()
                .aspectRatio(1.12f)
        ) {
            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(
                        StarGold.copy(alpha = 0.38f),
                        SaffronLight.copy(alpha = 0.16f),
                        Color.Transparent
                    ),
                    center = center,
                    radius = size.minDimension * 0.52f
                ),
                radius = size.minDimension * 0.52f,
                center = center
            )
        }

        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            modifier = Modifier.fillMaxWidth()
        ) {
            // Happy Indian primary school children reading colorful books together
            Surface(
                modifier = Modifier
                    .fillMaxWidth(0.86f)
                    .aspectRatio(16f / 10f),
                shape = RoundedCornerShape(32.dp),
                color = SunlitSurface,
                border = BorderStroke(3.5.dp, SunlitSurface),
                shadowElevation = 10.dp
            ) {
                Box(modifier = Modifier.fillMaxSize()) {
                    StoryIllustrationImage(
                        drawableRes = R.drawable.img_hero_kids_reading,
                        contentDescription = stringResource(R.string.splash_kids_image_desc),
                        modifier = Modifier
                            .fillMaxSize()
                            .clip(RoundedCornerShape(28.dp)),
                        contentScale = ContentScale.Crop
                    )
                    // Subtle joyful bottom rim glow
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(10.dp)
                            .align(Alignment.BottomCenter)
                            .background(
                                Brush.horizontalGradient(
                                    listOf(
                                        SaffronPrimary.copy(alpha = 0.7f),
                                        StarGold.copy(alpha = 0.7f),
                                        TealSecondary.copy(alpha = 0.7f),
                                        IndigoTertiary.copy(alpha = 0.7f)
                                    )
                                )
                            )
                    )
                }
            }

            // Magical animated open storybook overlapping gently beneath the children illustration
            AnimatedOpenStorybook(
                wavePhase = wavePhase,
                modifier = Modifier
                    .offset(y = (-18).dp)
                    .width(if (showCompact) 148.dp else 188.dp)
                    .height(if (showCompact) 76.dp else 94.dp)
            )
        }

        // Colorful floating Marathi letters (अ, आ, इ, ई) orbiting joyfully around the open storybook
        FloatingMarathiLetterBadge(
            letter = "अ",
            textColor = SaffronDark,
            bgColor = SaffronContainer,
            borderColor = SaffronPrimary,
            rotation = -9f + sin(wavePhase.toDouble()).toFloat() * 4f,
            sizeDp = if (showCompact) 42.dp else 50.dp,
            modifier = Modifier
                .align(Alignment.TopStart)
                .offset(x = 4.dp, y = (12 + float1).dp)
        )
        FloatingMarathiLetterBadge(
            letter = "आ",
            textColor = TealSecondary,
            bgColor = TealContainer,
            borderColor = TealSecondary,
            rotation = 8f + cos(wavePhase.toDouble()).toFloat() * 4f,
            sizeDp = if (showCompact) 42.dp else 50.dp,
            modifier = Modifier
                .align(Alignment.TopEnd)
                .offset(x = (-4).dp, y = (10 + float2).dp)
        )
        FloatingMarathiLetterBadge(
            letter = "इ",
            textColor = IndigoTertiary,
            bgColor = IndigoContainer,
            borderColor = IndigoTertiary,
            rotation = -6f + cos(wavePhase.toDouble() + 1.0).toFloat() * 5f,
            sizeDp = if (showCompact) 40.dp else 48.dp,
            modifier = Modifier
                .align(Alignment.BottomStart)
                .offset(x = 12.dp, y = (-14 + float3).dp)
        )
        FloatingMarathiLetterBadge(
            letter = "ई",
            textColor = StoryPinkAccent,
            bgColor = ModuleBgPassages,
            borderColor = StoryPinkAccent,
            rotation = 7f + sin(wavePhase.toDouble() + 2.0).toFloat() * 5f,
            sizeDp = if (showCompact) 40.dp else 48.dp,
            modifier = Modifier
                .align(Alignment.BottomEnd)
                .offset(x = (-12).dp, y = (-12 + float4).dp)
        )
    }
}

@Composable
private fun FloatingMarathiLetterBadge(
    letter: String,
    textColor: Color,
    bgColor: Color,
    borderColor: Color,
    rotation: Float,
    sizeDp: Dp,
    modifier: Modifier = Modifier
) {
    Surface(
        modifier = modifier
            .size(sizeDp)
            .rotate(rotation),
        shape = RoundedCornerShape(16.dp),
        color = bgColor,
        border = BorderStroke(2.2.dp, borderColor),
        shadowElevation = 6.dp
    ) {
        Box(contentAlignment = Alignment.Center) {
            Text(
                text = letter,
                style = TextStyle(
                    fontFamily = NotoDevanagariFontFamily,
                    fontWeight = FontWeight.Bold,
                    fontSize = (sizeDp.value * 0.50f).sp,
                    color = textColor
                )
            )
        }
    }
}

@Composable
private fun AnimatedOpenStorybook(
    wavePhase: Float,
    modifier: Modifier = Modifier
) {
    val pageLift = sin(wavePhase.toDouble() * 1.4).toFloat() * 4f
    Canvas(modifier = modifier) {
        val w = size.width
        val h = size.height
        val cx = w / 2f
        val baseY = h * 0.80f
        val spineTopY = h * 0.28f

        // Soft shadow underneath open book
        drawOval(
            color = InkDark.copy(alpha = 0.14f),
            topLeft = Offset(w * 0.08f, baseY - 2f),
            size = Size(w * 0.84f, h * 0.18f)
        )

        // Outer colorful hard cover
        val coverPath = Path().apply {
            moveTo(cx, baseY + h * 0.08f)
            lineTo(w * 0.04f, baseY - h * 0.06f)
            lineTo(w * 0.09f, spineTopY + h * 0.04f)
            quadraticTo(cx, spineTopY + h * 0.12f, cx, spineTopY + h * 0.18f)
            quadraticTo(cx, spineTopY + h * 0.12f, w * 0.91f, spineTopY + h * 0.04f)
            lineTo(w * 0.96f, baseY - h * 0.06f)
            close()
        }
        drawPath(
            path = coverPath,
            brush = Brush.horizontalGradient(
                listOf(SaffronPrimary, StoryPinkAccent, IndigoTertiary)
            )
        )

        // Left glowing page
        val leftPage = Path().apply {
            moveTo(cx - 2f, baseY - 2f)
            quadraticTo(w * 0.28f, baseY - h * 0.16f - pageLift, w * 0.09f, baseY - h * 0.12f)
            lineTo(w * 0.12f, spineTopY - pageLift * 0.5f)
            quadraticTo(w * 0.31f, spineTopY - h * 0.14f - pageLift, cx - 2f, spineTopY + h * 0.06f)
            close()
        }
        drawPath(path = leftPage, color = SunlitSurface)
        drawPath(path = leftPage, color = SaffronLight.copy(alpha = 0.65f), style = Stroke(width = 2.5f))

        // Right glowing page
        val rightPage = Path().apply {
            moveTo(cx + 2f, baseY - 2f)
            quadraticTo(w * 0.72f, baseY - h * 0.16f + pageLift, w * 0.91f, baseY - h * 0.12f)
            lineTo(w * 0.88f, spineTopY + pageLift * 0.5f)
            quadraticTo(w * 0.69f, spineTopY - h * 0.14f + pageLift, cx + 2f, spineTopY + h * 0.06f)
            close()
        }
        drawPath(path = rightPage, color = SunlitSurface)
        drawPath(path = rightPage, color = TealSecondary.copy(alpha = 0.55f), style = Stroke(width = 2.5f))

        // Subtle colorful reading lines on left and right pages
        val leftColors = listOf(SaffronPrimary, SkyWordAccent, ParrotGreen)
        val rightColors = listOf(StoryPinkAccent, IndigoTertiary, StarGold)
        for (i in 0..2) {
            val ly = spineTopY + h * (0.20f + i * 0.14f)
            drawLine(
                color = leftColors[i].copy(alpha = 0.72f),
                start = Offset(w * 0.18f, ly - pageLift * 0.3f),
                end = Offset(w * 0.42f, ly + h * 0.03f),
                strokeWidth = 4.5f,
                cap = StrokeCap.Round
            )
            drawLine(
                color = rightColors[i].copy(alpha = 0.72f),
                start = Offset(w * 0.58f, ly + h * 0.03f),
                end = Offset(w * 0.82f, ly + pageLift * 0.3f),
                strokeWidth = 4.5f,
                cap = StrokeCap.Round
            )
        }

        // Golden center spine crease & sparkle dot
        drawLine(
            color = StarGold,
            start = Offset(cx, spineTopY + h * 0.06f),
            end = Offset(cx, baseY + h * 0.02f),
            strokeWidth = 4f,
            cap = StrokeCap.Round
        )
        drawSparkleStar(
            center = Offset(cx, spineTopY - h * 0.08f + pageLift * 0.6f),
            radius = h * 0.13f,
            color = StarGold
        )
    }
}

@Composable
private fun SplashMarathiTypography(
    titleAlpha: Float,
    titleOffsetY: Float,
    schoolAlpha: Float,
    schoolOffsetY: Float,
    creditAlpha: Float,
    isLarge: Boolean,
    isCompactHeight: Boolean
) {
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(if (isCompactHeight) 6.dp else 10.dp)
    ) {
        // Title & Tagline (gentle staggered fade-in)
        Column(
            modifier = Modifier
                .alpha(titleAlpha)
                .offset(y = titleOffsetY.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            Text(
                text = stringResource(R.string.splash_title),
                style = TextStyle(
                    fontFamily = NotoDevanagariFontFamily,
                    fontWeight = FontWeight.Bold,
                    fontSize = when {
                        isLarge -> 56.sp
                        isCompactHeight -> 40.sp
                        else -> 48.sp
                    },
                    lineHeight = when {
                        isLarge -> 66.sp
                        isCompactHeight -> 48.sp
                        else -> 58.sp
                    },
                    brush = Brush.linearGradient(
                        listOf(SaffronDark, GameRedAccent, StoryPinkAccent, IndigoTertiary)
                    )
                ),
                textAlign = TextAlign.Center,
                modifier = Modifier.testTag("splash_title_text")
            )

            Surface(
                shape = RoundedCornerShape(50),
                color = SunlitSurface.copy(alpha = 0.94f),
                border = BorderStroke(2.dp, TealSecondary.copy(alpha = 0.65f)),
                shadowElevation = 4.dp
            ) {
                Text(
                    text = stringResource(R.string.splash_tagline),
                    modifier = Modifier.padding(horizontal = 22.dp, vertical = 8.dp),
                    style = TextStyle(
                        fontFamily = NotoDevanagariFontFamily,
                        fontWeight = FontWeight.Bold,
                        fontSize = when {
                            isLarge -> 23.sp
                            isCompactHeight -> 17.sp
                            else -> 20.sp
                        },
                        color = TealSecondary
                    ),
                    textAlign = TextAlign.Center
                )
            }
        }

        Spacer(Modifier.height(if (isCompactHeight) 2.dp else 8.dp))

        // School Name pill
        Surface(
            modifier = Modifier
                .alpha(schoolAlpha)
                .offset(y = schoolOffsetY.dp),
            shape = RoundedCornerShape(22.dp),
            color = StarGoldSoft.copy(alpha = 0.96f),
            border = BorderStroke(1.8.dp, SaffronLight),
            shadowElevation = 3.dp
        ) {
            Row(
                modifier = Modifier.padding(horizontal = 16.dp, vertical = 9.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Icon(
                    imageVector = Icons.Rounded.School,
                    contentDescription = null,
                    tint = SaffronDark,
                    modifier = Modifier.size(20.dp)
                )
                Text(
                    text = stringResource(R.string.splash_school_name),
                    style = TextStyle(
                        fontFamily = NotoDevanagariFontFamily,
                        fontWeight = FontWeight.Bold,
                        fontSize = when {
                            isLarge -> 19.sp
                            isCompactHeight -> 14.sp
                            else -> 16.sp
                        },
                        color = InkDark
                    ),
                    textAlign = TextAlign.Center
                )
            }
        }

        // Concept & technical support credit block
        Column(
            modifier = Modifier
                .alpha(creditAlpha)
                .padding(top = if (isCompactHeight) 2.dp else 6.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(2.dp)
        ) {
            Text(
                text = stringResource(R.string.splash_credit_label),
                style = TextStyle(
                    fontFamily = NotoDevanagariFontFamily,
                    fontWeight = FontWeight.Medium,
                    fontSize = if (isCompactHeight) 12.sp else 13.5.sp,
                    color = InkMuted
                ),
                textAlign = TextAlign.Center
            )
            Text(
                text = stringResource(R.string.splash_credit_name),
                style = TextStyle(
                    fontFamily = NotoDevanagariFontFamily,
                    fontWeight = FontWeight.Bold,
                    fontSize = when {
                        isLarge -> 19.sp
                        isCompactHeight -> 15.sp
                        else -> 17.sp
                    },
                    color = InkDark
                ),
                textAlign = TextAlign.Center
            )
        }
    }
}

@Composable
private fun RainbowSplashProgressBar(
    progress: Float,
    modifier: Modifier = Modifier
) {
    Surface(
        modifier = modifier.height(10.dp),
        shape = RoundedCornerShape(50),
        color = SunlitSurface.copy(alpha = 0.85f),
        border = BorderStroke(1.dp, SaffronLight.copy(alpha = 0.6f))
    ) {
        Box(modifier = Modifier.fillMaxSize()) {
            Box(
                modifier = Modifier
                    .fillMaxHeight()
                    .fillMaxWidth(progress.coerceIn(0f, 1f))
                    .clip(RoundedCornerShape(50))
                    .background(
                        Brush.horizontalGradient(
                            listOf(SaffronPrimary, StarGold, ParrotGreen, SkyWordAccent, IndigoTertiary, StoryPinkAccent)
                        )
                    )
            )
        }
    }
}

@Composable
private fun AmbientSplashCanvas(
    wavePhase: Float,
    wingPhase: Float,
    twinklePhase: Float,
    butterflyDrift: Float,
    modifier: Modifier = Modifier
) {
    Canvas(modifier = modifier) {
        val w = size.width
        val h = size.height

        // Soft decorative background bubbles / clouds
        drawCircle(
            color = SunlitSurface.copy(alpha = 0.48f),
            radius = w * 0.24f,
            center = Offset(w * 0.10f, h * 0.08f)
        )
        drawCircle(
            color = SunlitSurface.copy(alpha = 0.44f),
            radius = w * 0.18f,
            center = Offset(w * 0.90f, h * 0.11f)
        )
        drawCircle(
            color = ModuleBgWords.copy(alpha = 0.45f),
            radius = w * 0.22f,
            center = Offset(w * 0.05f, h * 0.92f)
        )
        drawCircle(
            color = ModuleBgSentences.copy(alpha = 0.45f),
            radius = w * 0.20f,
            center = Offset(w * 0.95f, h * 0.88f)
        )

        // Sparkling twinkling stars across the canvas
        val starSpecs = listOf(
            Triple(0.11f, 0.18f, 12f),
            Triple(0.26f, 0.09f, 9f),
            Triple(0.76f, 0.11f, 11f),
            Triple(0.89f, 0.22f, 13f),
            Triple(0.08f, 0.47f, 9f),
            Triple(0.92f, 0.46f, 10f),
            Triple(0.14f, 0.72f, 11f),
            Triple(0.86f, 0.69f, 12f),
            Triple(0.21f, 0.86f, 8f),
            Triple(0.80f, 0.85f, 9f),
            Triple(0.50f, 0.07f, 10f),
            Triple(0.42f, 0.93f, 8f)
        )
        val starColors = listOf(StarGold, SaffronPrimary, StoryPinkAccent, SkyWordAccent, LimeSentenceAccent)
        starSpecs.forEachIndexed { idx, (fx, fy, r) ->
            val pulse = 0.55f + 0.45f * sin(twinklePhase.toDouble() + idx * 0.85).toFloat()
            drawSparkleStar(
                center = Offset(w * fx, h * fy),
                radius = r * (0.75f + 0.45f * pulse),
                color = starColors[idx % starColors.size].copy(alpha = 0.45f + 0.55f * pulse)
            )
        }

        // Animated fluttering colorful butterflies drifting softly around the borders
        val flap = 0.45f + 0.55f * kotlin.math.abs(sin(wingPhase.toDouble())).toFloat()
        drawButterfly(
            center = Offset(
                x = w * (0.12f + 0.09f * butterflyDrift),
                y = h * 0.24f + sin(wavePhase.toDouble()).toFloat() * 14f
            ),
            sizePx = 22f,
            flap = flap,
            upperColor = SaffronPrimary,
            lowerColor = StarGold
        )
        drawButterfly(
            center = Offset(
                x = w * (0.88f - 0.10f * butterflyDrift),
                y = h * 0.28f + cos(wavePhase.toDouble() + 0.7).toFloat() * 15f
            ),
            sizePx = 20f,
            flap = 0.45f + 0.55f * kotlin.math.abs(cos(wingPhase.toDouble())).toFloat(),
            upperColor = StoryPinkAccent,
            lowerColor = IndigoTertiary
        )
        drawButterfly(
            center = Offset(
                x = w * (0.14f + 0.07f * (1f - butterflyDrift)),
                y = h * 0.76f + sin(wavePhase.toDouble() + 2.2).toFloat() * 12f
            ),
            sizePx = 19f,
            flap = flap,
            upperColor = TealSecondary,
            lowerColor = SkyWordAccent
        )
        drawButterfly(
            center = Offset(
                x = w * (0.85f - 0.08f * (1f - butterflyDrift)),
                y = h * 0.74f + cos(wavePhase.toDouble() + 1.8).toFloat() * 13f
            ),
            sizePx = 18f,
            flap = 0.45f + 0.55f * kotlin.math.abs(sin(wingPhase.toDouble() + 1.1)).toFloat(),
            upperColor = LimeSentenceAccent,
            lowerColor = ParrotGreen
        )
    }
}

private fun DrawScope.drawSparkleStar(
    center: Offset,
    radius: Float,
    color: Color
) {
    val inner = radius * 0.30f
    val path = Path().apply {
        moveTo(center.x, center.y - radius)
        lineTo(center.x + inner, center.y - inner)
        lineTo(center.x + radius, center.y)
        lineTo(center.x + inner, center.y + inner)
        lineTo(center.x, center.y + radius)
        lineTo(center.x - inner, center.y + inner)
        lineTo(center.x - radius, center.y)
        lineTo(center.x - inner, center.y - inner)
        close()
    }
    drawPath(path = path, color = color)
}

private fun DrawScope.drawButterfly(
    center: Offset,
    sizePx: Float,
    flap: Float,
    upperColor: Color,
    lowerColor: Color
) {
    val wingW = sizePx * flap
    // Upper left & right wings
    drawOval(
        color = upperColor.copy(alpha = 0.90f),
        topLeft = Offset(center.x - wingW * 1.15f, center.y - sizePx * 0.85f),
        size = Size(wingW * 1.1f, sizePx * 0.95f)
    )
    drawOval(
        color = upperColor.copy(alpha = 0.90f),
        topLeft = Offset(center.x + wingW * 0.05f, center.y - sizePx * 0.85f),
        size = Size(wingW * 1.1f, sizePx * 0.95f)
    )
    // Lower left & right wings
    drawOval(
        color = lowerColor.copy(alpha = 0.88f),
        topLeft = Offset(center.x - wingW * 0.88f, center.y - sizePx * 0.05f),
        size = Size(wingW * 0.85f, sizePx * 0.72f)
    )
    drawOval(
        color = lowerColor.copy(alpha = 0.88f),
        topLeft = Offset(center.x + wingW * 0.03f, center.y - sizePx * 0.05f),
        size = Size(wingW * 0.85f, sizePx * 0.72f)
    )
    // Tiny butterfly body
    drawRoundRect(
        color = InkDark,
        topLeft = Offset(center.x - 2.4f, center.y - sizePx * 0.55f),
        size = Size(4.8f, sizePx * 1.15f),
        cornerRadius = CornerRadius(4f, 4f)
    )
}
