package com.example.ui.components

import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.graphics.shapes.Morph
import com.example.ui.theme.ExpressivePolygons
import com.example.ui.theme.MorphPathBuffer

/**
 * LastWave-inspired Material 3 Expressive loading & pull-to-refresh indicator:
 * continuously rotates and morphs between scalloped cookie, clover, soft burst,
 * squircle, and rounded hexagon inside a crisp tonal pill circle.
 */
@Composable
fun LastWaveMorphingShapeLoader(
    modifier: Modifier = Modifier,
    size: Dp = 44.dp,
    progress: Float? = null,
    containerColor: Color = MaterialTheme.colorScheme.surfaceContainerHighest,
    shapeColor: Color = MaterialTheme.colorScheme.primary,
    contentDescriptionText: String = "Refreshing"
) {
    val morphSequence = remember {
        listOf(
            Morph(ExpressivePolygons.Cookie12, ExpressivePolygons.Clover4),
            Morph(ExpressivePolygons.Clover4, ExpressivePolygons.SoftBurst10),
            Morph(ExpressivePolygons.SoftBurst10, ExpressivePolygons.Squircle),
            Morph(ExpressivePolygons.Squircle, ExpressivePolygons.Flower7),
            Morph(ExpressivePolygons.Flower7, ExpressivePolygons.Cookie12)
        )
    }
    val buffer = remember { MorphPathBuffer() }

    val cycleValue: Float
    val rotationDeg: Float
    if (progress != null) {
        val clamped = progress.coerceIn(0f, 1.5f)
        cycleValue = (clamped * morphSequence.size * 0.7f) % morphSequence.size.toFloat()
        rotationDeg = clamped * 220f
    } else {
        val inf = rememberInfiniteTransition(label = "lastwave_loader")
        val animatedCycle by inf.animateFloat(
            initialValue = 0f,
            targetValue = morphSequence.size.toFloat(),
            animationSpec = infiniteRepeatable(
                animation = tween(durationMillis = 3600, easing = LinearEasing),
                repeatMode = RepeatMode.Restart
            ),
            label = "morph_cycle"
        )
        val animatedRot by inf.animateFloat(
            initialValue = 0f,
            targetValue = 360f,
            animationSpec = infiniteRepeatable(
                animation = tween(durationMillis = 2800, easing = LinearEasing),
                repeatMode = RepeatMode.Restart
            ),
            label = "morph_rot"
        )
        cycleValue = animatedCycle
        rotationDeg = animatedRot
    }

    val idx = cycleValue.toInt().coerceIn(0, morphSequence.lastIndex)
    val frac = (cycleValue - idx).coerceIn(0f, 1f)
    val activeMorph = morphSequence[idx]

    Box(
        modifier = modifier
            .size(size)
            .shadow(elevation = 6.dp, shape = CircleShape, clip = false)
            .clip(CircleShape)
            .background(containerColor)
            .semantics { contentDescription = contentDescriptionText },
        contentAlignment = Alignment.Center
    ) {
        Canvas(modifier = Modifier.size(size * 0.56f)) {
            val path = buffer.build(
                morph = activeMorph,
                progress = frac,
                width = this.size.width,
                height = this.size.height
            )
            rotate(degrees = rotationDeg) {
                drawPath(path = path, color = shapeColor)
            }
        }
    }
}
