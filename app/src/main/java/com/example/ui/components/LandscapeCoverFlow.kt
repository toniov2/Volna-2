package com.example.ui.components

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.asPaddingValues
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.PageSize
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ViewList
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.FavoriteBorder
import androidx.compose.material.icons.filled.Fullscreen
import androidx.compose.material.icons.filled.Pause
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.SkipNext
import androidx.compose.material.icons.filled.SkipPrevious
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.util.lerp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.data.local.VolnaSettingsState
import com.example.data.model.PlaybackProgress
import com.example.data.model.PlaybackUiState
import com.example.data.model.Track
import com.example.player.AudioMeterSnapshot
import com.example.player.VolnaStereoDspProcessor
import com.example.ui.i18n.rememberAppStrings
import com.example.ui.theme.VolnaMotion
import com.example.ui.theme.rememberArtworkPalette
import kotlinx.coroutines.flow.StateFlow
import kotlin.math.abs
import kotlin.math.roundToLong

/**
 * Pure layout predicate ensuring Cover Flow triggers ONLY on handheld phones rotated into landscape,
 * never on tablets (`smallestScreenWidthDp >= 600`) or TVs.
 */
fun shouldShowPhoneLandscapeCoverFlow(
    smallestScreenWidthDp: Int,
    widthDp: Float,
    heightDp: Float,
    isTvMode: Boolean,
    hasTracks: Boolean,
    showOnboarding: Boolean,
    isDismissedForRotation: Boolean,
    coverFlowEnabled: Boolean = true
): Boolean {
    if (!coverFlowEnabled || isTvMode || showOnboarding || !hasTracks || isDismissedForRotation) return false
    val isPhoneDevice = smallestScreenWidthDp in 1 until 600
    val isLandscape = widthDp > heightDp && widthDp >= 480f
    return isPhoneDevice && isLandscape
}

@Composable
fun LandscapeCoverFlowOverlay(
    tracks: List<Track>,
    playbackState: PlaybackUiState,
    progressFlow: StateFlow<PlaybackProgress>,
    settings: VolnaSettingsState,
    onSelectTrack: (Track, List<Track>) -> Unit,
    onTogglePlayPause: () -> Unit,
    onSkipNext: () -> Unit,
    onSkipPrevious: () -> Unit,
    onSeekTo: (Long) -> Unit,
    onToggleLike: (Track) -> Unit,
    onOpenFullPlayer: () -> Unit,
    onDismissToList: () -> Unit,
    modifier: Modifier = Modifier
) {
    if (tracks.isEmpty()) return
    val strings = rememberAppStrings()
    val en = strings.isEnglish
    val haptics = LocalHapticFeedback.current
    val hapticsEnabled = LocalHapticsEnabled.current
    val density = LocalDensity.current

    val activeTrack = playbackState.currentTrack ?: tracks.first()
    val activeIndex = remember(tracks, activeTrack.id) {
        tracks.indexOfFirst { it.id == activeTrack.id }.coerceAtLeast(0)
    }

    val pagerState = rememberPagerState(
        initialPage = activeIndex,
        pageCount = { tracks.size }
    )

    var lastSyncedTrackId by remember { mutableStateOf(activeTrack.id) }
    var isProgrammaticScroll by remember { mutableStateOf(false) }

    LaunchedEffect(activeTrack.id, activeIndex) {
        if (lastSyncedTrackId != activeTrack.id || pagerState.currentPage != activeIndex) {
            lastSyncedTrackId = activeTrack.id
            if (pagerState.currentPage != activeIndex) {
                isProgrammaticScroll = true
                try {
                    if (abs(pagerState.currentPage - activeIndex) <= 3) {
                        pagerState.animateScrollToPage(activeIndex)
                    } else {
                        pagerState.scrollToPage(activeIndex)
                    }
                } finally {
                    isProgrammaticScroll = false
                }
            }
        }
    }

    LaunchedEffect(pagerState.settledPage, pagerState.isScrollInProgress) {
        if (isProgrammaticScroll || pagerState.isScrollInProgress) return@LaunchedEffect
        val targetTrack = tracks.getOrNull(pagerState.settledPage) ?: return@LaunchedEffect
        if (targetTrack.id != activeTrack.id && targetTrack.id != lastSyncedTrackId) {
            lastSyncedTrackId = targetTrack.id
            if (hapticsEnabled) haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
            onSelectTrack(targetTrack, tracks)
        }
    }

    val displayTrack = tracks.getOrNull(pagerState.currentPage) ?: activeTrack
    val palette = rememberArtworkPalette(
        artworkResName = displayTrack.artworkResName,
        artworkUrl = displayTrack.artworkUrl,
        enabled = settings.adaptivePaletteEnabled,
        fallbackAccent = MaterialTheme.colorScheme.primary,
        fallbackTopTint = MaterialTheme.colorScheme.primaryContainer,
        fallbackBottomTint = Color(0xFF0A0C12)
    )
    val dynamicAccent by animateColorAsState(
        targetValue = palette.vibrantAccent,
        animationSpec = tween(320),
        label = "coverFlowAccent"
    )
    val stageTint by animateColorAsState(
        targetValue = palette.surfaceTopTint,
        animationSpec = tween(360),
        label = "coverFlowStageTint"
    )

    val progress by progressFlow.collectAsStateWithLifecycle()
    val liveMeter by VolnaStereoDspProcessor.meter.collectAsStateWithLifecycle()
    val safeInsets = WindowInsets.safeDrawing.asPaddingValues()

    BoxWithConstraints(
        modifier = modifier
            .fillMaxSize()
            .background(Color(0xFF0A0C12))
            .testTag("landscape_cover_flow")
    ) {
        BlurredArtworkBackdrop(
            artworkResName = displayTrack.artworkResName,
            artworkUrl = displayTrack.artworkUrl,
            blurEnabled = settings.blurEnabled,
            blurRadiusDp = settings.blurRadiusDp.coerceIn(18f, 28f),
            scrimAlphaTop = 0.60f,
            scrimAlphaBottom = 0.96f,
            surfaceTopTint = stageTint,
            accentTint = dynamicAccent,
            frostedMode = true,
            modifier = Modifier.fillMaxSize()
        )

        // Stage floor radial sheen (modern iOS 6 / Pixel spotlight homage)
        Box(
            modifier = Modifier
                .fillMaxSize()
                .drawBehind {
                    drawCircle(
                        brush = Brush.radialGradient(
                            colors = listOf(
                                dynamicAccent.copy(alpha = 0.20f),
                                stageTint.copy(alpha = 0.08f),
                                Color.Transparent
                            ),
                            center = androidx.compose.ui.geometry.Offset(size.width * 0.5f, size.height * 0.44f),
                            radius = size.maxDimension * 0.45f
                        )
                    )
                }
        )

        val itemDp = (maxHeight * 0.50f).coerceIn(142.dp, 218.dp)
        val isCompactBar = maxWidth < 740.dp
        val horizontalSidePadding = ((maxWidth - itemDp) / 2f).coerceAtLeast(32.dp)
        val coverShape = remember { RoundedCornerShape(18.dp) }

        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            modifier = Modifier
                .fillMaxSize()
                .padding(
                    start = safeInsets.calculateLeftPadding(androidx.compose.ui.unit.LayoutDirection.Ltr) + 12.dp,
                    end = safeInsets.calculateRightPadding(androidx.compose.ui.unit.LayoutDirection.Ltr) + 12.dp,
                    top = safeInsets.calculateTopPadding() + 6.dp,
                    bottom = safeInsets.calculateBottomPadding() + 8.dp
                )
        ) {
            // Top bar: Cover Flow badge + actions
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
                modifier = Modifier.fillMaxWidth()
            ) {
                Surface(
                    shape = CircleShape,
                    color = MaterialTheme.colorScheme.surfaceContainerHigh.copy(alpha = 0.78f),
                    border = BorderStroke(1.dp, dynamicAccent.copy(alpha = 0.34f))
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp)
                    ) {
                        LiveAnimatedWaveBadge(
                            isAnimated = playbackState.isPlaying && settings.animationsLevel != "minimal",
                            badgeSize = 20.dp,
                            containerColor = dynamicAccent.copy(alpha = 0.22f),
                            waveColor = dynamicAccent,
                            secondaryWaveColor = dynamicAccent.copy(alpha = 0.7f)
                        )
                        Text(
                            text = "Cover Flow • ${pagerState.currentPage + 1}/${tracks.size}",
                            style = MaterialTheme.typography.labelLarge,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                    }
                }

                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Surface(
                        onClick = onOpenFullPlayer,
                        shape = CircleShape,
                        color = MaterialTheme.colorScheme.surfaceContainerHigh.copy(alpha = 0.80f),
                        modifier = Modifier.minimumInteractiveComponentSize()
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp),
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Filled.Fullscreen,
                                contentDescription = if (en) "Full player" else "Полный плеер",
                                tint = MaterialTheme.colorScheme.onSurface,
                                modifier = Modifier.size(18.dp)
                            )
                            Text(
                                text = if (en) "Player" else "Плеер",
                                style = MaterialTheme.typography.labelMedium,
                                fontWeight = FontWeight.SemiBold,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                        }
                    }
                    Surface(
                        onClick = onDismissToList,
                        shape = CircleShape,
                        color = MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.90f),
                        modifier = Modifier
                            .minimumInteractiveComponentSize()
                            .testTag("cover_flow_dismiss_button")
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp),
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp)
                        ) {
                            Icon(
                                imageVector = Icons.AutoMirrored.Filled.ViewList,
                                contentDescription = if (en) "List view" else "Список",
                                tint = MaterialTheme.colorScheme.onSecondaryContainer,
                                modifier = Modifier.size(18.dp)
                            )
                            Text(
                                text = if (en) "List" else "Список",
                                style = MaterialTheme.typography.labelMedium,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.onSecondaryContainer
                            )
                        }
                    }
                }
            }

            // 3D Cover Flow Stage
            HorizontalPager(
                state = pagerState,
                pageSize = PageSize.Fixed(itemDp),
                contentPadding = PaddingValues(horizontal = horizontalSidePadding),
                pageSpacing = 14.dp,
                beyondViewportPageCount = 2,
                key = { page -> tracks.getOrNull(page)?.id ?: page },
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth()
            ) { page ->
                val pageTrack = tracks[page]
                val rawOffset = (pagerState.currentPage - page) + pagerState.currentPageOffsetFraction
                val clampedAbs = abs(rawOffset).coerceIn(0f, 1.5f)
                val perspectiveAngle = (rawOffset * -44f).coerceIn(-56f, 56f)
                val depthScale = lerp(1.06f, 0.74f, clampedAbs.coerceAtMost(1f))
                val depthAlpha = lerp(1f, 0.58f, clampedAbs.coerceAtMost(1f))
                val isCentered = abs(rawOffset) < 0.25f

                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.Center,
                    modifier = Modifier
                        .fillMaxHeight()
                        .width(itemDp)
                        .graphicsLayer {
                            rotationY = perspectiveAngle
                            cameraDistance = 12f * density.density
                            scaleX = depthScale
                            scaleY = depthScale
                            alpha = depthAlpha
                            translationY = clampedAbs * 8.dp.toPx()
                        }
                ) {
                    Box(
                        modifier = Modifier
                            .size(itemDp)
                            .drawBehind {
                                if (isCentered) {
                                    drawCircle(
                                        brush = Brush.radialGradient(
                                            colors = listOf(
                                                dynamicAccent.copy(alpha = 0.28f),
                                                Color.Transparent
                                            )
                                        ),
                                        radius = size.maxDimension * 0.72f
                                    )
                                }
                            }
                            .clickable {
                                if (isCentered) {
                                    if (hapticsEnabled) haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                    if (pageTrack.id == playbackState.currentTrack?.id) {
                                        onTogglePlayPause()
                                    } else {
                                        onSelectTrack(pageTrack, tracks)
                                    }
                                } else {
                                    onSelectTrack(pageTrack, tracks)
                                }
                            }
                            .border(
                                width = if (isCentered) 1.8.dp else 1.dp,
                                color = if (isCentered) dynamicAccent.copy(alpha = 0.65f)
                                else Color.White.copy(alpha = 0.16f),
                                shape = coverShape
                            )
                    ) {
                        TrackArtwork(
                            artworkResName = pageTrack.artworkResName,
                            artworkUrl = pageTrack.artworkUrl,
                            contentDescription = pageTrack.title,
                            shape = coverShape,
                            maxDecodeSizePx = 640,
                            modifier = Modifier.fillMaxSize()
                        )
                    }

                    // Soft glossy Cover Flow reflection clipped cleanly
                    Box(
                        modifier = Modifier
                            .width(itemDp * 0.88f)
                            .height(22.dp)
                            .padding(top = 4.dp)
                            .clip(RoundedCornerShape(12.dp))
                            .graphicsLayer {
                                scaleY = -1f
                                alpha = if (isCentered) 0.28f else 0.11f
                            }
                    ) {
                        TrackArtwork(
                            artworkResName = pageTrack.artworkResName,
                            artworkUrl = pageTrack.artworkUrl,
                            contentDescription = "",
                            shape = RoundedCornerShape(12.dp),
                            maxDecodeSizePx = 180,
                            modifier = Modifier.fillMaxSize()
                        )
                        Box(
                            modifier = Modifier
                                .fillMaxSize()
                                .background(
                                    Brush.verticalGradient(
                                        colors = listOf(
                                            Color(0xFF0A0C12),
                                            Color(0xFF0A0C12).copy(alpha = 0.48f)
                                        )
                                    )
                                )
                        )
                    }
                }
            }

            // Bottom Compact Floating Control Bar
            val durationMs = if (displayTrack.id == playbackState.currentTrack?.id && progress.durationMs > 0L) {
                progress.durationMs
            } else {
                displayTrack.durationMs.coerceAtLeast(1L)
            }
            val currentPosMs = if (displayTrack.id == playbackState.currentTrack?.id) progress.positionMs else 0L
            val fraction = (currentPosMs.toFloat() / durationMs.toFloat()).coerceIn(0f, 1f)

            val playInteraction = remember { MutableInteractionSource() }
            val playPressed by playInteraction.collectIsPressedAsState()
            val playCorner by animateDpAsState(
                targetValue = if (playPressed) 14.dp else if (playbackState.isPlaying) 18.dp else 26.dp,
                animationSpec = VolnaMotion.ButtonCornerSpring,
                label = "cfPlayCorner"
            )

            Surface(
                shape = RoundedCornerShape(24.dp),
                color = MaterialTheme.colorScheme.surfaceContainerHigh.copy(alpha = 0.88f),
                border = BorderStroke(1.dp, dynamicAccent.copy(alpha = 0.22f)),
                modifier = Modifier
                    .widthIn(max = 680.dp)
                    .fillMaxWidth()
            ) {
                Column(
                    verticalArrangement = Arrangement.spacedBy(2.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 14.dp, vertical = 6.dp)
                ) {
                    if (isCompactBar) {
                        WavyProgressSeekBar(
                            progress = fraction,
                            isPlaying = playbackState.isPlaying && displayTrack.id == playbackState.currentTrack?.id,
                            activeColor = dynamicAccent,
                            trackColor = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.22f),
                            secondaryColor = dynamicAccent.copy(alpha = 0.72f),
                            onSeekFraction = { frac ->
                                if (displayTrack.id == playbackState.currentTrack?.id) {
                                    onSeekTo((frac * durationMs).roundToLong())
                                } else {
                                    onSelectTrack(displayTrack, tracks)
                                }
                            },
                            animationsLevel = settings.animationsLevel,
                            totalDurationMs = durationMs,
                            visualizerEnabled = settings.playerVisualizerEnabled,
                            visualizerStyle = settings.playerVisualizerStyle,
                            wavyEnabled = settings.wavySeekbarEnabled,
                            glowEnabled = settings.seekbarGlowEnabled,
                            audioMeter = liveMeter
                        )
                    }
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(12.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(modifier = Modifier.weight(if (isCompactBar) 1f else 0.42f)) {
                            Text(
                                text = displayTrack.title,
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.onSurface,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            Text(
                                text = "${displayTrack.artist} • ${displayTrack.album}",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }

                        if (!isCompactBar) {
                            Box(modifier = Modifier.weight(0.36f)) {
                                WavyProgressSeekBar(
                                    progress = fraction,
                                    isPlaying = playbackState.isPlaying && displayTrack.id == playbackState.currentTrack?.id,
                                    activeColor = dynamicAccent,
                                    trackColor = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.22f),
                                    secondaryColor = dynamicAccent.copy(alpha = 0.72f),
                                    onSeekFraction = { frac ->
                                        if (displayTrack.id == playbackState.currentTrack?.id) {
                                            onSeekTo((frac * durationMs).roundToLong())
                                        } else {
                                            onSelectTrack(displayTrack, tracks)
                                        }
                                    },
                                    animationsLevel = settings.animationsLevel,
                                    totalDurationMs = durationMs,
                                    visualizerEnabled = settings.playerVisualizerEnabled,
                                    visualizerStyle = settings.playerVisualizerStyle,
                                    wavyEnabled = settings.wavySeekbarEnabled,
                                    glowEnabled = settings.seekbarGlowEnabled,
                                    audioMeter = liveMeter
                                )
                            }
                        }

                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(2.dp)
                        ) {
                            IconButton(
                                onClick = onSkipPrevious,
                                modifier = Modifier.testTag("cover_flow_prev_button")
                            ) {
                                Icon(
                                    imageVector = Icons.Filled.SkipPrevious,
                                    contentDescription = strings.prevTrackCd,
                                    tint = MaterialTheme.colorScheme.onSurface
                                )
                            }
                            Surface(
                                onClick = {
                                    if (hapticsEnabled) haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                    if (displayTrack.id == playbackState.currentTrack?.id) {
                                        onTogglePlayPause()
                                    } else {
                                        onSelectTrack(displayTrack, tracks)
                                    }
                                },
                                interactionSource = playInteraction,
                                shape = RoundedCornerShape(playCorner),
                                color = dynamicAccent,
                                contentColor = Color(0xFF0A0C12),
                                modifier = Modifier
                                    .height(48.dp)
                                    .width(56.dp)
                                    .expressivePressBounce(playInteraction, pressedScale = 1.08f)
                                    .testTag("cover_flow_play_pause_button")
                            ) {
                                Box(contentAlignment = Alignment.Center) {
                                    PlayPauseMorphIcon(
                                        isPlaying = playbackState.isPlaying && displayTrack.id == playbackState.currentTrack?.id,
                                        tint = Color(0xFF0A0C12),
                                        size = 24.dp,
                                        contentDescription = if (playbackState.isPlaying && displayTrack.id == playbackState.currentTrack?.id) strings.pauseCd else strings.playCd
                                    )
                                }
                            }
                            IconButton(
                                onClick = onSkipNext,
                                modifier = Modifier.testTag("cover_flow_next_button")
                            ) {
                                Icon(
                                    imageVector = Icons.Filled.SkipNext,
                                    contentDescription = strings.nextTrackCd,
                                    tint = MaterialTheme.colorScheme.onSurface
                                )
                            }
                            IconButton(
                                onClick = { onToggleLike(displayTrack) },
                                modifier = Modifier.testTag("cover_flow_like_button")
                            ) {
                                Icon(
                                    imageVector = if (displayTrack.isLiked) Icons.Filled.Favorite else Icons.Filled.FavoriteBorder,
                                    contentDescription = if (displayTrack.isLiked) {
                                        if (en) "Remove from Favorites" else "Убрать из избранного"
                                    } else {
                                        if (en) "Add to Favorites" else "В избранное"
                                    },
                                    tint = if (displayTrack.isLiked) dynamicAccent else MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}
