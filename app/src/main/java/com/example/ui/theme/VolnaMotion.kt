package com.example.ui.theme

import androidx.compose.animation.ContentTransform
import androidx.compose.animation.EnterTransition
import androidx.compose.animation.ExitTransition
import androidx.compose.animation.core.CubicBezierEasing
import androidx.compose.animation.core.FastOutLinearInEasing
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
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.IntOffset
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

    private fun durationMs(animationsLevel: String): Int = when (animationsLevel) {
        "minimal" -> 120
        "standard" -> 280
        else -> 360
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
                    durationMillis = (dur * 0.75f).roundToInt(),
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
            initialOffsetX = { fullWidth -> (fullWidth * 0.18f).roundToInt() * dir }
        ) + scaleIn(
            initialScale = 0.97f,
            animationSpec = tween(durationMillis = dur, easing = FastDecelEase)
        ) + fadeIn(
            animationSpec = tween(
                durationMillis = (dur * 0.68f).roundToInt(),
                delayMillis = (dur * 0.06f).roundToInt(),
                easing = LinearOutSlowInEasing
            )
        )
    }

    /**
     * Matching shared-axis horizontal exit transition that gets out of the way quickly
     * so entering and exiting text never smear or ghost over each other.
     */
    fun unifiedExit(
        directionSign: Int,
        transitionStyle: String = "slide",
        animationsLevel: String = "expressive"
    ): ExitTransition {
        val dur = (durationMs(animationsLevel) * 0.85f).roundToInt()
        if (animationsLevel == "minimal" || transitionStyle == "fade") {
            return fadeOut(animationSpec = tween(durationMillis = dur, easing = FastOutLinearInEasing))
        }
        val dir = if (directionSign >= 0) 1 else -1
        if (transitionStyle == "scale") {
            return fadeOut(
                animationSpec = tween(durationMillis = (dur * 0.45f).roundToInt(), easing = FastOutLinearInEasing)
            ) + scaleOut(
                targetScale = if (dir > 0) 1.04f else 0.94f,
                animationSpec = tween(durationMillis = dur, easing = EmphasizedAccelEase)
            )
        }
        // Exit slides opposite direction slightly and fades out rapidly
        return slideOutHorizontally(
            animationSpec = tween<IntOffset>(durationMillis = dur, easing = FastDecelEase),
            targetOffsetX = { fullWidth -> -(fullWidth * 0.12f).roundToInt() * dir }
        ) + fadeOut(
            animationSpec = tween(
                durationMillis = (dur * 0.42f).roundToInt(),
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
     * Clean vertical fade-through for bottom tab switches when user switches tabs.
     * Crisp, calm, zero stray horizontal swooshes between Home and Library.
     */
    fun tabFadeThroughEnter(animationsLevel: String = "expressive"): EnterTransition {
        val dur = if (animationsLevel == "minimal") 80 else 190
        return fadeIn(
            animationSpec = tween(durationMillis = dur, delayMillis = 35, easing = LinearOutSlowInEasing)
        )
    }

    fun tabFadeThroughExit(animationsLevel: String = "expressive"): ExitTransition {
        val dur = if (animationsLevel == "minimal") 60 else 100
        return fadeOut(
            animationSpec = tween(durationMillis = dur, easing = FastOutLinearInEasing)
        )
    }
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
