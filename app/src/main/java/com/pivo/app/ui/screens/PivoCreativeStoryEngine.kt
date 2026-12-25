package com.pivo.app.ui.screens

import androidx.compose.runtime.Stable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ColorFilter
import androidx.compose.ui.graphics.ColorMatrix
import kotlin.math.cos
import kotlin.math.sin
import kotlin.random.Random

data class PivoCreativeFilterSpec(
    val presetName: String = "Original",
    val brightness: Float = 0f,
    val contrast: Float = 1f,
    val saturation: Float = 1f,
    val hueShiftDeg: Float = 0f,
    val vignetteAlpha: Float = 0.2f,
    val tintColor: Color = Color.Transparent
)

data class PivoStoryStroke(
    val color: Color,
    val strokeWidthPx: Float = 10f,
    val points: List<Offset>
)

@Stable
class PivoCanvasTransformState(
    initialScale: Float = 1f,
    initialRotation: Float = 0f,
    initialOffset: Offset = Offset.Zero
) {
    var scale by mutableFloatStateOf(initialScale)
    var rotation by mutableFloatStateOf(initialRotation)
    var offset by mutableStateOf(initialOffset)

    fun applyTransform(pan: Offset, zoom: Float, rotationDeg: Float) {
        scale = (scale * zoom).coerceIn(0.5f, 3.5f)
        rotation = (rotation + rotationDeg) % 360f
        offset = Offset(
            x = (offset.x + pan.x).coerceIn(-600f, 600f),
            y = (offset.y + pan.y).coerceIn(-800f, 800f)
        )
    }

    fun reset() {
        scale = 1f
        rotation = 0f
        offset = Offset.Zero
    }
}

object PivoFilterLibrary {
    val presets: List<Pair<String, PivoCreativeFilterSpec>> = listOf(
        "Original" to PivoCreativeFilterSpec("Original"),
        "Void Neon" to PivoCreativeFilterSpec("Void Neon", 6f, 1.18f, 1.45f, 28f, 0.35f, Color(0x26A855F7)),
        "Cyber Rose" to PivoCreativeFilterSpec("Cyber Rose", 8f, 1.15f, 1.38f, -22f, 0.32f, Color(0x26EC4899)),
        "Golden Reel" to PivoCreativeFilterSpec("Golden Reel", 10f, 1.12f, 1.25f, 14f, 0.28f, Color(0x22F59E0B)),
        "Anime Pop" to PivoCreativeFilterSpec("Anime Pop", 14f, 1.24f, 1.75f, 10f, 0.18f, Color(0x1C38BDF8)),
        "CRT Glitch" to PivoCreativeFilterSpec("CRT Glitch", -4f, 1.35f, 1.50f, 55f, 0.45f, Color(0x2A22D3EE)),
        "Noir Ink" to PivoCreativeFilterSpec("Noir Ink", -6f, 1.38f, 0f, 0f, 0.50f, Color.Transparent),
        "Sunset Haze" to PivoCreativeFilterSpec("Sunset Haze", 12f, 1.08f, 1.32f, -35f, 0.30f, Color(0x29F43F5E)),
        "Emerald Lab" to PivoCreativeFilterSpec("Emerald Lab", 4f, 1.16f, 1.30f, 85f, 0.30f, Color(0x2410B981)),
        "Vintage VHS" to PivoCreativeFilterSpec("Vintage VHS", -8f, 1.20f, 0.82f, -12f, 0.55f, Color(0x24D97706)),
        "Ice Prism" to PivoCreativeFilterSpec("Ice Prism", 10f, 1.14f, 1.15f, 140f, 0.22f, Color(0x2667E8F9)),
        "Manga Contrast" to PivoCreativeFilterSpec("Manga Contrast", 2f, 1.60f, 0.15f, 0f, 0.40f, Color.Transparent)
    )

    fun byName(name: String): PivoCreativeFilterSpec {
        return presets.firstOrNull { it.first.equals(name, ignoreCase = true) }?.second
            ?: PivoCreativeFilterSpec()
    }

    fun randomCombo(): PivoCreativeFilterSpec {
        val base = presets.random().second
        return base.copy(
            presetName = "Custom Mix",
            brightness = Random.nextInt(-22, 24).toFloat(),
            contrast = Random.nextInt(85, 143) / 100f,
            saturation = Random.nextInt(40, 186) / 100f,
            hueShiftDeg = Random.nextInt(-65, 66).toFloat(),
            vignetteAlpha = Random.nextInt(10, 56) / 100f
        )
    }

    fun toColorFilter(spec: PivoCreativeFilterSpec): ColorFilter {
        val c = spec.contrast
        val t = (1f - c) / 2f * 255f + spec.brightness
        val contrastMatrix = ColorMatrix(
            floatArrayOf(
                c, 0f, 0f, 0f, t,
                0f, c, 0f, 0f, t,
                0f, 0f, c, 0f, t,
                0f, 0f, 0f, 1f, 0f
            )
        )
        val satMatrix = ColorMatrix().apply { setToSaturation(spec.saturation) }
        val rad = Math.toRadians(spec.hueShiftDeg.toDouble())
        val cosA = cos(rad).toFloat()
        val sinA = sin(rad).toFloat()
        val hueMatrix = ColorMatrix(
            floatArrayOf(
                0.213f + cosA * 0.787f - sinA * 0.213f, 0.715f - cosA * 0.715f - sinA * 0.715f, 0.072f - cosA * 0.072f + sinA * 0.928f, 0f, 0f,
                0.213f - cosA * 0.213f + sinA * 0.143f, 0.715f + cosA * 0.285f + sinA * 0.140f, 0.072f - cosA * 0.072f - sinA * 0.283f, 0f, 0f,
                0.213f - cosA * 0.213f - sinA * 0.787f, 0.715f - cosA * 0.715f + sinA * 0.715f, 0.072f + cosA * 0.928f + sinA * 0.072f, 0f, 0f,
                0f, 0f, 0f, 1f, 0f
            )
        )
        contrastMatrix.timesAssign(satMatrix)
        contrastMatrix.timesAssign(hueMatrix)
        return ColorFilter.colorMatrix(contrastMatrix)
    }
}
