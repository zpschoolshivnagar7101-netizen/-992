package com.example.ui.components

import androidx.annotation.DrawableRes
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalInspectionMode
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import com.example.R
import com.example.ui.theme.ParrotGreen
import com.example.ui.theme.StarGold
import com.example.ui.theme.SunlitSurfaceVariant
import kotlinx.coroutines.delay

/**
 * Loads pre-bundled raster artwork asynchronously via Coil 2 with LocalInspectionMode fallback
 * so both runtime devices and Compose previews display crisp illustrations without blocking UI.
 */
@Composable
fun StoryIllustrationImage(
    @DrawableRes drawableRes: Int,
    contentDescription: String,
    modifier: Modifier = Modifier,
    contentScale: ContentScale = ContentScale.Crop
) {
    val previewPainter = if (LocalInspectionMode.current) {
        painterResource(drawableRes)
    } else {
        null
    }

    if (LocalInspectionMode.current && previewPainter != null) {
        Image(
            painter = previewPainter,
            contentDescription = contentDescription,
            modifier = modifier,
            contentScale = contentScale
        )
    } else {
        AsyncImage(
            model = drawableRes,
            contentDescription = contentDescription,
            placeholder = previewPainter,
            error = previewPainter,
            modifier = modifier,
            contentScale = contentScale
        )
    }
}

/**
 * Cheerful animated parrot mascot (मिट्ठू) that gently bobs in the corner and leaps/cheers
 * with a smiling Marathi speech bubble whenever a child earns stars or taps it.
 */
@Composable
fun FloatingParrotMascot(
    celebrationMessage: String?,
    onTap: () -> Unit,
    modifier: Modifier = Modifier
) {
    var localCheer by remember { mutableStateOf<String?>(null) }
    var isCelebrating by remember { mutableStateOf(false) }

    val cheers = remember {
        listOf(
            "शाब्बास मित्रा! ✨",
            "छान वाचतोस! ⭐",
            "पुढे चल! 🎉",
            "अप्रतिम! 🦜"
        )
    }

    LaunchedEffect(celebrationMessage) {
        if (celebrationMessage != null) {
            isCelebrating = true
            localCheer = celebrationMessage
            delay(2800)
            isCelebrating = false
            localCheer = null
        }
    }

    val bobTransition = rememberInfiniteTransition(label = "parrot_bob")
    val bobOffset by bobTransition.animateFloat(
        initialValue = 0f,
        targetValue = -6f,
        animationSpec = infiniteRepeatable(
            tween(1100, easing = FastOutSlowInEasing),
            RepeatMode.Reverse
        ),
        label = "bob_y"
    )

    val interactionSource = remember { MutableInteractionSource() }
    val pressed by interactionSource.collectIsPressedAsState()
    val scale by animateFloatAsState(
        targetValue = when {
            pressed -> 0.9f
            isCelebrating -> 1.18f
            else -> 1f
        },
        animationSpec = spring(dampingRatio = Spring.DampingRatioMediumBouncy, stiffness = Spring.StiffnessMedium),
        label = "mascot_scale"
    )

    Row(
        modifier = modifier,
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        AnimatedVisibility(
            visible = localCheer != null,
            enter = fadeIn() + scaleIn(spring(dampingRatio = Spring.DampingRatioMediumBouncy)),
            exit = fadeOut() + scaleOut()
        ) {
            Surface(
                shape = RoundedCornerShape(20.dp),
                color = MaterialTheme.colorScheme.surface,
                border = BorderStroke(2.dp, StarGold),
                shadowElevation = 6.dp
            ) {
                Text(
                    text = localCheer.orEmpty(),
                    modifier = Modifier.padding(horizontal = 14.dp, vertical = 8.dp),
                    style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                    color = MaterialTheme.colorScheme.onBackground
                )
            }
        }

        Surface(
            modifier = Modifier
                .offset(y = bobOffset.dp)
                .scale(scale)
                .size(64.dp)
                .clip(CircleShape)
                .clickable(interactionSource = interactionSource, indication = null) {
                    localCheer = cheers.random()
                    isCelebrating = true
                    onTap()
                }
                .testTag("parrot_mascot_button"),
            shape = CircleShape,
            color = SunlitSurfaceVariant,
            border = BorderStroke(2.5.dp, if (isCelebrating) StarGold else ParrotGreen),
            shadowElevation = 8.dp
        ) {
            Box(contentAlignment = Alignment.Center) {
                StoryIllustrationImage(
                    drawableRes = R.drawable.img_parrot_mascot,
                    contentDescription = "वाचनाईचा मित्र पोपट मॅस्कॉट",
                    modifier = Modifier
                        .size(64.dp)
                        .clip(CircleShape)
                )
            }
        }
    }
}
