package com.pivo.app.ui.screens

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.ContentTransform
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.animation.slideOutVertically
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.pointer.pointerInput

object PivoMotion {
    fun screenTransition(isBack: Boolean, isReelOpen: Boolean = false): ContentTransform {
        if (isReelOpen) {
            return (fadeIn(tween(210)) + scaleIn(
                initialScale = 0.90f,
                animationSpec = spring(
                    dampingRatio = Spring.DampingRatioMediumBouncy,
                    stiffness = Spring.StiffnessMediumLow
                )
            )) togetherWith fadeOut(tween(140))
        }

        return if (isBack) {
            (slideInHorizontally(tween(210)) { -it / 5 } + fadeIn(tween(180))) togetherWith
                (slideOutHorizontally(tween(190)) { it / 4 } + fadeOut(tween(150)))
        } else {
            (slideInHorizontally(tween(210)) { it / 5 } + fadeIn(tween(180))) togetherWith
                (slideOutHorizontally(tween(190)) { -it / 4 } + fadeOut(tween(150)))
        }
    }

    fun storyViewerTransition(): ContentTransform {
        return (fadeIn(tween(200)) + scaleIn(
            initialScale = 0.95f,
            animationSpec = spring(
                dampingRatio = Spring.DampingRatioNoBouncy,
                stiffness = Spring.StiffnessMedium
            )
        )) togetherWith (fadeOut(tween(160)) + scaleOut(targetScale = 0.96f))
    }
}

@Composable
fun Modifier.pivoPressBounce(
    pressedScale: Float = 0.94f,
    onClick: () -> Unit
): Modifier {
    var pressed by remember { mutableStateOf(false) }
    val scale by animateFloatAsState(
        targetValue = if (pressed) pressedScale else 1f,
        animationSpec = spring(
            dampingRatio = Spring.DampingRatioMediumBouncy,
            stiffness = Spring.StiffnessHigh
        ),
        label = "pivo_press_bounce"
    )

    return this
        .graphicsLayer {
            scaleX = scale
            scaleY = scale
        }
        .pointerInput(Unit) {
            detectTapGestures(
                onPress = {
                    pressed = true
                    val released = tryAwaitRelease()
                    pressed = false
                    if (released) onClick()
                }
            )
        }
}

@Composable
fun PivoMessageBubbleMotion(
    visible: Boolean = true,
    isOutgoing: Boolean,
    content: @Composable () -> Unit
) {
    AnimatedVisibility(
        visible = visible,
        enter = fadeIn(tween(170)) +
            slideInVertically(
                initialOffsetY = { it / 2 },
                animationSpec = spring(
                    dampingRatio = Spring.DampingRatioMediumBouncy,
                    stiffness = Spring.StiffnessMediumLow
                )
            ) +
            scaleIn(
                initialScale = 0.92f,
                animationSpec = spring(
                    dampingRatio = Spring.DampingRatioMediumBouncy,
                    stiffness = Spring.StiffnessMedium
                )
            ),
        exit = fadeOut(tween(160)) +
            shrinkVertically(tween(180)) +
            slideOutHorizontally(tween(180)) { if (isOutgoing) it / 2 else -it / 2 } +
            scaleOut(targetScale = 0.84f)
    ) {
        content()
    }
}
