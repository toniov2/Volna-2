package com.example.ui.components

import androidx.compose.runtime.compositionLocalOf
import androidx.compose.ui.unit.dp

/**
 * Provides safe bottom padding so scrollable screens remain clear of the floating
 * Mini-Player and Navigation Bar.
 */
val LocalBottomOverlayPadding = compositionLocalOf { 172.dp }

/**
 * Stable bottom padding for full-screen sub-routes (Settings, Profile, Playlists, Artist)
 * that never depends on bottom-navigation visibility so exit animations stay flicker-free.
 */
val LocalSubScreenBottomPadding = compositionLocalOf { 112.dp }

/**
 * Controls whether interactive chips, buttons, and player gestures emit subtle haptic feedback.
 */
val LocalHapticsEnabled = compositionLocalOf { true }
