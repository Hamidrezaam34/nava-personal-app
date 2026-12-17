package com.nava.app.ui

import android.view.HapticFeedbackConstants
import android.view.SoundEffectConstants
import android.view.View
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.composed
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.platform.LocalView

object NavaFxSettings {
    var soundEnabled: Boolean = true
}

fun View.navaHaptic(type: Int = HapticFeedbackConstants.CLOCK_TICK) {
    runCatching { performHapticFeedback(type) }
}

fun View.navaClickSound() {
    if (NavaFxSettings.soundEnabled) runCatching { playSoundEffect(SoundEffectConstants.CLICK) }
}

@Composable
fun rememberNavaFeedback(): (Int) -> Unit {
    val view = LocalView.current
    return remember(view) {
        { type: Int ->
            view.navaHaptic(type)
            view.navaClickSound()
        }
    }
}

@Composable
fun rememberNavaHaptic(): (Int) -> Unit {
    val view = LocalView.current
    return remember(view) { { type: Int -> view.navaHaptic(type) } }
}

fun Modifier.navaPress(
    enabled: Boolean = true,
    pressedScale: Float = 0.97f,
    onClickLabel: String? = null,
    onClick: (() -> Unit)? = null
): Modifier = composed {
    val interaction = remember { MutableInteractionSource() }
    val pressed by interaction.collectIsPressedAsState()
    val scale by animateFloatAsState(
        targetValue = if (pressed && enabled) pressedScale else 1f,
        animationSpec = tween(120),
        label = "nava-press"
    )
    val scaled = this.graphicsLayer {
        scaleX = scale
        scaleY = scale
    }
    if (onClick == null) {
        scaled
    } else {
        scaled.clickable(
            enabled = enabled,
            onClickLabel = onClickLabel,
            interactionSource = interaction,
            indication = null,
            onClick = onClick
        )
    }
}

@Composable
fun animatedCount(target: Long, duration: Int = 700): Long {
    val displayed = remember { mutableStateOf(0f) }
    LaunchedEffect(target) {
        val anim = Animatable(displayed.value)
        anim.animateTo(
            targetValue = target.toFloat(),
            animationSpec = tween(durationMillis = duration, easing = FastOutSlowInEasing)
        ) {
            displayed.value = this.value
        }
    }
    return displayed.value.toLong()
}

@Composable
fun animatedCountInt(target: Int, duration: Int = 650): Int {
    val displayed = remember { mutableStateOf(0f) }
    LaunchedEffect(target) {
        val anim = Animatable(displayed.value)
        anim.animateTo(
            targetValue = target.toFloat(),
            animationSpec = tween(durationMillis = duration, easing = FastOutSlowInEasing)
        ) {
            displayed.value = this.value
        }
    }
    return displayed.value.toInt()
}
