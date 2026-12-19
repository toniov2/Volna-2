package com.example.ui.theme

import android.graphics.RenderEffect as AndroidRenderEffect
import android.graphics.Shader
import android.os.Build
import androidx.compose.animation.ContentTransform
import androidx.compose.animation.EnterTransition
import androidx.compose.animation.ExitTransition
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.CubicBezierEasing
import androidx.compose.animation.core.FastOutLinearInEasing
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.LinearOutSlowInEasing
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.animation.togetherWith
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.MutableFloatState
import androidx.compose.runtime.State
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.withFrameNanos
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.asComposeRenderEffect
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import kotlin.math.PI
import kotlin.math.roundToInt

/**
 * Pure directional helper returning +1 (forward/right), -1 (backward/left)
 * for screen transitions across tabs and sub-screens.
 */
fun computeUnifiedRouteDirection(
    fromTab: Int?,
    toTab: Int?,
    isPop: Boolean
): Int {
    if (fromTab != null && toTab != null && fromTab != toTab) {
        return if (toTab > fromTab) 1 else -1
    }
    return if (isPop) -1 else 1
}

/**
 * Freshly rewritten Material 3 Expressive motion system.
 *
 * Uses a single crisp, zero-ghosting emphasized shared-axis transition across
 * every navigation destination (Tabs, Profile, Settings, Sub-settings, Playlists,
 * Artist profiles) with clean hardware-composited transforms and no competing
 * per-item staggered alpha flashes.
 */
object VolnaMotion {

    // Emphasized decelerate curve inspired by Android 15/16 & M3 Expressive
    val FastDecelEase = CubicBezierEasing(0.05f, 0.70f, 0.10f, 1.0f)
    val EmphasizedAccelEase = CubicBezierEasing(0.30f, 0.0f, 0.80f, 0.15f)
    val StandardEase = CubicBezierEasing(0.20f, 0.0f, 0.0f, 1.0f)

    // Silky, unhurried springs for expressive controls, morphing buttons, and sheets
    val ButtonScaleSpring = spring<Float>(
        dampingRatio = 0.78f,
        stiffness = 380f
    )
    val ButtonCornerSpring = spring<Dp>(
        dampingRatio = 0.76f,
        stiffness = 340f
    )
    val MorphShapeSpring = spring<Float>(
        dampingRatio = 0.74f,
        stiffness = 300f
    )
    val IconTiltSpring = spring<Float>(
        dampingRatio = 0.72f,
        stiffness = 320f
    )
    val SheetExpandSpring = spring<Float>(
        dampingRatio = 0.88f,
        stiffness = 280f
    )

    @Volatile
    var speedScale: Float = 1.0f

    private fun durationMs(animationsLevel: String): Int {
        val base = when (animationsLevel) {
            "minimal" -> 120
            "standard" -> 320
            else -> 420
        }
        return (base * speedScale.coerceIn(0.60f, 1.60f)).roundToInt()
    }

    /**
     * Clean, crisp shared-axis horizontal enter transition (opaque fast fade-in
     * paired with directional slide and subtle expressive scale).
     */
    fun unifiedEnter(
        directionSign: Int,
        transitionStyle: String = "slide",
        animationsLevel: String = "expressive"
    ): EnterTransition {
        val dur = durationMs(animationsLevel)
        if (animationsLevel == "minimal" || transitionStyle == "fade") {
            return fadeIn(animationSpec = tween(durationMillis = dur, easing = LinearOutSlowInEasing))
        }
        val dir = if (directionSign >= 0) 1 else -1
        if (transitionStyle == "scale") {
            return fadeIn(
                animationSpec = tween(
                    durationMillis = (dur * 0.78f).roundToInt(),
                    delayMillis = (dur * 0.12f).roundToInt(),
                    easing = LinearOutSlowInEasing
                )
            ) + scaleIn(
                initialScale = if (dir > 0) 0.94f else 1.04f,
                animationSpec = tween(durationMillis = dur, easing = FastDecelEase)
            )
        }
        // Default: expressive M3 shared-axis X with gentle depth settle
        return slideInHorizontally(
            animationSpec = tween<IntOffset>(durationMillis = dur, easing = FastDecelEase),
            initialOffsetX = { fullWidth -> (fullWidth * 0.22f).roundToInt() * dir }
        ) + scaleIn(
            initialScale = 0.97f,
            animationSpec = tween(durationMillis = dur, easing = FastDecelEase)
        ) + fadeIn(
            animationSpec = tween(
                durationMillis = (dur * 0.75f).roundToInt(),
                delayMillis = (dur * 0.08f).roundToInt(),
                easing = LinearOutSlowInEasing
            )
        )
    }

    /**
     * Matching shared-axis horizontal exit transition that stays visible across the
     * full glide so entering and popping screens (including Profile) feel symmetrical.
     */
    fun unifiedExit(
        directionSign: Int,
        transitionStyle: String = "slide",
        animationsLevel: String = "expressive"
    ): ExitTransition {
        val dur = durationMs(animationsLevel)
        if (animationsLevel == "minimal" || transitionStyle == "fade") {
            return fadeOut(animationSpec = tween(durationMillis = dur, easing = FastOutLinearInEasing))
        }
        val dir = if (directionSign >= 0) 1 else -1
        if (transitionStyle == "scale") {
            return fadeOut(
                animationSpec = tween(durationMillis = (dur * 0.78f).roundToInt(), easing = FastOutLinearInEasing)
            ) + scaleOut(
                targetScale = if (dir > 0) 1.04f else 0.95f,
                animationSpec = tween(durationMillis = dur, easing = EmphasizedAccelEase)
            )
        }
        return slideOutHorizontally(
            animationSpec = tween<IntOffset>(durationMillis = dur, easing = FastDecelEase),
            targetOffsetX = { fullWidth -> -(fullWidth * 0.26f).roundToInt() * dir }
        ) + scaleOut(
            targetScale = 0.97f,
            animationSpec = tween(durationMillis = dur, easing = FastDecelEase)
        ) + fadeOut(
            animationSpec = tween(
                durationMillis = (dur * 0.80f).roundToInt(),
                easing = FastOutLinearInEasing
            )
        )
    }

    /**
     * Exact same shared-axis X transform for AnimatedContent inside Settings,
     * Profile sub-pages, and in-screen master/detail swaps.
     */
    fun unifiedContentTransform(
        forward: Boolean,
        transitionStyle: String = "slide",
        animationsLevel: String = "expressive"
    ): ContentTransform {
        val dir = if (forward) 1 else -1
        return (unifiedEnter(dir, transitionStyle, animationsLevel) togetherWith
            unifiedExit(dir, transitionStyle, animationsLevel)).apply {
            targetContentZIndex = if (forward) 1f else 0f
        }
    }

    /**
     * Smooth iOS-inspired horizontal pager slide for bottom navigation tab switches.
     */
    fun tabSlideEnter(directionSign: Int, animationsLevel: String = "expressive"): EnterTransition {
        val base = if (animationsLevel == "minimal") 90 else 280
        val dur = (base * speedScale.coerceIn(0.60f, 1.60f)).roundToInt()
        if (animationsLevel == "minimal") {
            return fadeIn(animationSpec = tween(dur, easing = LinearOutSlowInEasing))
        }
        val dir = if (directionSign >= 0) 1 else -1
        return slideInHorizontally(
            animationSpec = tween<IntOffset>(durationMillis = dur, easing = FastDecelEase),
            initialOffsetX = { fullWidth -> (fullWidth * 0.22f).roundToInt() * dir }
        ) + fadeIn(
            animationSpec = tween(durationMillis = (dur * 0.75f).roundToInt(), easing = LinearOutSlowInEasing)
        )
    }

    fun tabSlideExit(directionSign: Int, animationsLevel: String = "expressive"): ExitTransition {
        val base = if (animationsLevel == "minimal") 70 else 240
        val dur = (base * speedScale.coerceIn(0.60f, 1.60f)).roundToInt()
        if (animationsLevel == "minimal") {
            return fadeOut(animationSpec = tween(dur, easing = FastOutLinearInEasing))
        }
        val dir = if (directionSign >= 0) 1 else -1
        return slideOutHorizontally(
            animationSpec = tween<IntOffset>(durationMillis = dur, easing = FastDecelEase),
            targetOffsetX = { fullWidth -> -(fullWidth * 0.18f).roundToInt() * dir }
        ) + fadeOut(
            animationSpec = tween(durationMillis = (dur * 0.70f).roundToInt(), easing = FastOutLinearInEasing)
        )
    }

    /**
     * Clean fade-through compatibility helpers.
     */
    fun tabFadeThroughEnter(animationsLevel: String = "expressive"): EnterTransition {
        val dur = if (animationsLevel == "minimal") 80 else 210
        return fadeIn(
            animationSpec = tween(durationMillis = dur, delayMillis = 25, easing = LinearOutSlowInEasing)
        )
    }

    fun tabFadeThroughExit(animationsLevel: String = "expressive"): ExitTransition {
        val dur = if (animationsLevel == "minimal") 60 else 150
        return fadeOut(
            animationSpec = tween(durationMillis = dur, easing = FastOutLinearInEasing)
        )
    }
}

/**
 * Lightweight, zero-idle-cost GPU motion blur modifier for API 31+.
 * Strictly clears renderEffect to null when radius drops below 0.25f so settled
 * screens incur zero GPU blur cost. Safe no-op on Android 11 and below.
 */
fun Modifier.volnaMotionBlur(
    radiusX: Float,
    radiusY: Float = radiusX
): Modifier = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
    this.graphicsLayer {
        if (radiusX > 0.25f || radiusY > 0.25f) {
            renderEffect = AndroidRenderEffect
                .createBlurEffect(
                    radiusX.coerceAtLeast(0.01f),
                    radiusY.coerceAtLeast(0.01f),
                    Shader.TileMode.CLAMP
                )
                .asComposeRenderEffect()
        } else {
            renderEffect = null
        }
    }
} else {
    this
}

/**
 * Fires a subtle one-shot motion blur pulse whenever [triggerKey] changes after
 * the initial composition, decaying cleanly to 0f with zero ongoing GPU load.
 */
@Composable
fun rememberTransitionMotionBlurPx(
    triggerKey: Any?,
    enabled: Boolean,
    animationsLevel: String,
    peakDp: Dp = 4.0.dp,
    durationMs: Int = 220
): State<Float> {
    val blurPx = remember { Animatable(0f) }
    val lastKey = remember { mutableStateOf(triggerKey) }
    val density = LocalDensity.current
    val supportsBlur = Build.VERSION.SDK_INT >= Build.VERSION_CODES.S
    val active = enabled && supportsBlur && animationsLevel != "minimal"

    LaunchedEffect(triggerKey, active) {
        val changed = lastKey.value != triggerKey
        lastKey.value = triggerKey
        if (changed && active) {
            val peak = with(density) { peakDp.toPx() }
            val scaledDur = (durationMs * VolnaMotion.speedScale.coerceIn(0.60f, 1.60f)).roundToInt()
            blurPx.snapTo(peak)
            blurPx.animateTo(
                targetValue = 0f,
                animationSpec = tween(durationMillis = scaledDur, easing = FastOutSlowInEasing)
            )
        } else if (blurPx.value != 0f) {
            blurPx.snapTo(0f)
        }
    }
    return blurPx.asState()
}

/**
 * Velocity-damped continuous phase clock for waves and gently spinning emblems.
 * Smoothly accelerates on resume, smoothly coasts to a halt on pause at its exact
 * current phase (never snaps back!), and exits its coroutine when stopped so paused
 * screens consume zero CPU/GPU frames.
 */
@Composable
fun rememberCoastingPhase(
    isActive: Boolean,
    periodMs: Int,
    initialValue: Float = 0f,
    maxValue: Float = (2.0 * PI).toFloat(),
    accelMs: Float = 360f,
    decelMs: Float = 640f,
    animationsLevel: String = "expressive"
): State<Float> {
    val phaseState = remember { mutableFloatStateOf(initialValue) }
    val velocityRef = remember { mutableFloatStateOf(if (isActive && animationsLevel != "minimal") 1f else 0f) }
    val shouldRun = isActive && animationsLevel != "minimal"

    LaunchedEffect(shouldRun, periodMs, maxValue) {
        if (!shouldRun && velocityRef.floatValue <= 0.004f) {
            velocityRef.floatValue = 0f
            return@LaunchedEffect
        }
        val baseSpeedPerMs = maxValue / periodMs.coerceAtLeast(100).toFloat()
        var lastNanos = 0L
        while (true) {
            val stopNow = withFrameNanos { nanos ->
                if (lastNanos == 0L) {
                    lastNanos = nanos
                    return@withFrameNanos false
                }
                val dtMs = ((nanos - lastNanos) / 1_000_000f).coerceIn(0f, 64f)
                lastNanos = nanos
                val v = velocityRef.floatValue
                val nextV = if (shouldRun) {
                    (v + dtMs / accelMs.coerceAtLeast(60f)).coerceAtMost(1f)
                } else {
                    (v - dtMs / decelMs.coerceAtLeast(80f)).coerceAtLeast(0f)
                }
                velocityRef.floatValue = nextV
                if (nextV > 0.004f) {
                    // Smooth cubic ease for ultra-liquid acceleration/coasting
                    val easedSpeed = nextV * nextV * (3f - 2f * nextV)
                    var nextPhase = phaseState.floatValue + baseSpeedPerMs * dtMs * easedSpeed
                    if (nextPhase >= maxValue) nextPhase %= maxValue
                    if (nextPhase < 0f) nextPhase = (nextPhase % maxValue) + maxValue
                    phaseState.floatValue = nextPhase
                    false
                } else {
                    velocityRef.floatValue = 0f
                    !shouldRun
                }
            }
            if (stopNow) break
        }
    }
    return phaseState
}

/**
 * No-op compatibility modifier: staggered alpha flashes were intentionally removed
 * during the fresh transition rewrite so screens land cleanly in one motion.
 */
@Suppress("UNUSED_PARAMETER")
fun Modifier.volnaStaggeredReveal(
    index: Int,
    enabled: Boolean = true,
    minimal: Boolean = false
): Modifier = this

