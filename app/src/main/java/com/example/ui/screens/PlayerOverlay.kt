package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.Crossfade
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.snap
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.animation.slideOutVertically
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.awaitEachGesture
import androidx.compose.foundation.gestures.awaitFirstDown
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.gestures.detectHorizontalDragGestures
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.gestures.detectVerticalDragGestures
import androidx.compose.ui.input.pointer.positionChange
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.PlaylistAdd
import androidx.compose.material.icons.automirrored.filled.QueueMusic
import androidx.compose.material.icons.automirrored.filled.VolumeUp
import androidx.compose.material.icons.filled.ArrowDownward
import androidx.compose.material.icons.filled.ArrowUpward
import androidx.compose.material.icons.filled.Balance
import androidx.compose.material.icons.filled.BatteryChargingFull
import androidx.compose.material.icons.filled.Bedtime
import androidx.compose.material.icons.filled.BluetoothAudio
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.DeleteSweep
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.Fullscreen
import androidx.compose.material.icons.filled.GraphicEq
import androidx.compose.material.icons.filled.Headphones
import androidx.compose.material.icons.filled.Hearing
import androidx.compose.material.icons.filled.KeyboardArrowDown
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material.icons.filled.Lyrics
import androidx.compose.material.icons.filled.MoreVert
import androidx.compose.material.icons.filled.MusicNote
import androidx.compose.material.icons.filled.Pause
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.PowerSettingsNew
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Repeat
import androidx.compose.material.icons.filled.RepeatOne
import androidx.compose.material.icons.filled.RestartAlt
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.Shuffle
import androidx.compose.material.icons.filled.SkipNext
import androidx.compose.material.icons.filled.SkipPrevious
import androidx.compose.material.icons.filled.SpatialAudioOff
import androidx.compose.material3.Button
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.FilterChip
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.InputChip
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Slider
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.VerticalDivider
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.runtime.snapshotFlow
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import android.app.UiModeManager
import android.content.Context
import android.content.res.Configuration
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.clipToBounds
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.RoundRect
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.BlendMode
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.CompositingStrategy
import androidx.compose.ui.graphics.Outline
import androidx.compose.ui.graphics.RectangleShape
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.asComposeRenderEffect
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.lerp
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.boundsInRoot
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.layout.positionInWindow
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.LocalUriHandler
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.imageLoader
import coil.request.ImageRequest
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.data.local.DeviceEqProfile
import com.example.data.local.VolnaSettingsState
import com.example.data.model.PlaybackProgress
import com.example.data.model.PlaybackUiState
import com.example.data.model.RepeatMode as VolnaRepeatMode
import com.example.data.model.Track
import com.example.player.AudioCapabilitiesReport
import com.example.player.AudioEffectsState
import com.example.player.AudioMeterSnapshot
import com.example.player.BluetoothAudioDeviceInfo
import com.example.player.EqPreset
import com.example.data.remote.WikipediaArtistInfo
import com.example.ui.components.BluetoothBatteryChip
import com.example.ui.components.BlurredArtworkBackdrop
import com.example.ui.components.LiveAnimatedWaveBadge
import com.example.ui.components.LocalHapticsEnabled
import com.example.ui.components.PlayPauseMorphIcon
import com.example.ui.components.SourceStatusIcon
import com.example.ui.components.SparklingLikeButton
import com.example.ui.components.TrackArtwork
import com.example.ui.components.VolnaConfirmDialog
import com.example.ui.components.VolnaPixelDialog
import com.example.ui.components.WavyProgressSeekBar
import com.example.ui.components.expressivePressBounce
import com.example.ui.components.formatDuration
import com.example.ui.components.pixelGroupShape
import com.example.ui.components.rememberMorphCornerDp
import androidx.graphics.shapes.Morph
import com.example.ui.i18n.rememberAppStrings
import com.example.ui.theme.ExpressivePolygons
import com.example.ui.theme.MorphPathBuffer
import com.example.ui.theme.PolygonShape
import com.example.ui.theme.VolnaMotion
import com.example.ui.theme.rememberArtworkPalette
import com.example.ui.theme.rememberCoastingPhase
import com.example.ui.theme.rememberTransitionMotionBlurPx
import com.example.ui.theme.volnaMotionBlur
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch
import kotlin.math.PI
import kotlin.math.abs
import kotlin.math.atan2
import kotlin.math.cos
import kotlin.math.roundToInt
import kotlin.math.sin

@Immutable
data class PlayerOverlayActions(
    val onBluetoothChipClick: () -> Unit = {},
    val onCollapse: () -> Unit = {},
    val onTogglePlayPause: () -> Unit = {},
    val onSeekTo: (Long) -> Unit = {},
    val onSkipNext: () -> Unit = {},
    val onSkipPrevious: () -> Unit = {},
    val onToggleShuffle: () -> Unit = {},
    val onCycleRepeat: () -> Unit = {},
    val onCycleSpeed: () -> Unit = {},
    val onToggleLike: (Track) -> Unit = {},
    val onToggleAbLoop: () -> Unit = {},
    val onClearAbLoop: () -> Unit = {},
    val onSaveLyrics: (String, String?) -> Unit = { _, _ -> },
    val onFindLyricsOnline: (Track, Boolean) -> Unit = { _, _ -> },
    val onOpenQueue: () -> Unit = {},
    val onOpenEqualizer: () -> Unit = {},
    val onOpenSleepTimer: () -> Unit = {},
    val onOpenTrackActions: (Track) -> Unit = {},
    val onOpenArtist: (String) -> Unit = {}
)

@Composable
fun ExpressiveMiniPlayer(
    playbackState: PlaybackUiState,
    onExpand: () -> Unit,
    onDismissMiniPlayer: () -> Unit,
    onTogglePlayPause: () -> Unit,
    onSkipNext: () -> Unit,
    onSkipPrevious: () -> Unit,
    modifier: Modifier = Modifier,
    horizontalPadding: Dp = 12.dp,
    progressFlow: StateFlow<PlaybackProgress> = remember {
        MutableStateFlow(PlaybackProgress(playbackState.positionMs, playbackState.durationMs))
    },
    gesturesEnabled: Boolean = true,
    animationsLevel: String = "expressive",
    luminousGlow: Boolean = true,
    hasLiveBackdropBlur: Boolean = false,
    glassOpacity: Float = 0.72f,
    adaptivePaletteEnabled: Boolean = true,
    showProgressBar: Boolean = true,
    showWaveBadge: Boolean = true,
    doubleTapLikeEnabled: Boolean = true,
    onToggleLike: ((Track) -> Unit)? = null,
    onPillBoundsInWindow: ((left: Float, top: Float, right: Float, bottom: Float) -> Unit)? = null
) {
    val strings = rememberAppStrings()
    val haptics = LocalHapticFeedback.current
    val hapticsEnabled = LocalHapticsEnabled.current
    val hostView = LocalView.current
    val windowLoc = remember { IntArray(2) }
    DisposableEffect(Unit) {
        onDispose { onPillBoundsInWindow?.invoke(0f, 0f, 0f, 0f) }
    }
    val track = playbackState.currentTrack ?: return

    val palette = rememberArtworkPalette(
        artworkResName = track.artworkResName,
        artworkUrl = track.artworkUrl,
        enabled = adaptivePaletteEnabled,
        fallbackAccent = MaterialTheme.colorScheme.primary,
        fallbackTopTint = MaterialTheme.colorScheme.secondaryContainer,
        fallbackBottomTint = MaterialTheme.colorScheme.surfaceContainerHigh
    )

    val artShape = CircleShape
    val pillShape = RoundedCornerShape(30.dp)
    val coroutineScope = rememberCoroutineScope()
    var isDraggingPill by remember { mutableStateOf(false) }
    var dragOffsetX by remember { mutableFloatStateOf(0f) }
    var dragOffsetY by remember { mutableFloatStateOf(0f) }
    val resetOffsetX = remember { Animatable(0f) }
    val resetOffsetY = remember { Animatable(0f) }
    val heartPulse = remember { Animatable(0f) }
    var lastPulseIsLiked by remember { mutableStateOf(track.isLiked) }
    val currentTrack by rememberUpdatedState(track)
    val currentOnToggleLike by rememberUpdatedState(onToggleLike)
    val currentOnExpand by rememberUpdatedState(onExpand)

    fun hapticTick() {
        if (hapticsEnabled) haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
    }

    val adaptiveTintBase = if (adaptivePaletteEnabled) {
        lerp(MaterialTheme.colorScheme.surfaceContainerHigh, palette.surfaceTopTint, 0.56f)
    } else {
        MaterialTheme.colorScheme.surfaceContainerHigh
    }
    val containerColor = adaptiveTintBase.copy(
        alpha = if (hasLiveBackdropBlur) glassOpacity.coerceIn(0.76f, 0.96f) else 0.96f
    )
    val onPillColor = if (adaptiveTintBase.luminance() > 0.52f) Color(0xFF10151B) else Color(0xFFF3F6FA)
    val onPillMuted = onPillColor.copy(alpha = 0.72f)
    val playBtnContainer = if (adaptivePaletteEnabled) {
        lerp(Color.White, palette.vibrantAccent, 0.24f)
    } else {
        MaterialTheme.colorScheme.primary
    }
    val playBtnContent = if (playBtnContainer.luminance() > 0.45f) Color(0xFF0E1824) else Color.White
    val nextBtnContainer = onPillColor.copy(alpha = 0.14f)
    val borderColor = if (luminousGlow) {
        onPillColor.copy(alpha = if (playbackState.isPlaying) 0.18f else 0.10f)
    } else {
        MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.20f)
    }

    Surface(
        shape = pillShape,
        color = containerColor,
        contentColor = onPillColor,
        shadowElevation = if (playbackState.isPlaying) 10.dp else 6.dp,
        border = BorderStroke(width = 0.8.dp, color = borderColor),
        modifier = modifier
            .widthIn(max = 640.dp)
            .fillMaxWidth()
            .padding(horizontal = horizontalPadding)
            .onGloballyPositioned { coords ->
                if (coords.isAttached && onPillBoundsInWindow != null) {
                    val pos = coords.positionInWindow()
                    val sz = coords.size
                    onPillBoundsInWindow.invoke(
                        pos.x,
                        pos.y,
                        pos.x + sz.width,
                        pos.y + sz.height
                    )
                }
            }
            .graphicsLayer {
                val tx = if (isDraggingPill) dragOffsetX else resetOffsetX.value
                val ty = if (isDraggingPill) dragOffsetY else resetOffsetY.value
                translationX = tx
                translationY = ty
                val upLift = (-ty / 220f).coerceIn(0f, 1f)
                val downFade = (ty / 260f).coerceIn(0f, 1f)
                val s = 1f + upLift * 0.035f - downFade * 0.04f
                scaleX = s
                scaleY = s
                alpha = (1f - downFade * 0.55f).coerceIn(0.45f, 1f)
            }
            .pointerInput(track.id, doubleTapLikeEnabled, onToggleLike != null) {
                detectTapGestures(
                    onTap = { currentOnExpand() },
                    onDoubleTap = if (doubleTapLikeEnabled && onToggleLike != null) {
                        {
                            val latestTrack = currentTrack
                            hapticTick()
                            lastPulseIsLiked = !latestTrack.isLiked
                            currentOnToggleLike?.invoke(latestTrack)
                            coroutineScope.launch {
                                heartPulse.snapTo(0.05f)
                                heartPulse.animateTo(
                                    targetValue = 1f,
                                    animationSpec = spring(dampingRatio = 0.48f, stiffness = 420f)
                                )
                                kotlinx.coroutines.delay(240L)
                                heartPulse.animateTo(0f, tween(220))
                            }
                        }
                    } else null
                )
            }
            .pointerInput(track.id, gesturesEnabled) {
                if (!gesturesEnabled) return@pointerInput
                var totalDx = 0f
                var totalDy = 0f
                var lockedAxis = 0
                var didExpand = false
                detectDragGestures(
                    onDragStart = {
                        totalDx = 0f
                        totalDy = 0f
                        lockedAxis = 0
                        didExpand = false
                        coroutineScope.launch {
                            resetOffsetX.stop()
                            resetOffsetY.stop()
                        }
                        dragOffsetX = 0f
                        dragOffsetY = 0f
                        isDraggingPill = true
                    },
                    onDragEnd = {
                        val releaseX = dragOffsetX
                        val releaseY = dragOffsetY
                        if (!didExpand) {
                            when (lockedAxis) {
                                1 -> {
                                    if (totalDx < -95f) {
                                        hapticTick()
                                        onSkipNext()
                                    } else if (totalDx > 95f) {
                                        hapticTick()
                                        onSkipPrevious()
                                    }
                                }
                                2 -> {
                                    if (totalDy < -48f) {
                                        hapticTick()
                                        onExpand()
                                    } else if (totalDy > 72f) {
                                        hapticTick()
                                        onDismissMiniPlayer()
                                    }
                                }
                            }
                        }
                        coroutineScope.launch {
                            resetOffsetX.snapTo(releaseX)
                            resetOffsetY.snapTo(releaseY)
                            isDraggingPill = false
                            dragOffsetX = 0f
                            dragOffsetY = 0f
                            launch {
                                resetOffsetX.animateTo(
                                    0f,
                                    spring(dampingRatio = 0.78f, stiffness = 480f)
                                )
                            }
                            launch {
                                resetOffsetY.animateTo(
                                    0f,
                                    spring(dampingRatio = 0.78f, stiffness = 480f)
                                )
                            }
                        }
                    },
                    onDragCancel = {
                        val releaseX = dragOffsetX
                        val releaseY = dragOffsetY
                        coroutineScope.launch {
                            resetOffsetX.snapTo(releaseX)
                            resetOffsetY.snapTo(releaseY)
                            isDraggingPill = false
                            dragOffsetX = 0f
                            dragOffsetY = 0f
                            launch { resetOffsetX.animateTo(0f, spring(dampingRatio = 0.80f, stiffness = 500f)) }
                            launch { resetOffsetY.animateTo(0f, spring(dampingRatio = 0.80f, stiffness = 500f)) }
                        }
                    },
                    onDrag = { change, dragAmount ->
                        change.consume()
                        totalDx += dragAmount.x
                        totalDy += dragAmount.y
                        if (lockedAxis == 0 && (abs(totalDx) > 14f || abs(totalDy) > 14f)) {
                            lockedAxis = if (abs(totalDx) >= abs(totalDy)) 1 else 2
                        }
                        if (lockedAxis == 1) {
                            dragOffsetX = (totalDx * 0.55f).coerceIn(-110f, 110f)
                        } else if (lockedAxis == 2) {
                            if (totalDy < 0f) {
                                // Smooth damped lift upward + instant clean expand past threshold
                                dragOffsetY = (totalDy * 0.36f).coerceIn(-36f, 0f)
                                if (totalDy < -78f && !didExpand) {
                                    didExpand = true
                                    hapticTick()
                                    onExpand()
                                }
                            } else {
                                dragOffsetY = (totalDy * 0.62f).coerceIn(0f, 96f)
                            }
                        }
                    }
                )
            }
            .testTag("mini_player")
    ) {
        val miniWavePhase by rememberCoastingPhase(
            isActive = playbackState.isPlaying,
            periodMs = 2600,
            initialValue = 0.4f,
            maxValue = (2.0 * PI).toFloat(),
            accelMs = 340f,
            decelMs = 640f,
            animationsLevel = animationsLevel
        )
        val miniWaveGlowColor = if (adaptivePaletteEnabled) palette.vibrantAccent else MaterialTheme.colorScheme.primary
        val miniBackdropWavePath = remember { androidx.compose.ui.graphics.Path() }
        val miniGlowSoft = remember(miniWaveGlowColor, playbackState.isPlaying) {
            miniWaveGlowColor.copy(alpha = if (playbackState.isPlaying) 0.24f else 0.13f)
        }
        val miniWaveVeilColor = remember(miniWaveGlowColor, playbackState.isPlaying) {
            miniWaveGlowColor.copy(alpha = if (playbackState.isPlaying) 0.08f else 0.04f)
        }
        val miniGlowBrush = remember(miniGlowSoft) {
            Brush.radialGradient(
                colors = listOf(miniGlowSoft, Color.Transparent),
                center = Offset.Zero,
                radius = 420f
            )
        }
        BoxWithConstraints {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .drawBehind {
                        val driftX = kotlin.math.cos(miniWavePhase) * size.width * 0.14f
                        val cx = size.width * 0.28f + driftX
                        val cy = size.height * 0.38f
                        drawContext.canvas.save()
                        drawContext.canvas.translate(cx, cy)
                        drawCircle(
                            brush = miniGlowBrush,
                            radius = 420f,
                            center = Offset.Zero
                        )
                        drawContext.canvas.restore()
                        // Subtle Pixel-inspired flowing ambient wave veil
                        if (animationsLevel != "minimal") {
                            miniBackdropWavePath.reset()
                            val waveAmp = (if (playbackState.isPlaying) 5.dp else 2.5.dp).toPx()
                            val baseY = size.height * 0.62f
                            miniBackdropWavePath.moveTo(0f, size.height)
                            var x = 0f
                            val step = (size.width / 18f).coerceAtLeast(14f)
                            while (x <= size.width) {
                                val nx = x / size.width.coerceAtLeast(1f)
                                val y = baseY + sin(nx * (2f * PI.toFloat()) * 1.4f - miniWavePhase) * waveAmp
                                miniBackdropWavePath.lineTo(x, y)
                                x += step
                            }
                            miniBackdropWavePath.lineTo(size.width, size.height)
                            miniBackdropWavePath.close()
                            drawPath(
                                path = miniBackdropWavePath,
                                color = miniWaveVeilColor
                            )
                        }
                    }
            ) {
                // Subtle edge skip preview chips during horizontal swipe gesture
                if (isDraggingPill && abs(dragOffsetX) > 10f) {
                    val isPrevDrag = dragOffsetX > 0f
                    val swipeFrac = (abs(dragOffsetX) / 68f).coerceIn(0f, 1f)
                    Box(
                        contentAlignment = Alignment.Center,
                        modifier = Modifier
                            .align(if (isPrevDrag) Alignment.CenterStart else Alignment.CenterEnd)
                            .padding(horizontal = 10.dp)
                            .size(32.dp)
                            .graphicsLayer {
                                alpha = swipeFrac * 0.92f
                                val sc = 0.72f + 0.32f * swipeFrac
                                scaleX = sc
                                scaleY = sc
                            }
                            .clip(CircleShape)
                            .background(onPillColor.copy(alpha = 0.22f))
                    ) {
                        Icon(
                            imageVector = if (isPrevDrag) Icons.Filled.SkipPrevious else Icons.Filled.SkipNext,
                            contentDescription = if (isPrevDrag) strings.prevTrackCd else strings.nextTrackCd,
                            tint = onPillColor,
                            modifier = Modifier.size(18.dp)
                        )
                    }
                }
                // Double-tap like heart pulse overlay
                if (heartPulse.value > 0.01f) {
                    Box(
                        contentAlignment = Alignment.Center,
                        modifier = Modifier
                            .align(Alignment.Center)
                            .size(44.dp)
                            .graphicsLayer {
                                val hp = heartPulse.value
                                val sc = 0.65f + 0.45f * hp
                                scaleX = sc
                                scaleY = sc
                                alpha = hp.coerceIn(0f, 1f)
                            }
                            .clip(CircleShape)
                            .background(
                                if (lastPulseIsLiked) Color(0xFFE55377).copy(alpha = 0.92f)
                                else Color.Black.copy(alpha = 0.58f)
                            )
                    ) {
                        Icon(
                            imageVector = Icons.Filled.Favorite,
                            contentDescription = null,
                            tint = Color.White,
                            modifier = Modifier.size(22.dp)
                        )
                    }
                }
                Column {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(start = 8.dp, end = 8.dp, top = 7.dp, bottom = if (showProgressBar) 3.dp else 7.dp)
                    ) {
                        val miniArtCorner by animateDpAsState(
                            targetValue = if (playbackState.isPlaying) 15.dp else 23.dp,
                            animationSpec = VolnaMotion.ButtonCornerSpring,
                            label = "miniArtMorphCorner"
                        )
                        val miniArtShape = RoundedCornerShape(miniArtCorner)
                        AnimatedContent(
                            targetState = track,
                            contentKey = { it.id },
                            transitionSpec = {
                                if (animationsLevel == "minimal") {
                                    fadeIn(tween(110)) togetherWith fadeOut(tween(90))
                                } else {
                                    fadeIn(tween(220)) togetherWith fadeOut(tween(140))
                                }
                            },
                            label = "miniArtTransition"
                        ) { activeArtTrack ->
                            TrackArtwork(
                                artworkResName = activeArtTrack.artworkResName,
                                artworkUrl = activeArtTrack.artworkUrl,
                                contentDescription = activeArtTrack.title,
                                shape = miniArtShape,
                                maxDecodeSizePx = 180,
                                modifier = Modifier
                                    .size(46.dp)
                                    .border(
                                        width = 1.dp,
                                        color = onPillColor.copy(alpha = 0.18f),
                                        shape = miniArtShape
                                    )
                            )
                        }

                        Spacer(modifier = Modifier.width(12.dp))

                        AnimatedContent(
                            targetState = track,
                            contentKey = { it.id },
                            transitionSpec = {
                                if (animationsLevel == "minimal") {
                                    fadeIn(tween(110)) togetherWith fadeOut(tween(90))
                                } else {
                                    (slideInHorizontally(tween(220, easing = VolnaMotion.FastDecelEase)) { it / 6 } + fadeIn(tween(180))) togetherWith
                                        (slideOutHorizontally(tween(140)) { -it / 6 } + fadeOut(tween(110)))
                                }
                            },
                            label = "miniMetaTransition",
                            modifier = Modifier.weight(1f)
                        ) { activeTrack ->
                            Column(modifier = Modifier.fillMaxWidth()) {
                                Text(
                                    text = activeTrack.title,
                                    style = MaterialTheme.typography.titleMedium,
                                    fontWeight = FontWeight.Medium,
                                    color = onPillColor,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                                Text(
                                    text = activeTrack.artist,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = onPillMuted,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                        }

                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(0.dp)
                        ) {
                            MiniCircleTransportButton(
                                icon = Icons.Filled.SkipPrevious,
                                contentDescription = strings.prevTrackCd,
                                containerColor = nextBtnContainer,
                                contentColor = onPillColor,
                                size = 34.dp,
                                onClick = onSkipPrevious,
                                modifier = Modifier.testTag("mini_player_prev")
                            )

                            val miniPlayInteraction = remember { MutableInteractionSource() }
                            val miniPlayPressed by miniPlayInteraction.collectIsPressedAsState()
                            val miniPlayCorner by animateDpAsState(
                                targetValue = when {
                                    miniPlayPressed -> 9.dp
                                    playbackState.isPlaying -> 12.dp
                                    else -> 21.dp
                                },
                                animationSpec = if (animationsLevel == "minimal") {
                                    tween(durationMillis = 120)
                                } else {
                                    spring(
                                        dampingRatio = 0.72f,
                                        stiffness = 360f
                                    )
                                },
                                label = "miniPlayMorphCornerDp"
                            )
                            val miniPlayPulse = remember { Animatable(1f) }
                            var lastMiniPlaying by remember { mutableStateOf(playbackState.isPlaying) }
                            LaunchedEffect(playbackState.isPlaying) {
                                if (lastMiniPlaying != playbackState.isPlaying) {
                                    lastMiniPlaying = playbackState.isPlaying
                                    if (animationsLevel != "minimal") {
                                        miniPlayPulse.snapTo(0.88f)
                                        miniPlayPulse.animateTo(
                                            targetValue = 1f,
                                            animationSpec = spring(dampingRatio = 0.56f, stiffness = 360f)
                                        )
                                    } else {
                                        miniPlayPulse.snapTo(1f)
                                    }
                                }
                            }
                            Box(
                                contentAlignment = Alignment.Center,
                                modifier = Modifier
                                    .minimumInteractiveComponentSize()
                                    .expressivePressBounce(miniPlayInteraction, pressedScale = 1.05f)
                                    .clickable(
                                        interactionSource = miniPlayInteraction,
                                        indication = androidx.compose.material3.ripple(bounded = false, radius = 24.dp),
                                        onClick = onTogglePlayPause
                                    )
                                    .testTag("mini_player_play_pause")
                            ) {
                                Box(
                                    contentAlignment = Alignment.Center,
                                    modifier = Modifier
                                        .size(42.dp)
                                        .graphicsLayer {
                                            val ps = miniPlayPulse.value
                                            scaleX = ps
                                            scaleY = ps
                                        }
                                        .clip(RoundedCornerShape(miniPlayCorner))
                                        .background(playBtnContainer)
                                ) {
                                    PlayPauseMorphIcon(
                                        isPlaying = playbackState.isPlaying,
                                        tint = playBtnContent,
                                        size = 21.dp,
                                        contentDescription = if (playbackState.isPlaying) strings.pauseCd else strings.playCd
                                    )
                                }
                            }

                            MiniCircleTransportButton(
                                icon = Icons.Filled.SkipNext,
                                contentDescription = strings.nextTrackCd,
                                containerColor = nextBtnContainer,
                                contentColor = onPillColor,
                                size = 34.dp,
                                onClick = onSkipNext,
                                modifier = Modifier.testTag("mini_player_next")
                            )
                        }
                    }

                    if (showProgressBar) {
                        MiniPixelLinearBar(
                            progressFlow = progressFlow,
                            fallbackDurationMs = playbackState.durationMs,
                            activeColor = onPillColor.copy(alpha = 0.92f),
                            glowColor = miniWaveGlowColor,
                            trackColor = onPillColor.copy(alpha = 0.22f),
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 28.dp)
                                .height(6.dp)
                        )
                        Spacer(modifier = Modifier.height(6.dp))
                    }
                }
            }
        }
    }
}

@Composable
private fun MiniPixelLinearBar(
    progressFlow: StateFlow<PlaybackProgress>,
    fallbackDurationMs: Long,
    activeColor: Color,
    glowColor: Color,
    trackColor: Color,
    modifier: Modifier = Modifier
) {
    val prog by progressFlow.collectAsStateWithLifecycle()
    val durationMs = prog.durationMs.takeIf { it > 0L } ?: fallbackDurationMs.coerceAtLeast(1L)
    val fraction = (prog.positionMs.toFloat() / durationMs.toFloat()).coerceIn(0f, 1f)
    Canvas(modifier = modifier) {
        val midY = size.height * 0.5f
        val strokeW = 2.6.dp.toPx()
        val endX = size.width * fraction

        drawLine(
            color = trackColor,
            start = Offset(0f, midY),
            end = Offset(size.width, midY),
            strokeWidth = strokeW,
            cap = StrokeCap.Round
        )

        if (endX > 1f) {
            drawLine(
                color = glowColor.copy(alpha = 0.30f),
                start = Offset(0f, midY),
                end = Offset(endX, midY),
                strokeWidth = strokeW * 2.2f,
                cap = StrokeCap.Round
            )
            drawLine(
                color = activeColor,
                start = Offset(0f, midY),
                end = Offset(endX, midY),
                strokeWidth = strokeW,
                cap = StrokeCap.Round
            )
        }
    }
}

@Composable
private fun MiniCircleTransportButton(
    icon: ImageVector,
    contentDescription: String,
    containerColor: Color,
    contentColor: Color,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    size: androidx.compose.ui.unit.Dp = 38.dp
) {
    val interactionSource = remember { MutableInteractionSource() }
    Box(
        contentAlignment = Alignment.Center,
        modifier = modifier
            .minimumInteractiveComponentSize()
            .expressivePressBounce(interactionSource, pressedScale = 1.08f)
            .clickable(
                interactionSource = interactionSource,
                indication = androidx.compose.material3.ripple(bounded = false, radius = 22.dp),
                onClick = onClick
            )
    ) {
        Box(
            contentAlignment = Alignment.Center,
            modifier = Modifier
                .size(size)
                .clip(CircleShape)
                .background(containerColor)
        ) {
            Icon(
                imageVector = icon,
                contentDescription = contentDescription,
                tint = contentColor,
                modifier = Modifier.size(20.dp)
            )
        }
    }
}

@Composable
fun FullScreenPlayerOverlay(
    visible: Boolean,
    playbackState: PlaybackUiState,
    settings: VolnaSettingsState,
    bluetoothInfo: BluetoothAudioDeviceInfo,
    actions: PlayerOverlayActions,
    audioMeter: AudioMeterSnapshot = AudioMeterSnapshot(),
    audioMeterFlow: StateFlow<AudioMeterSnapshot>? = null,
    progressFlow: StateFlow<PlaybackProgress> = remember {
        MutableStateFlow(PlaybackProgress(playbackState.positionMs, playbackState.durationMs))
    },
    initialShowLyrics: Boolean = false,
    miniLeft: Float = 0f,
    miniTop: Float = 0f,
    miniRight: Float = 0f,
    miniBottom: Float = 0f,
    isSearchingOnlineLyrics: Boolean = false,
    onExpandProgressChanged: (Float) -> Unit = {}
) {
    val strings = rememberAppStrings()
    val density = LocalDensity.current
    val haptics = LocalHapticFeedback.current
    val hapticsEnabled = LocalHapticsEnabled.current
    val hostView = LocalView.current

    var retainedTrack by remember { mutableStateOf(playbackState.currentTrack) }
    if (playbackState.currentTrack != null) {
        retainedTrack = playbackState.currentTrack
    }

    val shouldShow = visible && playbackState.currentTrack != null
    val expandProgress = remember { Animatable(if (shouldShow) 1f else 0f) }
    val snapBackDragY = remember { Animatable(0f) }
    LaunchedEffect(shouldShow, settings.animationsLevel) {
        if (shouldShow) {
            if (settings.animationsLevel == "minimal") {
                expandProgress.animateTo(1f, tween(110, easing = VolnaMotion.FastDecelEase))
            } else {
                expandProgress.animateTo(
                    targetValue = 1f,
                    animationSpec = spring(
                        dampingRatio = 0.88f,
                        stiffness = 360f
                    )
                )
            }
        } else {
            launch {
                if (snapBackDragY.value != 0f) {
                    snapBackDragY.animateTo(
                        targetValue = 0f,
                        animationSpec = if (settings.animationsLevel == "minimal") {
                            tween(120, easing = FastOutSlowInEasing)
                        } else {
                            spring(dampingRatio = 0.90f, stiffness = 380f)
                        }
                    )
                }
            }
            expandProgress.animateTo(
                targetValue = 0f,
                animationSpec = if (settings.animationsLevel == "minimal") {
                    tween(140, easing = FastOutSlowInEasing)
                } else {
                    spring(
                        dampingRatio = 0.90f,
                        stiffness = 380f
                    )
                }
            )
            if (playbackState.currentTrack == null) {
                retainedTrack = null
            }
        }
    }

    BackHandler(enabled = visible) {
        actions.onCollapse()
    }

    val isSheetVisible by remember {
        derivedStateOf { shouldShow || expandProgress.value > 0.004f }
    }
    val scrimClickInteraction = remember { MutableInteractionSource() }
    val sheetClickInteraction = remember { MutableInteractionSource() }

    BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
        val rootW = constraints.maxWidth.toFloat().coerceAtLeast(1f)
        val rootH = constraints.maxHeight.toFloat().coerceAtLeast(1f)
        val fallbackL = rootW * 0.04f
        val fallbackR = rootW * 0.96f
        val fallbackB = (rootH - with(density) { 104.dp.toPx() }).coerceAtLeast(96f)
        val fallbackT = (fallbackB - with(density) { 68.dp.toPx() }).coerceAtLeast(0f)
        val hasMiniBounds = (miniRight - miniLeft) > 48f && (miniBottom - miniTop) > 24f
        val anchorL = if (hasMiniBounds) miniLeft.coerceIn(0f, rootW - 48f) else fallbackL
        val anchorT = if (hasMiniBounds) miniTop.coerceIn(0f, rootH - 28f) else fallbackT
        val anchorR = if (hasMiniBounds) miniRight.coerceIn(anchorL + 48f, rootW) else fallbackR
        val anchorB = if (hasMiniBounds) miniBottom.coerceIn(anchorT + 28f, rootH) else fallbackB
        val miniCornerPx = with(density) { 24.dp.toPx() }
        val sheetCornerPx = with(density) { 28.dp.toPx() }

        val track = playbackState.currentTrack ?: retainedTrack
        val context = LocalContext.current
        val isTvMode = remember(context) {
            (context.getSystemService(Context.UI_MODE_SERVICE) as? UiModeManager)?.currentModeType ==
                Configuration.UI_MODE_TYPE_TELEVISION
        }
        val prevQueueTrack = remember(track?.id, playbackState.queue, playbackState.currentQueueIndex) {
            val q = playbackState.queue
            val idx = playbackState.currentQueueIndex
            when {
                q.size <= 1 || idx < 0 -> null
                idx - 1 >= 0 -> q[idx - 1]
                else -> q.lastOrNull()
            }?.takeIf { it.id != track?.id }
        }
        val nextQueueTrack = remember(track?.id, playbackState.queue, playbackState.currentQueueIndex) {
            val q = playbackState.queue
            val idx = playbackState.currentQueueIndex
            when {
                q.size <= 1 || idx < 0 -> null
                idx + 1 < q.size -> q[idx + 1]
                else -> q.firstOrNull()
            }?.takeIf { it.id != track?.id }
        }
        LaunchedEffect(track?.id, prevQueueTrack?.id, nextQueueTrack?.id) {
            val loader = context.imageLoader
            listOfNotNull(prevQueueTrack?.artworkUrl, nextQueueTrack?.artworkUrl)
                .filter { it.isNotBlank() }
                .forEach { url ->
                    loader.enqueue(
                        ImageRequest.Builder(context)
                            .data(url)
                            .size(720)
                            .build()
                    )
                }
        }
        val isTabletOrLarger = LocalConfiguration.current.smallestScreenWidthDp >= 600 || isTvMode
        val isWideLandscape = isTabletOrLarger && maxWidth >= 740.dp && maxWidth > maxHeight
        if (isSheetVisible && track != null) {
            var showLyrics by remember(track.id, initialShowLyrics) { mutableStateOf(initialShowLyrics) }
            var showLyricsEditor by remember(track.id) { mutableStateOf(false) }
            val coroutineScope = rememberCoroutineScope()
            var isDraggingSheet by remember { mutableStateOf(false) }
            val sheetDragY = remember { mutableFloatStateOf(0f) }
            LaunchedEffect(visible) {
                if (visible) {
                    isDraggingSheet = false
                    sheetDragY.floatValue = 0f
                    snapBackDragY.snapTo(0f)
                }
            }
            LaunchedEffect(rootH) {
                snapshotFlow {
                    val p = expandProgress.value.coerceIn(0f, 1f)
                    val drag = if (isDraggingSheet) sheetDragY.floatValue else snapBackDragY.value
                    val dragFrac = (drag / (rootH * 0.45f)).coerceIn(0f, 1f)
                    (p * (1f - dragFrac * 0.72f)).coerceIn(0f, 1f)
                }.collect { m ->
                    onExpandProgressChanged(m)
                }
            }
            DisposableEffect(Unit) {
                onDispose { onExpandProgressChanged(0f) }
            }
            DisposableEffect(hostView, settings.keepScreenOnInPlayer, shouldShow) {
                if (shouldShow && settings.keepScreenOnInPlayer) {
                    hostView.keepScreenOn = true
                }
                onDispose {
                    hostView.keepScreenOn = false
                }
            }

            val palette = rememberArtworkPalette(
                artworkResName = track.artworkResName,
                artworkUrl = track.artworkUrl,
                enabled = settings.adaptivePaletteEnabled,
                fallbackAccent = MaterialTheme.colorScheme.primary,
                fallbackTopTint = MaterialTheme.colorScheme.primaryContainer,
                fallbackBottomTint = MaterialTheme.colorScheme.background
            )
            val dynamicAccent by animateColorAsState(
                targetValue = if (settings.adaptivePaletteEnabled) palette.vibrantAccent else MaterialTheme.colorScheme.primary,
                animationSpec = tween(260),
                label = "playerDynamicAccent"
            )
            val dynamicSurfaceTint by animateColorAsState(
                targetValue = if (settings.adaptivePaletteEnabled) palette.surfaceTopTint else MaterialTheme.colorScheme.primaryContainer,
                animationSpec = tween(260),
                label = "playerDynamicSurface"
            )
            val onDynamicAccent = remember(dynamicAccent) {
                if (dynamicAccent.luminance() > 0.48f) Color(0xFF101318) else Color.White
            }

            val coverCornerDp = if (settings.smoothCornersEnabled) 28.dp else 14.dp
            val isVinylMode = settings.playerArtworkStyle == "vinyl"
            val artworkShape: androidx.compose.ui.graphics.Shape = remember(settings.playerArtworkStyle, coverCornerDp) {
                when (settings.playerArtworkStyle) {
                    "vinyl", "circle" -> CircleShape
                    "squircle" -> com.example.ui.theme.PolygonShape(com.example.ui.theme.ExpressivePolygons.Squircle)
                    else -> RoundedCornerShape(coverCornerDp)
                }
            }
            val vinylAngle = remember { Animatable(0f) }
            LaunchedEffect(isVinylMode, playbackState.isPlaying, settings.animationsLevel) {
                if (isVinylMode && playbackState.isPlaying && settings.animationsLevel != "minimal") {
                    while (true) {
                        val start = vinylAngle.value % 360f
                        vinylAngle.snapTo(start)
                        vinylAngle.animateTo(
                            targetValue = start + 360f,
                            animationSpec = tween(durationMillis = 12000, easing = LinearEasing)
                        )
                    }
                }
            }
            var coverSkipDirection by remember { mutableIntStateOf(1) }

            val playPulseProgress = remember { Animatable(1f) }
            var lastPlayStateForPulse by remember(track.id) { mutableStateOf(playbackState.isPlaying) }
            LaunchedEffect(playbackState.isPlaying, settings.playPauseWaveEnabled) {
                if (playbackState.isPlaying != lastPlayStateForPulse) {
                    lastPlayStateForPulse = playbackState.isPlaying
                    if (settings.playPauseWaveEnabled && settings.animationsLevel != "minimal") {
                        playPulseProgress.snapTo(0f)
                        playPulseProgress.animateTo(
                            targetValue = 1f,
                            animationSpec = tween(durationMillis = 760, easing = VolnaMotion.FastDecelEase)
                        )
                    } else {
                        playPulseProgress.snapTo(1f)
                    }
                }
            }

            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .drawBehind {
                        val p = expandProgress.value.coerceIn(0f, 1f)
                        val currentDrag = if (isDraggingSheet) sheetDragY.floatValue else snapBackDragY.value
                        val dragFrac = (currentDrag / (size.height * 0.45f)).coerceIn(0f, 1f)
                        val m = (p * (1f - dragFrac * 0.72f)).coerceIn(0f, 1f)
                        val scrimAlpha = (0.52f * m).coerceIn(0f, 0.52f)
                        if (scrimAlpha > 0.002f) {
                            drawRect(Color.Black.copy(alpha = scrimAlpha))
                        }
                    }
                    .then(
                        if (settings.tapBackgroundDismissesPlayer && shouldShow) {
                            Modifier.clickable(
                                interactionSource = scrimClickInteraction,
                                indication = null,
                                onClick = actions.onCollapse
                            )
                        } else Modifier
                    )
            ) {
                Surface(
                    shape = RectangleShape,
                    modifier = Modifier
                        .fillMaxSize()
                        .graphicsLayer {
                            val p = expandProgress.value.coerceIn(0f, 1f)
                            val drag = if (isDraggingSheet) sheetDragY.floatValue else snapBackDragY.value
                            val dragFrac = (drag / (rootH * 0.52f)).coerceIn(0f, 1f)
                            val m = (p * (1f - dragFrac * 0.78f)).coerceIn(0f, 1f)
                            if (m < 0.999f || drag > 0.5f) {
                                val dragTopShift = drag * 0.22f * m
                                val curL = (anchorL * (1f - m)).coerceIn(0f, rootW - 48f)
                                val curT = (anchorT * (1f - m) + dragTopShift).coerceIn(0f, rootH - 28f)
                                val curR = (anchorR + (rootW - anchorR) * m).coerceIn(curL + 48f, rootW)
                                val curB = (anchorB + (rootH - anchorB) * m).coerceIn(curT + 28f, rootH)
                                val corner = miniCornerPx * (1f - m)
                                shape = MorphBoundsClipShape(curL, curT, curR, curB, corner)
                                clip = true
                            } else {
                                shape = RectangleShape
                                clip = false
                            }
                            alpha = (m / 0.12f).coerceIn(0f, 1f)
                        }
                        .clickable(
                            interactionSource = sheetClickInteraction,
                            indication = null,
                            onClick = {}
                        )
                        .pointerInput(track.id, rootH, showLyrics) {
                            if (showLyrics) return@pointerInput
                            detectVerticalDragGestures(
                                onDragStart = {
                                    sheetDragY.floatValue = 0f
                                    isDraggingSheet = true
                                },
                                onDragEnd = {
                                    val dragNow = sheetDragY.floatValue
                                    isDraggingSheet = false
                                    sheetDragY.floatValue = 0f
                                    if (dragNow > 105f) {
                                        if (hapticsEnabled) haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                        coroutineScope.launch {
                                            snapBackDragY.snapTo(dragNow)
                                            actions.onCollapse()
                                        }
                                    } else {
                                        coroutineScope.launch {
                                            snapBackDragY.snapTo(dragNow)
                                            snapBackDragY.animateTo(
                                                0f,
                                                spring(dampingRatio = 0.80f, stiffness = 360f)
                                            )
                                        }
                                    }
                                },
                                onDragCancel = {
                                    val dragNow = sheetDragY.floatValue
                                    isDraggingSheet = false
                                    sheetDragY.floatValue = 0f
                                    coroutineScope.launch {
                                        snapBackDragY.snapTo(dragNow)
                                        snapBackDragY.animateTo(0f)
                                    }
                                },
                                onVerticalDrag = { _, dragAmount ->
                                    val cur = sheetDragY.floatValue
                                    if (cur > 0f || dragAmount > 0f) {
                                        sheetDragY.floatValue = (cur + dragAmount).coerceIn(0f, rootH)
                                    }
                                }
                            )
                        },
                    color = MaterialTheme.colorScheme.background,
                    contentColor = MaterialTheme.colorScheme.onBackground
                ) {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .graphicsLayer {
                            val p = expandProgress.value.coerceIn(0f, 1f)
                            val drag = if (isDraggingSheet) sheetDragY.floatValue else snapBackDragY.value
                            val dragFrac = (drag / (rootH * 0.52f)).coerceIn(0f, 1f)
                            val m = (p * (1f - dragFrac * 0.78f)).coerceIn(0f, 1f)
                            val dragTopShift = drag * 0.22f * m
                            val curL = anchorL * (1f - m)
                            val curT = (anchorT * (1f - m) + dragTopShift).coerceIn(0f, rootH - 28f)
                            val curR = (anchorR + (rootW - anchorR) * m).coerceAtLeast(curL + 48f)
                            val curB = (anchorB + (rootH - anchorB) * m).coerceIn(curT + 28f, rootH)
                            val curCx = (curL + curR) * 0.5f
                            val curCy = (curT + curB) * 0.5f
                            val contentScale = 0.82f + 0.18f * m
                            scaleX = contentScale
                            scaleY = contentScale
                            translationX = (curCx - rootW * 0.5f) * (1f - m) * 0.48f
                            translationY = (curCy - rootH * 0.5f) * (1f - m) * 0.48f
                            if (settings.motionBlurEnabled && settings.animationsLevel != "minimal" && android.os.Build.VERSION.SDK_INT >= android.os.Build.VERSION_CODES.S) {
                                val flightEnvelope = (4f * m * (1f - m)).coerceIn(0f, 1f)
                                val r = flightEnvelope * 9.5.dp.toPx()
                                renderEffect = if (r > 0.35f) {
                                    android.graphics.RenderEffect
                                        .createBlurEffect(r * 0.35f, r, android.graphics.Shader.TileMode.CLAMP)
                                        .asComposeRenderEffect()
                                } else {
                                    null
                                }
                            } else {
                                renderEffect = null
                            }
                        }
                ) {
                    BlurredArtworkBackdrop(
                        artworkResName = track.artworkResName,
                        artworkUrl = track.artworkUrl,
                        blurEnabled = settings.blurEnabled && settings.frostedPlayerBackdrop,
                        blurRadiusDp = settings.blurRadiusDp,
                        surfaceTopTint = dynamicSurfaceTint,
                        accentTint = dynamicAccent,
                        frostedMode = settings.frostedPlayerBackdrop,
                        modifier = Modifier.fillMaxSize()
                    )

                    if (settings.playPauseWaveEnabled) {
                        Canvas(modifier = Modifier.fillMaxSize()) {
                            val pulseP = playPulseProgress.value
                            if (pulseP > 0.005f && pulseP < 0.995f) {
                                val fade = (1f - pulseP) * (1f - pulseP * 0.25f)
                                val origin = Offset(size.width * 0.5f, size.height * 0.34f)
                                val baseR = size.minDimension * 0.22f
                                val maxR = size.maxDimension * 0.72f
                                val radius = baseR + (maxR - baseR) * pulseP
                                drawCircle(
                                    brush = Brush.radialGradient(
                                        colors = listOf(
                                            Color.Transparent,
                                            dynamicAccent.copy(alpha = fade * 0.22f),
                                            dynamicSurfaceTint.copy(alpha = fade * 0.14f),
                                            Color.Transparent
                                        ),
                                        center = origin,
                                        radius = radius.coerceAtLeast(16f)
                                    ),
                                    radius = radius,
                                    center = origin
                                )
                                // Crisp expanding ripple ring
                                drawCircle(
                                    color = dynamicAccent.copy(alpha = fade * 0.42f),
                                    radius = radius * 0.92f,
                                    center = origin,
                                    style = Stroke(width = (3.5f * (1f - pulseP * 0.55f)).dp.toPx())
                                )
                            }
                        }
                    }

                    val isPortraitFullBleed = !isWideLandscape && !isTvMode && settings.fullBleedPlayerArtwork
                    val playerContainerModifier = if (isWideLandscape || isTvMode) {
                        Modifier
                            .align(Alignment.Center)
                            .fillMaxSize()
                            .windowInsetsPadding(WindowInsets.safeDrawing)
                            .padding(
                                horizontal = if (isTvMode) 44.dp else 36.dp,
                                vertical = if (isTvMode) 22.dp else 14.dp
                            )
                    } else if (isPortraitFullBleed) {
                        Modifier
                            .align(Alignment.Center)
                            .fillMaxSize()
                    } else {
                        Modifier
                            .align(Alignment.Center)
                            .widthIn(max = 580.dp)
                            .fillMaxSize()
                            .windowInsetsPadding(WindowInsets.safeDrawing)
                            .padding(horizontal = 20.dp, vertical = 10.dp)
                    }
                    val lyricsSwapBlurPx by rememberTransitionMotionBlurPx(
                        triggerKey = showLyrics,
                        enabled = settings.motionBlurEnabled,
                        animationsLevel = settings.animationsLevel,
                        peakDp = 6.0.dp,
                        durationMs = 230
                    )
                    AnimatedContent(
                        targetState = showLyrics,
                        transitionSpec = {
                            if (settings.animationsLevel == "minimal") {
                                fadeIn(tween(90)) togetherWith fadeOut(tween(80))
                            } else {
                                (fadeIn(tween(165)) + scaleIn(initialScale = 0.96f)) togetherWith
                                    (fadeOut(tween(130)) + scaleOut(targetScale = 0.96f))
                            }
                        },
                        label = "fullPlayerOrSyncedLyrics",
                        modifier = Modifier
                            .fillMaxSize()
                            .volnaMotionBlur(lyricsSwapBlurPx)
                    ) { lyricsMode ->
                        if (lyricsMode) {
                            SyncedLyricsView(
                                playbackState = playbackState,
                                accentColor = palette.vibrantAccent,
                                animationsLevel = settings.animationsLevel,
                                defaultImmersive = settings.immersiveLyricsMode,
                                progressFlow = progressFlow,
                                fontScale = settings.lyricsFontSizeScale,
                                centerAligned = settings.lyricsCentered,
                                visualizerEnabled = settings.playerVisualizerEnabled,
                                visualizerStyle = settings.playerVisualizerStyle,
                                audioMeter = audioMeter,
                                audioMeterFlow = audioMeterFlow,
                                isSearchingOnline = isSearchingOnlineLyrics,
                                onFindOnlineLyrics = { manual ->
                                    actions.onFindLyricsOnline(track, manual)
                                },
                                onTogglePlayPause = actions.onTogglePlayPause,
                                onSkipPrevious = actions.onSkipPrevious,
                                onSkipNext = actions.onSkipNext,
                                onSeekTo = actions.onSeekTo,
                                onEditLyrics = { showLyricsEditor = true },
                                onClose = { showLyrics = false },
                                modifier = Modifier.fillMaxSize()
                            )
                        } else {
                            Box(modifier = playerContainerModifier) {
                            var seekStickSignal by remember { mutableIntStateOf(0) }
                            var suppressNextCoverAnim by remember { mutableStateOf(false) }

                            val secondaryPillContainer = if (settings.adaptivePaletteEnabled) {
                                lerp(MaterialTheme.colorScheme.secondaryContainer, dynamicSurfaceTint, 0.55f)
                            } else {
                                MaterialTheme.colorScheme.secondaryContainer
                            }
                            val secondaryPillContent = if (settings.adaptivePaletteEnabled) {
                                if (secondaryPillContainer.luminance() > 0.45f) Color(0xFF141820) else Color(0xFFF3F6FA)
                            } else {
                                MaterialTheme.colorScheme.onSecondaryContainer
                            }
                            val playPillContainer = if (settings.adaptivePaletteEnabled) {
                                dynamicAccent
                            } else {
                                MaterialTheme.colorScheme.primaryContainer
                            }
                            val playPillContent = if (settings.adaptivePaletteEnabled) {
                                onDynamicAccent
                            } else {
                                MaterialTheme.colorScheme.onPrimaryContainer
                            }
                            val playWeight by animateFloatAsState(
                                targetValue = if (playbackState.isPlaying) 1.46f else 1.26f,
                                animationSpec = VolnaMotion.MorphShapeSpring,
                                label = "playerPlayWeight"
                            )
                            val transportGap by animateDpAsState(
                                targetValue = if (playbackState.isPlaying) 8.dp else 12.dp,
                                animationSpec = VolnaMotion.ButtonCornerSpring,
                                label = "playerTransportGap"
                            )
                            val playCorner by animateDpAsState(
                                targetValue = if (playbackState.isPlaying) 20.dp else 32.dp,
                                animationSpec = VolnaMotion.ButtonCornerSpring,
                                label = "playPillCorner"
                            )
                            val transportHeight = if (playbackState.drivingModeEnabled) 78.dp else 64.dp

                            if (isWideLandscape) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(if (isTvMode) 40.dp else 28.dp),
                                    modifier = Modifier.fillMaxSize()
                                ) {
                                    Column(
                                        horizontalAlignment = Alignment.CenterHorizontally,
                                        verticalArrangement = Arrangement.Center,
                                        modifier = Modifier
                                            .weight(0.45f)
                                            .fillMaxHeight()
                                    ) {
                                        BoxWithConstraints(
                                            contentAlignment = Alignment.Center,
                                            modifier = Modifier
                                                .weight(1f)
                                                .fillMaxWidth()
                                        ) {
                                            val wideLimit = minOf(maxWidth, maxHeight).coerceAtLeast(260.dp)
                                            val stillCoverDp = (wideLimit * 0.88f).coerceIn(280.dp, 460.dp)
                                            PlayerArtworkSwipeCarousel(
                                                track = track,
                                                prevTrack = prevQueueTrack,
                                                nextTrack = nextQueueTrack,
                                                coverSizeDp = stillCoverDp,
                                                artworkShape = artworkShape,
                                                isVinylMode = isVinylMode,
                                                vinylAngleDeg = vinylAngle.value,
                                                isPlaying = playbackState.isPlaying,
                                                animationsLevel = settings.animationsLevel,
                                                swipeEnabled = settings.swipeCoverToSkipEnabled,
                                                skipDirection = coverSkipDirection,
                                                suppressNextAnim = suppressNextCoverAnim,
                                                onConsumeSuppressAnim = { suppressNextCoverAnim = false },
                                                playPulseProgress = if (settings.playPauseWaveEnabled) playPulseProgress.value else 1f,
                                                dynamicAccent = dynamicAccent,
                                                dynamicSurfaceTint = dynamicSurfaceTint,
                                                onDoubleTap = {
                                                    if (hapticsEnabled) haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                                    actions.onTogglePlayPause()
                                                },
                                                onSwipeNext = {
                                                    if (hapticsEnabled) haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                                    coverSkipDirection = 1
                                                    seekStickSignal++
                                                    suppressNextCoverAnim = true
                                                    actions.onSkipNext()
                                                },
                                                onSwipePrev = {
                                                    if (hapticsEnabled) haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                                    coverSkipDirection = -1
                                                    seekStickSignal++
                                                    suppressNextCoverAnim = true
                                                    actions.onSkipPrevious()
                                                }
                                            )
                                        }
                                        if (bluetoothInfo.isConnected) {
                                            Spacer(modifier = Modifier.height(10.dp))
                                            BluetoothBatteryChip(
                                                btInfo = bluetoothInfo,
                                                onClick = actions.onBluetoothChipClick
                                            )
                                        }
                                    }

                                    Column(
                                        verticalArrangement = Arrangement.SpaceBetween,
                                        modifier = Modifier
                                            .weight(0.55f)
                                            .fillMaxHeight()
                                            .padding(vertical = 8.dp)
                                    ) {
                                        Row(
                                            verticalAlignment = Alignment.CenterVertically,
                                            horizontalArrangement = Arrangement.SpaceBetween,
                                            modifier = Modifier.fillMaxWidth()
                                        ) {
                                            PlayerTopCircleButton(
                                                icon = Icons.Filled.KeyboardArrowDown,
                                                contentDescription = strings.collapsePlayerCd,
                                                onClick = actions.onCollapse,
                                                modifier = Modifier.testTag("player_collapse_button")
                                            )
                                            Row(
                                                horizontalArrangement = Arrangement.spacedBy(5.dp),
                                                verticalAlignment = Alignment.CenterVertically
                                            ) {
                                                SourceStatusIcon(track = track, tint = dynamicAccent, modifier = Modifier.size(14.dp))
                                                Text(
                                                    text = if (playbackState.drivingModeEnabled) strings.drivingModeBadge else strings.nowPlayingHeader,
                                                    style = MaterialTheme.typography.titleSmall,
                                                    fontWeight = FontWeight.SemiBold,
                                                    color = MaterialTheme.colorScheme.onBackground
                                                )
                                            }
                                            Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                                PlayerTopCircleButton(
                                                    icon = Icons.Filled.GraphicEq,
                                                    contentDescription = strings.toolEqualizer,
                                                    onClick = actions.onOpenEqualizer
                                                )
                                                PlayerTopCircleButton(
                                                    icon = Icons.AutoMirrored.Filled.QueueMusic,
                                                    contentDescription = strings.queueTitle,
                                                    onClick = actions.onOpenQueue,
                                                    modifier = Modifier.testTag("player_queue_button")
                                                )
                                            }
                                        }

                                        Column(verticalArrangement = Arrangement.spacedBy(18.dp)) {
                                            Row(
                                                verticalAlignment = Alignment.CenterVertically,
                                                modifier = Modifier.fillMaxWidth()
                                            ) {
                                                Column(modifier = Modifier.weight(1f)) {
                                                    Text(
                                                        text = track.title,
                                                        style = MaterialTheme.typography.headlineMedium.copy(
                                                            fontFamily = com.example.ui.theme.PlayerHeroTitleFontFamily,
                                                            fontWeight = FontWeight.SemiBold,
                                                            letterSpacing = (-0.4).sp
                                                        ),
                                                        color = MaterialTheme.colorScheme.onBackground,
                                                        maxLines = 1,
                                                        overflow = TextOverflow.Ellipsis
                                                    )
                                                    Spacer(modifier = Modifier.height(4.dp))
                                                    Row(
                                                        verticalAlignment = Alignment.CenterVertically,
                                                        modifier = Modifier
                                                            .clip(RoundedCornerShape(10.dp))
                                                            .clickable { actions.onOpenArtist(track.artist) }
                                                            .padding(vertical = 2.dp, horizontal = 2.dp)
                                                            .testTag("player_artist_link")
                                                    ) {
                                                        Text(
                                                            text = "${track.artist} • ${track.album}",
                                                            style = MaterialTheme.typography.bodyLarge,
                                                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                                                            maxLines = 1,
                                                            overflow = TextOverflow.Ellipsis,
                                                            modifier = Modifier.weight(1f, fill = false)
                                                        )
                                                        Icon(
                                                            imageVector = Icons.AutoMirrored.Filled.KeyboardArrowRight,
                                                            contentDescription = null,
                                                            tint = MaterialTheme.colorScheme.onSurfaceVariant,
                                                            modifier = Modifier.size(18.dp)
                                                        )
                                                    }
                                                }
                                                Spacer(modifier = Modifier.width(8.dp))
                                                Box(
                                                    contentAlignment = Alignment.Center,
                                                    modifier = Modifier
                                                        .size(48.dp)
                                                        .clip(CircleShape)
                                                        .background(
                                                            if (track.isLiked) MaterialTheme.colorScheme.tertiaryContainer.copy(alpha = 0.65f)
                                                            else MaterialTheme.colorScheme.surfaceContainerHigh
                                                        )
                                                ) {
                                                    SparklingLikeButton(
                                                        isLiked = track.isLiked,
                                                        onClick = { actions.onToggleLike(track) },
                                                        inactiveTint = MaterialTheme.colorScheme.onSurface,
                                                        iconSize = 22.dp,
                                                        modifier = Modifier.testTag("player_like_button")
                                                    )
                                                }
                                                Spacer(modifier = Modifier.width(6.dp))
                                                PlayerTopCircleButton(
                                                    icon = Icons.Filled.MoreVert,
                                                    contentDescription = strings.trackActionsCd,
                                                    onClick = { actions.onOpenTrackActions(track) },
                                                    modifier = Modifier.testTag("player_more_button")
                                                )
                                            }

                                            PlayerSeekAndTimingSection(
                                                progressFlow = progressFlow,
                                                fallbackDurationMs = playbackState.durationMs,
                                                isPlaying = playbackState.isPlaying,
                                                animationsLevel = settings.animationsLevel,
                                                abLoopStartMs = playbackState.abLoopStartMs,
                                                abLoopEndMs = playbackState.abLoopEndMs,
                                                showPlayerFileInfo = settings.showPlayerFileInfo,
                                                formatLabel = track.formatLabel,
                                                accentColor = dynamicAccent,
                                                secondaryColor = MaterialTheme.colorScheme.tertiary,
                                                visualizerEnabled = settings.playerVisualizerEnabled,
                                                visualizerStyle = settings.playerVisualizerStyle,
                                                wavySeekbarEnabled = settings.wavySeekbarEnabled,
                                                seekbarGlowEnabled = settings.seekbarGlowEnabled,
                                                audioMeter = audioMeter,
                                                audioMeterFlow = audioMeterFlow,
                                                stickMorphSignal = seekStickSignal,
                                                onSeekTo = actions.onSeekTo
                                            )

                                            Row(
                                                verticalAlignment = Alignment.CenterVertically,
                                                horizontalArrangement = Arrangement.spacedBy(transportGap),
                                                modifier = Modifier.fillMaxWidth()
                                            ) {
                                                PixelTransportPill(
                                                    icon = Icons.Filled.SkipPrevious,
                                                    contentDescription = strings.prevTrackCd,
                                                    containerColor = secondaryPillContainer,
                                                    contentColor = secondaryPillContent,
                                                    cornerDp = if (playbackState.isPlaying) 30f else 32f,
                                                    height = transportHeight,
                                                    onClick = {
                                                        coverSkipDirection = -1
                                                        seekStickSignal++
                                                        actions.onSkipPrevious()
                                                    },
                                                    modifier = Modifier
                                                        .weight(1f)
                                                        .testTag("player_prev_button")
                                                )
                                                val playInteraction = remember { MutableInteractionSource() }
                                                Surface(
                                                    onClick = actions.onTogglePlayPause,
                                                    interactionSource = playInteraction,
                                                    shape = RoundedCornerShape(playCorner),
                                                    color = playPillContainer,
                                                    contentColor = playPillContent,
                                                    modifier = Modifier
                                                        .weight(playWeight)
                                                        .height(transportHeight)
                                                        .expressivePressBounce(playInteraction, pressedScale = 1.06f)
                                                        .minimumInteractiveComponentSize()
                                                        .testTag("player_play_pause_button")
                                                ) {
                                                    Box(contentAlignment = Alignment.Center) {
                                                        PlayPauseMorphIcon(
                                                            isPlaying = playbackState.isPlaying,
                                                            tint = playPillContent,
                                                            size = if (playbackState.drivingModeEnabled) 38.dp else 34.dp,
                                                            contentDescription = if (playbackState.isPlaying) strings.pauseCd else strings.playCd
                                                        )
                                                    }
                                                }
                                                PixelTransportPill(
                                                    icon = Icons.Filled.SkipNext,
                                                    contentDescription = strings.nextTrackCd,
                                                    containerColor = secondaryPillContainer,
                                                    contentColor = secondaryPillContent,
                                                    cornerDp = if (playbackState.isPlaying) 30f else 32f,
                                                    height = transportHeight,
                                                    onClick = {
                                                        coverSkipDirection = 1
                                                        seekStickSignal++
                                                        actions.onSkipNext()
                                                    },
                                                    modifier = Modifier
                                                        .weight(1f)
                                                        .testTag("player_next_button")
                                                )
                                            }
                                        }

                                        val timerSec = playbackState.sleepTimerRemainingSec
                                        Surface(
                                            shape = RoundedCornerShape(28.dp),
                                            color = lerp(
                                                MaterialTheme.colorScheme.surfaceContainerHigh,
                                                dynamicSurfaceTint,
                                                if (settings.adaptivePaletteEnabled) 0.16f else 0f
                                            ),
                                            border = BorderStroke(
                                                0.8.dp,
                                                MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.24f)
                                            ),
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .height(54.dp)
                                        ) {
                                            Row(
                                                verticalAlignment = Alignment.CenterVertically,
                                                modifier = Modifier.fillMaxSize()
                                            ) {
                                                DockToggleButton(
                                                    icon = Icons.Filled.Shuffle,
                                                    contentDescription = strings.shuffleCd,
                                                    checked = playbackState.shuffleEnabled,
                                                    activeTint = dynamicAccent,
                                                    onClick = actions.onToggleShuffle,
                                                    modifier = Modifier.weight(1f).testTag("player_shuffle_button")
                                                )
                                                VerticalDivider(thickness = 1.dp, color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.24f), modifier = Modifier.padding(vertical = 13.dp))
                                                DockToggleButton(
                                                    icon = Icons.Filled.Lyrics,
                                                    contentDescription = strings.toolLyrics,
                                                    checked = showLyrics,
                                                    activeTint = dynamicAccent,
                                                    onClick = { showLyrics = true },
                                                    modifier = Modifier.weight(1f).testTag("player_lyrics_button")
                                                )
                                                VerticalDivider(thickness = 1.dp, color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.24f), modifier = Modifier.padding(vertical = 13.dp))
                                                DockToggleButton(
                                                    icon = if (playbackState.repeatMode == VolnaRepeatMode.ONE) Icons.Filled.RepeatOne else Icons.Filled.Repeat,
                                                    contentDescription = strings.repeatCd,
                                                    checked = playbackState.repeatMode != VolnaRepeatMode.OFF,
                                                    activeTint = dynamicAccent,
                                                    onClick = actions.onCycleRepeat,
                                                    modifier = Modifier.weight(1f).testTag("player_repeat_button")
                                                )
                                                VerticalDivider(thickness = 1.dp, color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.24f), modifier = Modifier.padding(vertical = 13.dp))
                                                DockToggleButton(
                                                    icon = Icons.Filled.Bedtime,
                                                    contentDescription = strings.toolTimer,
                                                    checked = timerSec != null,
                                                    activeTint = dynamicAccent,
                                                    onClick = actions.onOpenSleepTimer,
                                                    modifier = Modifier.weight(1f).testTag("player_timer_button")
                                                )
                                                VerticalDivider(thickness = 1.dp, color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.24f), modifier = Modifier.padding(vertical = 13.dp))
                                                val speedInteraction = remember { MutableInteractionSource() }
                                                val speedActive = playbackState.playbackSpeed != 1.0f
                                                Box(
                                                    contentAlignment = Alignment.Center,
                                                    modifier = Modifier
                                                        .weight(1f)
                                                        .fillMaxHeight()
                                                        .expressivePressBounce(speedInteraction, pressedScale = 1.06f)
                                                        .clickable(
                                                            interactionSource = speedInteraction,
                                                            indication = androidx.compose.material3.ripple(bounded = false),
                                                            onClick = actions.onCycleSpeed
                                                        )
                                                        .testTag("player_speed_button")
                                                ) {
                                                    Text(
                                                        text = "${playbackState.playbackSpeed}x",
                                                        style = MaterialTheme.typography.labelLarge,
                                                        fontWeight = if (speedActive) FontWeight.Bold else FontWeight.SemiBold,
                                                        color = if (speedActive) dynamicAccent else MaterialTheme.colorScheme.onSurfaceVariant
                                                    )
                                                }
                                            }
                                        }
                                    }
                                }
                            } else {
                            BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
                            val portraitMaxW = maxWidth
                            val portraitMaxH = maxHeight
                            Column(
                                horizontalAlignment = Alignment.CenterHorizontally,
                                modifier = Modifier.fillMaxSize()
                            ) {
                                if (isPortraitFullBleed) {
                                    var showTopChrome by remember { mutableStateOf(true) }
                                    var topChromeTapTick by remember { mutableIntStateOf(0) }
                                    LaunchedEffect(shouldShow, showLyrics) {
                                        if (shouldShow || showLyrics) {
                                            showTopChrome = true
                                        }
                                    }

                                    // Framed high-clarity upper artwork: full composition visible with gentle side feathering
                                    Box(modifier = Modifier.fillMaxSize()) {
                                        val artBgHeight = minOf(portraitMaxW * 1.04f, portraitMaxH * 0.54f)
                                        val artTopOffset = (portraitMaxH * 0.045f).coerceAtLeast(24.dp)
                                        val scrimBottom = if (settings.adaptivePaletteEnabled) {
                                            lerp(Color(0xFF0B0E12), palette.surfaceBottomTint, 0.30f)
                                        } else {
                                            Color(0xFF0B0E12)
                                        }
                                        Box(
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .padding(top = artTopOffset)
                                                .height(artBgHeight)
                                                .align(Alignment.TopCenter)
                                        ) {
                                            PlayerArtworkSwipeCarousel(
                                                track = track,
                                                prevTrack = prevQueueTrack,
                                                nextTrack = nextQueueTrack,
                                                coverSizeDp = artBgHeight,
                                                artworkShape = RectangleShape,
                                                isVinylMode = false,
                                                vinylAngleDeg = 0f,
                                                isPlaying = playbackState.isPlaying,
                                                animationsLevel = settings.animationsLevel,
                                                swipeEnabled = settings.swipeCoverToSkipEnabled,
                                                skipDirection = coverSkipDirection,
                                                suppressNextAnim = suppressNextCoverAnim,
                                                onConsumeSuppressAnim = { suppressNextCoverAnim = false },
                                                playPulseProgress = if (settings.playPauseWaveEnabled) playPulseProgress.value else 1f,
                                                dynamicAccent = dynamicAccent,
                                                dynamicSurfaceTint = dynamicSurfaceTint,
                                                isFullBleed = true,
                                                fullBleedWidthDp = portraitMaxW,
                                                fullBleedHeightDp = artBgHeight,
                                                onSingleTap = {
                                                    showTopChrome = !showTopChrome
                                                    if (showTopChrome) topChromeTapTick++
                                                },
                                                onDoubleTap = {
                                                    if (hapticsEnabled) haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                                    actions.onTogglePlayPause()
                                                },
                                                onSwipeNext = {
                                                    if (hapticsEnabled) haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                                    coverSkipDirection = 1
                                                    seekStickSignal++
                                                    suppressNextCoverAnim = true
                                                    actions.onSkipNext()
                                                },
                                                onSwipePrev = {
                                                    if (hapticsEnabled) haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                                    coverSkipDirection = -1
                                                    seekStickSignal++
                                                    suppressNextCoverAnim = true
                                                    actions.onSkipPrevious()
                                                }
                                            )
                                            // Subtle left/right edge feather so artwork blends cleanly on slightly wider/narrower screens
                                            Box(
                                                modifier = Modifier
                                                    .fillMaxSize()
                                                    .background(
                                                        Brush.horizontalGradient(
                                                            0.0f to scrimBottom.copy(alpha = 0.44f),
                                                            0.07f to Color.Transparent,
                                                            0.93f to Color.Transparent,
                                                            1.0f to scrimBottom.copy(alpha = 0.44f)
                                                        )
                                                    )
                                            )
                                        }

                                        // Seamless gradient blend above top inset and below artwork into controls
                                        Box(
                                            modifier = Modifier
                                                .fillMaxSize()
                                                .background(
                                                    Brush.verticalGradient(
                                                        0.0f to Color.Black.copy(alpha = 0.42f),
                                                        0.12f to Color.Transparent,
                                                        0.44f to Color.Transparent,
                                                        0.56f to scrimBottom.copy(alpha = 0.72f),
                                                        0.66f to scrimBottom,
                                                        1.0f to Color(0xFF090C10)
                                                    )
                                                )
                                        )

                                        // Floating top chrome: smoothly fades out while playing, tap screen to bring back
                                        androidx.compose.animation.AnimatedVisibility(
                                            visible = showTopChrome,
                                            enter = fadeIn(tween(240)) + slideInVertically(tween(260, easing = VolnaMotion.FastDecelEase)) { -it / 2 },
                                            exit = fadeOut(tween(340)) + slideOutVertically(tween(320, easing = VolnaMotion.FastDecelEase)) { -it / 2 },
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .align(Alignment.TopCenter)
                                        ) {
                                            Box(
                                                modifier = Modifier
                                                    .fillMaxWidth()
                                                    .statusBarsPadding()
                                                    .padding(horizontal = 18.dp, vertical = 12.dp)
                                            ) {
                                                TranslucentPlayerCircleButton(
                                                    icon = Icons.Filled.KeyboardArrowDown,
                                                    contentDescription = strings.collapsePlayerCd,
                                                    onClick = actions.onCollapse,
                                                    modifier = Modifier
                                                        .align(Alignment.CenterStart)
                                                        .testTag("player_collapse_button")
                                                )

                                                Column(
                                                    horizontalAlignment = Alignment.CenterHorizontally,
                                                    modifier = Modifier
                                                        .align(Alignment.Center)
                                                        .padding(horizontal = 64.dp)
                                                ) {
                                                    Text(
                                                        text = (if (playbackState.drivingModeEnabled) strings.drivingModeBadge else strings.nowPlayingHeader).uppercase(),
                                                        style = MaterialTheme.typography.labelSmall.copy(
                                                            fontWeight = FontWeight.SemiBold,
                                                            letterSpacing = androidx.compose.ui.unit.TextUnit(1.2f, androidx.compose.ui.unit.TextUnitType.Sp)
                                                        ),
                                                        color = Color.White.copy(alpha = 0.82f),
                                                        maxLines = 1,
                                                        overflow = TextOverflow.Ellipsis
                                                    )
                                                    Text(
                                                        text = track.album.ifBlank { strings.appName },
                                                        style = MaterialTheme.typography.labelMedium,
                                                        fontWeight = FontWeight.Medium,
                                                        color = Color.White,
                                                        maxLines = 1,
                                                        overflow = TextOverflow.Ellipsis
                                                    )
                                                }

                                                TranslucentPlayerCircleButton(
                                                    icon = Icons.Filled.MoreVert,
                                                    contentDescription = strings.trackActionsCd,
                                                    onClick = { actions.onOpenTrackActions(track) },
                                                    modifier = Modifier
                                                        .align(Alignment.CenterEnd)
                                                        .testTag("player_more_button")
                                                )
                                            }
                                        }

                                        // Bottom-anchored player controls over seamless gradient
                                        Column(
                                            horizontalAlignment = Alignment.CenterHorizontally,
                                            modifier = Modifier
                                                .widthIn(max = 640.dp)
                                                .fillMaxWidth()
                                                .align(Alignment.BottomCenter)
                                                .navigationBarsPadding()
                                                .padding(horizontal = 24.dp, vertical = 14.dp)
                                        ) {
                                            Row(
                                                verticalAlignment = Alignment.CenterVertically,
                                                modifier = Modifier.fillMaxWidth()
                                            ) {
                                                AnimatedContent(
                                                    targetState = track,
                                                    contentKey = { it.id },
                                                    transitionSpec = {
                                                        (slideInVertically(tween(220, easing = VolnaMotion.FastDecelEase)) { it / 4 } + fadeIn(tween(180))) togetherWith
                                                            (slideOutVertically(tween(140)) { -it / 4 } + fadeOut(tween(100)))
                                                    },
                                                    label = "fullBleedMeta",
                                                    modifier = Modifier.weight(1f)
                                                ) { activeTrack ->
                                                    Column(modifier = Modifier.fillMaxWidth()) {
                                                        Text(
                                                            text = activeTrack.title,
                                                            style = MaterialTheme.typography.displaySmall.copy(
                                                                fontFamily = com.example.ui.theme.PlayerHeroTitleFontFamily,
                                                                fontSize = 27.sp,
                                                                lineHeight = 32.sp,
                                                                fontWeight = FontWeight.SemiBold,
                                                                letterSpacing = (-0.5).sp
                                                            ),
                                                            color = Color.White,
                                                            maxLines = 1,
                                                            overflow = TextOverflow.Ellipsis
                                                        )
                                                        Spacer(modifier = Modifier.height(3.dp))
                                                        Text(
                                                            text = activeTrack.artist,
                                                            style = MaterialTheme.typography.titleMedium,
                                                            color = Color.White.copy(alpha = 0.72f),
                                                            maxLines = 1,
                                                            overflow = TextOverflow.Ellipsis,
                                                            modifier = Modifier
                                                                .clip(RoundedCornerShape(6.dp))
                                                                .clickable { actions.onOpenArtist(activeTrack.artist) }
                                                                .testTag("player_artist_link")
                                                        )
                                                    }
                                                }
                                                Spacer(modifier = Modifier.width(8.dp))
                                                Box(
                                                    contentAlignment = Alignment.Center,
                                                    modifier = Modifier
                                                        .size(44.dp)
                                                        .clip(CircleShape)
                                                        .background(
                                                            if (track.isLiked) Color.White.copy(alpha = 0.22f)
                                                            else Color.White.copy(alpha = 0.12f)
                                                        )
                                                        .border(0.8.dp, Color.White.copy(alpha = 0.18f), CircleShape)
                                                ) {
                                                    SparklingLikeButton(
                                                        isLiked = track.isLiked,
                                                        onClick = { actions.onToggleLike(track) },
                                                        inactiveTint = Color.White,
                                                        iconSize = 20.dp,
                                                        modifier = Modifier.testTag("player_like_button")
                                                    )
                                                }
                                            }

                                            Spacer(modifier = Modifier.height(20.dp))

                                            val waveAccentColor = if (settings.adaptivePaletteEnabled) {
                                                lerp(Color.White, dynamicAccent, 0.56f)
                                            } else {
                                                MaterialTheme.colorScheme.primary
                                            }
                                            PlayerSeekAndTimingSection(
                                                progressFlow = progressFlow,
                                                fallbackDurationMs = playbackState.durationMs,
                                                isPlaying = playbackState.isPlaying,
                                                animationsLevel = settings.animationsLevel,
                                                abLoopStartMs = playbackState.abLoopStartMs,
                                                abLoopEndMs = playbackState.abLoopEndMs,
                                                showPlayerFileInfo = settings.showPlayerFileInfo,
                                                formatLabel = track.formatLabel,
                                                accentColor = waveAccentColor,
                                                secondaryColor = lerp(MaterialTheme.colorScheme.tertiary, dynamicAccent, 0.45f),
                                                visualizerEnabled = settings.playerVisualizerEnabled && settings.wavySeekbarEnabled,
                                                visualizerStyle = settings.playerVisualizerStyle,
                                                wavySeekbarEnabled = settings.wavySeekbarEnabled,
                                                seekbarGlowEnabled = settings.seekbarGlowEnabled,
                                                audioMeter = audioMeter,
                                                audioMeterFlow = audioMeterFlow,
                                                stickMorphSignal = seekStickSignal,
                                                isLastWaveFullBleed = true,
                                                onCodecBadgeClick = { actions.onOpenTrackActions(track) },
                                                onSeekTo = actions.onSeekTo
                                            )

                                            Spacer(modifier = Modifier.height(18.dp))

                                            // Morphing Transport Row: morphing Prev, wide morphing Play/Pause pill, morphing Next
                                            val lwHeight = if (playbackState.drivingModeEnabled) 72.dp else 62.dp
                                            val lwPlayBg = if (settings.adaptivePaletteEnabled) {
                                                lerp(Color.White, dynamicAccent, 0.22f)
                                            } else {
                                                Color.White
                                            }
                                            val lwPlayFg = if (lwPlayBg.luminance() > 0.45f) Color(0xFF0E1318) else Color.White
                                            val lwPlayInteraction = remember { MutableInteractionSource() }
                                            val lwPlayPressed by lwPlayInteraction.collectIsPressedAsState()
                                            val lwPlayCorner by animateDpAsState(
                                                targetValue = when {
                                                    lwPlayPressed -> 18.dp
                                                    playbackState.isPlaying -> 22.dp
                                                    else -> lwHeight / 2
                                                },
                                                animationSpec = VolnaMotion.ButtonCornerSpring,
                                                label = "lwPlayMorphCorner"
                                            )
                                            Row(
                                                verticalAlignment = Alignment.CenterVertically,
                                                horizontalArrangement = Arrangement.spacedBy(12.dp),
                                                modifier = Modifier.fillMaxWidth()
                                            ) {
                                                TranslucentPlayerCircleButton(
                                                    icon = Icons.Filled.SkipPrevious,
                                                    contentDescription = strings.prevTrackCd,
                                                    onClick = {
                                                        coverSkipDirection = -1
                                                        seekStickSignal++
                                                        actions.onSkipPrevious()
                                                    },
                                                    size = lwHeight,
                                                    containerColor = Color.White.copy(alpha = 0.14f),
                                                    modifier = Modifier.testTag("player_prev_button")
                                                )

                                                Surface(
                                                    onClick = actions.onTogglePlayPause,
                                                    interactionSource = lwPlayInteraction,
                                                    shape = RoundedCornerShape(lwPlayCorner),
                                                    color = lwPlayBg,
                                                    contentColor = lwPlayFg,
                                                    modifier = Modifier
                                                        .weight(1f)
                                                        .height(lwHeight)
                                                        .expressivePressBounce(lwPlayInteraction, pressedScale = 1.03f)
                                                        .testTag("player_play_pause_button")
                                                ) {
                                                    Row(
                                                        verticalAlignment = Alignment.CenterVertically,
                                                        horizontalArrangement = Arrangement.Center,
                                                        modifier = Modifier.fillMaxSize()
                                                    ) {
                                                        PlayPauseMorphIcon(
                                                            isPlaying = playbackState.isPlaying,
                                                            tint = lwPlayFg,
                                                            size = 24.dp,
                                                            contentDescription = if (playbackState.isPlaying) strings.pauseCd else strings.playCd
                                                        )
                                                        Spacer(modifier = Modifier.width(8.dp))
                                                        AnimatedContent(
                                                            targetState = playbackState.isPlaying,
                                                            transitionSpec = {
                                                                (fadeIn(tween(170)) + slideInVertically { if (targetState) it / 2 else -it / 2 }) togetherWith
                                                                    (fadeOut(tween(110)) + slideOutVertically { if (targetState) -it / 2 else it / 2 })
                                                            },
                                                            label = "lwPlayPauseLabel"
                                                        ) { playing ->
                                                            Text(
                                                                text = if (playing) {
                                                                    if (strings.isEnglish) "Pause" else "Пауза"
                                                                } else {
                                                                    if (strings.isEnglish) "Play" else "Играть"
                                                                },
                                                                style = MaterialTheme.typography.titleMedium,
                                                                fontWeight = FontWeight.SemiBold,
                                                                color = lwPlayFg
                                                            )
                                                        }
                                                    }
                                                }

                                                TranslucentPlayerCircleButton(
                                                    icon = Icons.Filled.SkipNext,
                                                    contentDescription = strings.nextTrackCd,
                                                    onClick = {
                                                        coverSkipDirection = 1
                                                        seekStickSignal++
                                                        actions.onSkipNext()
                                                    },
                                                    size = lwHeight,
                                                    containerColor = Color.White.copy(alpha = 0.14f),
                                                    modifier = Modifier.testTag("player_next_button")
                                                )
                                            }

                                            Spacer(modifier = Modifier.height(16.dp))

                                            // Bottom controls kept functionally identical per user instruction
                                            val timerSec = playbackState.sleepTimerRemainingSec
                                            Surface(
                                                shape = CircleShape,
                                                color = Color.White.copy(alpha = 0.10f),
                                                border = BorderStroke(0.6.dp, Color.White.copy(alpha = 0.14f)),
                                                modifier = Modifier
                                                    .fillMaxWidth()
                                                    .height(54.dp)
                                            ) {
                                                Row(
                                                    verticalAlignment = Alignment.CenterVertically,
                                                    modifier = Modifier.fillMaxSize()
                                                ) {
                                                    DockToggleButton(
                                                        icon = Icons.Filled.Shuffle,
                                                        contentDescription = strings.shuffleCd,
                                                        checked = playbackState.shuffleEnabled,
                                                        activeTint = Color.White,
                                                        inactiveTint = Color.White.copy(alpha = 0.65f),
                                                        onClick = actions.onToggleShuffle,
                                                        modifier = Modifier.weight(1f).testTag("player_shuffle_button")
                                                    )
                                                    VerticalDivider(thickness = 0.8.dp, color = Color.White.copy(alpha = 0.14f), modifier = Modifier.padding(vertical = 14.dp))
                                                    DockToggleButton(
                                                        icon = Icons.Filled.Lyrics,
                                                        contentDescription = strings.toolLyrics,
                                                        checked = showLyrics,
                                                        activeTint = Color.White,
                                                        inactiveTint = Color.White.copy(alpha = 0.65f),
                                                        onClick = { showLyrics = true },
                                                        modifier = Modifier.weight(1f).testTag("player_lyrics_button")
                                                    )
                                                    VerticalDivider(thickness = 0.8.dp, color = Color.White.copy(alpha = 0.14f), modifier = Modifier.padding(vertical = 14.dp))
                                                    DockToggleButton(
                                                        icon = if (playbackState.repeatMode == VolnaRepeatMode.ONE) Icons.Filled.RepeatOne else Icons.Filled.Repeat,
                                                        contentDescription = strings.repeatCd,
                                                        checked = playbackState.repeatMode != VolnaRepeatMode.OFF,
                                                        activeTint = Color.White,
                                                        inactiveTint = Color.White.copy(alpha = 0.65f),
                                                        onClick = actions.onCycleRepeat,
                                                        modifier = Modifier.weight(1f).testTag("player_repeat_button")
                                                    )
                                                    VerticalDivider(thickness = 0.8.dp, color = Color.White.copy(alpha = 0.14f), modifier = Modifier.padding(vertical = 14.dp))
                                                    DockToggleButton(
                                                        icon = Icons.Filled.Bedtime,
                                                        contentDescription = strings.toolTimer,
                                                        checked = timerSec != null,
                                                        activeTint = Color.White,
                                                        inactiveTint = Color.White.copy(alpha = 0.65f),
                                                        onClick = actions.onOpenSleepTimer,
                                                        modifier = Modifier.weight(1f).testTag("player_timer_button")
                                                    )
                                                    VerticalDivider(thickness = 0.8.dp, color = Color.White.copy(alpha = 0.14f), modifier = Modifier.padding(vertical = 14.dp))
                                                    val speedInteraction = remember { MutableInteractionSource() }
                                                    val speedActive = playbackState.playbackSpeed != 1.0f
                                                    Box(
                                                        contentAlignment = Alignment.Center,
                                                        modifier = Modifier
                                                            .weight(1f)
                                                            .fillMaxHeight()
                                                            .expressivePressBounce(speedInteraction, pressedScale = 1.04f)
                                                            .clickable(
                                                                interactionSource = speedInteraction,
                                                                indication = androidx.compose.material3.ripple(bounded = false),
                                                                onClick = actions.onCycleSpeed
                                                            )
                                                            .testTag("player_speed_button")
                                                    ) {
                                                        Text(
                                                            text = "${playbackState.playbackSpeed}x",
                                                            style = MaterialTheme.typography.labelLarge,
                                                            fontWeight = if (speedActive) FontWeight.Bold else FontWeight.SemiBold,
                                                            color = if (speedActive) Color.White else Color.White.copy(alpha = 0.70f)
                                                        )
                                                    }
                                                }
                                            }
                                        }
                                    }
                                } else {
                                    // Top Drag Handle + Pixel Player Header Bar
                                    Column(
                                        horizontalAlignment = Alignment.CenterHorizontally,
                                        modifier = Modifier.fillMaxWidth()
                                    ) {
                                        Box(
                                            modifier = Modifier
                                                .width(42.dp)
                                                .height(4.dp)
                                                .clip(CircleShape)
                                                .background(MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.45f))
                                        )
                                        Spacer(modifier = Modifier.height(8.dp))
                                        Box(modifier = Modifier.fillMaxWidth()) {
                                            PlayerTopCircleButton(
                                                icon = Icons.Filled.KeyboardArrowDown,
                                                contentDescription = strings.collapsePlayerCd,
                                                onClick = actions.onCollapse,
                                                modifier = Modifier
                                                    .align(Alignment.CenterStart)
                                                    .testTag("player_collapse_button")
                                            )

                                            Row(
                                                horizontalArrangement = Arrangement.spacedBy(6.dp),
                                                verticalAlignment = Alignment.CenterVertically,
                                                modifier = Modifier
                                                    .align(Alignment.Center)
                                                    .padding(horizontal = 92.dp)
                                            ) {
                                                if (settings.showLiveNowPlayingBadge) {
                                                    com.example.ui.components.LiveAnimatedWaveBadge(
                                                        isAnimated = playbackState.isPlaying && settings.animationsLevel != "minimal",
                                                        badgeSize = 20.dp,
                                                        containerColor = dynamicAccent.copy(alpha = 0.20f),
                                                        waveColor = dynamicAccent,
                                                        secondaryWaveColor = dynamicAccent.copy(alpha = 0.65f)
                                                    )
                                                }
                                                SourceStatusIcon(
                                                    track = track,
                                                    tint = dynamicAccent,
                                                    modifier = Modifier.size(14.dp)
                                                )
                                                Text(
                                                    text = if (playbackState.drivingModeEnabled) strings.drivingModeBadge else strings.nowPlayingHeader,
                                                    style = MaterialTheme.typography.titleSmall,
                                                    fontWeight = FontWeight.SemiBold,
                                                    color = MaterialTheme.colorScheme.onBackground,
                                                    maxLines = 1,
                                                    overflow = TextOverflow.Ellipsis
                                                )
                                            }

                                            Row(
                                                horizontalArrangement = Arrangement.spacedBy(6.dp),
                                                modifier = Modifier.align(Alignment.CenterEnd)
                                            ) {
                                                PlayerTopCircleButton(
                                                    icon = Icons.Filled.GraphicEq,
                                                    contentDescription = strings.toolEqualizer,
                                                    onClick = actions.onOpenEqualizer
                                                )
                                                PlayerTopCircleButton(
                                                    icon = Icons.AutoMirrored.Filled.QueueMusic,
                                                    contentDescription = strings.queueTitle,
                                                    onClick = actions.onOpenQueue,
                                                    modifier = Modifier.testTag("player_queue_button")
                                                )
                                            }
                                        }

                                        if (bluetoothInfo.isConnected) {
                                            Spacer(modifier = Modifier.height(6.dp))
                                            BluetoothBatteryChip(
                                                btInfo = bluetoothInfo,
                                                onClick = actions.onBluetoothChipClick
                                            )
                                        }
                                    }

                                    BoxWithConstraints(
                                        contentAlignment = Alignment.Center,
                                        modifier = Modifier
                                            .weight(1f)
                                            .fillMaxWidth()
                                            .padding(vertical = 8.dp)
                                    ) {
                                        val fitLimit = minOf(maxWidth, maxHeight).coerceAtLeast(210.dp)
                                        val requestedCoverDp = if (playbackState.drivingModeEnabled) {
                                            settings.playerCoverSizeDp.coerceIn(220f, 340f).dp
                                        } else {
                                            settings.playerCoverSizeDp.coerceIn(220f, 380f).dp
                                        }
                                        val stillCoverDp = minOf(requestedCoverDp, fitLimit)
                                        PlayerArtworkSwipeCarousel(
                                            track = track,
                                            prevTrack = prevQueueTrack,
                                            nextTrack = nextQueueTrack,
                                            coverSizeDp = stillCoverDp,
                                            artworkShape = artworkShape,
                                            isVinylMode = isVinylMode,
                                            vinylAngleDeg = vinylAngle.value,
                                            isPlaying = playbackState.isPlaying,
                                            animationsLevel = settings.animationsLevel,
                                            swipeEnabled = settings.swipeCoverToSkipEnabled,
                                            skipDirection = coverSkipDirection,
                                            suppressNextAnim = suppressNextCoverAnim,
                                            onConsumeSuppressAnim = { suppressNextCoverAnim = false },
                                            playPulseProgress = if (settings.playPauseWaveEnabled) playPulseProgress.value else 1f,
                                            dynamicAccent = dynamicAccent,
                                            dynamicSurfaceTint = dynamicSurfaceTint,
                                            onDoubleTap = {
                                                if (hapticsEnabled) haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                                actions.onTogglePlayPause()
                                            },
                                            onSwipeNext = {
                                                if (hapticsEnabled) haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                                coverSkipDirection = 1
                                                seekStickSignal++
                                                suppressNextCoverAnim = true
                                                actions.onSkipNext()
                                            },
                                            onSwipePrev = {
                                                if (hapticsEnabled) haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                                coverSkipDirection = -1
                                                seekStickSignal++
                                                suppressNextCoverAnim = true
                                                actions.onSkipPrevious()
                                            }
                                        )
                                    }
                                }

                                if (!isPortraitFullBleed) {
                                Column(
                                    horizontalAlignment = Alignment.CenterHorizontally,
                                    verticalArrangement = Arrangement.Top,
                                    modifier = Modifier.fillMaxWidth()
                                ) {


                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    AnimatedContent(
                                        targetState = track,
                                        contentKey = { it.id },
                                        transitionSpec = {
                                            if (settings.animationsLevel == "minimal") {
                                                fadeIn(tween(85)) togetherWith fadeOut(tween(75))
                                            } else {
                                                (slideInVertically(tween(150, easing = VolnaMotion.FastDecelEase)) { it / 3 } + fadeIn(tween(130))) togetherWith
                                                    (slideOutVertically(tween(115, easing = VolnaMotion.FastDecelEase)) { -it / 3 } + fadeOut(tween(100)))
                                            }
                                        },
                                        label = "playerTrackMeta",
                                        modifier = Modifier.weight(1f)
                                    ) { activeTrack ->
                                        Column(modifier = Modifier.fillMaxWidth()) {
                                            Text(
                                                text = activeTrack.title,
                                                style = (if (playbackState.drivingModeEnabled) {
                                                    MaterialTheme.typography.headlineMedium
                                                } else {
                                                    MaterialTheme.typography.headlineSmall
                                                }).copy(
                                                    fontFamily = com.example.ui.theme.PlayerHeroTitleFontFamily,
                                                    fontWeight = FontWeight.SemiBold,
                                                    letterSpacing = (-0.4).sp
                                                ),
                                                color = MaterialTheme.colorScheme.onBackground,
                                                maxLines = 1,
                                                overflow = TextOverflow.Ellipsis
                                            )
                                            Spacer(modifier = Modifier.height(2.dp))
                                            Row(
                                                verticalAlignment = Alignment.CenterVertically,
                                                modifier = Modifier
                                                    .clip(RoundedCornerShape(8.dp))
                                                    .clickable { actions.onOpenArtist(activeTrack.artist) }
                                                    .padding(vertical = 2.dp)
                                                    .testTag("player_artist_link")
                                            ) {
                                                Text(
                                                    text = "${activeTrack.artist} • ${activeTrack.album}",
                                                    style = if (playbackState.drivingModeEnabled) {
                                                        MaterialTheme.typography.titleMedium
                                                    } else {
                                                        MaterialTheme.typography.bodyMedium
                                                    },
                                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                                    maxLines = 1,
                                                    overflow = TextOverflow.Ellipsis,
                                                    modifier = Modifier.weight(1f, fill = false)
                                                )
                                                Icon(
                                                    imageVector = Icons.AutoMirrored.Filled.KeyboardArrowRight,
                                                    contentDescription = null,
                                                    tint = MaterialTheme.colorScheme.onSurfaceVariant,
                                                    modifier = Modifier.size(16.dp)
                                                )
                                            }
                                        }
                                    }
                                    Spacer(modifier = Modifier.width(8.dp))
                                    Box(
                                        contentAlignment = Alignment.Center,
                                        modifier = Modifier
                                            .size(44.dp)
                                            .clip(CircleShape)
                                            .background(
                                                if (track.isLiked) MaterialTheme.colorScheme.tertiaryContainer.copy(alpha = 0.65f)
                                                else MaterialTheme.colorScheme.surfaceContainerHigh
                                            )
                                    ) {
                                        SparklingLikeButton(
                                            isLiked = track.isLiked,
                                            onClick = { actions.onToggleLike(track) },
                                            inactiveTint = MaterialTheme.colorScheme.onSurface,
                                            iconSize = 21.dp,
                                            modifier = Modifier.testTag("player_like_button")
                                        )
                                    }
                                    Spacer(modifier = Modifier.width(4.dp))
                                    PlayerTopCircleButton(
                                        icon = Icons.Filled.MoreVert,
                                        contentDescription = strings.trackActionsCd,
                                        onClick = { actions.onOpenTrackActions(track) },
                                        modifier = Modifier.testTag("player_more_button")
                                    )
                                }

                                Spacer(modifier = Modifier.height(18.dp))

                                PlayerSeekAndTimingSection(
                                    progressFlow = progressFlow,
                                    fallbackDurationMs = playbackState.durationMs,
                                    isPlaying = playbackState.isPlaying,
                                    animationsLevel = settings.animationsLevel,
                                    abLoopStartMs = playbackState.abLoopStartMs,
                                    abLoopEndMs = playbackState.abLoopEndMs,
                                    showPlayerFileInfo = settings.showPlayerFileInfo,
                                    formatLabel = track.formatLabel,
                                    accentColor = dynamicAccent,
                                    secondaryColor = MaterialTheme.colorScheme.tertiary,
                                    visualizerEnabled = settings.playerVisualizerEnabled,
                                    visualizerStyle = settings.playerVisualizerStyle,
                                    wavySeekbarEnabled = settings.wavySeekbarEnabled,
                                    seekbarGlowEnabled = settings.seekbarGlowEnabled,
                                    audioMeter = audioMeter,
                                    audioMeterFlow = audioMeterFlow,
                                    stickMorphSignal = seekStickSignal,
                                    onSeekTo = actions.onSeekTo
                                )

                                Spacer(modifier = Modifier.height(24.dp))
                                val playPillContainer = if (settings.adaptivePaletteEnabled) {
                                    dynamicAccent
                                } else {
                                    MaterialTheme.colorScheme.primaryContainer
                                }
                                val playPillContent = if (settings.adaptivePaletteEnabled) {
                                    onDynamicAccent
                                } else {
                                    MaterialTheme.colorScheme.onPrimaryContainer
                                }
                                val playWeight by animateFloatAsState(
                                    targetValue = if (playbackState.isPlaying) 1.46f else 1.26f,
                                    animationSpec = spring(dampingRatio = 0.62f, stiffness = Spring.StiffnessMedium),
                                    label = "playerPlayWeight"
                                )
                                val transportGap by animateDpAsState(
                                    targetValue = if (playbackState.isPlaying) 7.dp else 11.dp,
                                    animationSpec = spring(dampingRatio = 0.65f, stiffness = Spring.StiffnessMedium),
                                    label = "playerTransportGap"
                                )
                                val playCorner by animateDpAsState(
                                    targetValue = if (playbackState.isPlaying) 20.dp else 32.dp,
                                    animationSpec = spring(dampingRatio = 0.65f, stiffness = Spring.StiffnessMedium),
                                    label = "playPillCorner"
                                )
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(transportGap),
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    PixelTransportPill(
                                        icon = Icons.Filled.SkipPrevious,
                                        contentDescription = strings.prevTrackCd,
                                        containerColor = secondaryPillContainer,
                                        contentColor = secondaryPillContent,
                                        cornerDp = if (playbackState.isPlaying) 30f else 32f,
                                        height = transportHeight,
                                        onClick = {
                                            coverSkipDirection = -1
                                            seekStickSignal++
                                            actions.onSkipPrevious()
                                        },
                                        modifier = Modifier
                                            .weight(1f)
                                            .testTag("player_prev_button")
                                    )

                                    val playInteraction = remember { MutableInteractionSource() }
                                    Surface(
                                        onClick = actions.onTogglePlayPause,
                                        interactionSource = playInteraction,
                                        shape = RoundedCornerShape(playCorner),
                                        color = playPillContainer,
                                        contentColor = playPillContent,
                                        modifier = Modifier
                                            .weight(playWeight)
                                            .height(transportHeight)
                                            .expressivePressBounce(playInteraction, pressedScale = 1.06f)
                                            .minimumInteractiveComponentSize()
                                            .testTag("player_play_pause_button")
                                    ) {
                                        Box(contentAlignment = Alignment.Center) {
                                            PlayPauseMorphIcon(
                                                isPlaying = playbackState.isPlaying,
                                                tint = playPillContent,
                                                size = if (playbackState.drivingModeEnabled) 38.dp else 34.dp,
                                                contentDescription = if (playbackState.isPlaying) strings.pauseCd else strings.playCd
                                            )
                                        }
                                    }

                                    PixelTransportPill(
                                        icon = Icons.Filled.SkipNext,
                                        contentDescription = strings.nextTrackCd,
                                        containerColor = secondaryPillContainer,
                                        contentColor = secondaryPillContent,
                                        cornerDp = if (playbackState.isPlaying) 30f else 32f,
                                        height = transportHeight,
                                        onClick = {
                                            coverSkipDirection = 1
                                            seekStickSignal++
                                            actions.onSkipNext()
                                        },
                                        modifier = Modifier
                                            .weight(1f)
                                            .testTag("player_next_button")
                                    )
                                }

                                Spacer(modifier = Modifier.height(14.dp))

                                val timerSec = playbackState.sleepTimerRemainingSec
                                Surface(
                                    shape = RoundedCornerShape(28.dp),
                                    color = lerp(
                                        MaterialTheme.colorScheme.surfaceContainerHigh,
                                        dynamicSurfaceTint,
                                        if (settings.adaptivePaletteEnabled) 0.16f else 0f
                                    ),
                                    border = BorderStroke(
                                        0.8.dp,
                                        MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.24f)
                                    ),
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .height(54.dp)
                                ) {
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        modifier = Modifier.fillMaxSize()
                                    ) {
                                        DockToggleButton(
                                            icon = Icons.Filled.Shuffle,
                                            contentDescription = strings.shuffleCd,
                                            checked = playbackState.shuffleEnabled,
                                            activeTint = dynamicAccent,
                                            onClick = actions.onToggleShuffle,
                                            modifier = Modifier
                                                .weight(1f)
                                                .testTag("player_shuffle_button")
                                        )
                                        VerticalDivider(
                                            thickness = 1.dp,
                                            color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.24f),
                                            modifier = Modifier.padding(vertical = 13.dp)
                                        )
                                        DockToggleButton(
                                            icon = Icons.Filled.Lyrics,
                                            contentDescription = strings.toolLyrics,
                                            checked = showLyrics,
                                            activeTint = dynamicAccent,
                                            onClick = { showLyrics = true },
                                            modifier = Modifier
                                                .weight(1f)
                                                .testTag("player_lyrics_button")
                                        )
                                        VerticalDivider(
                                            thickness = 1.dp,
                                            color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.24f),
                                            modifier = Modifier.padding(vertical = 13.dp)
                                        )
                                        DockToggleButton(
                                            icon = if (playbackState.repeatMode == VolnaRepeatMode.ONE) Icons.Filled.RepeatOne else Icons.Filled.Repeat,
                                            contentDescription = strings.repeatCd,
                                            checked = playbackState.repeatMode != VolnaRepeatMode.OFF,
                                            activeTint = dynamicAccent,
                                            onClick = actions.onCycleRepeat,
                                            modifier = Modifier
                                                .weight(1f)
                                                .testTag("player_repeat_button")
                                        )
                                        VerticalDivider(
                                            thickness = 1.dp,
                                            color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.24f),
                                            modifier = Modifier.padding(vertical = 13.dp)
                                        )
                                        DockToggleButton(
                                            icon = Icons.Filled.Bedtime,
                                            contentDescription = strings.toolTimer,
                                            checked = timerSec != null,
                                            activeTint = dynamicAccent,
                                            onClick = actions.onOpenSleepTimer,
                                            modifier = Modifier
                                                .weight(1f)
                                                .testTag("player_timer_button")
                                        )
                                        VerticalDivider(
                                            thickness = 1.dp,
                                            color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.24f),
                                            modifier = Modifier.padding(vertical = 13.dp)
                                        )
                                        val speedInteraction = remember { MutableInteractionSource() }
                                        val speedActive = playbackState.playbackSpeed != 1.0f
                                        Box(
                                            contentAlignment = Alignment.Center,
                                            modifier = Modifier
                                                .weight(1f)
                                                .fillMaxHeight()
                                                .expressivePressBounce(speedInteraction, pressedScale = 1.06f)
                                                .clickable(
                                                    interactionSource = speedInteraction,
                                                    indication = androidx.compose.material3.ripple(bounded = false),
                                                    onClick = actions.onCycleSpeed
                                                )
                                                .testTag("player_speed_button")
                                        ) {
                                            Text(
                                                text = "${playbackState.playbackSpeed}x",
                                                style = MaterialTheme.typography.labelLarge,
                                                fontWeight = if (speedActive) FontWeight.Bold else FontWeight.SemiBold,
                                                color = if (speedActive) dynamicAccent
                                                else MaterialTheme.colorScheme.onSurfaceVariant
                                            )
                                        }
                                    }
                                }
                                Spacer(modifier = Modifier.height(6.dp))
                                }
                                }
                            }
                            }
                            }
                        }
                        }
                    }
                }
            }
        }

        if (showLyricsEditor) {
            LyricsEditorDialog(
                initialText = track.lyrics.orEmpty(),
                onDismiss = { showLyricsEditor = false },
                onSave = { updated ->
                    actions.onSaveLyrics(track.id, updated)
                    showLyricsEditor = false
                }
            )
        }
        }
    }
}

/**
 * Spotify-style docked landscape split-screen Now Playing pane for tablets.
 */
@Composable
fun SplitScreenPlayerPane(
    playbackState: PlaybackUiState,
    settings: VolnaSettingsState,
    bluetoothInfo: BluetoothAudioDeviceInfo,
    actions: PlayerOverlayActions,
    onExpandFullscreen: (openLyrics: Boolean) -> Unit,
    onHideSplitPane: () -> Unit,
    modifier: Modifier = Modifier,
    audioMeter: AudioMeterSnapshot = AudioMeterSnapshot(),
    audioMeterFlow: StateFlow<AudioMeterSnapshot>? = null,
    progressFlow: StateFlow<PlaybackProgress> = remember {
        MutableStateFlow(PlaybackProgress(playbackState.positionMs, playbackState.durationMs))
    }
) {
    val strings = rememberAppStrings()
    val track = playbackState.currentTrack ?: return
    val palette = rememberArtworkPalette(
        artworkResName = track.artworkResName,
        artworkUrl = track.artworkUrl,
        enabled = settings.adaptivePaletteEnabled,
        fallbackAccent = MaterialTheme.colorScheme.primary,
        fallbackTopTint = MaterialTheme.colorScheme.primaryContainer,
        fallbackBottomTint = MaterialTheme.colorScheme.surfaceContainerLow
    )
    val artCorner = if (settings.smoothCornersEnabled) 22.dp else 12.dp

    val isVinylMode = settings.playerArtworkStyle == "vinyl"
    val artShape: androidx.compose.ui.graphics.Shape = remember(settings.playerArtworkStyle, artCorner) {
        when (settings.playerArtworkStyle) {
            "vinyl", "circle" -> CircleShape
            "squircle" -> com.example.ui.theme.PolygonShape(ExpressivePolygons.Squircle)
            else -> RoundedCornerShape(artCorner)
        }
    }
    val splitVinylAngle = remember { Animatable(0f) }
    LaunchedEffect(isVinylMode, playbackState.isPlaying, settings.animationsLevel) {
        if (isVinylMode && playbackState.isPlaying && settings.animationsLevel != "minimal") {
            while (true) {
                val start = splitVinylAngle.value % 360f
                splitVinylAngle.snapTo(start)
                splitVinylAngle.animateTo(
                    targetValue = start + 360f,
                    animationSpec = tween(durationMillis = 12000, easing = LinearEasing)
                )
            }
        }
    }

    val splitAccent by animateColorAsState(
        targetValue = if (settings.adaptivePaletteEnabled) palette.vibrantAccent else MaterialTheme.colorScheme.primary,
        animationSpec = tween(320),
        label = "splitDynamicAccent"
    )
    val onSplitAccent = remember(splitAccent) {
        if (splitAccent.luminance() > 0.48f) Color(0xFF101318) else Color.White
    }
    var splitSkipDir by remember { mutableIntStateOf(1) }
    val splitPulseProgress = remember { Animatable(1f) }
    var splitLastPlaying by remember(track.id) { mutableStateOf(playbackState.isPlaying) }
    LaunchedEffect(playbackState.isPlaying) {
        if (playbackState.isPlaying != splitLastPlaying) {
            splitLastPlaying = playbackState.isPlaying
            if (settings.animationsLevel != "minimal") {
                splitPulseProgress.snapTo(0f)
                splitPulseProgress.animateTo(1f, tween(680, easing = FastOutSlowInEasing))
            }
        }
    }

    Surface(
        shape = RoundedCornerShape(28.dp),
        color = MaterialTheme.colorScheme.surfaceContainerLow,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.25f)),
        tonalElevation = 2.dp,
        modifier = modifier
            .fillMaxHeight()
            .testTag("split_screen_player_pane")
    ) {
        Box(modifier = Modifier.fillMaxSize()) {
            BlurredArtworkBackdrop(
                artworkResName = track.artworkResName,
                artworkUrl = track.artworkUrl,
                blurEnabled = settings.blurEnabled && settings.frostedPlayerBackdrop,
                blurRadiusDp = settings.blurRadiusDp,
                surfaceTopTint = palette.surfaceTopTint,
                accentTint = splitAccent,
                frostedMode = settings.frostedPlayerBackdrop,
                modifier = Modifier.fillMaxSize()
            )
            Canvas(modifier = Modifier.fillMaxSize()) {
                val p = splitPulseProgress.value
                if (p > 0.005f && p < 0.995f) {
                    val fade = 1f - p
                    val r = size.maxDimension * (0.14f + 0.62f * p)
                    val o = Offset(size.width * 0.5f, size.height * 0.36f)
                    drawCircle(
                        brush = Brush.radialGradient(
                            colors = listOf(
                                Color.Transparent,
                                splitAccent.copy(alpha = fade * 0.16f),
                                Color.Transparent
                            ),
                            center = o,
                            radius = r.coerceAtLeast(10f)
                        ),
                        radius = r,
                        center = o
                    )
                }
            }
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                modifier = Modifier
                    .fillMaxSize()
                    .verticalScroll(rememberScrollState())
                    .padding(16.dp)
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    PlayerTopCircleButton(
                        icon = Icons.Filled.Fullscreen,
                        contentDescription = strings.splitPlayerExpandCd,
                        onClick = { onExpandFullscreen(false) },
                        modifier = Modifier.testTag("split_player_expand")
                    )
                    if (bluetoothInfo.isConnected) {
                        BluetoothBatteryChip(
                            btInfo = bluetoothInfo,
                            compact = true,
                            onClick = actions.onBluetoothChipClick
                        )
                    } else {
                        Text(
                            text = strings.nowPlayingHeader,
                            style = MaterialTheme.typography.labelLarge,
                            fontWeight = FontWeight.SemiBold,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                    PlayerTopCircleButton(
                        icon = Icons.AutoMirrored.Filled.KeyboardArrowRight,
                        contentDescription = strings.splitPlayerDockCd,
                        onClick = onHideSplitPane,
                        modifier = Modifier.testTag("split_player_hide")
                    )
                }

                Spacer(modifier = Modifier.height(14.dp))

                val splitArtGlow by animateFloatAsState(
                    targetValue = if (playbackState.isPlaying) 1f else 0.25f,
                    animationSpec = tween(320),
                    label = "splitArtGlow"
                )
                BoxWithConstraints(
                    contentAlignment = Alignment.Center,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    val dynamicCoverSize = (maxWidth - 28.dp).coerceIn(200.dp, 296.dp)
                    AnimatedContent(
                        targetState = track,
                        contentKey = { it.id },
                        transitionSpec = {
                            if (settings.animationsLevel == "minimal") {
                                fadeIn(tween(140)) togetherWith fadeOut(tween(120))
                            } else {
                                val dir = if (splitSkipDir >= 0) 1 else -1
                                (slideInHorizontally(tween(240, easing = FastOutSlowInEasing)) { (it * 0.2f).roundToInt() * dir } + fadeIn(tween(220)) + scaleIn(initialScale = 0.95f)) togetherWith
                                    (slideOutHorizontally(tween(180, easing = FastOutSlowInEasing)) { -(it * 0.2f).roundToInt() * dir } + fadeOut(tween(160)))
                            }
                        },
                        label = "splitCoverSwitch"
                    ) { activeTrack ->
                        Box(
                            contentAlignment = Alignment.Center,
                            modifier = Modifier
                                .size(dynamicCoverSize)
                                .drawBehind {
                                    if (splitArtGlow > 0.02f) {
                                        drawCircle(
                                            brush = Brush.radialGradient(
                                                colors = listOf(
                                                    splitAccent.copy(alpha = 0.22f * splitArtGlow),
                                                    Color.Transparent
                                                )
                                            ),
                                            radius = this.size.maxDimension * 0.72f
                                        )
                                    }
                                    val sp = splitPulseProgress.value
                                    if (settings.playPauseWaveEnabled && sp in 0.01f..0.99f) {
                                        val fade = (1f - sp) * (1f - sp * 0.25f)
                                        val waveR = this.size.minDimension * (0.44f + 0.30f * sp)
                                        drawCircle(
                                            color = splitAccent.copy(alpha = fade * 0.45f),
                                            radius = waveR,
                                            style = Stroke(width = (2.8f * (1f - sp * 0.5f)).dp.toPx())
                                        )
                                        drawCircle(
                                            color = Color.White.copy(alpha = fade * 0.30f),
                                            radius = waveR * 0.86f,
                                            style = Stroke(width = (2.0f * (1f - sp * 0.45f)).dp.toPx())
                                        )
                                    }
                                }
                                .graphicsLayer {
                                    if (isVinylMode) {
                                        rotationZ = splitVinylAngle.value
                                    }
                                }
                        ) {
                            TrackArtwork(
                                artworkResName = activeTrack.artworkResName,
                                artworkUrl = activeTrack.artworkUrl,
                                contentDescription = activeTrack.title,
                                shape = artShape,
                                maxDecodeSizePx = 640,
                                modifier = Modifier
                                    .fillMaxSize()
                                    .border(
                                        width = if (isVinylMode) 3.5.dp else 1.dp,
                                        color = if (isVinylMode) Color.Black.copy(alpha = 0.72f)
                                        else MaterialTheme.colorScheme.onSurface.copy(alpha = 0.12f),
                                        shape = artShape
                                    )
                            )
                            if (isVinylMode) {
                                Box(
                                    modifier = Modifier
                                        .size(44.dp)
                                        .clip(CircleShape)
                                        .background(Color.Black.copy(alpha = 0.55f))
                                        .border(1.5.dp, splitAccent.copy(alpha = 0.75f), CircleShape)
                                )
                                Box(
                                    modifier = Modifier
                                        .size(13.dp)
                                        .clip(CircleShape)
                                        .background(MaterialTheme.colorScheme.background)
                                )
                            }
                        }
                    }
                }

                Spacer(modifier = Modifier.height(14.dp))

                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    AnimatedContent(
                        targetState = track,
                        contentKey = { it.id },
                        transitionSpec = {
                            if (settings.animationsLevel == "minimal") {
                                fadeIn(tween(120)) togetherWith fadeOut(tween(100))
                            } else {
                                (slideInVertically(tween(220)) { it / 3 } + fadeIn(tween(200))) togetherWith
                                    (slideOutVertically(tween(160)) { -it / 3 } + fadeOut(tween(140)))
                            }
                        },
                        label = "splitTrackMeta",
                        modifier = Modifier.weight(1f)
                    ) { activeTrack ->
                        Column(modifier = Modifier.fillMaxWidth()) {
                            Text(
                                text = activeTrack.title,
                                style = MaterialTheme.typography.titleLarge,
                                fontWeight = FontWeight.Bold,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            Text(
                                text = activeTrack.artist,
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.primary,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                                modifier = Modifier
                                    .clip(RoundedCornerShape(8.dp))
                                    .clickable { actions.onOpenArtist(activeTrack.artist) }
                            )
                        }
                    }
                    SparklingLikeButton(
                        isLiked = track.isLiked,
                        onClick = { actions.onToggleLike(track) },
                        inactiveTint = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.testTag("split_player_like")
                    )
                    IconButton(onClick = { actions.onOpenTrackActions(track) }) {
                        Icon(Icons.Filled.MoreVert, contentDescription = strings.trackActionsCd)
                    }
                }

                Spacer(modifier = Modifier.height(8.dp))

                var splitSeekStickSignal by remember { mutableIntStateOf(0) }
                SplitPlayerSeekSection(
                    progressFlow = progressFlow,
                    fallbackDurationMs = playbackState.durationMs,
                    isPlaying = playbackState.isPlaying,
                    animationsLevel = settings.animationsLevel,
                    abLoopStartMs = playbackState.abLoopStartMs,
                    abLoopEndMs = playbackState.abLoopEndMs,
                    showPlayerFileInfo = settings.showPlayerFileInfo,
                    formatLabel = track.formatLabel,
                    accentColor = splitAccent,
                    secondaryColor = MaterialTheme.colorScheme.tertiary,
                    visualizerEnabled = settings.playerVisualizerEnabled,
                    visualizerStyle = settings.playerVisualizerStyle,
                    wavySeekbarEnabled = settings.wavySeekbarEnabled,
                    seekbarGlowEnabled = settings.seekbarGlowEnabled,
                    audioMeter = audioMeter,
                    audioMeterFlow = audioMeterFlow,
                    stickMorphSignal = splitSeekStickSignal,
                    onSeekTo = actions.onSeekTo
                )

                Spacer(modifier = Modifier.height(12.dp))

                val splitPlayWeight by animateFloatAsState(
                    targetValue = if (playbackState.isPlaying) 1.38f else 1.22f,
                    animationSpec = spring(dampingRatio = 0.65f, stiffness = Spring.StiffnessMedium),
                    label = "splitPlayWeight"
                )
                val splitGap by animateDpAsState(
                    targetValue = if (playbackState.isPlaying) 6.dp else 9.dp,
                    animationSpec = spring(dampingRatio = 0.65f, stiffness = Spring.StiffnessMedium),
                    label = "splitTransportGap"
                )
                val splitPlayCorner by animateDpAsState(
                    targetValue = if (playbackState.isPlaying) 18.dp else 28.dp,
                    animationSpec = spring(dampingRatio = 0.65f, stiffness = Spring.StiffnessMedium),
                    label = "splitPlayCorner"
                )
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(splitGap),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    PixelTransportPill(
                        icon = Icons.Filled.SkipPrevious,
                        contentDescription = strings.prevTrackCd,
                        containerColor = MaterialTheme.colorScheme.secondaryContainer,
                        contentColor = MaterialTheme.colorScheme.onSecondaryContainer,
                        cornerDp = 26f,
                        height = 54.dp,
                        onClick = {
                            splitSkipDir = -1
                            splitSeekStickSignal++
                            actions.onSkipPrevious()
                        },
                        modifier = Modifier.weight(1f)
                    )
                    val playInt = remember { MutableInteractionSource() }
                    Surface(
                        onClick = actions.onTogglePlayPause,
                        interactionSource = playInt,
                        shape = RoundedCornerShape(splitPlayCorner),
                        color = if (settings.adaptivePaletteEnabled) splitAccent else MaterialTheme.colorScheme.primaryContainer,
                        contentColor = if (settings.adaptivePaletteEnabled) onSplitAccent else MaterialTheme.colorScheme.onPrimaryContainer,
                        modifier = Modifier
                            .weight(splitPlayWeight)
                            .height(54.dp)
                            .expressivePressBounce(playInt, pressedScale = 1.06f)
                            .minimumInteractiveComponentSize()
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            PlayPauseMorphIcon(
                                isPlaying = playbackState.isPlaying,
                                tint = if (settings.adaptivePaletteEnabled) onSplitAccent else MaterialTheme.colorScheme.onPrimaryContainer,
                                size = 30.dp,
                                contentDescription = if (playbackState.isPlaying) strings.pauseCd else strings.playCd
                            )
                        }
                    }
                    PixelTransportPill(
                        icon = Icons.Filled.SkipNext,
                        contentDescription = strings.nextTrackCd,
                        containerColor = MaterialTheme.colorScheme.secondaryContainer,
                        contentColor = MaterialTheme.colorScheme.onSecondaryContainer,
                        cornerDp = 26f,
                        height = 54.dp,
                        onClick = {
                            splitSkipDir = 1
                            splitSeekStickSignal++
                            actions.onSkipNext()
                        },
                        modifier = Modifier.weight(1f)
                    )
                }

                Spacer(modifier = Modifier.height(12.dp))

                Surface(
                    shape = RoundedCornerShape(24.dp),
                    color = MaterialTheme.colorScheme.surfaceContainerHigh,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(48.dp)
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.fillMaxSize()) {
                        DockToggleButton(
                            icon = Icons.Filled.Shuffle,
                            contentDescription = strings.shuffleCd,
                            checked = playbackState.shuffleEnabled,
                            onClick = actions.onToggleShuffle,
                            modifier = Modifier.weight(1f)
                        )
                        DockToggleButton(
                            icon = Icons.Filled.Lyrics,
                            contentDescription = strings.toolLyrics,
                            checked = false,
                            onClick = { onExpandFullscreen(true) },
                            modifier = Modifier.weight(1f)
                        )
                        DockToggleButton(
                            icon = if (playbackState.repeatMode == VolnaRepeatMode.ONE) Icons.Filled.RepeatOne else Icons.Filled.Repeat,
                            contentDescription = strings.repeatCd,
                            checked = playbackState.repeatMode != VolnaRepeatMode.OFF,
                            onClick = actions.onCycleRepeat,
                            modifier = Modifier.weight(1f)
                        )
                        DockToggleButton(
                            icon = Icons.Filled.GraphicEq,
                            contentDescription = strings.toolEqualizer,
                            checked = false,
                            onClick = actions.onOpenEqualizer,
                            modifier = Modifier.weight(1f)
                        )
                        DockToggleButton(
                            icon = Icons.AutoMirrored.Filled.QueueMusic,
                            contentDescription = strings.queueTitle,
                            checked = false,
                            onClick = actions.onOpenQueue,
                            modifier = Modifier.weight(1f)
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun PlayerTopCircleButton(
    icon: ImageVector,
    contentDescription: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    checked: Boolean = false
) {
    val interactionSource = remember { MutableInteractionSource() }
    val isPressed by interactionSource.collectIsPressedAsState()
    val morph = remember { Morph(ExpressivePolygons.SoftCircle, ExpressivePolygons.Squircle) }
    val pathBuffer = remember { MorphPathBuffer() }
    val morphProgress by animateFloatAsState(
        targetValue = if (isPressed || checked) 1f else 0f,
        animationSpec = VolnaMotion.MorphShapeSpring,
        label = "playerTopMorph"
    )
    val iconTilt by animateFloatAsState(
        targetValue = if (isPressed) -9f else 0f,
        animationSpec = VolnaMotion.IconTiltSpring,
        label = "playerTopTilt"
    )
    val bgColor = if (checked) MaterialTheme.colorScheme.primaryContainer
    else MaterialTheme.colorScheme.surfaceContainerHigh

    Box(
        contentAlignment = Alignment.Center,
        modifier = modifier
            .minimumInteractiveComponentSize()
            .expressivePressBounce(interactionSource, pressedScale = 1.09f)
            .clickable(
                interactionSource = interactionSource,
                indication = androidx.compose.material3.ripple(bounded = false, radius = 24.dp),
                onClick = onClick
            )
    ) {
        Box(
            contentAlignment = Alignment.Center,
            modifier = Modifier
                .size(44.dp)
                .drawBehind {
                    val path = pathBuffer.build(
                        morph = morph,
                        progress = morphProgress,
                        width = size.width,
                        height = size.height
                    )
                    drawPath(path = path, color = bgColor)
                }
        ) {
            Icon(
                imageVector = icon,
                contentDescription = contentDescription,
                tint = if (checked) MaterialTheme.colorScheme.onPrimaryContainer
                else MaterialTheme.colorScheme.onSurface,
                modifier = Modifier
                    .size(21.dp)
                    .graphicsLayer { rotationZ = iconTilt }
            )
        }
    }
}

@Composable
private fun PixelTransportPill(
    icon: ImageVector,
    contentDescription: String,
    containerColor: Color,
    contentColor: Color,
    cornerDp: Float,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    height: androidx.compose.ui.unit.Dp = 64.dp
) {
    val interactionSource = remember { MutableInteractionSource() }
    val isPressed by interactionSource.collectIsPressedAsState()
    val animatedCorner by animateDpAsState(
        targetValue = if (isPressed) 16.dp else cornerDp.dp,
        animationSpec = VolnaMotion.ButtonCornerSpring,
        label = "transportCorner"
    )
    val iconScale by animateFloatAsState(
        targetValue = if (isPressed) 0.90f else 1f,
        animationSpec = VolnaMotion.ButtonScaleSpring,
        label = "transportIconScale"
    )
    Surface(
        onClick = onClick,
        interactionSource = interactionSource,
        shape = RoundedCornerShape(animatedCorner),
        color = containerColor,
        contentColor = contentColor,
        modifier = modifier
            .height(height)
            .expressivePressBounce(interactionSource, pressedScale = 1.07f)
            .minimumInteractiveComponentSize()
    ) {
        Box(contentAlignment = Alignment.Center) {
            Icon(
                imageVector = icon,
                contentDescription = contentDescription,
                modifier = Modifier
                    .size(30.dp)
                    .graphicsLayer {
                        scaleX = iconScale
                        scaleY = iconScale
                    }
            )
        }
    }
}

@Composable
private fun DockToggleButton(
    icon: ImageVector,
    contentDescription: String,
    checked: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    activeTint: Color = MaterialTheme.colorScheme.primary,
    inactiveTint: Color = MaterialTheme.colorScheme.onSurfaceVariant
) {
    val interactionSource = remember { MutableInteractionSource() }
    val isPressed by interactionSource.collectIsPressedAsState()
    val tint by animateColorAsState(
        targetValue = if (checked) activeTint else inactiveTint,
        animationSpec = tween(140),
        label = "dockTint"
    )
    val badgeMorph = remember { Morph(ExpressivePolygons.SoftCircle, ExpressivePolygons.Cookie8) }
    val pathBuffer = remember { MorphPathBuffer() }
    val activeMorph by animateFloatAsState(
        targetValue = if (isPressed || checked) 1f else 0f,
        animationSpec = VolnaMotion.MorphShapeSpring,
        label = "dockBadgeMorph"
    )
    val iconTilt by animateFloatAsState(
        targetValue = if (isPressed) -9f else 0f,
        animationSpec = VolnaMotion.IconTiltSpring,
        label = "dockIconTilt"
    )
    Box(
        contentAlignment = Alignment.Center,
        modifier = modifier
            .fillMaxHeight()
            .expressivePressBounce(interactionSource, pressedScale = 1.08f)
            .clickable(
                interactionSource = interactionSource,
                indication = androidx.compose.material3.ripple(bounded = false),
                onClick = onClick
            )
    ) {
        Box(
            contentAlignment = Alignment.Center,
            modifier = Modifier
                .size(34.dp)
                .drawBehind {
                    if (activeMorph > 0.02f) {
                        val path = pathBuffer.build(
                            morph = badgeMorph,
                            progress = activeMorph,
                            width = size.width,
                            height = size.height
                        )
                        drawPath(
                            path = path,
                            color = activeTint.copy(alpha = if (checked) 0.14f else 0.08f * activeMorph)
                        )
                    }
                }
        ) {
            Icon(
                imageVector = icon,
                contentDescription = contentDescription,
                tint = tint,
                modifier = Modifier
                    .size(22.dp)
                    .graphicsLayer { rotationZ = iconTilt }
            )
        }
    }
}

@Composable
private fun LyricsEditorDialog(
    initialText: String,
    onDismiss: () -> Unit,
    onSave: (String) -> Unit
) {
    val strings = rememberAppStrings()
    var text by remember { mutableStateOf(initialText) }

    VolnaPixelDialog(
        onDismissRequest = onDismiss,
        title = strings.lyricsEditTitle,
        badgeIcon = Icons.Filled.Edit,
        badgeColor = MaterialTheme.colorScheme.primaryContainer,
        badgeTint = MaterialTheme.colorScheme.onPrimaryContainer,
        confirmButton = {
            Button(
                onClick = { onSave(text) },
                shape = CircleShape
            ) {
                Text(strings.lyricsSaveBtn)
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text(strings.cancelBtn) }
        }
    ) {
        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Text(
                text = strings.lyricsEditHint,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            OutlinedTextField(
                value = text,
                onValueChange = { text = it },
                minLines = 5,
                maxLines = 10,
                shape = RoundedCornerShape(18.dp),
                modifier = Modifier.fillMaxWidth()
            )
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
fun EqualizerBottomSheet(
    eqState: AudioEffectsState,
    onDismiss: () -> Unit,
    onToggleEnabled: (Boolean) -> Unit,
    onSelectPreset: (EqPreset) -> Unit,
    onBandChange: (Int, Int) -> Unit,
    onToggleBassBoost: (Boolean) -> Unit = {},
    onBassBoostChange: (Int) -> Unit,
    onToggleLoudness: (Boolean) -> Unit,
    onLoudnessGainChange: (Int) -> Unit,
    onToggleVirtualizer: (Boolean) -> Unit,
    onVirtualizerStrengthChange: (Int) -> Unit,
    onStereoBalanceChange: (Float) -> Unit = {},
    onToggleMonoAudio: (Boolean) -> Unit = {},
    onToggleNormalizeVolume: (Boolean) -> Unit = {},
    onToggleSkipSilence: (Boolean) -> Unit = {},
    onAudioPitchChange: (Float) -> Unit = {},
    onResetDsp: () -> Unit = {},
    btDeviceName: String = "",
    savedDeviceProfiles: Map<String, DeviceEqProfile> = emptyMap(),
    onSaveProfileForDevice: (String) -> Unit = {},
    onApplyDeviceProfile: (String) -> Unit = {},
    onDeleteDeviceProfile: (String) -> Unit = {}
) {
    val strings = rememberAppStrings()
    val haptics = LocalHapticFeedback.current
    val hapticsEnabled = LocalHapticsEnabled.current
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    val coroutineScope = rememberCoroutineScope()
    var isClosing by remember { mutableStateOf(false) }
    val sheetReveal = remember { Animatable(0f) }
    LaunchedEffect(Unit) {
        delay(24L)
        sheetReveal.animateTo(
            targetValue = 1f,
            animationSpec = spring(dampingRatio = 0.78f, stiffness = 290f)
        )
    }
    fun dismissAnimated() {
        if (isClosing) return
        isClosing = true
        coroutineScope.launch {
            runCatching { sheetState.hide() }
            onDismiss()
        }
    }
    fun Modifier.eqStagger(step: Int): Modifier = this.graphicsLayer {
        val start = (step * 0.07f).coerceAtMost(0.35f)
        val frac = ((sheetReveal.value - start) / (1f - start)).coerceIn(0f, 1f)
        alpha = frac
        translationY = (1f - frac) * 26.dp.toPx()
        val sc = 0.94f + 0.06f * frac
        scaleX = sc
        scaleY = sc
    }

    val dbUnit = if (strings.isEnglish) "dB" else "дБ"
    val eqAccent = MaterialTheme.colorScheme.primary
    val eqOnAccent = MaterialTheme.colorScheme.onPrimary
    val cardGroupTopShape = remember { RoundedCornerShape(topStart = 20.dp, topEnd = 20.dp, bottomStart = 6.dp, bottomEnd = 6.dp) }
    val cardGroupMidShape = remember { RoundedCornerShape(6.dp) }
    val cardGroupBottomShape = remember { RoundedCornerShape(topStart = 6.dp, topEnd = 6.dp, bottomStart = 20.dp, bottomEnd = 20.dp) }

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        sheetMaxWidth = 580.dp,
        dragHandle = null,
        containerColor = MaterialTheme.colorScheme.surface
    ) {
        BackHandler(enabled = !isClosing) {
            dismissAnimated()
        }
        Column(
            verticalArrangement = Arrangement.spacedBy(12.dp),
            modifier = Modifier
                .fillMaxWidth()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 16.dp, vertical = 14.dp)
        ) {
            // Pixel Player EQ Top Header Bar
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
                modifier = Modifier
                    .fillMaxWidth()
                    .eqStagger(0)
            ) {
                com.example.ui.components.ExpressiveShapeIconButton(
                    icon = Icons.Filled.KeyboardArrowDown,
                    contentDescription = strings.closeBtn,
                    onClick = { dismissAnimated() },
                    restPolygon = ExpressivePolygons.SoftCircle,
                    activePolygon = ExpressivePolygons.Squircle,
                    size = 48.dp,
                    containerColor = MaterialTheme.colorScheme.surfaceContainerHigh,
                    contentColor = MaterialTheme.colorScheme.onSurface
                )

                Surface(
                    shape = CircleShape,
                    color = MaterialTheme.colorScheme.surfaceContainerHigh,
                    border = BorderStroke(
                        width = 1.dp,
                        color = if (eqState.isEnabled) eqAccent.copy(alpha = 0.35f)
                        else MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.25f)
                    )
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        modifier = Modifier.padding(horizontal = 14.dp, vertical = 8.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Filled.GraphicEq,
                            contentDescription = null,
                            tint = if (eqState.isEnabled) eqAccent else MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.size(18.dp)
                        )
                        Text(
                            text = strings.menuEqualizer,
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold,
                            maxLines = 1
                        )
                    }
                }

                com.example.ui.components.ExpressiveShapeIconButton(
                    icon = Icons.Filled.PowerSettingsNew,
                    contentDescription = strings.menuEqualizer,
                    checked = eqState.isEnabled,
                    onClick = {
                        if (hapticsEnabled) haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                        onToggleEnabled(!eqState.isEnabled)
                    },
                    restPolygon = ExpressivePolygons.SoftCircle,
                    activePolygon = ExpressivePolygons.Cookie8,
                    size = 48.dp,
                    containerColor = MaterialTheme.colorScheme.surfaceContainerHighest,
                    activeContainerColor = eqAccent,
                    contentColor = MaterialTheme.colorScheme.onSurfaceVariant,
                    activeContentColor = eqOnAccent
                )
            }

            // Preset Capsule Strip
            LazyRow(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .eqStagger(1)
            ) {
                items(EqPreset.entries) { preset ->
                    val isSelected = eqState.selectedPreset == preset && eqState.isEnabled
                    val presetInt = remember { MutableInteractionSource() }
                    val presetCorner = rememberMorphCornerDp(presetInt, idleCorner = 24.dp, pressedCorner = 12.dp)
                    Surface(
                        onClick = {
                            if (hapticsEnabled) haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                            onSelectPreset(preset)
                        },
                        interactionSource = presetInt,
                        shape = RoundedCornerShape(presetCorner),
                        color = if (isSelected) MaterialTheme.colorScheme.primaryContainer
                        else MaterialTheme.colorScheme.surfaceContainerHigh,
                        contentColor = if (isSelected) MaterialTheme.colorScheme.onPrimaryContainer
                        else MaterialTheme.colorScheme.onSurfaceVariant,
                        border = if (isSelected) BorderStroke(1.2.dp, eqAccent.copy(alpha = 0.50f)) else null,
                        modifier = Modifier.expressivePressBounce(presetInt, pressedScale = 1.07f)
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp),
                            modifier = Modifier.padding(horizontal = 14.dp, vertical = 9.dp)
                        ) {
                            if (isSelected) {
                                Box(
                                    contentAlignment = Alignment.Center,
                                    modifier = Modifier
                                        .size(16.dp)
                                        .clip(com.example.ui.theme.PolygonShape(ExpressivePolygons.Cookie8))
                                        .background(eqAccent)
                                ) {
                                    Icon(
                                        imageVector = Icons.Filled.Check,
                                        contentDescription = null,
                                        tint = eqOnAccent,
                                        modifier = Modifier.size(11.dp)
                                    )
                                }
                            }
                            Text(
                                text = strings.eqPresetName(preset),
                                style = MaterialTheme.typography.labelLarge,
                                fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
                                maxLines = 1
                            )
                        }
                    }
                }
            }

            // Bluetooth / Device EQ Profiles Card
            if (btDeviceName.isNotBlank() || savedDeviceProfiles.isNotEmpty()) {
                Surface(
                    shape = RoundedCornerShape(20.dp),
                    color = MaterialTheme.colorScheme.surfaceContainerHigh,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        verticalArrangement = Arrangement.spacedBy(8.dp),
                        modifier = Modifier.padding(14.dp)
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween,
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Text(
                                text = strings.eqDeviceProfilesTitle,
                                style = MaterialTheme.typography.titleSmall,
                                fontWeight = FontWeight.SemiBold,
                                modifier = Modifier.weight(1f)
                            )
                            if (btDeviceName.isNotBlank()) {
                                FilledTonalButton(
                                    onClick = { onSaveProfileForDevice(btDeviceName) },
                                    modifier = Modifier.testTag("eq_save_device_profile")
                                ) {
                                    Text(
                                        text = "${strings.eqSaveForDeviceBtn}: $btDeviceName",
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                }
                            }
                        }
                        if (savedDeviceProfiles.isNotEmpty()) {
                            var pendingDeleteProfile by remember { mutableStateOf<String?>(null) }
                            FlowRow(
                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                                verticalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                savedDeviceProfiles.values.forEach { profile ->
                                    val isCurrentDevice = profile.deviceName == btDeviceName && btDeviceName.isNotBlank()
                                    InputChip(
                                        selected = isCurrentDevice,
                                        onClick = { onApplyDeviceProfile(profile.deviceName) },
                                        label = {
                                            Text(
                                                text = if (isCurrentDevice) "${profile.deviceName} • ${strings.eqProfileSavedBadge}"
                                                else profile.deviceName,
                                                maxLines = 1,
                                                overflow = TextOverflow.Ellipsis
                                            )
                                        },
                                        trailingIcon = {
                                            Icon(
                                                imageVector = Icons.Filled.Close,
                                                contentDescription = strings.eqDeleteProfileCd,
                                                modifier = Modifier
                                                    .size(16.dp)
                                                    .clickable { pendingDeleteProfile = profile.deviceName }
                                            )
                                        }
                                    )
                                }
                            }
                            pendingDeleteProfile?.let { targetDevice ->
                                VolnaConfirmDialog(
                                    onDismiss = { pendingDeleteProfile = null },
                                    title = strings.deleteEqProfileConfirmTitle,
                                    message = "$targetDevice\n\n${strings.deleteEqProfileConfirmMsg}",
                                    confirmLabel = strings.confirmRemoveBtn,
                                    cancelLabel = strings.cancelBtn,
                                    isDestructive = true,
                                    onConfirm = {
                                        onDeleteDeviceProfile(targetDevice)
                                        pendingDeleteProfile = null
                                    }
                                )
                            }
                        }
                    }
                }
            }

            // Pixel Player Central 5-Band Vertical Capsule Equalizer Card
            Surface(
                shape = RoundedCornerShape(26.dp),
                color = MaterialTheme.colorScheme.surfaceContainerHigh,
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.22f)),
                modifier = Modifier
                    .fillMaxWidth()
                    .eqStagger(2)
            ) {
                Column(
                    verticalArrangement = Arrangement.spacedBy(12.dp),
                    modifier = Modifier.padding(horizontal = 14.dp, vertical = 16.dp)
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Surface(
                            shape = CircleShape,
                            color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = if (eqState.isEnabled) 0.9f else 0.45f)
                        ) {
                            Text(
                                text = strings.eqPresetName(eqState.selectedPreset),
                                style = MaterialTheme.typography.labelMedium,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.onPrimaryContainer,
                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 5.dp)
                            )
                        }
                        Text(
                            text = if (eqState.isEnabled) {
                                "${eqState.bandLevelsMillibels.size} ${if (strings.isEnglish) "bands active" else "полос активно"}"
                            } else {
                                if (strings.isEnglish) "Bypassed" else "Отключён"
                            },
                            style = MaterialTheme.typography.labelMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }

                    PixelEqCurveGraph(
                        bandLevelsMb = eqState.bandLevelsMillibels,
                        minMb = eqState.minMillibels,
                        maxMb = eqState.maxMillibels,
                        bassBoostStrength = eqState.bassBoostStrength,
                        enabled = eqState.isEnabled,
                        accentColor = eqAccent,
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(66.dp)
                    )

                    Row(
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(216.dp)
                    ) {
                        eqState.bandLevelsMillibels.forEachIndexed { idx, level ->
                            val freqLabel = eqState.bandFreqLabels.getOrElse(idx) { "${idx + 1}" }
                            val dbValue = level / 100f
                            val dbText = "%+.1f".format(dbValue)
                            PixelVerticalEqBandSlider(
                                freqLabel = freqLabel,
                                dbLabel = dbText,
                                levelMb = level,
                                minMb = eqState.minMillibels,
                                maxMb = eqState.maxMillibels,
                                enabled = eqState.isEnabled,
                                onValueChange = { onBandChange(idx, it) },
                                modifier = Modifier
                                    .weight(1f)
                                    .fillMaxHeight()
                            )
                        }
                    }
                }
            }

            // Pixel Player 3 Side-by-Side Rotary Arc Dial Cards (Bass Boost / Virtualizer / Loudness)
            Row(
                horizontalArrangement = Arrangement.spacedBy(10.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .eqStagger(3)
            ) {
                val bassDbLift = (eqState.bassBoostStrength / 1000f) * 7.8f
                val bassActive = eqState.isEnabled && eqState.bassBoostEnabled
                PixelRotaryDialCard(
                    title = strings.settingsBassBoost,
                    valueLabel = "${eqState.bassBoostStrength / 10}%",
                    subLabel = if (bassActive && eqState.bassBoostStrength > 0) "+%.1f %s".format(bassDbLift, dbUnit)
                    else (if (strings.isEnglish) "Sub-bass" else "Суб-бас"),
                    fraction = (eqState.bassBoostStrength / 1000f).coerceIn(0f, 1f),
                    enabled = bassActive,
                    accentColor = MaterialTheme.colorScheme.primary,
                    onFractionChange = { frac ->
                        if (!eqState.bassBoostEnabled && frac > 0.02f) onToggleBassBoost(true)
                        onBassBoostChange((frac * 1000f).roundToInt().coerceIn(0, 1000))
                    },
                    onToggleEnabled = onToggleBassBoost,
                    modifier = Modifier.weight(1f)
                )
                PixelRotaryDialCard(
                    title = strings.settingsSpatialTitle,
                    valueLabel = "${eqState.virtualizerStrength / 10}%",
                    subLabel = if (eqState.isEnabled && eqState.virtualizerEnabled) {
                        if (strings.isEnglish) "3D Wide" else "3D Сцена"
                    } else {
                        if (strings.isEnglish) "Stereo" else "Стерео"
                    },
                    fraction = (eqState.virtualizerStrength / 1000f).coerceIn(0f, 1f),
                    enabled = eqState.isEnabled && eqState.virtualizerEnabled,
                    accentColor = MaterialTheme.colorScheme.tertiary,
                    onFractionChange = { frac ->
                        if (!eqState.virtualizerEnabled && frac > 0.02f) onToggleVirtualizer(true)
                        onVirtualizerStrengthChange((frac * 1000f).roundToInt().coerceIn(0, 1000))
                    },
                    onToggleEnabled = onToggleVirtualizer,
                    modifier = Modifier.weight(1f)
                )
                PixelRotaryDialCard(
                    title = strings.settingsLoudnessTitle,
                    valueLabel = "+%.1f %s".format(eqState.loudnessGainMb / 100f, dbUnit),
                    subLabel = if (strings.isEnglish) "Dynamic" else "Гейн",
                    fraction = (eqState.loudnessGainMb / 1500f).coerceIn(0f, 1f),
                    enabled = eqState.loudnessEnabled,
                    accentColor = MaterialTheme.colorScheme.secondary,
                    onFractionChange = { frac ->
                        if (!eqState.loudnessEnabled && frac > 0.02f) onToggleLoudness(true)
                        onLoudnessGainChange((frac * 1500f).roundToInt().coerceIn(0, 1500))
                    },
                    onToggleEnabled = onToggleLoudness,
                    modifier = Modifier.weight(1f)
                )
            }

            // Grouped Tone & Balance Section
            Column(
                verticalArrangement = Arrangement.spacedBy(3.dp),
                modifier = Modifier.eqStagger(4)
            ) {
                Surface(
                    shape = cardGroupTopShape,
                    color = MaterialTheme.colorScheme.surfaceContainerHigh,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(modifier = Modifier.padding(horizontal = 16.dp, vertical = 14.dp)) {
                        val pct = (eqState.stereoBalance * 100).roundToInt()
                        val balLabel = when {
                            pct < -3 -> "${strings.stereoLeftChannel} ${-pct}%"
                            pct > 3 -> "${strings.stereoRightChannel} +$pct%"
                            else -> strings.stereoCenterChannel
                        }
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween,
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(
                                    imageVector = Icons.Filled.Balance,
                                    contentDescription = null,
                                    tint = MaterialTheme.colorScheme.primary,
                                    modifier = Modifier.size(20.dp)
                                )
                                Spacer(modifier = Modifier.width(8.dp))
                                Text(
                                    text = strings.stereoBalanceTitle,
                                    style = MaterialTheme.typography.titleSmall,
                                    fontWeight = FontWeight.SemiBold
                                )
                            }
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Text(
                                    text = balLabel,
                                    style = MaterialTheme.typography.labelMedium,
                                    color = MaterialTheme.colorScheme.primary,
                                    fontWeight = FontWeight.SemiBold
                                )
                                if (abs(eqState.stereoBalance) > 0.03f) {
                                    TextButton(onClick = { onStereoBalanceChange(0f) }) {
                                        Text(strings.stereoCenterChannel, style = MaterialTheme.typography.labelSmall)
                                    }
                                }
                            }
                        }
                        Text(
                            text = strings.stereoBalanceSub,
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        Slider(
                            value = eqState.stereoBalance,
                            onValueChange = { rawBal ->
                                val snapped = if (abs(rawBal) < 0.055f) 0f else rawBal
                                if (snapped == 0f && abs(eqState.stereoBalance) >= 0.055f && hapticsEnabled) {
                                    haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                }
                                onStereoBalanceChange(snapped)
                            },
                            valueRange = -1f..1f,
                            modifier = Modifier.testTag("eq_stereo_balance_slider")
                        )
                        Row(
                            horizontalArrangement = Arrangement.SpaceBetween,
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Text(strings.stereoLeftChannel, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                            Text(strings.stereoCenterChannel, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                            Text(strings.stereoRightChannel, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        }
                    }
                }

                Surface(
                    shape = cardGroupBottomShape,
                    color = MaterialTheme.colorScheme.surfaceContainerHigh,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(modifier = Modifier.padding(horizontal = 16.dp, vertical = 14.dp)) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween,
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(Icons.Filled.MusicNote, contentDescription = null, tint = MaterialTheme.colorScheme.primary, modifier = Modifier.size(18.dp))
                                Spacer(modifier = Modifier.width(8.dp))
                                Text(strings.audioPitchTitle, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.SemiBold)
                            }
                            Text(
                                text = "%.2fx".format(eqState.audioPitch),
                                style = MaterialTheme.typography.labelMedium,
                                color = MaterialTheme.colorScheme.primary,
                                fontWeight = FontWeight.SemiBold
                            )
                        }
                        Slider(
                            value = eqState.audioPitch,
                            onValueChange = onAudioPitchChange,
                            valueRange = 0.75f..1.25f
                        )
                    }
                }
            }

            // Grouped Audio Toggles Section
            Column(verticalArrangement = Arrangement.spacedBy(3.dp)) {
                Surface(
                    shape = cardGroupTopShape,
                    color = MaterialTheme.colorScheme.surfaceContainerHigh,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween,
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 16.dp, vertical = 12.dp)
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.weight(1f)) {
                            Icon(Icons.Filled.Hearing, contentDescription = null, tint = MaterialTheme.colorScheme.primary, modifier = Modifier.size(20.dp))
                            Spacer(modifier = Modifier.width(10.dp))
                            Column {
                                Text(strings.monoAudioTitle, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.SemiBold)
                                Text(strings.monoAudioSub, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                            }
                        }
                        Spacer(modifier = Modifier.width(10.dp))
                        Switch(checked = eqState.monoAudioEnabled, onCheckedChange = onToggleMonoAudio)
                    }
                }

                Surface(
                    shape = cardGroupMidShape,
                    color = MaterialTheme.colorScheme.surfaceContainerHigh,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween,
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 16.dp, vertical = 12.dp)
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(strings.normalizeVolumeTitle, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.SemiBold)
                            Text(strings.normalizeVolumeSub, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        }
                        Spacer(modifier = Modifier.width(10.dp))
                        Switch(checked = eqState.normalizeVolumeEnabled, onCheckedChange = onToggleNormalizeVolume)
                    }
                }

                Surface(
                    shape = cardGroupBottomShape,
                    color = MaterialTheme.colorScheme.surfaceContainerHigh,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween,
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 16.dp, vertical = 12.dp)
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(strings.skipSilenceTitle, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.SemiBold)
                            Text(strings.skipSilenceSub, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        }
                        Spacer(modifier = Modifier.width(10.dp))
                        Switch(checked = eqState.skipSilenceEnabled, onCheckedChange = onToggleSkipSilence)
                    }
                }
            }

            var showResetDspConfirm by remember { mutableStateOf(false) }
            val resetDspInt = remember { MutableInteractionSource() }
            FilledTonalButton(
                onClick = { showResetDspConfirm = true },
                interactionSource = resetDspInt,
                shape = RoundedCornerShape(18.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(48.dp)
                    .expressivePressBounce(resetDspInt, pressedScale = 1.04f)
                    .testTag("eq_reset_dsp_button")
            ) {
                Icon(Icons.Filled.RestartAlt, contentDescription = null, modifier = Modifier.size(18.dp))
                Spacer(modifier = Modifier.width(8.dp))
                Text(strings.settingsResetDspBtn, fontWeight = FontWeight.SemiBold)
            }

            if (showResetDspConfirm) {
                VolnaConfirmDialog(
                    onDismiss = { showResetDspConfirm = false },
                    title = strings.resetDspConfirmTitle,
                    message = strings.resetDspConfirmMsg,
                    confirmLabel = strings.confirmResetBtn,
                    cancelLabel = strings.cancelBtn,
                    isDestructive = false,
                    onConfirm = {
                        onResetDsp()
                        showResetDspConfirm = false
                    }
                )
            }

            Spacer(modifier = Modifier.height(14.dp))
        }
    }
}

@Composable
private fun PixelVerticalEqBandSlider(
    freqLabel: String,
    dbLabel: String,
    levelMb: Int,
    minMb: Int,
    maxMb: Int,
    enabled: Boolean,
    onValueChange: (Int) -> Unit,
    modifier: Modifier = Modifier
) {
    val density = LocalDensity.current
    val haptics = LocalHapticFeedback.current
    val hapticsEnabled = LocalHapticsEnabled.current
    val span = (maxMb - minMb).coerceAtLeast(1)
    val targetFraction = ((levelMb - minMb).toFloat() / span.toFloat()).coerceIn(0f, 1f)
    var isDragging by remember { mutableStateOf(false) }
    val fraction by animateFloatAsState(
        targetValue = targetFraction,
        animationSpec = if (isDragging) snap() else spring(dampingRatio = 0.58f, stiffness = Spring.StiffnessMediumLow),
        label = "eqBandFrac_$freqLabel"
    )
    val thumbShape = remember { PolygonShape(ExpressivePolygons.Cookie12) }
    val activeColor by animateColorAsState(
        targetValue = if (enabled) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.outline,
        animationSpec = tween(220),
        label = "eqBandActiveColor_$freqLabel"
    )
    val activeTrackBg = MaterialTheme.colorScheme.surfaceContainerHighest
    val onThumbColor = if (enabled) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.surface
    var trackHeightPx by remember { mutableIntStateOf(1) }
    val thumbSizeDp = 26.dp
    val thumbHalfPx = with(density) { (thumbSizeDp / 2).toPx() }
    var lastHapticZero by remember(levelMb == 0) { mutableStateOf(levelMb == 0) }
    val gearRotation by animateFloatAsState(
        targetValue = fraction * 165f,
        animationSpec = if (isDragging) snap() else spring(dampingRatio = 0.68f, stiffness = Spring.StiffnessMediumLow),
        label = "eqGearRot_$freqLabel"
    )
    val thumbScale by animateFloatAsState(
        targetValue = if (isDragging) 1.18f else 1f,
        animationSpec = spring(dampingRatio = 0.45f, stiffness = Spring.StiffnessMedium),
        label = "eqThumbScale_$freqLabel"
    )

    fun mapYToMb(yPx: Float): Int {
        val h = trackHeightPx.toFloat().coerceAtLeast(thumbHalfPx * 2f + 1f)
        val usable = (h - thumbHalfPx * 2f).coerceAtLeast(1f)
        val norm = 1f - ((yPx - thumbHalfPx) / usable).coerceIn(0f, 1f)
        val raw = minMb + (norm * span).roundToInt()
        val snapped = if (abs(raw) <= 125) 0 else raw
        if (snapped == 0 && !lastHapticZero && hapticsEnabled) {
            haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
        }
        lastHapticZero = snapped == 0
        return snapped.coerceIn(minMb, maxMb)
    }

    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(6.dp),
        modifier = modifier
    ) {
        Text(
            text = dbLabel,
            style = MaterialTheme.typography.labelSmall,
            fontWeight = if (abs(levelMb) > 50 && enabled) FontWeight.Bold else FontWeight.Medium,
            color = if (abs(levelMb) > 50 && enabled) activeColor else MaterialTheme.colorScheme.onSurfaceVariant,
            maxLines = 1
        )

        Box(
            contentAlignment = Alignment.Center,
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth()
                .onSizeChanged { trackHeightPx = it.height }
                .pointerInput(minMb, maxMb) {
                    detectTapGestures { offset ->
                        if (hapticsEnabled) haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                        onValueChange(mapYToMb(offset.y))
                    }
                }
                .pointerInput(minMb, maxMb) {
                    detectVerticalDragGestures(
                        onDragStart = { isDragging = true },
                        onDragEnd = { isDragging = false },
                        onDragCancel = { isDragging = false }
                    ) { change, _ ->
                        change.consume()
                        onValueChange(mapYToMb(change.position.y))
                    }
                }
        ) {
            Canvas(modifier = Modifier.fillMaxSize()) {
                val cx = size.width / 2f
                val trackW = 16.dp.toPx()
                val usableH = (size.height - thumbHalfPx * 2f).coerceAtLeast(1f)
                val topY = thumbHalfPx
                val bottomY = size.height - thumbHalfPx
                val thumbY = topY + usableH * (1f - fraction)
                val zeroY = topY + usableH * (1f - ((-minMb).toFloat() / span.toFloat()).coerceIn(0f, 1f))

                // Capsule Background Track
                drawRoundRect(
                    color = activeTrackBg,
                    topLeft = Offset(cx - trackW / 2f, topY - 4.dp.toPx()),
                    size = Size(trackW, usableH + 8.dp.toPx()),
                    cornerRadius = CornerRadius(trackW / 2f, trackW / 2f)
                )

                // Zero dB Center Tick
                drawLine(
                    color = activeColor.copy(alpha = 0.28f),
                    start = Offset(cx - trackW * 0.85f, zeroY),
                    end = Offset(cx + trackW * 0.85f, zeroY),
                    strokeWidth = 1.5.dp.toPx(),
                    cap = StrokeCap.Round
                )

                // Active Capsule Fill from Bottom up to Thumb
                val fillHeight = ((bottomY + 4.dp.toPx()) - thumbY).coerceAtLeast(0f)
                if (fillHeight > 1f) {
                    drawRoundRect(
                        color = activeColor.copy(alpha = if (enabled) 0.42f else 0.20f),
                        topLeft = Offset(cx - trackW / 2f, thumbY),
                        size = Size(trackW, fillHeight),
                        cornerRadius = CornerRadius(trackW / 2f, trackW / 2f)
                    )
                }
            }

            // Rotating Scalloped Cookie12 Gear Thumb
            val usableH = (trackHeightPx.toFloat() - thumbHalfPx * 2f).coerceAtLeast(1f)
            val thumbCenterY = thumbHalfPx + usableH * (1f - fraction)
            val thumbOffsetY = (thumbCenterY - trackHeightPx / 2f).roundToInt()
            Box(
                contentAlignment = Alignment.Center,
                modifier = Modifier
                    .offset { IntOffset(0, thumbOffsetY) }
                    .size(thumbSizeDp)
                    .graphicsLayer {
                        rotationZ = gearRotation
                        scaleX = thumbScale
                        scaleY = thumbScale
                    }
                    .clip(thumbShape)
                    .background(activeColor)
                    .border(1.5.dp, MaterialTheme.colorScheme.surface.copy(alpha = 0.45f), thumbShape)
            ) {
                Box(
                    modifier = Modifier
                        .size(7.dp)
                        .clip(CircleShape)
                        .background(onThumbColor)
                )
            }
        }

        Text(
            text = freqLabel,
            style = MaterialTheme.typography.labelSmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
            textAlign = TextAlign.Center
        )
    }
}

@Composable
private fun PixelEqCurveGraph(
    bandLevelsMb: List<Int>,
    minMb: Int,
    maxMb: Int,
    bassBoostStrength: Int,
    enabled: Boolean,
    accentColor: Color,
    modifier: Modifier = Modifier
) {
    val activeColor by animateColorAsState(
        targetValue = if (enabled) accentColor else MaterialTheme.colorScheme.outline,
        animationSpec = tween(220),
        label = "eqCurveAccent"
    )
    val animatedBass by animateFloatAsState(
        targetValue = bassBoostStrength.toFloat(),
        animationSpec = spring(dampingRatio = 0.60f, stiffness = Spring.StiffnessMediumLow),
        label = "eqCurveBassBoost"
    )
    val animatedBands = List(bandLevelsMb.size) { idx ->
        key(idx) {
            animateFloatAsState(
                targetValue = bandLevelsMb[idx].toFloat(),
                animationSpec = spring(dampingRatio = 0.60f, stiffness = Spring.StiffnessMediumLow),
                label = "eqCurveBand_$idx"
            ).value
        }
    }
    val bgSurface = MaterialTheme.colorScheme.surfaceContainerHighest.copy(alpha = 0.65f)
    val zeroLineColor = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.22f)
    val curvePath = remember { androidx.compose.ui.graphics.Path() }
    val fillPath = remember { androidx.compose.ui.graphics.Path() }

    Box(
        modifier = modifier
            .clip(RoundedCornerShape(16.dp))
            .background(bgSurface)
    ) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            val span = (maxMb - minMb).coerceAtLeast(1).toFloat()
            val padX = 14.dp.toPx()
            val padY = 10.dp.toPx()
            val usableW = (size.width - padX * 2f).coerceAtLeast(1f)
            val usableH = (size.height - padY * 2f).coerceAtLeast(1f)
            val zeroNorm = ((-minMb).toFloat() / span).coerceIn(0f, 1f)
            val zeroY = padY + usableH * (1f - zeroNorm)

            // Center 0 dB reference line & top/bottom subtle guides
            drawLine(
                color = zeroLineColor,
                start = Offset(padX, zeroY),
                end = Offset(size.width - padX, zeroY),
                strokeWidth = 1.dp.toPx()
            )
            drawLine(
                color = zeroLineColor.copy(alpha = 0.12f),
                start = Offset(padX, padY),
                end = Offset(size.width - padX, padY),
                strokeWidth = 0.8.dp.toPx()
            )
            drawLine(
                color = zeroLineColor.copy(alpha = 0.12f),
                start = Offset(padX, size.height - padY),
                end = Offset(size.width - padX, size.height - padY),
                strokeWidth = 0.8.dp.toPx()
            )

            if (animatedBands.isEmpty()) return@Canvas

            val bassLiftMb = (animatedBass / 1000f) * 650f
            val points = animatedBands.mapIndexed { idx, mb ->
                val effectiveMb = if (idx == 0) mb + bassLiftMb else if (idx == 1) mb + bassLiftMb * 0.4f else mb
                val clampedMb = effectiveMb.coerceIn(minMb.toFloat(), maxMb.toFloat())
                val norm = ((clampedMb - minMb) / span).coerceIn(0f, 1f)
                val x = if (animatedBands.size == 1) size.width / 2f
                else padX + (idx.toFloat() / (animatedBands.size - 1)) * usableW
                val y = padY + usableH * (1f - norm)
                Offset(x, y)
            }

            curvePath.reset()
            curvePath.moveTo(points.first().x, points.first().y)
            for (i in 0 until points.lastIndex) {
                val p0 = points[i]
                val p1 = points[i + 1]
                val midX = (p0.x + p1.x) * 0.5f
                curvePath.cubicTo(midX, p0.y, midX, p1.y, p1.x, p1.y)
            }

            fillPath.reset()
            fillPath.addPath(curvePath)
            fillPath.lineTo(points.last().x, zeroY)
            fillPath.lineTo(points.first().x, zeroY)
            fillPath.close()

            drawPath(
                path = fillPath,
                brush = Brush.verticalGradient(
                    colors = listOf(
                        activeColor.copy(alpha = if (enabled) 0.34f else 0.14f),
                        activeColor.copy(alpha = 0.03f)
                    )
                )
            )
            drawPath(
                path = curvePath,
                color = activeColor.copy(alpha = 0.28f),
                style = Stroke(width = 6.dp.toPx(), cap = StrokeCap.Round)
            )
            drawPath(
                path = curvePath,
                color = activeColor,
                style = Stroke(width = 2.4.dp.toPx(), cap = StrokeCap.Round)
            )

            points.forEach { pt ->
                drawCircle(
                    color = activeColor.copy(alpha = 0.25f),
                    radius = 5.5.dp.toPx(),
                    center = pt
                )
                drawCircle(
                    color = activeColor,
                    radius = 3.dp.toPx(),
                    center = pt
                )
            }
        }
    }
}

@Composable
private fun PixelRotaryDialCard(
    title: String,
    valueLabel: String,
    subLabel: String,
    fraction: Float,
    enabled: Boolean,
    accentColor: Color,
    onFractionChange: (Float) -> Unit,
    onToggleEnabled: (Boolean) -> Unit,
    modifier: Modifier = Modifier
) {
    val activeAccent by animateColorAsState(
        targetValue = if (enabled) accentColor else MaterialTheme.colorScheme.outline,
        animationSpec = tween(220),
        label = "dialAccent_$title"
    )
    var isDragging by remember { mutableStateOf(false) }
    val displayFraction by animateFloatAsState(
        targetValue = fraction.coerceIn(0f, 1f),
        animationSpec = if (isDragging) snap() else spring(dampingRatio = 0.52f, stiffness = Spring.StiffnessMediumLow),
        label = "dialFraction_$title"
    )
    val glowStrength by animateFloatAsState(
        targetValue = if (enabled) 1f else 0f,
        animationSpec = spring(dampingRatio = 0.62f, stiffness = Spring.StiffnessMediumLow),
        label = "dialGlow_$title"
    )
    val cardPop = remember { Animatable(1f) }
    var lastEnabled by remember { mutableStateOf(enabled) }
    LaunchedEffect(enabled) {
        if (enabled != lastEnabled) {
            lastEnabled = enabled
            cardPop.snapTo(if (enabled) 0.92f else 0.96f)
            cardPop.animateTo(
                targetValue = if (enabled) 1.055f else 1f,
                animationSpec = spring(dampingRatio = 0.42f, stiffness = Spring.StiffnessMedium)
            )
            if (cardPop.value != 1f) {
                cardPop.animateTo(
                    targetValue = 1f,
                    animationSpec = spring(dampingRatio = 0.66f, stiffness = Spring.StiffnessMediumLow)
                )
            }
        }
    }
    val trackBg = MaterialTheme.colorScheme.surfaceContainerHighest
    var dialSizePx by remember { mutableIntStateOf(1) }

    fun mapAngleToFraction(touch: Offset): Float {
        val cx = dialSizePx / 2f
        val cy = dialSizePx / 2f
        var angleDeg = (atan2(touch.y - cy, touch.x - cx) * (180.0 / PI)).toFloat()
        if (angleDeg < 0f) angleDeg += 360f
        val rel = (angleDeg - 135f + 360f) % 360f
        val clamped = when {
            rel <= 270f -> rel
            rel <= 315f -> 270f
            else -> 0f
        }
        return (clamped / 270f).coerceIn(0f, 1f)
    }

    val cardInteraction = remember { MutableInteractionSource() }
    val cardCorner = rememberMorphCornerDp(cardInteraction, idleCorner = 24.dp, pressedCorner = 14.dp)
    Surface(
        onClick = { onToggleEnabled(!enabled) },
        interactionSource = cardInteraction,
        shape = RoundedCornerShape(cardCorner),
        color = MaterialTheme.colorScheme.surfaceContainerHigh,
        border = BorderStroke(
            width = 1.2.dp,
            color = if (enabled) activeAccent.copy(alpha = 0.46f)
            else MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.22f)
        ),
        modifier = modifier
            .expressivePressBounce(cardInteraction, pressedScale = 1.03f)
            .graphicsLayer {
                scaleX = cardPop.value
                scaleY = cardPop.value
            }
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(5.dp),
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 8.dp, vertical = 12.dp)
        ) {
            Text(
                text = title,
                style = MaterialTheme.typography.labelMedium,
                fontWeight = FontWeight.Bold,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                textAlign = TextAlign.Center
            )

            Box(
                contentAlignment = Alignment.Center,
                modifier = Modifier
                    .size(80.dp)
                    .onSizeChanged { dialSizePx = minOf(it.width, it.height) }
                    .pointerInput(Unit) {
                        detectTapGestures { offset ->
                            onFractionChange(mapAngleToFraction(offset))
                        }
                    }
                    .pointerInput(Unit) {
                        detectDragGestures(
                            onDragStart = { isDragging = true },
                            onDragEnd = { isDragging = false },
                            onDragCancel = { isDragging = false }
                        ) { change, _ ->
                            change.consume()
                            onFractionChange(mapAngleToFraction(change.position))
                        }
                    }
            ) {
                Canvas(modifier = Modifier.fillMaxSize()) {
                    val strokePx = 6.5.dp.toPx()
                    val pad = strokePx / 2f + 4.dp.toPx()
                    val arcSize = Size(size.width - pad * 2f, size.height - pad * 2f)
                    val topLeft = Offset(pad, pad)
                    val center = Offset(size.width / 2f, size.height / 2f)
                    val radius = arcSize.width / 2f

                    // Subtle tick marks around outer ring
                    val outerR = radius + 3.5.dp.toPx()
                    val tickCount = 9
                    for (t in 0..tickCount) {
                        val tickFrac = t.toFloat() / tickCount.toFloat()
                        val tickRad = (135f + 270f * tickFrac) * (PI / 180.0)
                        val isActiveTick = tickFrac <= displayFraction + 0.02f && glowStrength > 0.1f
                        drawCircle(
                            color = if (isActiveTick) activeAccent.copy(alpha = 0.7f * glowStrength)
                            else trackBg.copy(alpha = 0.9f),
                            radius = (1.2f + 0.4f * glowStrength).dp.toPx(),
                            center = Offset(
                                x = center.x + (outerR * cos(tickRad)).toFloat(),
                                y = center.y + (outerR * sin(tickRad)).toFloat()
                            )
                        )
                    }

                    drawArc(
                        color = trackBg,
                        startAngle = 135f,
                        sweepAngle = 270f,
                        useCenter = false,
                        topLeft = topLeft,
                        size = arcSize,
                        style = Stroke(width = strokePx, cap = StrokeCap.Round)
                    )

                    val sweep = (270f * displayFraction.coerceIn(0f, 1f)).coerceAtLeast(0f)
                    if (sweep > 0.5f) {
                        if (glowStrength > 0.02f) {
                            drawArc(
                                color = activeAccent.copy(alpha = 0.24f * glowStrength),
                                startAngle = 135f,
                                sweepAngle = sweep,
                                useCenter = false,
                                topLeft = topLeft,
                                size = arcSize,
                                style = Stroke(width = strokePx * 1.85f, cap = StrokeCap.Round)
                            )
                        }
                        drawArc(
                            color = activeAccent,
                            startAngle = 135f,
                            sweepAngle = sweep,
                            useCenter = false,
                            topLeft = topLeft,
                            size = arcSize,
                            style = Stroke(width = strokePx, cap = StrokeCap.Round)
                        )
                    }

                    val rad = ((135f + sweep) * (PI / 180.0))
                    val dotCenter = Offset(
                        x = center.x + (radius * cos(rad)).toFloat(),
                        y = center.y + (radius * sin(rad)).toFloat()
                    )
                    drawCircle(
                        color = activeAccent,
                        radius = (if (isDragging) 6.4f else 4.8f + 0.7f * glowStrength).dp.toPx(),
                        center = dotCenter
                    )
                }

                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Text(
                        text = valueLabel,
                        style = MaterialTheme.typography.labelMedium,
                        fontWeight = FontWeight.ExtraBold,
                        color = if (enabled) activeAccent else MaterialTheme.colorScheme.onSurfaceVariant,
                        maxLines = 1
                    )
                    Text(
                        text = subLabel,
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }

            com.example.ui.components.PixelToggleSwitch(
                checked = enabled,
                onCheckedChange = onToggleEnabled,
                modifier = Modifier.graphicsLayer {
                    scaleX = 0.84f
                    scaleY = 0.84f
                }
            )
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SleepTimerBottomSheet(
    remainingSec: Int?,
    onDismiss: () -> Unit,
    onSelectMinutes: (Int?) -> Unit,
    fadeOutEnabled: Boolean = true,
    onToggleFadeOut: (Boolean) -> Unit = {}
) {
    val strings = rememberAppStrings()
    val presets = listOf(10, 15, 30, 45, 60)
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        sheetMaxWidth = 560.dp,
        containerColor = MaterialTheme.colorScheme.surface
    ) {
        Column(
            verticalArrangement = Arrangement.spacedBy(3.dp),
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 8.dp)
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 4.dp, vertical = 6.dp)
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Box(
                        contentAlignment = Alignment.Center,
                        modifier = Modifier
                            .size(40.dp)
                            .clip(CircleShape)
                            .background(MaterialTheme.colorScheme.primaryContainer)
                    ) {
                        Icon(
                            imageVector = Icons.Filled.Bedtime,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.onPrimaryContainer,
                            modifier = Modifier.size(20.dp)
                        )
                    }
                    Spacer(modifier = Modifier.width(12.dp))
                    Text(
                        text = strings.sleepTimerTitle,
                        style = MaterialTheme.typography.headlineSmall,
                        fontWeight = FontWeight.Bold
                    )
                }
                if (remainingSec != null) {
                    Surface(
                        shape = CircleShape,
                        color = MaterialTheme.colorScheme.primaryContainer
                    ) {
                        Text(
                            text = formatDuration(remainingSec * 1000L),
                            style = MaterialTheme.typography.labelLarge,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onPrimaryContainer,
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 5.dp)
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(6.dp))

            com.example.ui.components.PixelGroupedSwitchRow(
                icon = Icons.AutoMirrored.Filled.VolumeUp,
                title = strings.sleepTimerFadeOutTitle,
                subtitle = strings.sleepTimerFadeOutSub,
                checked = fadeOutEnabled,
                onCheckedChange = onToggleFadeOut,
                badgeColor = MaterialTheme.colorScheme.secondaryContainer,
                iconTint = MaterialTheme.colorScheme.onSecondaryContainer,
                shape = RoundedCornerShape(20.dp),
                switchTestTag = "sleep_timer_fadeout_switch"
            )

            com.example.ui.components.PixelSectionHeader(
                title = if (strings.isEnglish) "Timer Presets" else "Интервалы"
            )

            presets.forEachIndexed { idx, mins ->
                val interaction = remember { MutableInteractionSource() }
                Surface(
                    onClick = {
                        onSelectMinutes(mins)
                        onDismiss()
                    },
                    interactionSource = interaction,
                    shape = com.example.ui.components.pixelGroupShape(idx, presets.size),
                    color = MaterialTheme.colorScheme.surfaceContainerHigh,
                    modifier = Modifier
                        .fillMaxWidth()
                        .expressivePressBounce(interaction, pressedScale = 1.02f)
                        .minimumInteractiveComponentSize()
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween,
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 16.dp, vertical = 14.dp)
                    ) {
                        Text(
                            text = "$mins ${strings.minutesUnit}",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.SemiBold
                        )
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.KeyboardArrowRight,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }

            if (remainingSec != null) {
                Spacer(modifier = Modifier.height(8.dp))
                OutlinedButton(
                    onClick = {
                        onSelectMinutes(null)
                        onDismiss()
                    },
                    shape = RoundedCornerShape(18.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(48.dp)
                ) {
                    Text(strings.disableTimer, fontWeight = FontWeight.SemiBold)
                }
            }
            Spacer(modifier = Modifier.height(18.dp))
        }
    }
}

@Composable
fun TrackInfoDialog(
    track: Track,
    onDismiss: () -> Unit,
    wikiInfo: WikipediaArtistInfo? = null,
    isLoadingWiki: Boolean = false,
    onLoadWiki: () -> Unit = {},
    onOpenArtist: ((String) -> Unit)? = null
) {
    val strings = rememberAppStrings()
    val uriHandler = LocalUriHandler.current
    LaunchedEffect(track.id) {
        onLoadWiki()
    }
    val kbpsUnit = if (strings.isEnglish) "kbps" else "кбит/с"
    val hzUnit = if (strings.isEnglish) "Hz" else "Гц"
    val infoItems = buildList {
        add(strings.trackInfoArtist to track.artist)
        add(strings.trackInfoAlbum to track.album)
        add(strings.trackInfoFormat to track.audioFormat.uppercase())
        if (track.bitrateKbps > 0) {
            add(strings.trackInfoBitrate to "${track.bitrateKbps} $kbpsUnit")
        }
        add(strings.trackInfoSampleRate to "${track.sampleRateHz} $hzUnit")
        add(strings.trackInfoDuration to formatDuration(track.durationMs))
        add(strings.trackInfoPlays to track.playCount.toString())
        add(
            (if (strings.isEnglish) "Source" else "Статус") to
                if (track.isPlayableOffline) strings.trackInfoStatusOffline else strings.trackInfoStatusOnline
        )
    }

    VolnaPixelDialog(
        onDismissRequest = onDismiss,
        title = track.title,
        subtitle = "${track.artist} • ${track.album}",
        customBadge = {
            LiveAnimatedWaveBadge(
                isAnimated = true,
                badgeSize = 52.dp,
                containerColor = MaterialTheme.colorScheme.primaryContainer,
                waveColor = MaterialTheme.colorScheme.onPrimaryContainer
            )
        },
        confirmButton = {
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                if (onOpenArtist != null) {
                    FilledTonalButton(
                        onClick = {
                            onDismiss()
                            onOpenArtist(track.artist)
                        },
                        shape = CircleShape
                    ) {
                        Text(if (strings.isEnglish) "Artist" else "Артист")
                    }
                }
                Button(
                    onClick = onDismiss,
                    shape = CircleShape
                ) {
                    Text(strings.closeBtn)
                }
            }
        }
    ) {
        Column(
            verticalArrangement = Arrangement.spacedBy(8.dp),
            modifier = Modifier.verticalScroll(rememberScrollState())
        ) {
            Column(verticalArrangement = Arrangement.spacedBy(3.dp)) {
                infoItems.forEachIndexed { idx, (label, value) ->
                    com.example.ui.components.PixelGroupedInfoRow(
                        label = label,
                        value = value,
                        shape = com.example.ui.components.pixelGroupShape(idx, infoItems.size),
                        valueColor = if (idx == infoItems.lastIndex) MaterialTheme.colorScheme.primary
                        else MaterialTheme.colorScheme.onSurface
                    )
                }
            }

            if (isLoadingWiki || wikiInfo != null) {
                Surface(
                    shape = RoundedCornerShape(18.dp),
                    color = MaterialTheme.colorScheme.surfaceContainerHighest.copy(alpha = 0.72f),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        verticalArrangement = Arrangement.spacedBy(6.dp),
                        modifier = Modifier.padding(12.dp)
                    ) {
                        Text(
                            text = if (strings.isEnglish) "Wikipedia Info" else "Справка из Википедии",
                            style = MaterialTheme.typography.labelLarge,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.primary
                        )
                        if (isLoadingWiki) {
                            Text(
                                text = if (strings.isEnglish) "Searching Wikipedia…" else "Поиск в Википедии…",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        } else if (wikiInfo != null) {
                            Text(
                                text = wikiInfo.extract,
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurface,
                                maxLines = 5,
                                overflow = TextOverflow.Ellipsis
                            )
                            val url = wikiInfo.pageUrl
                            if (!url.isNullOrBlank()) {
                                TextButton(
                                    onClick = { runCatching { uriHandler.openUri(url) } },
                                    contentPadding = PaddingValues(horizontal = 8.dp, vertical = 2.dp)
                                ) {
                                    Text(if (strings.isEnglish) "Open article" else "Открыть статью")
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun QueueBottomSheet(
    playbackState: PlaybackUiState,
    showQueueHistory: Boolean = false,
    onDismiss: () -> Unit,
    onSelectIndex: (Int) -> Unit,
    onMoveItem: (Int, Int) -> Unit,
    onRemoveIndex: (Int) -> Unit,
    onShuffleUpcoming: () -> Unit,
    onClearUpcoming: () -> Unit,
    onSaveAsPlaylist: (String) -> Unit
) {
    val strings = rememberAppStrings()
    var showSaveDialog by remember { mutableStateOf(false) }
    var showClearQueueConfirm by remember { mutableStateOf(false) }

    val displayedItems = remember(playbackState.queue, playbackState.currentQueueIndex, showQueueHistory) {
        val indexed = playbackState.queue.mapIndexed { idx, track -> idx to track }
        if (showQueueHistory || playbackState.currentQueueIndex <= 0) {
            indexed
        } else {
            indexed.drop(playbackState.currentQueueIndex.coerceIn(0, indexed.size))
        }
    }

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetMaxWidth = 560.dp
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(bottom = 24.dp)
        ) {
            Text(
                text = "${strings.queueTitle} (${playbackState.queue.size})",
                style = MaterialTheme.typography.headlineSmall,
                modifier = Modifier.padding(horizontal = 20.dp, vertical = 6.dp)
            )

            if (playbackState.queue.isNotEmpty()) {
                LazyRow(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 20.dp, vertical = 6.dp)
                ) {
                    item(contentType = "queue_action") {
                        FilledTonalButton(onClick = onShuffleUpcoming, enabled = playbackState.queue.size > 2) {
                            Icon(Icons.Filled.Shuffle, contentDescription = null, modifier = Modifier.size(16.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(strings.queueShuffleBtn)
                        }
                    }
                    item(contentType = "queue_action") {
                        FilledTonalButton(onClick = { showSaveDialog = true }) {
                            Icon(Icons.AutoMirrored.Filled.PlaylistAdd, contentDescription = null, modifier = Modifier.size(16.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(strings.queueSavePlaylistBtn)
                        }
                    }
                    item(contentType = "queue_action") {
                        OutlinedButton(onClick = { showClearQueueConfirm = true }, enabled = playbackState.queue.size > 1) {
                            Icon(Icons.Filled.DeleteSweep, contentDescription = null, modifier = Modifier.size(16.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(strings.queueClearBtn)
                        }
                    }
                }
            }

            if (displayedItems.isEmpty()) {
                Text(
                    text = strings.queueEmpty,
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.padding(20.dp)
                )
            } else {
                val queueCoverShape = remember { RoundedCornerShape(12.dp) }
                LazyColumn(
                    modifier = Modifier.height(360.dp),
                    contentPadding = PaddingValues(vertical = 4.dp)
                ) {
                    itemsIndexed(
                        items = displayedItems,
                        key = { _, (idx, t) -> "${idx}_${t.id}" },
                        contentType = { _, _ -> "queue_item" }
                    ) { displayIdx, (index, track) ->
                        val isCurrent = index == playbackState.currentQueueIndex
                        val isPlayedHistory = index < playbackState.currentQueueIndex
                        val rowInteraction = remember { MutableInteractionSource() }
                        Surface(
                            onClick = { onSelectIndex(index) },
                            interactionSource = rowInteraction,
                            shape = pixelGroupShape(displayIdx, displayedItems.size),
                            color = when {
                                isCurrent -> MaterialTheme.colorScheme.primaryContainer
                                isPlayedHistory -> MaterialTheme.colorScheme.surfaceContainerLow
                                else -> MaterialTheme.colorScheme.surfaceContainerHigh
                            },
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 16.dp, vertical = 1.5.dp)
                                .expressivePressBounce(rowInteraction, pressedScale = 1.015f)
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(start = 12.dp, end = 4.dp, top = 8.dp, bottom = 8.dp)
                            ) {
                                TrackArtwork(
                                    artworkResName = track.artworkResName,
                                    artworkUrl = track.artworkUrl,
                                    contentDescription = track.title,
                                    shape = queueCoverShape,
                                    maxDecodeSizePx = 180,
                                    modifier = Modifier.size(46.dp)
                                )
                                Spacer(modifier = Modifier.width(12.dp))
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = track.title,
                                        style = MaterialTheme.typography.titleSmall,
                                        color = if (isCurrent) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurface,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                    Text(
                                        text = "${track.artist} • ${track.audioFormat}",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                }
                                if (index > 0) {
                                    IconButton(
                                        onClick = { onMoveItem(index, index - 1) },
                                        modifier = Modifier.minimumInteractiveComponentSize()
                                    ) {
                                        Icon(Icons.Filled.ArrowUpward, contentDescription = strings.moveUpCd, modifier = Modifier.size(18.dp))
                                    }
                                }
                                if (index < playbackState.queue.lastIndex) {
                                    IconButton(
                                        onClick = { onMoveItem(index, index + 1) },
                                        modifier = Modifier.minimumInteractiveComponentSize()
                                    ) {
                                        Icon(Icons.Filled.ArrowDownward, contentDescription = strings.moveDownCd, modifier = Modifier.size(18.dp))
                                    }
                                }
                                if (playbackState.queue.size > 1) {
                                    IconButton(
                                        onClick = { onRemoveIndex(index) },
                                        modifier = Modifier.minimumInteractiveComponentSize()
                                    ) {
                                        Icon(Icons.Filled.Close, contentDescription = strings.removeFromQueueCd)
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }

    if (showClearQueueConfirm) {
        VolnaConfirmDialog(
            onDismiss = { showClearQueueConfirm = false },
            title = strings.clearQueueConfirmTitle,
            message = strings.clearQueueConfirmMsg,
            confirmLabel = strings.confirmClearBtn,
            cancelLabel = strings.cancelBtn,
            isDestructive = true,
            onConfirm = {
                onClearUpcoming()
                showClearQueueConfirm = false
            }
        )
    }

    if (showSaveDialog) {
        var playlistTitle by remember { mutableStateOf("") }
        VolnaPixelDialog(
            onDismissRequest = { showSaveDialog = false },
            title = strings.newPlaylist,
            badgeIcon = Icons.AutoMirrored.Filled.PlaylistAdd,
            badgeColor = MaterialTheme.colorScheme.primaryContainer,
            badgeTint = MaterialTheme.colorScheme.onPrimaryContainer,
            confirmButton = {
                Button(
                    onClick = {
                        if (playlistTitle.isNotBlank()) {
                            onSaveAsPlaylist(playlistTitle)
                            showSaveDialog = false
                        }
                    },
                    enabled = playlistTitle.isNotBlank(),
                    shape = CircleShape
                ) {
                    Text(strings.createBtn)
                }
            },
            dismissButton = {
                TextButton(onClick = { showSaveDialog = false }) { Text(strings.cancelBtn) }
            }
        ) {
            OutlinedTextField(
                value = playlistTitle,
                onValueChange = { playlistTitle = it },
                label = { Text(strings.playlistNameLabel) },
                singleLine = true,
                shape = RoundedCornerShape(18.dp),
                modifier = Modifier.fillMaxWidth()
            )
        }
    }
}

@Composable
private fun MiniPlayerProgressBar(
    progressFlow: StateFlow<PlaybackProgress>,
    fallbackDurationMs: Long,
    accentColor: Color,
    trackColor: Color,
    modifier: Modifier = Modifier
) {
    val progState = progressFlow.collectAsStateWithLifecycle()
    Canvas(modifier = modifier) {
        val prog = progState.value
        val durationMs = prog.durationMs.takeIf { it > 0L } ?: fallbackDurationMs
        val progress = if (durationMs > 0L) {
            (prog.positionMs.toFloat() / durationMs.toFloat()).coerceIn(0f, 1f)
        } else 0f
        drawRect(color = trackColor)
        if (progress > 0.001f) {
            drawRect(
                color = accentColor,
                size = Size(width = size.width * progress, height = size.height)
            )
        }
    }
}

@Composable
private fun PlayerArtworkSwipeCarousel(
    track: Track,
    prevTrack: Track?,
    nextTrack: Track?,
    coverSizeDp: Dp,
    artworkShape: Shape,
    isVinylMode: Boolean,
    vinylAngleDeg: Float,
    isPlaying: Boolean,
    animationsLevel: String,
    swipeEnabled: Boolean,
    skipDirection: Int,
    suppressNextAnim: Boolean,
    onConsumeSuppressAnim: () -> Unit,
    playPulseProgress: Float,
    dynamicAccent: Color,
    dynamicSurfaceTint: Color,
    isFullBleed: Boolean = false,
    fullBleedWidthDp: Dp = coverSizeDp,
    fullBleedHeightDp: Dp = coverSizeDp,
    onSingleTap: (() -> Unit)? = null,
    onDoubleTap: () -> Unit,
    onSwipeNext: () -> Unit,
    onSwipePrev: () -> Unit
) {
    val density = LocalDensity.current
    val coroutineScope = rememberCoroutineScope()
    val coverPx = with(density) { (if (isFullBleed) fullBleedWidthDp else coverSizeDp).toPx() }.coerceAtLeast(1f)
    val gapPx = with(density) { (if (isFullBleed) 0.dp else 26.dp).toPx() }
    val stepPx = coverPx + gapPx
    val dragThresholdPx = (coverPx * 0.24f).coerceIn(84f, 160f)

    var isDraggingCover by remember { mutableStateOf(false) }
    val coverDragX = remember { mutableFloatStateOf(0f) }
    val coverSettleX = remember { Animatable(0f) }
    var isSettlingTransition by remember { mutableStateOf(false) }

    var optimisticTrack by remember { mutableStateOf<Track?>(null) }
    var lastCommittedTrack by remember { mutableStateOf(track) }
    var exitingButtonTrack by remember { mutableStateOf<Track?>(null) }
    val buttonSlideProgress = remember { Animatable(1f) }
    var activeButtonDir by remember { mutableIntStateOf(1) }

    val displayTrack = optimisticTrack ?: track

    LaunchedEffect(track.id) {
        if (optimisticTrack?.id == track.id) {
            optimisticTrack = null
            exitingButtonTrack = null
            buttonSlideProgress.snapTo(1f)
            lastCommittedTrack = track
            if (suppressNextAnim) onConsumeSuppressAnim()
        } else if (suppressNextAnim) {
            onConsumeSuppressAnim()
            exitingButtonTrack = null
            buttonSlideProgress.snapTo(1f)
            lastCommittedTrack = track
        } else if (lastCommittedTrack.id != track.id) {
            if (animationsLevel == "minimal") {
                exitingButtonTrack = null
                buttonSlideProgress.snapTo(1f)
                lastCommittedTrack = track
            } else {
                val outgoing = lastCommittedTrack
                activeButtonDir = if (skipDirection >= 0) 1 else -1
                exitingButtonTrack = outgoing
                lastCommittedTrack = track
                buttonSlideProgress.snapTo(0f)
                buttonSlideProgress.animateTo(
                    targetValue = 1f,
                    animationSpec = tween(
                        durationMillis = 420,
                        easing = androidx.compose.animation.core.CubicBezierEasing(0.22f, 1.0f, 0.36f, 1.0f)
                    )
                )
                exitingButtonTrack = null
            }
        }
    }

    LaunchedEffect(optimisticTrack?.id) {
        val pendingId = optimisticTrack?.id ?: return@LaunchedEffect
        delay(1200L)
        if (optimisticTrack?.id == pendingId && track.id != pendingId) {
            optimisticTrack = null
            lastCommittedTrack = track
        }
    }

    val playArtworkGlow by animateFloatAsState(
        targetValue = if (isPlaying) 1f else 0.25f,
        animationSpec = tween(320),
        label = "carouselArtworkGlow"
    )

    val currentDragPx = if (isDraggingCover) coverDragX.floatValue else coverSettleX.value
    val dragFraction = (currentDragPx / stepPx).coerceIn(-1f, 1f)
    val absFrac = abs(dragFraction)
    val buttonShiftFraction = 1f - buttonSlideProgress.value
    val buttonSlidePx = activeButtonDir * (coverPx * 0.92f) * buttonShiftFraction
    val mainScale = (1f - absFrac * 0.08f) * (1f - buttonShiftFraction * 0.08f)

    Box(
        contentAlignment = Alignment.Center,
        modifier = Modifier
            .fillMaxWidth()
            .height(if (isFullBleed) fullBleedHeightDp else coverSizeDp + 16.dp)
            .clipToBounds()
            .pointerInput(displayTrack.id, onSingleTap != null) {
                detectTapGestures(
                    onTap = { onSingleTap?.invoke() },
                    onDoubleTap = { onDoubleTap() }
                )
            }
            .pointerInput(displayTrack.id, swipeEnabled, prevTrack?.id, nextTrack?.id, stepPx) {
                if (!swipeEnabled) return@pointerInput
                val touchSlop = viewConfiguration.touchSlop
                awaitEachGesture {
                    val down = awaitFirstDown(requireUnconsumed = false)
                    if (isSettlingTransition) return@awaitEachGesture
                    var totalDx = 0f
                    var totalDy = 0f
                    var horizontalLocked = false
                    var pointerId = down.id

                    while (true) {
                        val event = awaitPointerEvent()
                        val change = event.changes.firstOrNull { it.id == pointerId } ?: break
                        if (!change.pressed) {
                            break
                        }
                        val delta = change.positionChange()
                        if (!horizontalLocked) {
                            totalDx += delta.x
                            totalDy += delta.y
                            val absX = abs(totalDx)
                            val absY = abs(totalDy)
                            // Yield immediately to vertical sheet collapse for any downward/diagonal drag
                            if (absY > touchSlop * 0.8f && absY >= absX * 0.65f) {
                                return@awaitEachGesture
                            }
                            if (absX > touchSlop * 1.15f && absX > absY * 1.55f) {
                                horizontalLocked = true
                                isDraggingCover = true
                                coverDragX.floatValue = 0f
                                change.consume()
                            }
                        } else {
                            val limit = stepPx * 0.96f
                            coverDragX.floatValue = (coverDragX.floatValue + delta.x).coerceIn(-limit, limit)
                            change.consume()
                        }
                    }

                    if (!horizontalLocked || !isDraggingCover) return@awaitEachGesture
                    val dx = coverDragX.floatValue
                    isDraggingCover = false
                    coverDragX.floatValue = 0f
                    if (dx < -dragThresholdPx && nextTrack != null) {
                        val targetTrack = nextTrack
                        isSettlingTransition = true
                        coroutineScope.launch {
                            try {
                                coverSettleX.snapTo(dx)
                                coverSettleX.animateTo(
                                    targetValue = -stepPx,
                                    animationSpec = tween(135, easing = FastOutSlowInEasing)
                                )
                                optimisticTrack = targetTrack
                                lastCommittedTrack = targetTrack
                                exitingButtonTrack = null
                                buttonSlideProgress.snapTo(1f)
                                coverSettleX.snapTo(0f)
                            } finally {
                                isSettlingTransition = false
                            }
                            onSwipeNext()
                        }
                    } else if (dx > dragThresholdPx && prevTrack != null) {
                        val targetTrack = prevTrack
                        isSettlingTransition = true
                        coroutineScope.launch {
                            try {
                                coverSettleX.snapTo(dx)
                                coverSettleX.animateTo(
                                    targetValue = stepPx,
                                    animationSpec = tween(135, easing = FastOutSlowInEasing)
                                )
                                optimisticTrack = targetTrack
                                lastCommittedTrack = targetTrack
                                exitingButtonTrack = null
                                buttonSlideProgress.snapTo(1f)
                                coverSettleX.snapTo(0f)
                            } finally {
                                isSettlingTransition = false
                            }
                            onSwipePrev()
                        }
                    } else {
                        coroutineScope.launch {
                            coverSettleX.snapTo(dx)
                            coverSettleX.animateTo(
                                targetValue = 0f,
                                animationSpec = spring(dampingRatio = 0.64f, stiffness = Spring.StiffnessMedium)
                            )
                        }
                    }
                }
            }
    ) {
        val itemBoxModifier = if (isFullBleed) {
            Modifier.width(fullBleedWidthDp).height(fullBleedHeightDp)
        } else {
            Modifier.size(coverSizeDp)
        }

        // Exiting cover during button-triggered skip (isolated from swipe state)
        val outgoingBtnTrack = exitingButtonTrack
        if (outgoingBtnTrack != null && buttonSlideProgress.value < 0.99f && abs(currentDragPx) < 1f) {
            val outProgress = buttonSlideProgress.value
            val outShift = -activeButtonDir * (coverPx * 0.92f) * outProgress
            Box(
                contentAlignment = Alignment.Center,
                modifier = itemBoxModifier
                    .graphicsLayer {
                        translationX = outShift
                        alpha = (1f - outProgress * 1.15f).coerceIn(0f, 1f)
                        val outScale = 1f - outProgress * 0.08f
                        scaleX = outScale
                        scaleY = outScale
                    }
            ) {
                TrackArtwork(
                    artworkResName = outgoingBtnTrack.artworkResName,
                    artworkUrl = outgoingBtnTrack.artworkUrl,
                    contentDescription = outgoingBtnTrack.title,
                    shape = artworkShape,
                    maxDecodeSizePx = 720,
                    modifier = Modifier
                        .fillMaxSize()
                        .then(
                            if (isFullBleed && outgoingBtnTrack.artworkResName == "img_cover_midnight_1796959185385") {
                                Modifier.graphicsLayer { scaleX = 1.28f; scaleY = 1.28f }
                            } else if (!isFullBleed) {
                                Modifier.border(
                                    width = 1.dp,
                                    color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.14f),
                                    shape = artworkShape
                                )
                            } else Modifier
                        )
                )
            }
        }

        // Incoming adjacent track peeking smoothly during horizontal drag
        val incomingTrack = when {
            currentDragPx < -2f -> nextTrack
            currentDragPx > 2f -> prevTrack
            else -> null
        }
        if (incomingTrack != null && absFrac > 0.01f) {
            val incomingShift = if (currentDragPx < 0f) stepPx + currentDragPx else -stepPx + currentDragPx
            val incomingScale = if (isFullBleed) 1f else (0.86f + 0.14f * absFrac).coerceIn(0.86f, 1f)
            val incomingAlpha = if (isFullBleed) (0.55f + 0.45f * absFrac).coerceIn(0f, 1f) else (0.35f + 0.65f * absFrac).coerceIn(0f, 1f)
            Box(
                contentAlignment = Alignment.Center,
                modifier = itemBoxModifier
                    .graphicsLayer {
                        translationX = incomingShift
                        scaleX = incomingScale
                        scaleY = incomingScale
                        alpha = incomingAlpha
                    }
            ) {
                TrackArtwork(
                    artworkResName = incomingTrack.artworkResName,
                    artworkUrl = incomingTrack.artworkUrl,
                    contentDescription = incomingTrack.title,
                    shape = artworkShape,
                    maxDecodeSizePx = 720,
                    modifier = Modifier
                        .fillMaxSize()
                        .then(
                            if (isFullBleed && incomingTrack.artworkResName == "img_cover_midnight_1796959185385") {
                                Modifier.graphicsLayer { scaleX = 1.28f; scaleY = 1.28f }
                            } else if (!isFullBleed) {
                                Modifier.border(
                                    width = 1.dp,
                                    color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.14f),
                                    shape = artworkShape
                                )
                            } else Modifier
                        )
                )
            }
        }

        // Active centered track cover
        Box(
            contentAlignment = Alignment.Center,
            modifier = itemBoxModifier
                .drawBehind {
                    if (!isFullBleed && playArtworkGlow > 0.02f && absFrac < 0.85f) {
                        drawCircle(
                            brush = Brush.radialGradient(
                                colors = listOf(
                                    dynamicAccent.copy(alpha = 0.24f * playArtworkGlow * (1f - absFrac)),
                                    dynamicSurfaceTint.copy(alpha = 0.12f * playArtworkGlow * (1f - absFrac)),
                                    Color.Transparent
                                )
                            ),
                            radius = this.size.maxDimension * 0.72f
                        )
                    }
                    if (!isFullBleed && playPulseProgress in 0.01f..0.99f && absFrac < 0.6f) {
                        val fade = (1f - playPulseProgress) * (1f - playPulseProgress * 0.25f) * (1f - absFrac)
                        val rOuter = this.size.minDimension * (0.46f + 0.28f * playPulseProgress)
                        val rInner = this.size.minDimension * (0.44f + 0.19f * playPulseProgress)
                        drawCircle(
                            color = dynamicAccent.copy(alpha = fade * 0.48f),
                            radius = rOuter,
                            style = Stroke(width = (3.0f * (1f - playPulseProgress * 0.5f)).dp.toPx())
                        )
                        drawCircle(
                            color = Color.White.copy(alpha = fade * 0.34f),
                            radius = rInner,
                            style = Stroke(width = (2.0f * (1f - playPulseProgress * 0.45f)).dp.toPx())
                        )
                    }
                }
                .graphicsLayer {
                    translationX = currentDragPx + buttonSlidePx
                    val effectiveScale = if (isFullBleed) 1f else mainScale
                    scaleX = effectiveScale
                    scaleY = effectiveScale
                    alpha = ((1f - absFrac * (if (isFullBleed) 0.15f else 0.35f)) * buttonSlideProgress.value.coerceIn(0.15f, 1f)).coerceIn(0.15f, 1f)
                    rotationZ = if (isVinylMode || isFullBleed) 0f else dragFraction * -3.5f
                }
        ) {
            Box(
                contentAlignment = Alignment.Center,
                modifier = Modifier
                    .fillMaxSize()
                    .graphicsLayer {
                        if (isVinylMode && !isFullBleed) {
                            rotationZ = vinylAngleDeg
                        }
                    }
            ) {
                val activeFullBleedZoom = if (isFullBleed && displayTrack.artworkResName == "img_cover_midnight_1796959185385") 1.12f else 1f
                TrackArtwork(
                    artworkResName = displayTrack.artworkResName,
                    artworkUrl = displayTrack.artworkUrl,
                    contentDescription = displayTrack.title,
                    shape = artworkShape,
                    maxDecodeSizePx = 720,
                    modifier = Modifier
                        .fillMaxSize()
                        .then(
                            if (isFullBleed && activeFullBleedZoom > 1.001f) {
                                Modifier.graphicsLayer {
                                    scaleX = activeFullBleedZoom
                                    scaleY = activeFullBleedZoom
                                }
                            } else if (!isFullBleed) {
                                Modifier.border(
                                    width = if (isVinylMode) 4.dp else 1.dp,
                                    color = if (isVinylMode) Color.Black.copy(alpha = 0.72f)
                                    else MaterialTheme.colorScheme.onSurface.copy(alpha = 0.14f),
                                    shape = artworkShape
                                )
                            } else Modifier
                        )
                )
                if (isFullBleed && playPulseProgress in 0.01f..0.99f) {
                    Canvas(modifier = Modifier.fillMaxSize()) {
                        val fade = (1f - playPulseProgress) * (1f - playPulseProgress * 0.25f)
                        val center = Offset(size.width * 0.5f, size.height * 0.50f)
                        val maxR = size.maxDimension * 0.68f
                        val r1 = size.minDimension * 0.14f + maxR * playPulseProgress
                        val r2 = size.minDimension * 0.08f + maxR * (playPulseProgress * 0.74f)
                        drawCircle(
                            brush = Brush.radialGradient(
                                colors = listOf(
                                    Color.Transparent,
                                    dynamicAccent.copy(alpha = fade * 0.22f),
                                    Color.White.copy(alpha = fade * 0.14f),
                                    Color.Transparent
                                ),
                                center = center,
                                radius = r1.coerceAtLeast(16f)
                            ),
                            radius = r1,
                            center = center
                        )
                        drawCircle(
                            color = Color.White.copy(alpha = fade * 0.36f),
                            radius = r1 * 0.90f,
                            center = center,
                            style = Stroke(width = (2.8f * (1f - playPulseProgress * 0.5f)).dp.toPx())
                        )
                        drawCircle(
                            color = dynamicAccent.copy(alpha = fade * 0.44f),
                            radius = r2,
                            center = center,
                            style = Stroke(width = (2.0f * (1f - playPulseProgress * 0.4f)).dp.toPx())
                        )
                    }
                }
                if (isVinylMode && !isFullBleed) {
                    Box(
                        modifier = Modifier
                            .size(56.dp)
                            .clip(CircleShape)
                            .background(Color.Black.copy(alpha = 0.55f))
                            .border(1.5.dp, dynamicAccent.copy(alpha = 0.75f), CircleShape)
                    )
                    Box(
                        modifier = Modifier
                            .size(16.dp)
                            .clip(CircleShape)
                            .background(MaterialTheme.colorScheme.background)
                            .border(1.dp, Color.White.copy(alpha = 0.6f), CircleShape)
                    )
                }
            }
        }
    }
}

@Composable
private fun TranslucentPlayerCircleButton(
    icon: ImageVector,
    contentDescription: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    size: Dp = 44.dp,
    containerColor: Color = Color.Black.copy(alpha = 0.28f),
    contentColor: Color = Color.White
) {
    val interactionSource = remember { MutableInteractionSource() }
    val isPressed by interactionSource.collectIsPressedAsState()
    val morphCorner by animateDpAsState(
        targetValue = if (isPressed) (size * 0.28f) else (size / 2),
        animationSpec = VolnaMotion.ButtonCornerSpring,
        label = "playerCircleMorphCorner"
    )
    Box(
        contentAlignment = Alignment.Center,
        modifier = modifier
            .minimumInteractiveComponentSize()
            .expressivePressBounce(interactionSource, pressedScale = 1.05f)
            .clickable(
                interactionSource = interactionSource,
                indication = androidx.compose.material3.ripple(bounded = false, radius = size / 2 + 4.dp),
                onClick = onClick
            )
    ) {
        Box(
            contentAlignment = Alignment.Center,
            modifier = Modifier
                .size(size)
                .clip(RoundedCornerShape(morphCorner))
                .background(containerColor)
                .border(0.6.dp, Color.White.copy(alpha = 0.14f), RoundedCornerShape(morphCorner))
        ) {
            Icon(
                imageVector = icon,
                contentDescription = contentDescription,
                tint = contentColor,
                modifier = Modifier.size(if (size >= 56.dp) 26.dp else 21.dp)
            )
        }
    }
}

@Composable
private fun LastWavePillSeekBar(
    progress: Float,
    onSeekFraction: (Float) -> Unit,
    modifier: Modifier = Modifier,
    activeColor: Color = Color.White,
    trackColor: Color = Color.White.copy(alpha = 0.24f)
) {
    var draggingFraction by remember { mutableStateOf<Float?>(null) }
    val displayFrac = (draggingFraction ?: progress).coerceIn(0f, 1f)
    Box(
        contentAlignment = Alignment.Center,
        modifier = modifier
            .fillMaxWidth()
            .height(34.dp)
            .pointerInput(Unit) {
                detectTapGestures { offset ->
                    if (size.width > 0) {
                        onSeekFraction((offset.x / size.width.toFloat()).coerceIn(0f, 1f))
                    }
                }
            }
            .pointerInput(Unit) {
                detectHorizontalDragGestures(
                    onDragStart = { offset ->
                        if (size.width > 0) {
                            draggingFraction = (offset.x / size.width.toFloat()).coerceIn(0f, 1f)
                        }
                    },
                    onDragEnd = {
                        draggingFraction?.let(onSeekFraction)
                        draggingFraction = null
                    },
                    onDragCancel = {
                        draggingFraction = null
                    },
                    onHorizontalDrag = { change, _ ->
                        change.consume()
                        if (size.width > 0) {
                            draggingFraction = (change.position.x / size.width.toFloat()).coerceIn(0f, 1f)
                        }
                    }
                )
            }
    ) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            val w = size.width
            val cy = size.height / 2f
            val trackH = 10.dp.toPx()
            val trackTop = cy - trackH / 2f
            val trackRadius = CornerRadius(trackH / 2f, trackH / 2f)
            val thumbW = if (draggingFraction != null) 5.dp.toPx() else 3.8.dp.toPx()
            val thumbH = if (draggingFraction != null) 30.dp.toPx() else 26.dp.toPx()
            val gap = 6.dp.toPx()
            val thumbCx = (displayFrac * w).coerceIn(thumbW / 2f, (w - thumbW / 2f).coerceAtLeast(thumbW / 2f))

            // Left active rounded pill
            val activeEnd = (thumbCx - thumbW / 2f - gap).coerceAtLeast(0f)
            if (activeEnd > 2f) {
                drawRoundRect(
                    color = activeColor,
                    topLeft = Offset(0f, trackTop),
                    size = Size(activeEnd, trackH),
                    cornerRadius = trackRadius
                )
            }

            // Right inactive rounded pill
            val inactiveStart = (thumbCx + thumbW / 2f + gap).coerceAtMost(w)
            val inactiveW = (w - inactiveStart).coerceAtLeast(0f)
            if (inactiveW > 2f) {
                drawRoundRect(
                    color = trackColor,
                    topLeft = Offset(inactiveStart, trackTop),
                    size = Size(inactiveW, trackH),
                    cornerRadius = trackRadius
                )
            }

            // Tall vertical rounded pill thumb
            drawRoundRect(
                color = activeColor,
                topLeft = Offset(thumbCx - thumbW / 2f, cy - thumbH / 2f),
                size = Size(thumbW, thumbH),
                cornerRadius = CornerRadius(thumbW / 2f, thumbW / 2f)
            )
        }
    }
}

@Composable
private fun PlayerSeekAndTimingSection(
    progressFlow: StateFlow<PlaybackProgress>,
    fallbackDurationMs: Long,
    isPlaying: Boolean,
    animationsLevel: String,
    abLoopStartMs: Long?,
    abLoopEndMs: Long?,
    showPlayerFileInfo: Boolean,
    formatLabel: String,
    accentColor: Color,
    secondaryColor: Color = MaterialTheme.colorScheme.tertiary,
    visualizerEnabled: Boolean = false,
    visualizerStyle: String = "wave",
    wavySeekbarEnabled: Boolean = true,
    seekbarGlowEnabled: Boolean = true,
    audioMeter: AudioMeterSnapshot = AudioMeterSnapshot(),
    audioMeterFlow: StateFlow<AudioMeterSnapshot>? = null,
    stickMorphSignal: Int = 0,
    isLastWaveFullBleed: Boolean = false,
    onCodecBadgeClick: (() -> Unit)? = null,
    onSeekTo: (Long) -> Unit
) {
    val prog by progressFlow.collectAsStateWithLifecycle()
    val liveMeter = if (visualizerEnabled && audioMeterFlow != null) {
        audioMeterFlow.collectAsStateWithLifecycle().value
    } else {
        audioMeter
    }
    val durationMs = (prog.durationMs.takeIf { it > 0L } ?: fallbackDurationMs).coerceAtLeast(1L)
    val liveFraction = (prog.positionMs.toFloat() / durationMs.toFloat()).coerceIn(0f, 1f)
    val abStartFraction = abLoopStartMs?.let { (it.toFloat() / durationMs).coerceIn(0f, 1f) }
    val abEndFraction = abLoopEndMs?.let { (it.toFloat() / durationMs).coerceIn(0f, 1f) }
    val remainingMs = (durationMs - prog.positionMs).coerceAtLeast(0L)

    if (isLastWaveFullBleed && !wavySeekbarEnabled) {
        LastWavePillSeekBar(
            progress = liveFraction,
            activeColor = Color.White,
            trackColor = Color.White.copy(alpha = 0.24f),
            onSeekFraction = { frac -> onSeekTo((frac * durationMs).toLong()) },
            modifier = Modifier.testTag("player_seek_slider")
        )
    } else {
        Spacer(modifier = Modifier.height(6.dp))
        WavyProgressSeekBar(
            progress = liveFraction,
            isPlaying = isPlaying,
            animationsLevel = animationsLevel,
            totalDurationMs = durationMs,
            abLoopStartFraction = abStartFraction,
            abLoopEndFraction = abEndFraction,
            visualizerEnabled = visualizerEnabled,
            visualizerStyle = visualizerStyle,
            audioMeter = liveMeter,
            wavyEnabled = wavySeekbarEnabled,
            glowEnabled = seekbarGlowEnabled,
            activeColor = accentColor,
            secondaryColor = secondaryColor,
            trackColor = if (isLastWaveFullBleed) Color.White.copy(alpha = 0.24f) else MaterialTheme.colorScheme.onSurface.copy(alpha = 0.22f),
            stickMorphSignal = stickMorphSignal,
            onSeekFraction = { frac -> onSeekTo((frac * durationMs).toLong()) },
            modifier = Modifier.testTag("player_seek_slider")
        )
    }

    Spacer(modifier = Modifier.height(8.dp))

    Row(
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
        modifier = Modifier.fillMaxWidth()
    ) {
        Text(
            text = formatDuration(prog.positionMs),
            style = MaterialTheme.typography.labelMedium,
            color = if (isLastWaveFullBleed) Color.White.copy(alpha = 0.72f) else MaterialTheme.colorScheme.onSurfaceVariant
        )

        if (showPlayerFileInfo) {
            Surface(
                shape = CircleShape,
                color = if (isLastWaveFullBleed) Color.White.copy(alpha = 0.12f) else MaterialTheme.colorScheme.surfaceContainerHigh,
                border = BorderStroke(
                    0.8.dp,
                    if (isLastWaveFullBleed) Color.White.copy(alpha = 0.16f) else accentColor.copy(alpha = 0.26f)
                ),
                onClick = { onCodecBadgeClick?.invoke() },
                enabled = onCodecBadgeClick != null
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                ) {
                    Icon(
                        imageVector = Icons.Filled.GraphicEq,
                        contentDescription = null,
                        tint = if (isLastWaveFullBleed) Color.White.copy(alpha = 0.85f) else accentColor,
                        modifier = Modifier.size(12.dp)
                    )
                    Spacer(modifier = Modifier.width(5.dp))
                    Text(
                        text = formatLabel,
                        style = MaterialTheme.typography.labelSmall.copy(
                            fontWeight = FontWeight.SemiBold,
                            letterSpacing = androidx.compose.ui.unit.TextUnit(0.2f, androidx.compose.ui.unit.TextUnitType.Sp)
                        ),
                        color = if (isLastWaveFullBleed) Color.White.copy(alpha = 0.90f) else accentColor
                    )
                    if (onCodecBadgeClick != null) {
                        Spacer(modifier = Modifier.width(2.dp))
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.KeyboardArrowRight,
                            contentDescription = null,
                            tint = if (isLastWaveFullBleed) Color.White.copy(alpha = 0.65f) else accentColor.copy(alpha = 0.75f),
                            modifier = Modifier.size(13.dp)
                        )
                    }
                }
            }
        }

        Text(
            text = if (isLastWaveFullBleed) "-${formatDuration(remainingMs)}" else formatDuration(durationMs),
            style = MaterialTheme.typography.labelMedium,
            color = if (isLastWaveFullBleed) Color.White.copy(alpha = 0.72f) else MaterialTheme.colorScheme.onSurfaceVariant
        )
    }
}

@Composable
private fun SplitPlayerSeekSection(
    progressFlow: StateFlow<PlaybackProgress>,
    fallbackDurationMs: Long,
    isPlaying: Boolean,
    animationsLevel: String,
    abLoopStartMs: Long?,
    abLoopEndMs: Long?,
    showPlayerFileInfo: Boolean,
    formatLabel: String,
    accentColor: Color,
    secondaryColor: Color = MaterialTheme.colorScheme.tertiary,
    visualizerEnabled: Boolean = false,
    visualizerStyle: String = "wave",
    wavySeekbarEnabled: Boolean = true,
    seekbarGlowEnabled: Boolean = true,
    audioMeter: AudioMeterSnapshot = AudioMeterSnapshot(),
    audioMeterFlow: StateFlow<AudioMeterSnapshot>? = null,
    stickMorphSignal: Int = 0,
    onSeekTo: (Long) -> Unit
) {
    val prog by progressFlow.collectAsStateWithLifecycle()
    val liveMeter = if (visualizerEnabled && audioMeterFlow != null) {
        audioMeterFlow.collectAsStateWithLifecycle().value
    } else {
        audioMeter
    }
    val durationMs = (prog.durationMs.takeIf { it > 0L } ?: fallbackDurationMs).coerceAtLeast(1L)
    val liveFraction = (prog.positionMs.toFloat() / durationMs.toFloat()).coerceIn(0f, 1f)
    val abStartFraction = abLoopStartMs?.let { (it.toFloat() / durationMs).coerceIn(0f, 1f) }
    val abEndFraction = abLoopEndMs?.let { (it.toFloat() / durationMs).coerceIn(0f, 1f) }

    Spacer(modifier = Modifier.height(6.dp))

    WavyProgressSeekBar(
        progress = liveFraction,
        isPlaying = isPlaying,
        animationsLevel = animationsLevel,
        totalDurationMs = durationMs,
        abLoopStartFraction = abStartFraction,
        abLoopEndFraction = abEndFraction,
        visualizerEnabled = visualizerEnabled,
        visualizerStyle = visualizerStyle,
        audioMeter = liveMeter,
        wavyEnabled = wavySeekbarEnabled,
        glowEnabled = seekbarGlowEnabled,
        activeColor = accentColor,
        secondaryColor = secondaryColor,
        trackColor = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.22f),
        stickMorphSignal = stickMorphSignal,
        onSeekFraction = { frac -> onSeekTo((frac * durationMs).toLong()) }
    )

    Spacer(modifier = Modifier.height(8.dp))

    Row(
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
        modifier = Modifier.fillMaxWidth()
    ) {
        Text(
            text = formatDuration(prog.positionMs),
            style = MaterialTheme.typography.labelSmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
        if (showPlayerFileInfo) {
            Surface(
                shape = CircleShape,
                color = MaterialTheme.colorScheme.surfaceContainerHigh,
                border = BorderStroke(0.8.dp, accentColor.copy(alpha = 0.26f))
            ) {
                Text(
                    text = formatLabel,
                    style = MaterialTheme.typography.labelSmall.copy(
                        fontWeight = FontWeight.SemiBold,
                        letterSpacing = androidx.compose.ui.unit.TextUnit(0.15f, androidx.compose.ui.unit.TextUnitType.Sp)
                    ),
                    color = accentColor,
                    modifier = Modifier.padding(horizontal = 9.dp, vertical = 2.dp)
                )
            }
        }
        Text(
            text = formatDuration(durationMs),
            style = MaterialTheme.typography.labelSmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun BluetoothAudioDeviceSheet(
    btInfo: BluetoothAudioDeviceInfo,
    audioCapabilities: AudioCapabilitiesReport,
    savedDeviceProfiles: Map<String, DeviceEqProfile>,
    autoPlayOnBluetooth: Boolean,
    onToggleAutoPlay: (Boolean) -> Unit,
    onApplyDeviceProfile: (String) -> Unit,
    onSaveProfileForDevice: (String) -> Unit,
    onDeleteDeviceProfile: (String) -> Unit,
    onRefreshBattery: () -> Unit,
    onOpenEqualizer: () -> Unit,
    onOpenBluetoothSettings: () -> Unit,
    onDismiss: () -> Unit
) {
    val strings = rememberAppStrings()
    val haptics = LocalHapticFeedback.current
    val hapticsEnabled = LocalHapticsEnabled.current
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    val deviceName = btInfo.deviceName.ifBlank {
        if (btInfo.isWired) "Headphones" else "Bluetooth Audio"
    }
    val matchedProfile = savedDeviceProfiles[deviceName]
    val activeOutCap = audioCapabilities.outputDevices.firstOrNull {
        it.name.equals(deviceName, ignoreCase = true) || (!btInfo.isWired && it.isWireless) || (btInfo.isWired && !it.isWireless)
    }
    val badgeShape = remember { PolygonShape(ExpressivePolygons.Cookie8, rotationDegrees = 10f) }

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        sheetMaxWidth = 560.dp,
        containerColor = MaterialTheme.colorScheme.surfaceContainerLow
    ) {
        Column(
            verticalArrangement = Arrangement.spacedBy(10.dp),
            modifier = Modifier
                .fillMaxWidth()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp)
                .padding(bottom = 26.dp)
                .testTag("bluetooth_device_sheet")
        ) {
            // Header Card with Animated Morphing Badge
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(12.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Box(
                    contentAlignment = Alignment.Center,
                    modifier = Modifier
                        .size(54.dp)
                        .clip(badgeShape)
                        .background(MaterialTheme.colorScheme.primaryContainer)
                ) {
                    Icon(
                        imageVector = if (btInfo.isWired) Icons.Filled.Headphones else Icons.Filled.BluetoothAudio,
                        contentDescription = deviceName,
                        tint = MaterialTheme.colorScheme.onPrimaryContainer,
                        modifier = Modifier.size(26.dp)
                    )
                }
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = deviceName,
                        style = MaterialTheme.typography.headlineSmall,
                        fontWeight = FontWeight.Bold,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Spacer(modifier = Modifier.height(2.dp))
                    Row(
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Surface(
                            shape = CircleShape,
                            color = MaterialTheme.colorScheme.secondaryContainer
                        ) {
                            Text(
                                text = activeOutCap?.typeLabel
                                    ?: if (btInfo.isWired) "Wired / DAC" else "Bluetooth A2DP",
                                style = MaterialTheme.typography.labelSmall,
                                fontWeight = FontWeight.SemiBold,
                                color = MaterialTheme.colorScheme.onSecondaryContainer,
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                            )
                        }
                        if (audioCapabilities.maxReportedSampleRateHz > 0) {
                            Surface(
                                shape = CircleShape,
                                color = MaterialTheme.colorScheme.primaryContainer
                            ) {
                                Text(
                                    text = "${audioCapabilities.maxReportedSampleRateHz / 1000} kHz",
                                    style = MaterialTheme.typography.labelSmall,
                                    fontWeight = FontWeight.Bold,
                                    color = MaterialTheme.colorScheme.onPrimaryContainer,
                                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                                )
                            }
                        }
                        if (audioCapabilities.spatializerSupported) {
                            Surface(
                                shape = CircleShape,
                                color = MaterialTheme.colorScheme.tertiaryContainer
                            ) {
                                Text(
                                    text = "3D Spatial",
                                    style = MaterialTheme.typography.labelSmall,
                                    fontWeight = FontWeight.Bold,
                                    color = MaterialTheme.colorScheme.onTertiaryContainer,
                                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                                )
                            }
                        }
                    }
                }
                IconButton(
                    onClick = {
                        if (hapticsEnabled) haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                        onRefreshBattery()
                    },
                    modifier = Modifier
                        .minimumInteractiveComponentSize()
                        .testTag("bt_sheet_refresh_button")
                ) {
                    Icon(
                        imageVector = Icons.Filled.Refresh,
                        contentDescription = strings.btSheetRefreshBtn
                    )
                }
            }

            // TWS Battery Section (L / R / Case or Single)
            if (!btInfo.isWired) {
                Text(
                    text = strings.btSheetBatteryTitle,
                    style = MaterialTheme.typography.labelLarge,
                    color = MaterialTheme.colorScheme.primary,
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier.padding(top = 4.dp)
                )

                val l = btInfo.leftBattery
                val r = btInfo.rightBattery
                val c = btInfo.caseBattery
                val main = btInfo.batteryPercent

                if (l != null || r != null || c != null || main != null) {
                    Row(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        if (l != null) {
                            BluetoothBatteryRingCard(
                                label = strings.btBatteryLeftShort,
                                percent = l,
                                sublabel = if (strings.isEnglish) "Left" else "Левый",
                                modifier = Modifier.weight(1f)
                            )
                        }
                        if (r != null) {
                            BluetoothBatteryRingCard(
                                label = strings.btBatteryRightShort,
                                percent = r,
                                sublabel = if (strings.isEnglish) "Right" else "Правый",
                                modifier = Modifier.weight(1f)
                            )
                        }
                        if (c != null) {
                            BluetoothBatteryRingCard(
                                label = "C",
                                percent = c,
                                sublabel = if (strings.isEnglish) "Case" else "Кейс",
                                modifier = Modifier.weight(1f)
                            )
                        } else if (l == null && r == null && main != null) {
                            BluetoothBatteryRingCard(
                                label = "BT",
                                percent = main,
                                sublabel = if (strings.isEnglish) "Battery" else "Заряд",
                                modifier = Modifier.weight(1f)
                            )
                        }
                    }
                } else {
                    Surface(
                        shape = RoundedCornerShape(18.dp),
                        color = MaterialTheme.colorScheme.surfaceContainerHigh,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(10.dp),
                            modifier = Modifier.padding(horizontal = 14.dp, vertical = 12.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Filled.BatteryChargingFull,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.primary
                            )
                            Text(
                                text = if (btInfo.needsPermissionForBattery) strings.btGrantPermissionHint
                                else if (strings.isEnglish) "Tap refresh to read headset battery level"
                                else "Нажмите «Обновить», чтобы считать уровень заряда",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                modifier = Modifier.weight(1f)
                            )
                            TextButton(onClick = onRefreshBattery) {
                                Text(strings.btSheetRefreshBtn)
                            }
                        }
                    }
                }
            }

            // Auto-EQ Profile Card
            Text(
                text = strings.btSheetProfileCardTitle,
                style = MaterialTheme.typography.labelLarge,
                color = MaterialTheme.colorScheme.primary,
                fontWeight = FontWeight.Bold,
                modifier = Modifier.padding(top = 4.dp)
            )

            Surface(
                shape = RoundedCornerShape(20.dp),
                color = MaterialTheme.colorScheme.surfaceContainerHigh,
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    verticalArrangement = Arrangement.spacedBy(10.dp),
                    modifier = Modifier.padding(14.dp)
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Box(
                            contentAlignment = Alignment.Center,
                            modifier = Modifier
                                .size(38.dp)
                                .clip(RoundedCornerShape(12.dp))
                                .background(MaterialTheme.colorScheme.tertiaryContainer)
                        ) {
                            Icon(
                                imageVector = Icons.Filled.GraphicEq,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.onTertiaryContainer,
                                modifier = Modifier.size(20.dp)
                            )
                        }
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = if (matchedProfile != null) {
                                    "${strings.eqProfileSavedBadge} • ${matchedProfile.presetName}"
                                } else {
                                    deviceName
                                },
                                style = MaterialTheme.typography.titleSmall,
                                fontWeight = FontWeight.Bold,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            Text(
                                text = if (matchedProfile != null) {
                                    if (strings.isEnglish) {
                                        "Bass ${matchedProfile.bassBoostStrength / 10}% • 3D ${matchedProfile.virtualizerStrength / 10}%"
                                    } else {
                                        "Бас ${matchedProfile.bassBoostStrength / 10}% • 3D ${matchedProfile.virtualizerStrength / 10}%"
                                    }
                                } else {
                                    strings.btSheetNoProfileHint
                                },
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }

                    Row(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        if (matchedProfile != null) {
                            FilledTonalButton(
                                onClick = {
                                    if (hapticsEnabled) haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                    onApplyDeviceProfile(deviceName)
                                },
                                shape = CircleShape,
                                modifier = Modifier.weight(1f)
                            ) {
                                Icon(Icons.Filled.Check, contentDescription = null, modifier = Modifier.size(16.dp))
                                Spacer(modifier = Modifier.width(6.dp))
                                Text(
                                    text = if (strings.isEnglish) "Apply EQ" else "Применить",
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                            var showDeleteProfileConfirm by remember { mutableStateOf(false) }
                            IconButton(
                                onClick = {
                                    if (hapticsEnabled) haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                    showDeleteProfileConfirm = true
                                },
                                modifier = Modifier.minimumInteractiveComponentSize()
                            ) {
                                Icon(
                                    imageVector = Icons.Filled.DeleteSweep,
                                    contentDescription = strings.eqDeleteProfileCd,
                                    tint = MaterialTheme.colorScheme.error
                                )
                            }
                            if (showDeleteProfileConfirm) {
                                VolnaConfirmDialog(
                                    onDismiss = { showDeleteProfileConfirm = false },
                                    title = strings.deleteEqProfileConfirmTitle,
                                    message = "$deviceName\n\n${strings.deleteEqProfileConfirmMsg}",
                                    confirmLabel = strings.confirmRemoveBtn,
                                    cancelLabel = strings.cancelBtn,
                                    isDestructive = true,
                                    onConfirm = {
                                        onDeleteDeviceProfile(deviceName)
                                        showDeleteProfileConfirm = false
                                    }
                                )
                            }
                        } else {
                            FilledTonalButton(
                                onClick = {
                                    if (hapticsEnabled) haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                    onSaveProfileForDevice(deviceName)
                                },
                                shape = CircleShape,
                                modifier = Modifier.weight(1f)
                            ) {
                                Text(
                                    text = "${strings.eqSaveForDeviceBtn}: $deviceName",
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                        }
                    }
                }
            }

            // Pixel Stacked Actions Group
            Column(verticalArrangement = Arrangement.spacedBy(3.dp)) {
                com.example.ui.components.PixelGroupedSwitchRow(
                    icon = Icons.Filled.PlayArrow,
                    title = strings.autoPlayBtTitle,
                    subtitle = strings.autoPlayBtSub,
                    checked = autoPlayOnBluetooth,
                    onCheckedChange = onToggleAutoPlay,
                    badgeColor = MaterialTheme.colorScheme.primaryContainer,
                    iconTint = MaterialTheme.colorScheme.onPrimaryContainer,
                    shape = com.example.ui.components.pixelGroupShape(0, 3),
                    switchTestTag = "bt_sheet_autoplay_switch"
                )

                val eqInteraction = remember { MutableInteractionSource() }
                Surface(
                    onClick = {
                        onDismiss()
                        onOpenEqualizer()
                    },
                    interactionSource = eqInteraction,
                    shape = com.example.ui.components.pixelGroupShape(1, 3),
                    color = MaterialTheme.colorScheme.surfaceContainerHigh,
                    modifier = Modifier
                        .fillMaxWidth()
                        .expressivePressBounce(eqInteraction, pressedScale = 1.015f)
                        .minimumInteractiveComponentSize()
                        .testTag("bt_sheet_open_eq_button")
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(12.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 14.dp, vertical = 12.dp)
                    ) {
                        Box(
                            contentAlignment = Alignment.Center,
                            modifier = Modifier
                                .size(38.dp)
                                .clip(RoundedCornerShape(12.dp))
                                .background(MaterialTheme.colorScheme.secondaryContainer)
                        ) {
                            Icon(
                                imageVector = Icons.Filled.GraphicEq,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.onSecondaryContainer,
                                modifier = Modifier.size(20.dp)
                            )
                        }
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = strings.btSheetOpenEqBtn,
                                style = MaterialTheme.typography.titleSmall,
                                fontWeight = FontWeight.SemiBold
                            )
                            Text(
                                text = strings.menuEqualizerSub,
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.KeyboardArrowRight,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }

                val sysInteraction = remember { MutableInteractionSource() }
                Surface(
                    onClick = onOpenBluetoothSettings,
                    interactionSource = sysInteraction,
                    shape = com.example.ui.components.pixelGroupShape(2, 3),
                    color = MaterialTheme.colorScheme.surfaceContainerHigh,
                    modifier = Modifier
                        .fillMaxWidth()
                        .expressivePressBounce(sysInteraction, pressedScale = 1.015f)
                        .minimumInteractiveComponentSize()
                        .testTag("bt_sheet_system_settings_button")
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(12.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 14.dp, vertical = 12.dp)
                    ) {
                        Box(
                            contentAlignment = Alignment.Center,
                            modifier = Modifier
                                .size(38.dp)
                                .clip(RoundedCornerShape(12.dp))
                                .background(MaterialTheme.colorScheme.surfaceContainerHighest)
                        ) {
                            Icon(
                                imageVector = Icons.Filled.Settings,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.onSurface,
                                modifier = Modifier.size(20.dp)
                            )
                        }
                        Text(
                            text = strings.btSheetOpenSettingsBtn,
                            style = MaterialTheme.typography.titleSmall,
                            fontWeight = FontWeight.SemiBold,
                            modifier = Modifier.weight(1f)
                        )
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.KeyboardArrowRight,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun BluetoothBatteryRingCard(
    label: String,
    percent: Int,
    sublabel: String,
    modifier: Modifier = Modifier
) {
    val clamped = percent.coerceIn(0, 100)
    val ringColor = when {
        clamped <= 20 -> MaterialTheme.colorScheme.error
        clamped <= 45 -> MaterialTheme.colorScheme.tertiary
        else -> MaterialTheme.colorScheme.primary
    }
    val trackColor = MaterialTheme.colorScheme.surfaceContainerHighest
    val animFraction by androidx.compose.animation.core.animateFloatAsState(
        targetValue = clamped / 100f,
        animationSpec = spring(dampingRatio = 0.78f, stiffness = Spring.StiffnessMediumLow),
        label = "btRing_$label"
    )

    Surface(
        shape = RoundedCornerShape(20.dp),
        color = MaterialTheme.colorScheme.surfaceContainerHigh,
        modifier = modifier
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(6.dp),
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 10.dp, vertical = 12.dp)
        ) {
            Box(
                contentAlignment = Alignment.Center,
                modifier = Modifier.size(56.dp)
            ) {
                Canvas(modifier = Modifier.fillMaxSize()) {
                    val stroke = 5.dp.toPx()
                    drawCircle(
                        color = trackColor,
                        style = Stroke(width = stroke)
                    )
                    drawArc(
                        color = ringColor,
                        startAngle = -90f,
                        sweepAngle = 360f * animFraction,
                        useCenter = false,
                        style = Stroke(width = stroke, cap = StrokeCap.Round)
                    )
                }
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Text(
                        text = "$clamped%",
                        style = MaterialTheme.typography.labelLarge,
                        fontWeight = FontWeight.ExtraBold,
                        color = ringColor
                    )
                    Text(
                        text = label,
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
            Text(
                text = sublabel,
                style = MaterialTheme.typography.labelMedium,
                fontWeight = FontWeight.SemiBold,
                maxLines = 1
            )
        }
    }
}

private data class MorphBoundsClipShape(
    val left: Float,
    val top: Float,
    val right: Float,
    val bottom: Float,
    val cornerRadiusPx: Float
) : Shape {
    override fun createOutline(
        size: Size,
        layoutDirection: LayoutDirection,
        density: Density
    ): Outline {
        val l = left.coerceIn(0f, size.width)
        val t = top.coerceIn(0f, size.height)
        val r = right.coerceIn(l, size.width)
        val b = bottom.coerceIn(t, size.height)
        val c = cornerRadiusPx.coerceAtLeast(0f)
        return Outline.Rounded(
            RoundRect(
                left = l,
                top = t,
                right = r,
                bottom = b,
                cornerRadius = CornerRadius(c, c)
            )
        )
    }
}
