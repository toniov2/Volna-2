package com.example.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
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
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Notes
import androidx.compose.material.icons.filled.Album
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Fullscreen
import androidx.compose.material.icons.filled.FullscreenExit
import androidx.compose.material.icons.filled.GraphicEq
import androidx.compose.material.icons.filled.KeyboardArrowDown
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.SkipNext
import androidx.compose.material.icons.filled.SkipPrevious
import androidx.compose.material.icons.filled.Timer
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.produceState
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.BlendMode
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.CompositingStrategy
import androidx.compose.ui.graphics.TransformOrigin
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.lerp
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.data.model.PlaybackProgress
import com.example.data.model.PlaybackUiState
import com.example.player.AudioMeterSnapshot
import com.example.player.LrcParser
import com.example.ui.components.CompactPlayingBars
import com.example.ui.components.PlayPauseMorphIcon
import com.example.ui.components.TrackArtwork
import com.example.ui.components.WavyProgressSeekBar
import com.example.ui.components.expressivePressBounce
import com.example.ui.components.formatDuration
import com.example.ui.components.rememberMorphCornerDp
import com.example.ui.i18n.rememberAppStrings
import com.example.ui.theme.LyricsFontFamily
import com.example.ui.theme.VolnaMotion
import com.example.ui.theme.rememberCoastingPhase
import kotlin.math.abs
import kotlin.math.cos
import kotlin.math.sin
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch

@Composable
fun SyncedLyricsView(
    playbackState: PlaybackUiState,
    accentColor: Color,
    animationsLevel: String,
    defaultImmersive: Boolean,
    onTogglePlayPause: () -> Unit,
    onSkipPrevious: () -> Unit,
    onSkipNext: () -> Unit,
    onSeekTo: (Long) -> Unit,
    onEditLyrics: () -> Unit,
    onClose: () -> Unit,
    modifier: Modifier = Modifier,
    progressFlow: StateFlow<PlaybackProgress> = remember {
        MutableStateFlow(PlaybackProgress(playbackState.positionMs, playbackState.durationMs))
    },
    fontScale: Float = 1.0f,
    centerAligned: Boolean = false,
    visualizerEnabled: Boolean = false,
    visualizerStyle: String = "wave",
    audioMeter: AudioMeterSnapshot = AudioMeterSnapshot(),
    audioMeterFlow: StateFlow<AudioMeterSnapshot>? = null,
    isSearchingOnline: Boolean = false,
    onFindOnlineLyrics: (manual: Boolean) -> Unit = {}
) {
    val strings = rememberAppStrings()
    val track = playbackState.currentTrack ?: return
    val parsed = remember(track.lyrics) { LrcParser.parse(track.lyrics) }
    var useSyncedMode by remember(track.id, parsed.isSynced) { mutableStateOf(parsed.isSynced) }
    var immersiveActive by remember(track.id, defaultImmersive) { mutableStateOf(defaultImmersive) }
    var chromeVisible by remember(track.id, immersiveActive) { mutableStateOf(true) }

    LaunchedEffect(track.id, parsed.lines.isEmpty()) {
        if (parsed.lines.isEmpty()) {
            onFindOnlineLyrics(false)
        }
    }

    val activeLineIdx by produceState(initialValue = -1, parsed, useSyncedMode, progressFlow) {
        if (!useSyncedMode || !parsed.isSynced) {
            value = -1
        } else {
            value = parsed.findActiveLineIndex(progressFlow.value.positionMs)
            progressFlow.collect { prog ->
                val next = parsed.findActiveLineIndex(prog.positionMs)
                if (next != value) {
                    value = next
                }
            }
        }
    }

    val listState = rememberLazyListState()
    val coroutineScope = rememberCoroutineScope()
    LaunchedEffect(activeLineIdx, useSyncedMode) {
        if (useSyncedMode && activeLineIdx >= 0 && activeLineIdx < parsed.lines.size && !listState.isScrollInProgress) {
            val vh = listState.layoutInfo.viewportSize.height
            val centerOffset = if (vh > 0) -(vh * 0.34f).toInt() else 0
            listState.animateScrollToItem(activeLineIdx, scrollOffset = centerOffset)
        }
    }
    val userScrolledAway by remember(activeLineIdx, useSyncedMode) {
        derivedStateOf {
            if (!useSyncedMode || activeLineIdx < 0) false
            else {
                val visibleItems = listState.layoutInfo.visibleItemsInfo
                visibleItems.isNotEmpty() && visibleItems.none { it.index == activeLineIdx }
            }
        }
    }

    val showChrome = !immersiveActive || chromeVisible
    val luminousAccent = remember(accentColor) {
        lerp(Color.White, accentColor, 0.48f)
    }

    // Subtle living aura behind lyrics (coasts smoothly to rest when paused)
    val auraPhase by rememberCoastingPhase(
        isActive = playbackState.isPlaying,
        periodMs = 11000,
        initialValue = 0.6f,
        maxValue = (Math.PI * 2).toFloat(),
        accelMs = 420f,
        decelMs = 760f,
        animationsLevel = animationsLevel
    )

    val safeScale = fontScale.coerceIn(0.84f, 1.25f)
    val alignMode = if (centerAligned) TextAlign.Center else TextAlign.Start

    BoxWithConstraints(
        modifier = modifier
            .fillMaxSize()
            .clip(RoundedCornerShape(0.dp))
            .drawBehind {
                val driftX = cos(auraPhase) * size.width * 0.14f
                val driftY = sin(auraPhase) * size.height * 0.08f
                drawRect(
                    brush = Brush.verticalGradient(
                        0.0f to lerp(Color(0xFF0A1018), accentColor, 0.22f),
                        0.55f to lerp(Color(0xFF090E14), accentColor, 0.10f),
                        1.0f to Color(0xFF070A0F)
                    )
                )
                drawCircle(
                    brush = Brush.radialGradient(
                        colors = listOf(
                            accentColor.copy(alpha = 0.22f),
                            Color.Transparent
                        ),
                        center = Offset(size.width * 0.28f + driftX, size.height * 0.22f + driftY),
                        radius = size.maxDimension * 0.56f
                    ),
                    radius = size.maxDimension * 0.56f,
                    center = Offset(size.width * 0.28f + driftX, size.height * 0.22f + driftY)
                )
                drawCircle(
                    brush = Brush.radialGradient(
                        colors = listOf(
                            accentColor.copy(alpha = 0.14f),
                            Color.Transparent
                        ),
                        center = Offset(size.width * 0.78f - driftX * 0.6f, size.height * 0.72f - driftY),
                        radius = size.maxDimension * 0.50f
                    ),
                    radius = size.maxDimension * 0.50f,
                    center = Offset(size.width * 0.78f - driftX * 0.6f, size.height * 0.72f - driftY)
                )
            }
            .clickable(
                interactionSource = remember { MutableInteractionSource() },
                indication = null
            ) {
                if (immersiveActive) {
                    chromeVisible = !chromeVisible
                }
            }
            .testTag("synced_lyrics_view")
    ) {
        val isWideStudio = maxWidth >= 740.dp && maxWidth > maxHeight
        if (isWideStudio) {
            Row(
                horizontalArrangement = Arrangement.spacedBy(28.dp),
                modifier = Modifier
                    .fillMaxSize()
                    .windowInsetsPadding(WindowInsets.safeDrawing)
                    .padding(horizontal = 24.dp, vertical = 14.dp)
            ) {
                Column(
                    verticalArrangement = Arrangement.SpaceBetween,
                    horizontalAlignment = Alignment.CenterHorizontally,
                    modifier = Modifier
                        .weight(0.38f)
                        .fillMaxSize()
                        .verticalScroll(rememberScrollState())
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        LyricsHeaderActionChip(
                            icon = if (useSyncedMode && parsed.isSynced) Icons.Filled.Timer else Icons.AutoMirrored.Filled.Notes,
                            label = if (useSyncedMode && parsed.isSynced) "LRC" else "TXT",
                            selected = useSyncedMode && parsed.isSynced,
                            onClick = {
                                if (parsed.isSynced) useSyncedMode = !useSyncedMode
                            }
                        )
                        LyricsGlassIconButton(
                            icon = Icons.Filled.Close,
                            contentDescription = strings.closeBtn,
                            onClick = onClose,
                            modifier = Modifier.testTag("lyrics_close_button")
                        )
                    }

                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(12.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        TrackArtwork(
                            artworkResName = track.artworkResName,
                            artworkUrl = track.artworkUrl,
                            contentDescription = track.title,
                            shape = RoundedCornerShape(26.dp),
                            maxDecodeSizePx = 560,
                            modifier = Modifier
                                .size(196.dp)
                                .border(0.8.dp, Color.White.copy(alpha = 0.14f), RoundedCornerShape(26.dp))
                        )
                        Text(
                            text = track.title,
                            fontFamily = LyricsFontFamily,
                            fontSize = 21.sp,
                            fontWeight = FontWeight.Medium,
                            color = Color.White,
                            textAlign = TextAlign.Center,
                            maxLines = 2,
                            overflow = TextOverflow.Ellipsis
                        )
                        Text(
                            text = track.artist,
                            style = MaterialTheme.typography.bodyMedium,
                            color = Color.White.copy(alpha = 0.68f),
                            textAlign = TextAlign.Center,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                            LyricsGlassIconButton(
                                icon = Icons.Filled.Search,
                                contentDescription = strings.lyricsFindOnlineBtn,
                                isLoading = isSearchingOnline,
                                onClick = { onFindOnlineLyrics(true) },
                                modifier = Modifier.testTag("lyrics_find_online_icon_button")
                            )
                            LyricsGlassIconButton(
                                icon = Icons.Filled.Edit,
                                contentDescription = strings.lyricsEditBtn,
                                onClick = onEditLyrics
                            )
                        }
                    }

                    LyricsTransportDock(
                        progressFlow = progressFlow,
                        isPlaying = playbackState.isPlaying,
                        fallbackDurationMs = playbackState.durationMs,
                        animationsLevel = animationsLevel,
                        accentColor = luminousAccent,
                        visualizerEnabled = true,
                        visualizerStyle = visualizerStyle,
                        audioMeter = audioMeter,
                        audioMeterFlow = audioMeterFlow,
                        onTogglePlayPause = onTogglePlayPause,
                        onSkipPrevious = onSkipPrevious,
                        onSkipNext = onSkipNext,
                        onSeekTo = onSeekTo
                    )
                }

                LyricsEditorialScrollPane(
                    parsed = parsed,
                    activeLineIdx = activeLineIdx,
                    useSyncedMode = useSyncedMode,
                    isSearchingOnline = isSearchingOnline,
                    animationsLevel = animationsLevel,
                    luminousAccent = luminousAccent,
                    accentColor = accentColor,
                    safeScale = safeScale,
                    alignMode = alignMode,
                    centerAligned = centerAligned,
                    listState = listState,
                    userScrolledAway = userScrolledAway,
                    onSeekTo = onSeekTo,
                    onFindOnline = { onFindOnlineLyrics(true) },
                    onEditLyrics = onEditLyrics,
                    modifier = Modifier
                        .weight(0.62f)
                        .fillMaxSize()
                )
            }
            return@BoxWithConstraints
        }

        // Portrait Modern Editorial Lyrics Studio
        Column(
            modifier = Modifier
                .align(Alignment.Center)
                .widthIn(max = 640.dp)
                .fillMaxSize()
                .windowInsetsPadding(WindowInsets.safeDrawing)
                .padding(horizontal = 20.dp, vertical = 8.dp)
        ) {
            AnimatedVisibility(
                visible = showChrome,
                enter = fadeIn(tween(260)) + slideInVertically(tween(280, easing = VolnaMotion.FastDecelEase)) { -it / 2 },
                exit = fadeOut(tween(200)) + slideOutVertically(tween(240, easing = VolnaMotion.FastDecelEase)) { -it / 2 }
            ) {
                Column(
                    verticalArrangement = Arrangement.spacedBy(10.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(bottom = 6.dp)
                ) {
                    // Single clean floating header: Cover + Title/Artist + Collapse
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(12.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        val headerInt = remember { MutableInteractionSource() }
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier
                                .weight(1f)
                                .clip(RoundedCornerShape(18.dp))
                                .clickable(
                                    interactionSource = headerInt,
                                    indication = null,
                                    onClick = onClose
                                )
                                .padding(vertical = 4.dp)
                        ) {
                            TrackArtwork(
                                artworkResName = track.artworkResName,
                                artworkUrl = track.artworkUrl,
                                contentDescription = track.title,
                                shape = RoundedCornerShape(12.dp),
                                maxDecodeSizePx = 180,
                                modifier = Modifier
                                    .size(44.dp)
                                    .border(0.6.dp, Color.White.copy(alpha = 0.16f), RoundedCornerShape(12.dp))
                            )
                            Spacer(modifier = Modifier.width(12.dp))
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = track.title,
                                    fontFamily = LyricsFontFamily,
                                    fontSize = 16.sp,
                                    fontWeight = FontWeight.Medium,
                                    color = Color.White,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                                Text(
                                    text = track.artist,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = Color.White.copy(alpha = 0.65f),
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                            if (playbackState.isPlaying) {
                                Spacer(modifier = Modifier.width(8.dp))
                                CompactPlayingBars(
                                    isPlaying = true,
                                    color = luminousAccent
                                )
                            }
                        }

                        LyricsGlassIconButton(
                            icon = Icons.Filled.KeyboardArrowDown,
                            contentDescription = strings.closeBtn,
                            onClick = onClose,
                            modifier = Modifier.testTag("lyrics_close_button")
                        )
                    }

                    // Slim minimal utility row — short labels so nothing ever truncates to "..."
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        if (parsed.lines.isNotEmpty()) {
                            Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                LyricsHeaderActionChip(
                                    icon = Icons.Filled.Timer,
                                    label = "LRC",
                                    selected = useSyncedMode && parsed.isSynced,
                                    enabled = parsed.isSynced,
                                    onClick = { if (parsed.isSynced) useSyncedMode = true }
                                )
                                LyricsHeaderActionChip(
                                    icon = Icons.AutoMirrored.Filled.Notes,
                                    label = "TXT",
                                    selected = !useSyncedMode || !parsed.isSynced,
                                    onClick = { useSyncedMode = false }
                                )
                            }
                        } else {
                            Spacer(modifier = Modifier.width(1.dp))
                        }

                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            LyricsGlassIconButton(
                                icon = Icons.Filled.Search,
                                contentDescription = strings.lyricsFindOnlineBtn,
                                isLoading = isSearchingOnline,
                                visualSize = 38.dp,
                                onClick = { onFindOnlineLyrics(true) },
                                modifier = Modifier.testTag("lyrics_find_online_icon_button")
                            )
                            LyricsGlassIconButton(
                                icon = Icons.Filled.Edit,
                                contentDescription = strings.lyricsEditBtn,
                                visualSize = 38.dp,
                                onClick = onEditLyrics
                            )
                            LyricsGlassIconButton(
                                icon = if (immersiveActive) Icons.Filled.FullscreenExit else Icons.Filled.Fullscreen,
                                contentDescription = strings.lyricsImmersiveTitle,
                                selected = immersiveActive,
                                visualSize = 38.dp,
                                onClick = {
                                    immersiveActive = !immersiveActive
                                    chromeVisible = true
                                }
                            )
                        }
                    }
                }
            }

            // Pure editorial floating lyrics pane (zero boxes!)
            LyricsEditorialScrollPane(
                parsed = parsed,
                activeLineIdx = activeLineIdx,
                useSyncedMode = useSyncedMode,
                isSearchingOnline = isSearchingOnline,
                animationsLevel = animationsLevel,
                luminousAccent = luminousAccent,
                accentColor = accentColor,
                safeScale = safeScale,
                alignMode = alignMode,
                centerAligned = centerAligned,
                listState = listState,
                userScrolledAway = userScrolledAway,
                onSeekTo = onSeekTo,
                onFindOnline = { onFindOnlineLyrics(true) },
                onEditLyrics = onEditLyrics,
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth()
            )

            // Bottom floating wavy transport dock
            AnimatedVisibility(
                visible = showChrome,
                enter = fadeIn(tween(260)) + slideInVertically(tween(280, easing = VolnaMotion.FastDecelEase)) { it / 2 },
                exit = fadeOut(tween(200)) + slideOutVertically(tween(240, easing = VolnaMotion.FastDecelEase)) { it / 2 }
            ) {
                LyricsTransportDock(
                    progressFlow = progressFlow,
                    isPlaying = playbackState.isPlaying,
                    fallbackDurationMs = playbackState.durationMs,
                    animationsLevel = animationsLevel,
                    accentColor = luminousAccent,
                    visualizerEnabled = true,
                    visualizerStyle = visualizerStyle,
                    audioMeter = audioMeter,
                    audioMeterFlow = audioMeterFlow,
                    onTogglePlayPause = onTogglePlayPause,
                    onSkipPrevious = onSkipPrevious,
                    onSkipNext = onSkipNext,
                    onSeekTo = onSeekTo,
                    modifier = Modifier.padding(top = 8.dp, bottom = 4.dp)
                )
            }
        }
    }
}

@Composable
private fun LyricsEditorialScrollPane(
    parsed: com.example.player.ParsedLrc,
    activeLineIdx: Int,
    useSyncedMode: Boolean,
    isSearchingOnline: Boolean,
    animationsLevel: String,
    luminousAccent: Color,
    accentColor: Color,
    safeScale: Float,
    alignMode: TextAlign,
    centerAligned: Boolean,
    listState: androidx.compose.foundation.lazy.LazyListState,
    userScrolledAway: Boolean,
    onSeekTo: (Long) -> Unit,
    onFindOnline: () -> Unit,
    onEditLyrics: () -> Unit,
    modifier: Modifier = Modifier
) {
    val strings = rememberAppStrings()
    val coroutineScope = rememberCoroutineScope()

    Box(modifier = modifier) {
        if (parsed.lines.isEmpty()) {
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(14.dp, Alignment.CenterVertically),
                modifier = Modifier
                    .fillMaxSize()
                    .clickable(onClick = onEditLyrics)
                    .padding(28.dp)
            ) {
                if (isSearchingOnline) {
                    CircularProgressIndicator(
                        color = luminousAccent,
                        strokeWidth = 2.5.dp,
                        modifier = Modifier.size(36.dp)
                    )
                    Text(
                        text = strings.lyricsSearchingOnline,
                        fontFamily = LyricsFontFamily,
                        fontSize = 16.sp,
                        fontWeight = FontWeight.Normal,
                        color = Color.White.copy(alpha = 0.72f),
                        textAlign = TextAlign.Center
                    )
                } else {
                    Icon(
                        imageVector = Icons.Filled.GraphicEq,
                        contentDescription = null,
                        tint = luminousAccent.copy(alpha = 0.78f),
                        modifier = Modifier.size(44.dp)
                    )
                    Text(
                        text = strings.lyricsUnavailable,
                        fontFamily = LyricsFontFamily,
                        fontSize = 17.sp,
                        fontWeight = FontWeight.Normal,
                        color = Color.White.copy(alpha = 0.76f),
                        textAlign = TextAlign.Center
                    )
                    Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        FilledTonalButton(
                            onClick = onFindOnline,
                            shape = CircleShape,
                            modifier = Modifier.testTag("lyrics_find_online_button")
                        ) {
                            Icon(Icons.Filled.Search, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(strings.lyricsFindOnlineBtn)
                        }
                        LyricsGlassIconButton(
                            icon = Icons.Filled.Edit,
                            contentDescription = strings.lyricsEditBtn,
                            onClick = onEditLyrics
                        )
                    }
                }
            }
        } else {
            val lyricsFadeMask = remember {
                Brush.verticalGradient(
                    0.0f to Color.Transparent,
                    0.10f to Color.Black,
                    0.86f to Color.Black,
                    1.0f to Color.Transparent
                )
            }
            LazyColumn(
                state = listState,
                contentPadding = PaddingValues(top = 56.dp, bottom = 92.dp, start = 4.dp, end = 4.dp),
                verticalArrangement = Arrangement.spacedBy(24.dp),
                modifier = Modifier
                    .fillMaxSize()
                    .graphicsLayer(compositingStrategy = CompositingStrategy.Offscreen)
                    .drawWithContent {
                        drawContent()
                        drawRect(brush = lyricsFadeMask, blendMode = BlendMode.DstIn)
                    }
            ) {
                itemsIndexed(
                    items = parsed.lines,
                    key = { idx, line -> "${idx}_${line.timestampMs}" },
                    contentType = { _, _ -> "lyric_line" }
                ) { idx, line ->
                    val isCurrent = useSyncedMode && idx == activeLineIdx
                    val dist = if (useSyncedMode && activeLineIdx >= 0) abs(idx - activeLineIdx) else 0
                    val isPast = useSyncedMode && activeLineIdx >= 0 && idx < activeLineIdx

                    val targetScale = when {
                        !useSyncedMode -> 1f
                        isCurrent -> 1.045f
                        dist == 1 -> 0.98f
                        else -> 0.94f
                    }
                    val animatedScale by animateFloatAsState(
                        targetValue = if (animationsLevel == "minimal") 1f else targetScale,
                        animationSpec = spring(dampingRatio = 0.80f, stiffness = 240f),
                        label = "edLrcScale"
                    )
                    val targetAlpha = when {
                        !useSyncedMode -> 0.92f
                        isCurrent -> 1f
                        dist == 1 -> if (isPast) 0.42f else 0.58f
                        dist == 2 -> if (isPast) 0.28f else 0.36f
                        else -> 0.20f
                    }
                    val animatedAlpha by animateFloatAsState(
                        targetValue = targetAlpha,
                        animationSpec = tween(360),
                        label = "edLrcAlpha"
                    )
                    val animatedColor by animateColorAsState(
                        targetValue = when {
                            !useSyncedMode -> Color.White.copy(alpha = 0.92f)
                            isCurrent -> Color.White
                            else -> Color.White.copy(alpha = 0.84f)
                        },
                        animationSpec = tween(320),
                        label = "edLrcColor"
                    )

                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(12.dp))
                            .clickable(enabled = line.hasTimestamp) { onSeekTo(line.timestampMs) }
                            .drawBehind {
                                if (isCurrent) {
                                    drawCircle(
                                        brush = Brush.radialGradient(
                                            colors = listOf(
                                                accentColor.copy(alpha = 0.16f),
                                                Color.Transparent
                                            )
                                        ),
                                        radius = size.width * 0.48f,
                                        center = Offset(
                                            if (centerAligned) size.width * 0.5f else size.width * 0.22f,
                                            size.height * 0.5f
                                        )
                                    )
                                }
                            }
                            .padding(vertical = 4.dp, horizontal = 4.dp)
                            .graphicsLayer {
                                transformOrigin = TransformOrigin(if (centerAligned) 0.5f else 0f, 0.5f)
                                scaleX = animatedScale
                                scaleY = animatedScale
                                alpha = animatedAlpha
                            }
                    ) {
                        Text(
                            text = line.text,
                            fontFamily = LyricsFontFamily,
                            fontSize = ((if (isCurrent) 27f else 22.5f) * safeScale).sp,
                            lineHeight = ((if (isCurrent) 34f else 29f) * safeScale).sp,
                            fontWeight = if (isCurrent) FontWeight.SemiBold else FontWeight.Normal,
                            letterSpacing = if (isCurrent) (-0.4).sp else (-0.2).sp,
                            color = animatedColor,
                            textAlign = alignMode,
                            modifier = Modifier.fillMaxWidth()
                        )
                    }
                }
            }

            // Sync-back pill when user scrolls away from active lyric line
            androidx.compose.animation.AnimatedVisibility(
                visible = userScrolledAway && activeLineIdx >= 0,
                enter = fadeIn(tween(220)) + slideInVertically { it / 2 },
                exit = fadeOut(tween(180)) + slideOutVertically { it / 2 },
                modifier = Modifier
                    .align(Alignment.BottomCenter)
                    .padding(bottom = 14.dp)
            ) {
                Surface(
                    onClick = {
                        coroutineScope.launch {
                            val vh = listState.layoutInfo.viewportSize.height
                            val centerOffset = if (vh > 0) -(vh * 0.34f).toInt() else 0
                            listState.animateScrollToItem(activeLineIdx, scrollOffset = centerOffset)
                        }
                    },
                    shape = CircleShape,
                    color = Color.White.copy(alpha = 0.18f),
                    border = BorderStroke(0.8.dp, Color.White.copy(alpha = 0.22f)),
                    contentColor = Color.White
                ) {
                    Text(
                        text = strings.lyricsJumpToActiveBtn,
                        style = MaterialTheme.typography.labelLarge,
                        fontWeight = FontWeight.Medium,
                        modifier = Modifier.padding(horizontal = 16.dp, vertical = 9.dp)
                    )
                }
            }
        }
    }
}

@Composable
private fun LyricsHeaderActionChip(
    icon: ImageVector,
    label: String,
    selected: Boolean,
    onClick: () -> Unit,
    enabled: Boolean = true
) {
    val interaction = remember { MutableInteractionSource() }
    val corner = rememberMorphCornerDp(interaction, idleCorner = 20.dp, pressedCorner = 10.dp)
    val bg by animateColorAsState(
        targetValue = if (selected) Color.White.copy(alpha = 0.90f) else Color.White.copy(alpha = 0.12f),
        animationSpec = tween(220),
        label = "lrcChipBg"
    )
    val fg by animateColorAsState(
        targetValue = if (selected) Color(0xFF0E141B) else Color.White.copy(alpha = 0.85f),
        animationSpec = tween(220),
        label = "lrcChipFg"
    )
    Surface(
        onClick = onClick,
        enabled = enabled,
        interactionSource = interaction,
        shape = RoundedCornerShape(corner),
        color = bg,
        contentColor = fg,
        modifier = Modifier
            .alpha(if (enabled) 1f else 0.38f)
            .expressivePressBounce(interaction, pressedScale = 1.04f)
            .minimumInteractiveComponentSize()
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(5.dp),
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 7.dp)
        ) {
            Icon(icon, contentDescription = null, modifier = Modifier.size(15.dp))
            Text(
                text = label,
                style = MaterialTheme.typography.labelMedium,
                fontWeight = FontWeight.SemiBold,
                maxLines = 1
            )
        }
    }
}

@Composable
private fun LyricsGlassIconButton(
    icon: ImageVector,
    contentDescription: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    selected: Boolean = false,
    isLoading: Boolean = false,
    visualSize: androidx.compose.ui.unit.Dp = 42.dp
) {
    val interaction = remember { MutableInteractionSource() }
    val isPressed by interaction.collectIsPressedAsState()
    val corner by animateDpAsState(
        targetValue = if (isPressed) visualSize * 0.28f else visualSize / 2,
        animationSpec = VolnaMotion.ButtonCornerSpring,
        label = "lrcGlassIconCorner"
    )
    Box(
        contentAlignment = Alignment.Center,
        modifier = modifier
            .minimumInteractiveComponentSize()
            .expressivePressBounce(interaction, pressedScale = 1.05f)
            .clickable(
                interactionSource = interaction,
                enabled = !isLoading,
                indication = androidx.compose.material3.ripple(bounded = false, radius = visualSize / 2 + 4.dp),
                onClick = onClick
            )
    ) {
        Box(
            contentAlignment = Alignment.Center,
            modifier = Modifier
                .size(visualSize)
                .clip(RoundedCornerShape(corner))
                .background(
                    if (selected) Color.White.copy(alpha = 0.26f)
                    else Color.White.copy(alpha = 0.12f)
                )
                .border(0.6.dp, Color.White.copy(alpha = 0.16f), RoundedCornerShape(corner))
        ) {
            if (isLoading) {
                CircularProgressIndicator(
                    color = Color.White,
                    strokeWidth = 2.dp,
                    modifier = Modifier.size(17.dp)
                )
            } else {
                Icon(
                    imageVector = icon,
                    contentDescription = contentDescription,
                    tint = Color.White,
                    modifier = Modifier.size(19.dp)
                )
            }
        }
    }
}

@Composable
private fun LyricsTransportDock(
    progressFlow: StateFlow<PlaybackProgress>,
    isPlaying: Boolean,
    fallbackDurationMs: Long,
    animationsLevel: String,
    accentColor: Color,
    visualizerEnabled: Boolean,
    visualizerStyle: String,
    audioMeter: AudioMeterSnapshot,
    audioMeterFlow: StateFlow<AudioMeterSnapshot>?,
    onTogglePlayPause: () -> Unit,
    onSkipPrevious: () -> Unit,
    onSkipNext: () -> Unit,
    onSeekTo: (Long) -> Unit,
    modifier: Modifier = Modifier
) {
    val strings = rememberAppStrings()
    var lyricsSeekStickSignal by remember { mutableIntStateOf(0) }
    val prog by progressFlow.collectAsStateWithLifecycle()
    val liveMeter = if (visualizerEnabled && audioMeterFlow != null) {
        audioMeterFlow.collectAsStateWithLifecycle().value
    } else {
        audioMeter
    }
    val durationMs = prog.durationMs.takeIf { it > 0L } ?: fallbackDurationMs.coerceAtLeast(1L)
    val progress = (prog.positionMs.toFloat() / durationMs.toFloat()).coerceIn(0f, 1f)

    val playBg = lerp(Color.White, accentColor, 0.22f)
    val playFg = if (playBg.luminance() > 0.45f) Color(0xFF0E141B) else Color.White

    Column(modifier = modifier.fillMaxWidth()) {
        WavyProgressSeekBar(
            progress = progress,
            isPlaying = isPlaying,
            animationsLevel = animationsLevel,
            totalDurationMs = durationMs,
            visualizerEnabled = visualizerEnabled,
            visualizerStyle = visualizerStyle,
            audioMeter = liveMeter,
            activeColor = accentColor,
            secondaryColor = Color.White.copy(alpha = 0.72f),
            trackColor = Color.White.copy(alpha = 0.20f),
            stickMorphSignal = lyricsSeekStickSignal,
            onSeekFraction = { frac -> onSeekTo((frac * durationMs).toLong()) }
        )
        Row(
            horizontalArrangement = Arrangement.SpaceBetween,
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 2.dp)
        ) {
            Text(
                text = formatDuration(prog.positionMs),
                style = MaterialTheme.typography.labelSmall,
                color = Color.White.copy(alpha = 0.65f)
            )
            Text(
                text = formatDuration(durationMs),
                style = MaterialTheme.typography.labelSmall,
                color = Color.White.copy(alpha = 0.65f)
            )
        }
        Spacer(modifier = Modifier.height(10.dp))
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(16.dp, Alignment.CenterHorizontally),
            modifier = Modifier.fillMaxWidth()
        ) {
            val prevInt = remember { MutableInteractionSource() }
            val prevCorner = rememberMorphCornerDp(prevInt, idleCorner = 28.dp, pressedCorner = 14.dp)
            Surface(
                onClick = {
                    lyricsSeekStickSignal++
                    onSkipPrevious()
                },
                interactionSource = prevInt,
                shape = RoundedCornerShape(prevCorner),
                color = Color.White.copy(alpha = 0.14f),
                contentColor = Color.White,
                modifier = Modifier
                    .size(54.dp)
                    .expressivePressBounce(prevInt, 1.05f)
                    .minimumInteractiveComponentSize()
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Icon(Icons.Filled.SkipPrevious, contentDescription = strings.prevTrackCd, modifier = Modifier.size(24.dp))
                }
            }

            val playInt = remember { MutableInteractionSource() }
            val playCorner = rememberMorphCornerDp(
                playInt,
                idleCorner = if (isPlaying) 20.dp else 32.dp,
                pressedCorner = 16.dp
            )
            val playWidth by animateDpAsState(
                targetValue = if (isPlaying) 104.dp else 88.dp,
                animationSpec = VolnaMotion.ButtonCornerSpring,
                label = "lyricsPlayMorphWidth"
            )
            Surface(
                onClick = onTogglePlayPause,
                interactionSource = playInt,
                shape = RoundedCornerShape(playCorner),
                color = playBg,
                contentColor = playFg,
                modifier = Modifier
                    .size(width = playWidth, height = 60.dp)
                    .expressivePressBounce(playInt, 1.04f)
                    .minimumInteractiveComponentSize()
            ) {
                Box(contentAlignment = Alignment.Center) {
                    PlayPauseMorphIcon(
                        isPlaying = isPlaying,
                        tint = playFg,
                        size = 28.dp,
                        contentDescription = if (isPlaying) strings.pauseCd else strings.playCd
                    )
                }
            }

            val nextInt = remember { MutableInteractionSource() }
            val nextCorner = rememberMorphCornerDp(nextInt, idleCorner = 28.dp, pressedCorner = 14.dp)
            Surface(
                onClick = {
                    lyricsSeekStickSignal++
                    onSkipNext()
                },
                interactionSource = nextInt,
                shape = RoundedCornerShape(nextCorner),
                color = Color.White.copy(alpha = 0.14f),
                contentColor = Color.White,
                modifier = Modifier
                    .size(54.dp)
                    .expressivePressBounce(nextInt, 1.05f)
                    .minimumInteractiveComponentSize()
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Icon(Icons.Filled.SkipNext, contentDescription = strings.nextTrackCd, modifier = Modifier.size(24.dp))
                }
            }
        }
    }
}
