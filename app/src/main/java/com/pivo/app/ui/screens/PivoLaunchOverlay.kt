package com.pivo.app.ui.components

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.scale
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.unit.dp
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

@Composable
fun PivoLaunchOverlay(
    onFinished: () -> Unit
) {
    val buttonScale = remember { Animatable(0.55f) }
    val ringScale = remember { Animatable(0.6f) }
    val ringAlpha = remember { Animatable(0.85f) }
    val screenAlpha = remember { Animatable(1f) }

    LaunchedEffect(Unit) {
        // 1. Play button pop + pulse ring
        launch {
            buttonScale.animateTo(
                targetValue = 1.12f,
                animationSpec = tween(durationMillis = 260, easing = FastOutSlowInEasing)
            )
            buttonScale.animateTo(
                targetValue = 0.96f,
                animationSpec = tween(durationMillis = 120, easing = FastOutSlowInEasing)
            )
            // 2. Zoom-through into the app (like opening a video/app)
            buttonScale.animateTo(
                targetValue = 16f,
                animationSpec = tween(durationMillis = 360, easing = FastOutSlowInEasing)
            )
        }

        launch {
            ringScale.animateTo(
                targetValue = 2.6f,
                animationSpec = tween(durationMillis = 480, easing = FastOutSlowInEasing)
            )
        }
        launch {
            ringAlpha.animateTo(
                targetValue = 0f,
                animationSpec = tween(durationMillis = 480, easing = FastOutSlowInEasing)
            )
        }

        delay(420L)
        screenAlpha.animateTo(
            targetValue = 0f,
            animationSpec = tween(durationMillis = 220, easing = FastOutSlowInEasing)
        )
        onFinished()
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .alpha(screenAlpha.value)
            .background(
                Brush.radialGradient(
                    colors = listOf(Color(0xFF23083D), Color(0xFF090212))
                )
            ),
        contentAlignment = Alignment.Center
    ) {
        // Expanding glow ring
        Canvas(
            modifier = Modifier
                .size(120.dp)
                .scale(ringScale.value)
                .alpha(ringAlpha.value)
        ) {
            drawCircle(
                brush = Brush.linearGradient(
                    colors = listOf(Color(0xFFD946EF), Color(0xFF7C3AED))
                ),
                radius = size.minDimension / 2f,
                style = androidx.compose.ui.graphics.drawscope.Stroke(width = 8f)
            )
        }

        // Play button badge (zooms through on launch)
        Box(
            modifier = Modifier
                .size(92.dp)
                .scale(buttonScale.value),
            contentAlignment = Alignment.Center
        ) {
            Canvas(modifier = Modifier.fillMaxSize()) {
                drawCircle(
                    brush = Brush.linearGradient(
                        colors = listOf(Color(0xFFD946EF), Color(0xFF8B5CF6))
                    )
                )
                val w = size.width
                val h = size.height
                val triangle = Path().apply {
                    moveTo(w * 0.39f, h * 0.28f)
                    lineTo(w * 0.74f, h * 0.50f)
                    lineTo(w * 0.39f, h * 0.72f)
                    close()
                }
                drawPath(path = triangle, color = Color.White)
            }
        }
    }
}
