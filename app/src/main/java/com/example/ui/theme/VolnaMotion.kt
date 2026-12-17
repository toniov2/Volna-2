package com.example.ui.theme

import androidx.compose.animation.ContentTransform
import androidx.compose.animation.EnterTransition
import androidx.compose.animation.ExitTransition
import androidx.compose.animation.core.CubicBezierEasing
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.animation.togetherWith
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.IntOffset
import kotlin.math.roundToInt

/**
 * Centralized, ultra-snappy Material 3 Expressive motion specs shared across
 * NavHost routes (Home, Profile, Settings, Playlists, Collections, Artist Profile)
 * and in-screen master/detail transitions (Settings categories -> sub-pages).
 */
object VolnaMotion {

    val FastDecelEase = CubicBezierEasing(0.18f, 1.0f, 0.30f, 1.0f)

    // Snappy, zero-lag high-stiffness springs for interactive controls
    val ButtonScaleSpring = spring<Float>(
        dampingRatio = 0.50f,
        stiffness = 680f
    )
    val ButtonCornerSpring = spring<Dp>(
        dampingRatio = 0.54f,
        stiffness = 660f
    )
    val MorphShapeSpring = spring<Float>(
        dampingRatio = 0.48f,
        stiffness = 640f
    )
    val IconTiltSpring = spring<Float>(
        dampingRatio = 0.46f,
        stiffness = 620f
    )

    private val SubSlideSpring = spring<IntOffset>(
        dampingRatio = 0.90f,
        stiffness = 640f
    )
    private val SubScaleSpring = spring<Float>(
        dampingRatio = 0.90f,
        stiffness = 640f
    )

    fun subPushEnter(minimal: Boolean): EnterTransition = if (minimal) {
        fadeIn(tween(85))
    } else {
        slideInHorizontally(SubSlideSpring) { (it * 0.28f).roundToInt() } +
            fadeIn(tween(115, easing = FastOutSlowInEasing)) +
            scaleIn(initialScale = 0.965f, animationSpec = SubScaleSpring)
    }

    fun subPushExit(minimal: Boolean): ExitTransition = if (minimal) {
        fadeOut(tween(80))
    } else {
        slideOutHorizontally(tween(150, easing = FastDecelEase)) { -(it * 0.14f).roundToInt() } +
            fadeOut(tween(125, easing = FastOutSlowInEasing)) +
            scaleOut(targetScale = 0.97f, animationSpec = tween(150, easing = FastDecelEase))
    }

    fun subPopEnter(minimal: Boolean): EnterTransition = if (minimal) {
        fadeIn(tween(85))
    } else {
        slideInHorizontally(SubSlideSpring) { -(it * 0.14f).roundToInt() } +
            fadeIn(tween(115, easing = FastOutSlowInEasing)) +
            scaleIn(initialScale = 0.97f, animationSpec = SubScaleSpring)
    }

    fun subPopExit(minimal: Boolean): ExitTransition = if (minimal) {
        fadeOut(tween(85))
    } else {
        slideOutHorizontally(tween(165, easing = FastDecelEase)) { (it * 0.34f).roundToInt() } +
            fadeOut(tween(135, delayMillis = 20, easing = FastOutSlowInEasing)) +
            scaleOut(targetScale = 0.96f, animationSpec = tween(165, easing = FastDecelEase))
    }

    fun subContentTransform(forward: Boolean, minimal: Boolean): ContentTransform = if (forward) {
        (subPushEnter(minimal) togetherWith subPushExit(minimal)).apply {
            targetContentZIndex = 1f
        }
    } else {
        (subPopEnter(minimal) togetherWith subPopExit(minimal)).apply {
            targetContentZIndex = -1f
        }
    }
}
