package com.example.ui.screens

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.FolderOpen
import androidx.compose.material.icons.filled.GraphicEq
import androidx.compose.material.icons.filled.HighQuality
import androidx.compose.material.icons.filled.History
import androidx.compose.material.icons.filled.LocalFireDepartment
import androidx.compose.material.icons.filled.MoreVert
import androidx.compose.material.icons.filled.MusicNote
import androidx.compose.material.icons.filled.NightsStay
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Shuffle
import androidx.compose.material.icons.filled.Waves
import androidx.compose.material.icons.outlined.FavoriteBorder
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.material3.pulltorefresh.PullToRefreshBox
import androidx.compose.material3.pulltorefresh.rememberPullToRefreshState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.lerp
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.zIndex
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.graphics.shapes.Morph
import androidx.graphics.shapes.RoundedPolygon
import com.example.data.model.LibraryFilter
import com.example.data.model.PlaybackUiState
import com.example.data.model.Playlist
import com.example.data.model.SmartMixType
import com.example.data.model.SpotifyAuthState
import com.example.data.model.Track
import com.example.player.BluetoothAudioDeviceInfo
import com.example.ui.components.AccountAvatarButton
import com.example.ui.components.AnimatedMorphingShapeRibbon
import com.example.ui.components.BluetoothBatteryChip
import com.example.ui.components.CompactPlayingBars
import com.example.ui.components.ExpressiveFilterGroup
import com.example.ui.components.FormatBadge
import com.example.ui.components.LiveAnimatedWaveBadge
import com.example.ui.components.LocalBottomOverlayPadding
import com.example.ui.components.LocalHapticsEnabled
import com.example.ui.components.SourceStatusIcon
import com.example.ui.components.SparklingLikeButton
import com.example.ui.components.TrackArtwork
import com.example.ui.components.TrackListRow
import com.example.ui.components.expressivePressBounce
import com.example.ui.components.formatDuration
import com.example.ui.components.rememberMorphCornerDp
import com.example.ui.i18n.rememberAppStrings
import com.example.data.local.DEFAULT_HOME_SECTIONS
import com.example.ui.components.LastWaveMorphingShapeLoader
import com.example.ui.theme.ExpressivePolygons
import com.example.ui.theme.MorphPathBuffer
import com.example.ui.theme.PolygonShape
import com.example.ui.theme.VolnaMotion
import com.example.ui.theme.volnaStaggeredReveal
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Locale
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin

private val LOSSLESS_FORMATS = setOf("FLAC", "WAV", "OPUS", "ALAC")

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HomeScreen(
    tracks: List<Track>,
    downloadedTracks: List<Track>,
    likedTracks: List<Track>,
    recentTracks: List<Track>,
    mostPlayedTracks: List<Track>,
    playlists: List<Playlist>,
    selectedFilter: LibraryFilter,
    playbackState: PlaybackUiState,
    authState: SpotifyAuthState,
    offlineOnlyMode: Boolean,
    onSelectFilter: (LibraryFilter) -> Unit,
    onPlayTrack: (Track, List<Track>) -> Unit,
    onOpenPlaylist: (Playlist) -> Unit,
    onOpenLikedCollection: () -> Unit,
    onShuffleAll: () -> Unit,
    onPlayOfflineCollection: () -> Unit,
    onLikeTrack: (Track) -> Unit,
    onDownloadTrack: (Track) -> Unit,
    onOpenTrackActions: (Track) -> Unit,
    onImportAudioClick: () -> Unit,
    onOpenEqualizer: () -> Unit,
    onOpenSettings: () -> Unit,
    onOpenAccountMenu: () -> Unit,
    modifier: Modifier = Modifier,
    blurEnabled: Boolean = false,
    bluetoothInfo: BluetoothAudioDeviceInfo = BluetoothAudioDeviceInfo(),
    onBluetoothChipClick: () -> Unit = {},
    onOpenSmartMix: (SmartMixType) -> Unit = {},
    onOpenVersionDialog: () -> Unit = {},
    onAddToQueueNext: (Track) -> Unit = {},
    collageTemplate: String = "cosmic_swirl",
    autoSwitchCollage: Boolean = false,
    smoothCornersEnabled: Boolean = true,
    animationsLevel: String = "expressive",
    isAmbientActive: Boolean = true,
    showBetaBadge: Boolean = false,
    staggeredAnimations: Boolean = false,
    customDisplayName: String = "",
    customAvatarUri: String? = null,
    visibleHomeSections: Set<String> = DEFAULT_HOME_SECTIONS,
    onStartInfiniteRadio: () -> Unit = onShuffleAll,
    onPlayMoodOrGenreRadio: (query: String, label: String) -> Unit = { _, _ -> onShuffleAll() },
    onRefreshFeed: (() -> Unit)? = null
) {
    val strings = rememberAppStrings()
    val bottomOverlayPadding = LocalBottomOverlayPadding.current
    val haptics = LocalHapticFeedback.current
    val hapticsEnabled = LocalHapticsEnabled.current
    val ambientAnimations = animationsLevel != "minimal" && isAmbientActive

    val hapticTap = remember(haptics, hapticsEnabled) {
        { if (hapticsEnabled) haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove) }
    }

    val greetingText = remember(strings) {
        val hour = Calendar.getInstance().get(Calendar.HOUR_OF_DAY)
        when (hour) {
            in 5..11 -> strings.greetingMorning
            in 12..17 -> strings.greetingDay
            in 18..22 -> strings.greetingEvening
            else -> strings.greetingNight
        }
    }

    val effectiveCollageTemplate = remember(collageTemplate, autoSwitchCollage) {
        if (!autoSwitchCollage) {
            collageTemplate
        } else {
            val hour = Calendar.getInstance().get(Calendar.HOUR_OF_DAY)
            when (hour) {
                in 5..11 -> "wave_mosaic"
                in 12..17 -> "bento_grid"
                in 18..21 -> "cosmic_swirl"
                else -> "vinyl_stack"
            }
        }
    }

    val allowedTrackIds = remember(tracks) {
        tracks.asSequence().map { it.id }.toHashSet()
    }

    val filteredMostPlayed = remember(mostPlayedTracks, allowedTrackIds, selectedFilter) {
        if (selectedFilter == LibraryFilter.ALL) mostPlayedTracks
        else mostPlayedTracks.filter { it.id in allowedTrackIds }
    }

    val filteredRecent = remember(recentTracks, allowedTrackIds, selectedFilter) {
        if (selectedFilter == LibraryFilter.ALL) recentTracks
        else recentTracks.filter { it.id in allowedTrackIds }
    }

    val filteredPlaylists = remember(playlists, selectedFilter, authState.isConnected) {
        val base = when (selectedFilter) {
            LibraryFilter.ALL, LibraryFilter.OFFLINE -> playlists
            LibraryFilter.LOCAL -> playlists.filter { !it.isSpotifySynced }
            LibraryFilter.SPOTIFY -> playlists.filter { it.isSpotifySynced }
        }
        if (selectedFilter == LibraryFilter.ALL && authState.isConnected) {
            base.sortedByDescending { if (it.id == "sp_pl_top_tracks") 2 else if (it.isSpotifySynced) 1 else 0 }
        } else {
            base
        }
    }

    val losslessTracks = remember(tracks, downloadedTracks, likedTracks, recentTracks, selectedFilter) {
        val base = if (selectedFilter == LibraryFilter.ALL) {
            (tracks + downloadedTracks + likedTracks + recentTracks).distinctBy { it.id }
        } else {
            tracks
        }
        base.filter {
            it.audioFormat.uppercase() in LOSSLESS_FORMATS ||
                it.sampleRateHz >= 48000
        }
    }

    val collageKey = remember(tracks, selectedFilter) {
        tracks.asSequence().map { it.id }.sorted().joinToString(",")
    }
    val collageTracks = remember(collageKey, selectedFilter) {
        tracks.sortedBy { it.id }.take(5)
    }
    val cardCornerDp = if (smoothCornersEnabled) 18.dp else 11.dp
    val roundedCoverShape = remember(cardCornerDp) { RoundedCornerShape(cardCornerDp) }
    val mostPlayedCardShape = remember { RoundedCornerShape(18.dp) }
    val recentCardShape = remember { RoundedCornerShape(18.dp) }
    val playlistCardShape = remember { RoundedCornerShape(22.dp) }
    val playCountBadgeShape = remember { RoundedCornerShape(10.dp) }
    val cookie8BadgeShape = remember { PolygonShape(ExpressivePolygons.Cookie8, rotationDegrees = 10f) }
    val dailyMixTracks = remember(tracks) { tracks.take(5) }
    val remainingTracks = remember(tracks) { if (tracks.size > 5) tracks.drop(5) else emptyList() }
    val homeFilterOptions = remember(strings) {
        listOf(
            LibraryFilter.ALL to strings.filterAll,
            LibraryFilter.OFFLINE to strings.filterOffline,
            LibraryFilter.LOCAL to strings.filterLocal,
            LibraryFilter.SPOTIFY to strings.filterSpotify
        )
    }

    BoxWithConstraints(
        modifier = modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
    ) {
        val gridColumns = when {
            maxWidth >= 840.dp -> 4
            maxWidth >= 540.dp -> 2
            else -> 1
        }
        val mixesPerRow = if (gridColumns >= 4) 4 else 2
        val gridTrackShape = remember(cardCornerDp) { RoundedCornerShape(cardCornerDp) }
        val chunkedRemaining = remember(remainingTracks, gridColumns) {
            if (gridColumns > 1) remainingTracks.chunked(gridColumns) else emptyList()
        }

        val homeListState = androidx.compose.foundation.lazy.rememberLazyListState()
        val refreshScope = rememberCoroutineScope()
        val pullState = rememberPullToRefreshState()
        var isRefreshing by remember { mutableStateOf(false) }
        var selectedMood by remember { mutableStateOf("all") }

        val formattedDateUpper = remember(strings.isEnglish) {
            val locale = if (strings.isEnglish) Locale.US else Locale("ru", "RU")
            val pattern = if (strings.isEnglish) "EEEE, MMMM d" else "EEEE, d MMMM"
            SimpleDateFormat(pattern, locale).format(Calendar.getInstance().time).uppercase(locale)
        }

        val moodOptions = remember(strings.isEnglish) {
            if (strings.isEnglish) {
                listOf(
                    "all" to "All",
                    "chill" to "Relax",
                    "energy" to "Energy",
                    "party" to "Party",
                    "workout" to "Workout",
                    "happy" to "Happy",
                    "drive" to "On the road"
                )
            } else {
                listOf(
                    "all" to "Все",
                    "chill" to "Релакс",
                    "energy" to "Заряд энергии",
                    "party" to "Вечеринка",
                    "workout" to "Тренировка",
                    "happy" to "Весёлая",
                    "drive" to "В дороге"
                )
            }
        }

        PullToRefreshBox(
            isRefreshing = isRefreshing,
            onRefresh = {
                if (!isRefreshing) {
                    isRefreshing = true
                    hapticTap()
                    onRefreshFeed?.invoke()
                    refreshScope.launch {
                        delay(1100L)
                        isRefreshing = false
                    }
                }
            },
            state = pullState,
            indicator = {
                val showIndicator = isRefreshing || pullState.distanceFraction > 0.04f
                if (showIndicator) {
                    Box(
                        modifier = Modifier
                            .align(Alignment.TopCenter)
                            .padding(top = 12.dp)
                            .graphicsLayer {
                                val pullPx = (pullState.distanceFraction.coerceIn(0f, 1.4f) * 64.dp.toPx())
                                translationY = if (isRefreshing) 28.dp.toPx() else (pullPx - 28.dp.toPx()).coerceAtLeast(0f)
                                val scale = if (isRefreshing) 1f else pullState.distanceFraction.coerceIn(0.4f, 1f)
                                scaleX = scale
                                scaleY = scale
                                alpha = if (isRefreshing) 1f else pullState.distanceFraction.coerceIn(0f, 1f)
                            }
                    ) {
                        LastWaveMorphingShapeLoader(
                            size = 46.dp,
                            progress = if (isRefreshing) null else pullState.distanceFraction,
                            contentDescriptionText = if (strings.isEnglish) "Refreshing feed" else "Обновление ленты"
                        )
                    }
                }
            },
            modifier = Modifier.fillMaxSize()
        ) {
        LazyColumn(
            state = homeListState,
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(bottom = bottomOverlayPadding + 16.dp)
        ) {
        // 1. Pixel Player-style Top Bar: Status Pill on Left + Action Circles & Account Avatar on Right
        item(key = "home_top_bar", contentType = "top_bar") {
            val versionBadgeInteraction = remember { MutableInteractionSource() }
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(start = 16.dp, end = 12.dp, top = 12.dp, bottom = 6.dp)
            ) {
                run {
                    val badgeSurfaceColor = lerp(
                        MaterialTheme.colorScheme.surfaceContainerHigh,
                        MaterialTheme.colorScheme.primaryContainer,
                        0.28f
                    )
                    Surface(
                        onClick = {
                            hapticTap()
                            onOpenVersionDialog()
                        },
                        interactionSource = versionBadgeInteraction,
                        shape = CircleShape,
                        color = badgeSurfaceColor,
                        contentColor = MaterialTheme.colorScheme.onSurface,
                        border = BorderStroke(
                            width = 1.dp,
                            color = MaterialTheme.colorScheme.primary.copy(alpha = 0.24f)
                        ),
                        modifier = Modifier
                            .expressivePressBounce(versionBadgeInteraction, pressedScale = 1.045f)
                            .minimumInteractiveComponentSize()
                            .testTag("home_version_badge")
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier.padding(start = 7.dp, end = 13.dp, top = 6.dp, bottom = 6.dp)
                        ) {
                            LiveAnimatedWaveBadge(
                                isAnimated = ambientAnimations,
                                badgeSize = 24.dp,
                                waveColor = MaterialTheme.colorScheme.primary,
                                secondaryWaveColor = MaterialTheme.colorScheme.tertiary,
                                containerColor = MaterialTheme.colorScheme.primaryContainer
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = when {
                                    offlineOnlyMode -> strings.statusOfflineActive
                                    authState.isConnected -> "${strings.statusSpotifyConnectedPrefix}${authState.userDisplayName ?: "OK"}"
                                    showBetaBadge -> strings.appBetaBadge
                                    else -> strings.appName
                                },
                                style = MaterialTheme.typography.labelLarge,
                                fontWeight = FontWeight.SemiBold,
                                color = MaterialTheme.colorScheme.onSurface,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    }
                }

                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    TopActionCircleButton(
                        icon = Icons.Filled.FolderOpen,
                        contentDescription = strings.actionFiles,
                        tapTiltDegrees = -18f,
                        onClick = {
                            hapticTap()
                            onImportAudioClick()
                        },
                        modifier = Modifier.testTag("quick_import_button")
                    )
                    TopActionCircleButton(
                        icon = Icons.Filled.GraphicEq,
                        contentDescription = strings.actionEqualizerShort,
                        tapTiltDegrees = 22f,
                        spinOnTap = true,
                        onClick = {
                            hapticTap()
                            onOpenEqualizer()
                        },
                        modifier = Modifier.testTag("quick_eq_button")
                    )
                    AccountAvatarButton(
                        authState = authState,
                        offlineOnlyMode = offlineOnlyMode,
                        customDisplayName = customDisplayName,
                        customAvatarUri = customAvatarUri,
                        animationsLevel = animationsLevel,
                        onClick = {
                            hapticTap()
                            onOpenAccountMenu()
                        },
                        modifier = Modifier.testTag("home_account_button")
                    )
                }
            }
        }

        if (bluetoothInfo.isConnected) {
            item(key = "home_bluetooth_chip", contentType = "bluetooth_chip") {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 2.dp)
                ) {
                    BluetoothBatteryChip(
                        btInfo = bluetoothInfo,
                        onClick = {
                            hapticTap()
                            onBluetoothChipClick()
                        }
                    )
                }
            }
        }

        // 2. Crisp Open-Canvas Editorial Hero: "Ваш микс" + Living Shapes + Morphing Buttons
        item(key = "home_hero_header", contentType = "hero_header") {
            val cs = MaterialTheme.colorScheme
            val shuffleInteraction = remember { MutableInteractionSource() }
            val shufflePressed by shuffleInteraction.collectIsPressedAsState()
            val shuffleMorph = remember { Morph(ExpressivePolygons.SoftCircle, ExpressivePolygons.Cookie8) }
            val shufflePathBuffer = remember { MorphPathBuffer() }
            val shuffleMorphProgress by animateFloatAsState(
                targetValue = if (shufflePressed) 1f else 0.22f,
                animationSpec = VolnaMotion.MorphShapeSpring,
                label = "homeShuffleShapeMorph"
            )
            val shuffleRotDeg by animateFloatAsState(
                targetValue = if (shufflePressed) 36f else 0f,
                animationSpec = VolnaMotion.IconTiltSpring,
                label = "homeShuffleRot"
            )

            val playInteraction = remember { MutableInteractionSource() }
            val playPressed by playInteraction.collectIsPressedAsState()
            val playMorph = remember { Morph(ExpressivePolygons.Clover4, ExpressivePolygons.SoftBurst10) }
            val playPathBuffer = remember { MorphPathBuffer() }
            val playMorphProgress by animateFloatAsState(
                targetValue = if (playPressed) 1f else 0.14f,
                animationSpec = VolnaMotion.MorphShapeSpring,
                label = "homePlayShapeMorph"
            )
            val playRotDeg by animateFloatAsState(
                targetValue = if (playPressed) 22f else 0f,
                animationSpec = VolnaMotion.IconTiltSpring,
                label = "homePlayRot"
            )

            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 18.dp, vertical = 6.dp)
            ) {
                Text(
                    text = "$formattedDateUpper  •  $greetingText",
                    style = MaterialTheme.typography.labelSmall.copy(
                        letterSpacing = 1.0.sp,
                        fontWeight = FontWeight.Medium
                    ),
                    color = cs.primary.copy(alpha = 0.90f),
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Spacer(modifier = Modifier.height(6.dp))
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier
                            .weight(1f)
                            .padding(end = 10.dp)
                    ) {
                        Text(
                            text = remember(strings.heroMixTitle) { strings.heroMixTitle.replace('\n', ' ') },
                            style = MaterialTheme.typography.displayLarge.copy(
                                fontSize = 31.sp,
                                lineHeight = 35.sp,
                                fontWeight = FontWeight.Medium,
                                letterSpacing = (-0.8).sp
                            ),
                            color = cs.onBackground,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        Spacer(modifier = Modifier.height(8.dp))
                        AnimatedMorphingShapeRibbon(
                            isAnimated = ambientAnimations,
                            itemSize = 24.dp,
                            interactive = true
                        )
                    }

                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        val shuffleBg = cs.secondaryContainer
                        val shuffleFg = cs.onSecondaryContainer
                        Box(
                            contentAlignment = Alignment.Center,
                            modifier = Modifier
                                .size(50.dp)
                                .expressivePressBounce(shuffleInteraction, pressedScale = 1.06f)
                                .minimumInteractiveComponentSize()
                                .drawBehind {
                                    val p = shufflePathBuffer.build(
                                        morph = shuffleMorph,
                                        progress = shuffleMorphProgress,
                                        width = size.width,
                                        height = size.height,
                                        rotationDegrees = shuffleRotDeg
                                    )
                                    drawPath(path = p, color = shuffleBg)
                                }
                                .clickable(
                                    interactionSource = shuffleInteraction,
                                    indication = androidx.compose.material3.ripple(bounded = false, radius = 26.dp),
                                    onClick = {
                                        hapticTap()
                                        onShuffleAll()
                                    }
                                )
                                .testTag("quick_shuffle_button")
                        ) {
                            Icon(
                                imageVector = Icons.Filled.Shuffle,
                                contentDescription = strings.actionMix,
                                tint = shuffleFg,
                                modifier = Modifier.size(22.dp)
                            )
                        }

                        val playBg = cs.primary
                        val playFg = cs.onPrimary
                        Box(
                            contentAlignment = Alignment.Center,
                            modifier = Modifier
                                .size(60.dp)
                                .expressivePressBounce(playInteraction, pressedScale = 1.06f)
                                .minimumInteractiveComponentSize()
                                .drawBehind {
                                    val p = playPathBuffer.build(
                                        morph = playMorph,
                                        progress = playMorphProgress,
                                        width = size.width,
                                        height = size.height,
                                        rotationDegrees = playRotDeg
                                    )
                                    drawPath(path = p, color = playBg)
                                }
                                .clickable(
                                    interactionSource = playInteraction,
                                    indication = androidx.compose.material3.ripple(bounded = false, radius = 32.dp),
                                    onClick = {
                                        hapticTap()
                                        val first = collageTracks.firstOrNull() ?: tracks.firstOrNull()
                                        if (first != null) onPlayTrack(first, tracks.ifEmpty { collageTracks })
                                        else onStartInfiniteRadio()
                                    }
                                )
                                .testTag("home_hero_play_button")
                        ) {
                            Icon(
                                imageVector = Icons.Filled.PlayArrow,
                                contentDescription = strings.playCd,
                                tint = playFg,
                                modifier = Modifier.size(28.dp)
                            )
                        }
                    }
                }
            }
        }

        // 3. Open-Canvas Sculpted Floating Artwork Collage (zero boxes!)
        if (collageTracks.isNotEmpty()) {
            item(key = "home_hero_collage", contentType = "hero_collage") {
                Box(
                    contentAlignment = Alignment.Center,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    HeroArtworkCollage(
                        tracks = collageTracks,
                        template = effectiveCollageTemplate,
                        smoothCorners = smoothCornersEnabled,
                        animationsLevel = if (isAmbientActive) animationsLevel else "minimal",
                        onTrackClick = { track ->
                            hapticTap()
                            onPlayTrack(track, collageTracks)
                        },
                        modifier = Modifier
                            .widthIn(max = 520.dp)
                            .padding(horizontal = 12.dp, vertical = 2.dp)
                    )
                }
            }
        }

        // 4. Living Dual-Sine Wave Divider (softly breathes even on pause)
        item(key = "home_living_wave_divider", contentType = "wave_divider") {
            HomeLivingWaveRibbon(
                isPlaying = playbackState.isPlaying,
                animationsLevel = if (isAmbientActive) animationsLevel else "minimal",
                primaryColor = MaterialTheme.colorScheme.primary,
                secondaryColor = MaterialTheme.colorScheme.tertiary,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp, vertical = 6.dp)
                    .height(22.dp)
            )
        }

        // 5. Four Living Morphing Polygon Quick-Action Emblems (open canvas — NO AI boxes!)
        if ("quick_access" in visibleHomeSections || "infinite_radio" in visibleHomeSections) {
            item(key = "home_morphing_quick_actions", contentType = "morph_quick_actions") {
                val quickAmbientActive = ambientAnimations && playbackState.isPlaying
                val sharedAmbientRot = if (quickAmbientActive) {
                    val inf = rememberInfiniteTransition(label = "quickActionsSharedAmbient")
                    inf.animateFloat(
                        initialValue = 0f,
                        targetValue = 360f,
                        animationSpec = infiniteRepeatable(
                            animation = tween(durationMillis = 22000, easing = LinearEasing),
                            repeatMode = RepeatMode.Restart
                        ),
                        label = "quickActionsSharedRot"
                    ).value
                } else {
                    0f
                }
                Row(
                    horizontalArrangement = Arrangement.SpaceEvenly,
                    verticalAlignment = Alignment.Top,
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 10.dp, vertical = 8.dp)
                ) {
                    SculptedQuickAction(
                        label = if (strings.isEnglish) "Liked" else "Любимые",
                        badge = "${likedTracks.size}",
                        icon = Icons.Filled.Favorite,
                        idlePolygon = ExpressivePolygons.Clover4,
                        pressedPolygon = ExpressivePolygons.SoftBurst10,
                        containerColor = Color(0xFF214A70),
                        iconTint = Color(0xFFB5DAFF),
                        ambientRotationDeg = sharedAmbientRot,
                        onClick = {
                            hapticTap()
                            onOpenLikedCollection()
                        },
                        modifier = Modifier.weight(1f)
                    )
                    SculptedQuickAction(
                        label = if (strings.isEnglish) "Radio" else "Радио",
                        badge = if (strings.isEnglish) "Flow" else "Поток",
                        icon = Icons.Filled.Waves,
                        idlePolygon = ExpressivePolygons.SoftBurst10,
                        pressedPolygon = ExpressivePolygons.Cookie8,
                        containerColor = Color(0xFF433262),
                        iconTint = Color(0xFFE5CCFF),
                        ambientRotationDeg = -sharedAmbientRot * 0.85f,
                        onClick = {
                            hapticTap()
                            onStartInfiniteRadio()
                        },
                        modifier = Modifier
                            .weight(1f)
                            .testTag("home_infinite_radio_card")
                    )
                    SculptedQuickAction(
                        label = if (strings.isEnglish) "Discover" else "Новинки",
                        badge = if (strings.isEnglish) "Mix" else "Микс",
                        icon = Icons.Filled.AutoAwesome,
                        idlePolygon = ExpressivePolygons.Cookie8,
                        pressedPolygon = ExpressivePolygons.Clover4,
                        containerColor = Color(0xFF174F49),
                        iconTint = Color(0xFF96F0DE),
                        ambientRotationDeg = sharedAmbientRot * 0.75f,
                        onClick = {
                            hapticTap()
                            onOpenSmartMix(SmartMixType.RECENTLY_ADDED)
                        },
                        modifier = Modifier.weight(1f)
                    )
                    SculptedQuickAction(
                        label = if (strings.isEnglish) "Offline" else "Офлайн",
                        badge = "${downloadedTracks.size}",
                        icon = Icons.Filled.HighQuality,
                        idlePolygon = ExpressivePolygons.GemDiamond,
                        pressedPolygon = ExpressivePolygons.Squircle,
                        containerColor = Color(0xFF534022),
                        iconTint = Color(0xFFF6D99A),
                        ambientRotationDeg = -sharedAmbientRot * 0.6f,
                        onClick = {
                            hapticTap()
                            onPlayOfflineCollection()
                        },
                        modifier = Modifier.weight(1f)
                    )
                }
            }
        }

        // 4. Quick Source Filter Chips (All / Offline / Local / Spotify)
        item(key = "home_filters", contentType = "filter_group") {
            ExpressiveFilterGroup(
                options = homeFilterOptions,
                selected = selectedFilter,
                onSelect = onSelectFilter,
                modifier = Modifier.padding(top = 4.dp, bottom = 6.dp)
            )
        }

        // 5. Pixel Player Unified DAILY MIX Card
        if (tracks.isEmpty()) {
            item(key = "home_empty_state", contentType = "empty_state") {
                Card(
                    colors = CardDefaults.cardColors(
                        containerColor = MaterialTheme.colorScheme.surfaceContainerLow
                    ),
                    shape = RoundedCornerShape(24.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 8.dp)
                ) {
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(24.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Filled.MusicNote,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.size(40.dp)
                        )
                        Spacer(modifier = Modifier.height(10.dp))
                        Text(
                            text = strings.emptyCategoryTitle,
                            style = MaterialTheme.typography.titleMedium,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = strings.emptyCategorySubtitle,
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        Spacer(modifier = Modifier.height(12.dp))
                        Row(
                            horizontalArrangement = Arrangement.spacedBy(10.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            val primaryCtaInt = remember { MutableInteractionSource() }
                            val primaryCtaCorner = rememberMorphCornerDp(primaryCtaInt, 22.dp, 12.dp, label = "homeEmptyCtaCorner")
                            Button(
                                onClick = {
                                    if (selectedFilter == LibraryFilter.SPOTIFY) onOpenAccountMenu()
                                    else onImportAudioClick()
                                },
                                interactionSource = primaryCtaInt,
                                shape = RoundedCornerShape(primaryCtaCorner),
                                modifier = Modifier.expressivePressBounce(primaryCtaInt)
                            ) {
                                Text(
                                    text = if (selectedFilter == LibraryFilter.SPOTIFY) {
                                        strings.connectSpotifyBtn
                                    } else {
                                        strings.actionFiles
                                    }
                                )
                            }
                            if (selectedFilter != LibraryFilter.ALL) {
                                val resetInt = remember { MutableInteractionSource() }
                                val resetCorner = rememberMorphCornerDp(resetInt, 22.dp, 12.dp, label = "homeEmptyResetCorner")
                                OutlinedButton(
                                    onClick = { onSelectFilter(LibraryFilter.ALL) },
                                    interactionSource = resetInt,
                                    shape = RoundedCornerShape(resetCorner),
                                    modifier = Modifier
                                        .expressivePressBounce(resetInt)
                                        .testTag("home_reset_filter_button")
                                ) {
                                    Text(strings.filterResetBtn)
                                }
                            }
                        }
                    }
                }
            }
        } else {
            item(key = "home_daily_mix", contentType = "daily_mix") {
                val dailyMixBannerInteraction = remember { MutableInteractionSource() }
                val rowArtShape = remember(cardCornerDp) { RoundedCornerShape(10.dp) }
                val cs = MaterialTheme.colorScheme
                val bannerBrush = remember(cs.primaryContainer, cs.tertiaryContainer) {
                    Brush.horizontalGradient(
                        colors = listOf(
                            cs.primaryContainer.copy(alpha = 0.92f),
                            cs.tertiaryContainer.copy(alpha = 0.72f)
                        )
                    )
                }
                val emblemColor = cs.primary
                Surface(
                    shape = RoundedCornerShape(26.dp),
                    color = cs.surfaceContainerLow,
                    border = BorderStroke(1.dp, cs.primary.copy(alpha = 0.14f)),
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 8.dp)
                ) {
                    Column(modifier = Modifier.fillMaxWidth()) {
                        // Top Gradient Header
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .background(bannerBrush)
                                .expressivePressBounce(dailyMixBannerInteraction, pressedScale = 1.012f)
                                .clickable(
                                    interactionSource = dailyMixBannerInteraction,
                                    indication = null,
                                    onClick = {
                                        hapticTap()
                                        onPlayTrack(tracks.first(), tracks)
                                    }
                                )
                                .padding(horizontal = 16.dp, vertical = 14.dp)
                                .testTag("daily_mix_banner")
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(12.dp),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                val emblemAngle = remember { androidx.compose.runtime.mutableFloatStateOf(10f) }
                                androidx.compose.runtime.LaunchedEffect(ambientAnimations, playbackState.isPlaying) {
                                    if (!ambientAnimations || !playbackState.isPlaying) return@LaunchedEffect
                                    var lastFrameMs = androidx.compose.runtime.withFrameMillis { it }
                                    while (true) {
                                        val nowMs = androidx.compose.runtime.withFrameMillis { it }
                                        val dtSec = ((nowMs - lastFrameMs).coerceIn(0L, 64L)) / 1000f
                                        lastFrameMs = nowMs
                                        emblemAngle.floatValue = (emblemAngle.floatValue + dtSec * 22.5f) % 360f
                                    }
                                }
                                Box(
                                    contentAlignment = Alignment.Center,
                                    modifier = Modifier.size(46.dp)
                                ) {
                                    Box(
                                        modifier = Modifier
                                            .size(44.dp)
                                            .graphicsLayer {
                                                rotationZ = emblemAngle.floatValue
                                                clip = true
                                                shape = cookie8BadgeShape
                                            }
                                            .background(emblemColor)
                                    )
                                    Icon(
                                        imageVector = Icons.Filled.PlayArrow,
                                        contentDescription = null,
                                        tint = cs.onPrimary,
                                        modifier = Modifier.size(22.dp)
                                    )
                                }

                                Column(modifier = Modifier.weight(1f)) {
                                    val subtitleText = if (selectedFilter == LibraryFilter.ALL) {
                                        "${strings.dailyMixSubtitle} • ${tracks.size} ${strings.tracksCountSuffix}"
                                    } else {
                                        "${tracks.size} ${strings.tracksCountSuffix}"
                                    }
                                    Text(
                                        text = strings.dailyMixTitle,
                                        style = MaterialTheme.typography.titleMedium,
                                        fontWeight = FontWeight.ExtraBold,
                                        color = MaterialTheme.colorScheme.onPrimaryContainer
                                    )
                                    Text(
                                        text = subtitleText,
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onPrimaryContainer.copy(alpha = 0.82f),
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                }

                                val previewCovers = remember(tracks) { tracks.take(3) }
                                val miniCoverShape = remember { RoundedCornerShape(10.dp) }
                                if (previewCovers.isNotEmpty()) {
                                    Row(horizontalArrangement = Arrangement.spacedBy((-12).dp)) {
                                        previewCovers.forEachIndexed { idx, t ->
                                            val tilt = when (idx) {
                                                0 -> -7f
                                                1 -> 3f
                                                else -> 10f
                                            }
                                            TrackArtwork(
                                                artworkResName = t.artworkResName,
                                                artworkUrl = t.artworkUrl,
                                                contentDescription = t.title,
                                                shape = miniCoverShape,
                                                maxDecodeSizePx = 180,
                                                modifier = Modifier
                                                    .size(36.dp)
                                                    .zIndex((3 - idx).toFloat())
                                                    .rotate(tilt)
                                                    .border(
                                                        1.5.dp,
                                                        MaterialTheme.colorScheme.surface,
                                                        miniCoverShape
                                                    )
                                            )
                                        }
                                    }
                                }

                                val mixShuffleInteraction = remember { MutableInteractionSource() }
                                val mixShufflePressed by mixShuffleInteraction.collectIsPressedAsState()
                                val mixShuffleMorph = remember { Morph(ExpressivePolygons.SoftCircle, ExpressivePolygons.Cookie8) }
                                val mixShuffleBuffer = remember { MorphPathBuffer() }
                                val mixShuffleProgress by animateFloatAsState(
                                    targetValue = if (mixShufflePressed) 1f else 0f,
                                    animationSpec = VolnaMotion.MorphShapeSpring,
                                    label = "dailyMixShuffleMorph"
                                )
                                val mixShuffleIconRot by animateFloatAsState(
                                    targetValue = if (mixShufflePressed) 18f else 0f,
                                    animationSpec = VolnaMotion.IconTiltSpring,
                                    label = "dailyMixShuffleRot"
                                )
                                val mixShuffleSurfaceColor = MaterialTheme.colorScheme.surface
                                Box(
                                    contentAlignment = Alignment.Center,
                                    modifier = Modifier
                                        .minimumInteractiveComponentSize()
                                        .expressivePressBounce(mixShuffleInteraction, pressedScale = 1.08f)
                                        .clickable(
                                            interactionSource = mixShuffleInteraction,
                                            indication = androidx.compose.material3.ripple(bounded = false, radius = 24.dp),
                                            onClick = {
                                                hapticTap()
                                                val shuffled = tracks.shuffled()
                                                if (shuffled.isNotEmpty()) {
                                                    onPlayTrack(shuffled.first(), shuffled)
                                                } else {
                                                    onShuffleAll()
                                                }
                                            }
                                        )
                                        .testTag("daily_mix_shuffle_button")
                                ) {
                                    Box(
                                        contentAlignment = Alignment.Center,
                                        modifier = Modifier
                                            .size(38.dp)
                                            .drawBehind {
                                                val p = mixShuffleBuffer.build(
                                                    morph = mixShuffleMorph,
                                                    progress = mixShuffleProgress,
                                                    width = size.width,
                                                    height = size.height
                                                )
                                                drawPath(path = p, color = mixShuffleSurfaceColor)
                                            }
                                    ) {
                                        Icon(
                                            imageVector = Icons.Filled.Shuffle,
                                            contentDescription = strings.dailyMixShuffleCd,
                                            tint = MaterialTheme.colorScheme.onPrimaryContainer,
                                            modifier = Modifier
                                                .size(18.dp)
                                                .graphicsLayer { rotationZ = mixShuffleIconRot }
                                        )
                                    }
                                }
                            }
                        }

                        // Flush Track Rows Inside Unified Daily Mix Card (smooth filter switch)
                        AnimatedContent(
                            targetState = dailyMixTracks,
                            contentKey = { list ->
                                "${selectedFilter.name}_${list.size}_${list.firstOrNull()?.id.orEmpty()}"
                            },
                            transitionSpec = {
                                (fadeIn(tween(150)) + scaleIn(initialScale = 0.985f, animationSpec = tween(150))) togetherWith
                                    fadeOut(tween(100))
                            },
                            label = "dailyMixFilterRows"
                        ) { mixTracks ->
                            Column(modifier = Modifier.fillMaxWidth()) {
                                mixTracks.forEachIndexed { idx, track ->
                                    if (idx > 0) {
                                        HorizontalDivider(
                                            color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.20f),
                                            modifier = Modifier.padding(horizontal = 14.dp)
                                        )
                                    }
                                    val isCurrent = playbackState.currentTrack?.id == track.id
                                    val isPlayingNow = isCurrent && playbackState.isPlaying
                                    val rowBg = if (isCurrent) {
                                        lerp(
                                            MaterialTheme.colorScheme.surfaceContainerLow,
                                            MaterialTheme.colorScheme.primaryContainer,
                                            0.40f
                                        )
                                    } else {
                                        MaterialTheme.colorScheme.surfaceContainerLow
                                    }
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .background(rowBg)
                                            .clickable {
                                                hapticTap()
                                                onPlayTrack(track, tracks)
                                            }
                                            .padding(start = 12.dp, end = 4.dp, top = 8.dp, bottom = 8.dp)
                                    ) {
                                        Box(contentAlignment = Alignment.Center) {
                                            TrackArtwork(
                                                artworkResName = track.artworkResName,
                                                artworkUrl = track.artworkUrl,
                                                contentDescription = track.title,
                                                shape = rowArtShape,
                                                maxDecodeSizePx = 160,
                                                modifier = Modifier.size(44.dp)
                                            )
                                            if (isPlayingNow) {
                                                Box(
                                                    contentAlignment = Alignment.Center,
                                                    modifier = Modifier
                                                        .size(44.dp)
                                                        .clip(rowArtShape)
                                                        .background(Color.Black.copy(alpha = 0.56f))
                                                ) {
                                                    CompactPlayingBars(
                                                        isPlaying = true,
                                                        color = MaterialTheme.colorScheme.primary
                                                    )
                                                }
                                            }
                                        }

                                        Spacer(modifier = Modifier.width(12.dp))

                                        Column(modifier = Modifier.weight(1f)) {
                                            Text(
                                                text = track.title,
                                                style = MaterialTheme.typography.titleSmall,
                                                fontWeight = if (isCurrent) FontWeight.Bold else FontWeight.SemiBold,
                                                color = if (isCurrent) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurface,
                                                maxLines = 1,
                                                overflow = TextOverflow.Ellipsis
                                            )
                                            Spacer(modifier = Modifier.height(2.dp))
                                            Row(
                                                verticalAlignment = Alignment.CenterVertically,
                                                horizontalArrangement = Arrangement.spacedBy(5.dp)
                                            ) {
                                                SourceStatusIcon(track = track)
                                                if (track.audioFormat.isNotBlank()) {
                                                    FormatBadge(format = track.audioFormat)
                                                }
                                                Text(
                                                    text = "${track.artist} • ${formatDuration(track.durationMs)}",
                                                    style = MaterialTheme.typography.bodySmall,
                                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                                    maxLines = 1,
                                                    overflow = TextOverflow.Ellipsis
                                                )
                                            }
                                        }

                                        SparklingLikeButton(
                                            isLiked = track.isLiked,
                                            onClick = { onLikeTrack(track) },
                                            inactiveTint = MaterialTheme.colorScheme.onSurfaceVariant,
                                            modifier = Modifier.testTag("home_daily_like_${track.id}")
                                        )

                                        IconButton(
                                            onClick = { onOpenTrackActions(track) },
                                            modifier = Modifier.minimumInteractiveComponentSize()
                                        ) {
                                            Icon(
                                                imageVector = Icons.Filled.MoreVert,
                                                contentDescription = strings.trackActionsCd,
                                                tint = MaterialTheme.colorScheme.onSurfaceVariant,
                                                modifier = Modifier.size(20.dp)
                                            )
                                        }
                                    }
                                }
                            }
                        }

                        // Unified Card Footer Action
                        HorizontalDivider(
                            color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.22f)
                        )
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween,
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable {
                                    hapticTap()
                                    onPlayTrack(tracks.first(), tracks)
                                }
                                .padding(horizontal = 16.dp, vertical = 12.dp)
                        ) {
                            Text(
                                text = if (strings.isEnglish) {
                                    "Play full ${strings.dailyMixTitle} (${tracks.size})"
                                } else {
                                    "Слушать весь ${strings.dailyMixTitle} (${tracks.size})"
                                },
                                style = MaterialTheme.typography.labelLarge,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.primary
                            )
                            Icon(
                                imageVector = Icons.AutoMirrored.Filled.ArrowForward,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.primary,
                                modifier = Modifier.size(18.dp)
                            )
                        }
                    }
                }
            }
        }

        // 6. Quick 2-column Mixes Grid
        item(key = "home_quick_mixes_header", contentType = "section_header") {
            Spacer(modifier = Modifier.height(14.dp))
            Text(
                text = strings.sectionQuickMixes,
                style = MaterialTheme.typography.headlineSmall,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.onBackground,
                modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp)
            )
        }

        item(key = "home_quick_mixes_grid", contentType = "quick_mixes_grid") {
            val cs = MaterialTheme.colorScheme
            val likedBrush = remember(cs.primary, cs.tertiary) {
                Brush.linearGradient(listOf(cs.primary, cs.tertiary))
            }
            val topMixPlaylists = remember(filteredPlaylists) { filteredPlaylists.take(3) }
            val hasTopPlayed = filteredMostPlayed.isNotEmpty()
            val hasLossless = losslessTracks.isNotEmpty()
            val totalTileCount = 1 + topMixPlaylists.size + (if (hasTopPlayed) 1 else 0) + (if (hasLossless) 1 else 0)
            val rowCount = (totalTileCount + mixesPerRow - 1) / mixesPerRow

            Column(
                verticalArrangement = Arrangement.spacedBy(10.dp),
                modifier = Modifier.padding(horizontal = 16.dp)
            ) {
                @Composable
                fun renderQuickMixTileAt(tileIdx: Int, tileMod: Modifier) {
                    val playlistEnd = 1 + topMixPlaylists.size
                    when {
                        tileIdx == 0 -> {
                            val likedInteraction = remember { MutableInteractionSource() }
                            Surface(
                                onClick = onOpenLikedCollection,
                                interactionSource = likedInteraction,
                                shape = RoundedCornerShape(18.dp),
                                color = cs.primaryContainer.copy(alpha = 0.85f),
                                contentColor = cs.onPrimaryContainer,
                                modifier = tileMod
                                    .height(64.dp)
                                    .expressivePressBounce(likedInteraction, pressedScale = 1.04f)
                                    .minimumInteractiveComponentSize()
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    modifier = Modifier
                                        .fillMaxSize()
                                        .padding(horizontal = 8.dp)
                                ) {
                                    Box(
                                        modifier = Modifier
                                            .size(46.dp)
                                            .clip(cookie8BadgeShape)
                                            .background(likedBrush),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Icon(
                                            imageVector = Icons.Filled.Favorite,
                                            contentDescription = null,
                                            tint = cs.onPrimary,
                                            modifier = Modifier.size(21.dp)
                                        )
                                    }
                                    Spacer(modifier = Modifier.width(10.dp))
                                    Column(modifier = Modifier.padding(end = 8.dp)) {
                                        Text(
                                            text = strings.likedTitle,
                                            style = MaterialTheme.typography.titleSmall,
                                            fontWeight = FontWeight.Bold,
                                            color = cs.onPrimaryContainer,
                                            maxLines = 1
                                        )
                                        Text(
                                            text = "${likedTracks.size} ${strings.tracksCountSuffix}",
                                            style = MaterialTheme.typography.bodySmall,
                                            color = cs.onPrimaryContainer.copy(alpha = 0.8f)
                                        )
                                    }
                                }
                            }
                        }
                        tileIdx in 1 until playlistEnd -> {
                            val pl = topMixPlaylists[tileIdx - 1]
                            QuickMixPlaylistTile(
                                playlist = pl,
                                onClick = { onOpenPlaylist(pl) },
                                modifier = tileMod
                            )
                        }
                        tileIdx == playlistEnd && hasTopPlayed -> {
                            SmartMixTile(
                                title = strings.smartMixTopPlayed,
                                subtitle = "${filteredMostPlayed.size} ${strings.tracksCountSuffix}",
                                icon = Icons.Filled.LocalFireDepartment,
                                gradientStart = cs.tertiary,
                                gradientEnd = cs.primary,
                                onClick = { onPlayTrack(filteredMostPlayed.first(), filteredMostPlayed) },
                                modifier = tileMod.testTag("smart_mix_top_played")
                            )
                        }
                        hasLossless -> {
                            SmartMixTile(
                                title = strings.smartMixLossless,
                                subtitle = "${losslessTracks.size} ${strings.tracksCountSuffix}",
                                icon = Icons.Filled.HighQuality,
                                gradientStart = cs.secondary,
                                gradientEnd = cs.tertiary,
                                onClick = { onOpenSmartMix(SmartMixType.HIRES_LOSSLESS) },
                                modifier = tileMod.testTag("smart_mix_lossless")
                            )
                        }
                    }
                }

                for (r in 0 until rowCount) {
                    val startIdx = r * mixesPerRow
                    Row(
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        for (c in 0 until mixesPerRow) {
                            val idx = startIdx + c
                            if (idx < totalTileCount) {
                                renderQuickMixTileAt(idx, Modifier.weight(1f))
                            } else {
                                Spacer(modifier = Modifier.weight(1f))
                            }
                        }
                    }
                }

                Spacer(modifier = Modifier.height(2.dp))

                LazyRow(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    item(key = "smart_chip_recent") {
                        val chipInt = remember { MutableInteractionSource() }
                        val chipCorner = com.example.ui.components.rememberMorphCornerDp(
                            interactionSource = chipInt,
                            idleCorner = 14.dp,
                            pressedCorner = 9.dp,
                            label = "smartChipRecent"
                        )
                        FilterChip(
                            selected = false,
                            onClick = { onOpenSmartMix(SmartMixType.RECENTLY_ADDED) },
                            interactionSource = chipInt,
                            shape = RoundedCornerShape(chipCorner),
                            label = { Text(strings.smartMixRecentAdded) },
                            leadingIcon = { Icon(Icons.Filled.History, contentDescription = null, modifier = Modifier.size(16.dp)) },
                            modifier = Modifier
                                .expressivePressBounce(chipInt, pressedScale = 1.05f)
                                .minimumInteractiveComponentSize()
                        )
                    }
                    item(key = "smart_chip_forgotten") {
                        val chipInt = remember { MutableInteractionSource() }
                        val chipCorner = com.example.ui.components.rememberMorphCornerDp(
                            interactionSource = chipInt,
                            idleCorner = 14.dp,
                            pressedCorner = 9.dp,
                            label = "smartChipForgotten"
                        )
                        FilterChip(
                            selected = false,
                            onClick = { onOpenSmartMix(SmartMixType.FORGOTTEN_GEMS) },
                            interactionSource = chipInt,
                            shape = RoundedCornerShape(chipCorner),
                            label = { Text(strings.smartMixForgottenGems) },
                            leadingIcon = { Icon(Icons.Filled.AutoAwesome, contentDescription = null, modifier = Modifier.size(16.dp)) },
                            modifier = Modifier
                                .expressivePressBounce(chipInt, pressedScale = 1.05f)
                                .minimumInteractiveComponentSize()
                        )
                    }
                    item(key = "smart_chip_night") {
                        val chipInt = remember { MutableInteractionSource() }
                        val chipCorner = com.example.ui.components.rememberMorphCornerDp(
                            interactionSource = chipInt,
                            idleCorner = 14.dp,
                            pressedCorner = 9.dp,
                            label = "smartChipNight"
                        )
                        FilterChip(
                            selected = false,
                            onClick = { onOpenSmartMix(SmartMixType.NIGHT_CHILL) },
                            interactionSource = chipInt,
                            shape = RoundedCornerShape(chipCorner),
                            label = { Text(strings.smartMixNightChill) },
                            leadingIcon = { Icon(Icons.Filled.NightsStay, contentDescription = null, modifier = Modifier.size(16.dp)) },
                            modifier = Modifier
                                .expressivePressBounce(chipInt, pressedScale = 1.05f)
                                .minimumInteractiveComponentSize()
                        )
                    }
                }
            }
        }

        // 7. Most Played Carousel
        if (filteredMostPlayed.isNotEmpty()) {
            item(key = "home_most_played_header", contentType = "section_header") {
                Spacer(modifier = Modifier.height(16.dp))
                Text(
                    text = strings.sectionMostPlayed,
                    style = MaterialTheme.typography.headlineSmall,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onBackground,
                    modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp)
                )
            }
            item(key = "home_most_played_carousel", contentType = "most_played_carousel") {
                LazyRow(
                    contentPadding = PaddingValues(horizontal = 16.dp),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    items(
                        items = filteredMostPlayed,
                        key = { "most_${it.id}" },
                        contentType = { "most_played_card" }
                    ) { track ->
                        val cardInteraction = remember { MutableInteractionSource() }
                        Surface(
                            onClick = { onPlayTrack(track, filteredMostPlayed) },
                            interactionSource = cardInteraction,
                            shape = mostPlayedCardShape,
                            color = MaterialTheme.colorScheme.surfaceContainerHigh,
                            contentColor = MaterialTheme.colorScheme.onSurface,
                            border = BorderStroke(
                                1.dp,
                                MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.18f)
                            ),
                            modifier = Modifier
                                .width(136.dp)
                                .expressivePressBounce(cardInteraction, pressedScale = 1.04f)
                        ) {
                            Column(modifier = Modifier.padding(8.dp)) {
                                Box {
                                    TrackArtwork(
                                        artworkResName = track.artworkResName,
                                        artworkUrl = track.artworkUrl,
                                        contentDescription = track.title,
                                        shape = roundedCoverShape,
                                        maxDecodeSizePx = 360,
                                        modifier = Modifier.size(120.dp)
                                    )
                                    Surface(
                                        shape = playCountBadgeShape,
                                        color = MaterialTheme.colorScheme.surface.copy(alpha = 0.88f),
                                        modifier = Modifier
                                            .align(Alignment.TopEnd)
                                            .padding(6.dp)
                                    ) {
                                        Text(
                                            text = "${track.playCount}×",
                                            style = MaterialTheme.typography.labelSmall,
                                            fontWeight = FontWeight.Bold,
                                            color = MaterialTheme.colorScheme.primary,
                                            modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                                        )
                                    }
                                }
                                Spacer(modifier = Modifier.height(8.dp))
                                Text(
                                    text = track.title,
                                    style = MaterialTheme.typography.titleSmall,
                                    color = MaterialTheme.colorScheme.onSurface,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                                Text(
                                    text = "${track.playCount} ${strings.playsCountSuffix}",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                        }
                    }
                }
            }
        }

        // 8. Recently Played Carousel
        if (filteredRecent.isNotEmpty()) {
            item(key = "home_recent_header", contentType = "section_header") {
                Spacer(modifier = Modifier.height(16.dp))
                Text(
                    text = strings.sectionRecent,
                    style = MaterialTheme.typography.headlineSmall,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onBackground,
                    modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp)
                )
            }
            item(key = "home_recent_carousel", contentType = "recent_carousel") {
                LazyRow(
                    contentPadding = PaddingValues(horizontal = 16.dp),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    items(
                        items = filteredRecent,
                        key = { "recent_${it.id}" },
                        contentType = { "recent_card" }
                    ) { track ->
                        val cardInteraction = remember { MutableInteractionSource() }
                        Surface(
                            onClick = { onPlayTrack(track, filteredRecent) },
                            interactionSource = cardInteraction,
                            shape = recentCardShape,
                            color = MaterialTheme.colorScheme.surfaceContainerLow,
                            contentColor = MaterialTheme.colorScheme.onSurface,
                            modifier = Modifier
                                .width(126.dp)
                                .expressivePressBounce(cardInteraction, pressedScale = 1.04f)
                        ) {
                            Column(modifier = Modifier.padding(6.dp)) {
                                TrackArtwork(
                                    artworkResName = track.artworkResName,
                                    artworkUrl = track.artworkUrl,
                                    contentDescription = track.title,
                                    shape = roundedCoverShape,
                                    maxDecodeSizePx = 360,
                                    modifier = Modifier.size(114.dp)
                                )
                                Spacer(modifier = Modifier.height(8.dp))
                                Text(
                                    text = track.title,
                                    style = MaterialTheme.typography.titleSmall,
                                    color = MaterialTheme.colorScheme.onSurface,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                                Text(
                                    text = track.artist,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                        }
                    }
                }
            }
        }

        // 9. Featured Playlists
        if (filteredPlaylists.isNotEmpty()) {
            item(key = "home_playlists_header", contentType = "section_header") {
                Spacer(modifier = Modifier.height(16.dp))
                Text(
                    text = strings.sectionPlaylistsForYou,
                    style = MaterialTheme.typography.headlineSmall,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onBackground,
                    modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp)
                )
            }
            item(key = "home_playlists_carousel", contentType = "playlists_carousel") {
                LazyRow(
                    contentPadding = PaddingValues(horizontal = 16.dp),
                    horizontalArrangement = Arrangement.spacedBy(14.dp)
                ) {
                    items(
                        items = filteredPlaylists,
                        key = { it.id },
                        contentType = { "playlist_card" }
                    ) { playlist ->
                        val cardInteraction = remember { MutableInteractionSource() }
                        Card(
                            onClick = { onOpenPlaylist(playlist) },
                            interactionSource = cardInteraction,
                            colors = CardDefaults.cardColors(
                                containerColor = MaterialTheme.colorScheme.surfaceContainerHigh,
                                contentColor = MaterialTheme.colorScheme.onSurface
                            ),
                            shape = playlistCardShape,
                            modifier = Modifier
                                .width(164.dp)
                                .expressivePressBounce(cardInteraction, pressedScale = 1.035f)
                        ) {
                            Column(modifier = Modifier.padding(10.dp)) {
                                Box {
                                    TrackArtwork(
                                        artworkResName = playlist.artworkResName,
                                        artworkUrl = playlist.artworkUrl,
                                        contentDescription = playlist.name,
                                        shape = roundedCoverShape,
                                        maxDecodeSizePx = 360,
                                        modifier = Modifier.size(144.dp)
                                    )
                                    Box(
                                        modifier = Modifier
                                            .align(Alignment.BottomEnd)
                                            .padding(8.dp)
                                            .size(38.dp)
                                            .clip(cookie8BadgeShape)
                                            .background(MaterialTheme.colorScheme.primary),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Icon(
                                            imageVector = Icons.Filled.PlayArrow,
                                            contentDescription = null,
                                            tint = MaterialTheme.colorScheme.onPrimary,
                                            modifier = Modifier.size(20.dp)
                                        )
                                    }
                                }
                                Spacer(modifier = Modifier.height(10.dp))
                                Text(
                                    text = playlist.name,
                                    style = MaterialTheme.typography.titleSmall,
                                    fontWeight = FontWeight.Bold,
                                    color = MaterialTheme.colorScheme.onSurface,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                                Text(
                                    text = playlist.description,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    maxLines = 2,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                        }
                    }
                }
            }
        }

        // 10. Remaining All / Filtered Tracks List
        if (remainingTracks.isNotEmpty()) {
            item(key = "home_remaining_header", contentType = "section_header") {
                Spacer(modifier = Modifier.height(16.dp))
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween,
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 8.dp)
                ) {
                    Text(
                        text = when (selectedFilter) {
                            LibraryFilter.ALL -> strings.sectionAllMusic
                            LibraryFilter.OFFLINE -> strings.sectionDownloaded
                            LibraryFilter.LOCAL -> strings.sectionLocalFiles
                            LibraryFilter.SPOTIFY -> strings.sectionSpotifyCatalog
                        },
                        style = MaterialTheme.typography.headlineSmall,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onBackground
                    )
                    Text(
                        text = "${tracks.size}",
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.primary
                    )
                }
            }
            if (gridColumns == 1) {
                itemsIndexed(
                    items = remainingTracks,
                    key = { _, it -> it.id },
                    contentType = { _, _ -> "track_row" }
                ) { idx, track ->
                    val isCurrent = playbackState.currentTrack?.id == track.id
                    TrackListRow(
                        track = track,
                        isCurrent = isCurrent,
                        isPlaying = isCurrent && playbackState.isPlaying,
                        shape = com.example.ui.components.pixelGroupShape(idx, remainingTracks.size),
                        onPlayClick = { onPlayTrack(track, tracks) },
                        onLikeClick = { onLikeTrack(track) },
                        onDownloadClick = { onDownloadTrack(track) },
                        onOpenActions = { onOpenTrackActions(track) },
                        onAddToQueueNextClick = { onAddToQueueNext(track) },
                        modifier = Modifier.animateItem()
                    )
                }
            } else {
                items(
                    items = chunkedRemaining,
                    key = { row -> row.joinToString("_") { it.id } },
                    contentType = { "track_grid_row" }
                ) { rowTracks ->
                    Row(
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 16.dp, vertical = 4.dp)
                            .animateItem()
                    ) {
                        rowTracks.forEach { track ->
                            val isCurrent = playbackState.currentTrack?.id == track.id
                            TrackListRow(
                                track = track,
                                isCurrent = isCurrent,
                                isPlaying = isCurrent && playbackState.isPlaying,
                                shape = gridTrackShape,
                                outerPadding = PaddingValues(0.dp),
                                onPlayClick = { onPlayTrack(track, tracks) },
                                onLikeClick = { onLikeTrack(track) },
                                onDownloadClick = { onDownloadTrack(track) },
                                onOpenActions = { onOpenTrackActions(track) },
                                onAddToQueueNextClick = { onAddToQueueNext(track) },
                                modifier = Modifier.weight(1f)
                            )
                        }
                        repeat(gridColumns - rowTracks.size) {
                            Spacer(modifier = Modifier.weight(1f))
                        }
                    }
                }
            }
        }
        }
        }
    }
}

@Composable
private fun QuickAccessSquareCard(
    title: String,
    subtitle: String,
    colors: List<Color>,
    icon: ImageVector,
    onClick: () -> Unit
) {
    val intSrc = remember { MutableInteractionSource() }
    Surface(
        onClick = onClick,
        interactionSource = intSrc,
        shape = RoundedCornerShape(20.dp),
        color = colors.first(),
        modifier = Modifier
            .size(width = 132.dp, height = 132.dp)
            .expressivePressBounce(intSrc, pressedScale = 0.96f)
    ) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(Brush.linearGradient(colors))
                .padding(14.dp)
        ) {
            Box(
                contentAlignment = Alignment.Center,
                modifier = Modifier
                    .size(38.dp)
                    .clip(RoundedCornerShape(12.dp))
                    .background(Color.White.copy(alpha = 0.14f))
                    .align(Alignment.TopStart)
            ) {
                Icon(
                    imageVector = icon,
                    contentDescription = null,
                    tint = Color.White,
                    modifier = Modifier.size(20.dp)
                )
            }
            Column(modifier = Modifier.align(Alignment.BottomStart)) {
                Text(
                    text = title,
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.SemiBold,
                    color = Color.White,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    text = subtitle,
                    style = MaterialTheme.typography.labelSmall,
                    color = Color.White.copy(alpha = 0.72f),
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }
    }
}

@Composable
private fun TopActionCircleButton(
    icon: ImageVector,
    contentDescription: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    tapTiltDegrees: Float = -14f,
    spinOnTap: Boolean = false
) {
    val interactionSource = remember { MutableInteractionSource() }
    val isPressed by interactionSource.collectIsPressedAsState()
    val morph = remember { Morph(ExpressivePolygons.SoftCircle, ExpressivePolygons.Cookie8) }
    val pathBuffer = remember { MorphPathBuffer() }
    var tapCount by remember { mutableIntStateOf(0) }
    val tapBurst = remember { Animatable(0f) }
    val tapSpin = remember { Animatable(0f) }

    androidx.compose.runtime.LaunchedEffect(tapCount) {
        if (tapCount > 0) {
            tapBurst.snapTo(1f)
            tapBurst.animateTo(
                targetValue = 0f,
                animationSpec = spring(dampingRatio = 0.42f, stiffness = 420f)
            )
        }
    }
    androidx.compose.runtime.LaunchedEffect(tapCount, spinOnTap) {
        if (tapCount > 0 && spinOnTap) {
            tapSpin.snapTo(0f)
            tapSpin.animateTo(
                targetValue = 360f,
                animationSpec = spring(dampingRatio = 0.56f, stiffness = 360f)
            )
            tapSpin.snapTo(0f)
        }
    }

    val holdMorphProgress by animateFloatAsState(
        targetValue = if (isPressed) 1f else 0f,
        animationSpec = VolnaMotion.MorphShapeSpring,
        label = "topActionMorph"
    )
    val holdIconTilt by animateFloatAsState(
        targetValue = if (isPressed) tapTiltDegrees * 0.65f else 0f,
        animationSpec = VolnaMotion.IconTiltSpring,
        label = "topActionTilt"
    )
    val bgColor = MaterialTheme.colorScheme.surfaceContainerHigh
    val activeBgColor = MaterialTheme.colorScheme.primaryContainer

    Box(
        contentAlignment = Alignment.Center,
        modifier = modifier
            .minimumInteractiveComponentSize()
            .expressivePressBounce(interactionSource, pressedScale = 1.12f)
            .clickable(
                interactionSource = interactionSource,
                indication = androidx.compose.material3.ripple(bounded = false, radius = 24.dp),
                onClick = {
                    tapCount += 1
                    onClick()
                }
            )
    ) {
        Box(
            contentAlignment = Alignment.Center,
            modifier = Modifier
                .size(42.dp)
                .graphicsLayer {
                    val scale = 1f + tapBurst.value * 0.14f
                    scaleX = scale
                    scaleY = scale
                }
                .drawBehind {
                    val combinedMorph = maxOf(holdMorphProgress, tapBurst.value).coerceIn(0f, 1f)
                    val path = pathBuffer.build(
                        morph = morph,
                        progress = combinedMorph,
                        width = size.width,
                        height = size.height,
                        rotationDegrees = tapBurst.value * (if (spinOnTap) 36f else -22f)
                    )
                    drawPath(
                        path = path,
                        color = lerp(bgColor, activeBgColor, (tapBurst.value * 0.65f).coerceIn(0f, 1f))
                    )
                }
        ) {
            Icon(
                imageVector = icon,
                contentDescription = contentDescription,
                tint = MaterialTheme.colorScheme.onSurface,
                modifier = Modifier
                    .size(20.dp)
                    .graphicsLayer {
                        rotationZ = if (spinOnTap) {
                            tapSpin.value + holdIconTilt
                        } else {
                            holdIconTilt + tapBurst.value * tapTiltDegrees
                        }
                        val iconScale = 1f + tapBurst.value * 0.16f
                        scaleX = iconScale
                        scaleY = iconScale
                    }
            )
        }
    }
}

@Composable
private fun HeroArtworkCollage(
    tracks: List<Track>,
    template: String,
    smoothCorners: Boolean,
    onTrackClick: (Track) -> Unit,
    modifier: Modifier = Modifier,
    animationsLevel: String = "expressive"
) {
    val squircleShape = remember { PolygonShape(ExpressivePolygons.Squircle) }
    val cardCorner = if (smoothCorners) 22.dp else 12.dp
    val softRoundedSquare = remember(cardCorner) { RoundedCornerShape(cardCorner) }
    val pillCapsuleShape = remember { RoundedCornerShape(64.dp) }
    val floatPhaseState = if (animationsLevel != "minimal") {
        val inf = rememberInfiniteTransition(label = "heroCollageFloat")
        inf.animateFloat(
            initialValue = 0f,
            targetValue = (2.0 * PI).toFloat(),
            animationSpec = infiniteRepeatable(
                animation = tween(6200, easing = LinearEasing),
                repeatMode = RepeatMode.Restart
            ),
            label = "heroFloatPhase"
        )
    } else null

    BoxWithConstraints(
        contentAlignment = Alignment.Center,
        modifier = modifier.fillMaxWidth()
    ) {
        val boxWidth = maxWidth.coerceAtMost(440.dp)
        Box(
            modifier = Modifier
                .width(boxWidth)
                .height(236.dp)
        ) {
            fun tileFloatMod(seed: Int): Modifier = if (floatPhaseState == null) {
                Modifier
            } else {
                Modifier.graphicsLayer {
                    val p = floatPhaseState.value
                    val shift = sin(p + seed * 1.15f)
                    val sway = cos(p + seed * 0.9f)
                    translationY = shift * 3.8f
                    val breath = 1f + sway * 0.018f
                    scaleX = breath
                    scaleY = breath
                }
            }
            when (template) {
                "vinyl_stack" -> {
                    tracks.getOrNull(1)?.let { t1 ->
                        CollageTile(
                            track = t1,
                            shape = softRoundedSquare,
                            onClick = { onTrackClick(t1) },
                            modifier = Modifier
                                .align(Alignment.CenterStart)
                                .offset(x = 12.dp)
                                .then(tileFloatMod(1))
                                .size(134.dp)
                                .rotate(-14f)
                        )
                    }
                    tracks.getOrNull(2)?.let { t2 ->
                        CollageTile(
                            track = t2,
                            shape = softRoundedSquare,
                            onClick = { onTrackClick(t2) },
                            modifier = Modifier
                                .align(Alignment.CenterEnd)
                                .offset(x = (-12).dp)
                                .then(tileFloatMod(2))
                                .size(134.dp)
                                .rotate(14f)
                        )
                    }
                    tracks.getOrNull(3)?.let { t3 ->
                        CollageTile(
                            track = t3,
                            shape = CircleShape,
                            onClick = { onTrackClick(t3) },
                            modifier = Modifier
                                .align(Alignment.TopEnd)
                                .offset(x = (-42).dp, y = 10.dp)
                                .then(tileFloatMod(3))
                                .size(58.dp)
                        )
                    }
                    tracks.getOrNull(4)?.let { t4 ->
                        CollageTile(
                            track = t4,
                            shape = CircleShape,
                            onClick = { onTrackClick(t4) },
                            modifier = Modifier
                                .align(Alignment.BottomStart)
                                .offset(x = 42.dp, y = (-10).dp)
                                .then(tileFloatMod(4))
                                .size(58.dp)
                        )
                    }
                    tracks.getOrNull(0)?.let { t0 ->
                        CollageTile(
                            track = t0,
                            shape = CircleShape,
                            onClick = { onTrackClick(t0) },
                            modifier = Modifier
                                .align(Alignment.Center)
                                .then(tileFloatMod(0))
                                .size(180.dp)
                                .border(3.dp, MaterialTheme.colorScheme.surface, CircleShape)
                        )
                    }
                }

                "wave_mosaic" -> {
                    Column(
                        verticalArrangement = Arrangement.spacedBy(10.dp),
                        modifier = Modifier.fillMaxSize()
                    ) {
                        Row(
                            horizontalArrangement = Arrangement.spacedBy(10.dp),
                            modifier = Modifier
                                .weight(1.15f)
                                .fillMaxWidth()
                        ) {
                            tracks.getOrNull(0)?.let { t0 ->
                                CollageTile(
                                    track = t0,
                                    shape = RoundedCornerShape(topStart = cardCorner + 6.dp, topEnd = cardCorner, bottomStart = 12.dp, bottomEnd = cardCorner),
                                    onClick = { onTrackClick(t0) },
                                    modifier = Modifier
                                        .weight(1.45f)
                                        .fillMaxHeight()
                                )
                            }
                            tracks.getOrNull(1)?.let { t1 ->
                                CollageTile(
                                    track = t1,
                                    shape = RoundedCornerShape(cardCorner),
                                    onClick = { onTrackClick(t1) },
                                    modifier = Modifier
                                        .weight(1f)
                                        .fillMaxHeight()
                                )
                            }
                        }
                        Row(
                            horizontalArrangement = Arrangement.spacedBy(10.dp),
                            modifier = Modifier
                                .weight(0.95f)
                                .fillMaxWidth()
                        ) {
                            listOfNotNull(tracks.getOrNull(2), tracks.getOrNull(3), tracks.getOrNull(4)).forEach { itemTrack ->
                                CollageTile(
                                    track = itemTrack,
                                    shape = softRoundedSquare,
                                    onClick = { onTrackClick(itemTrack) },
                                    modifier = Modifier
                                        .weight(1f)
                                        .fillMaxHeight()
                                )
                            }
                        }
                    }
                }

                "bento_grid" -> {
                    Row(
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                        modifier = Modifier.fillMaxSize()
                    ) {
                        tracks.getOrNull(0)?.let { t0 ->
                            CollageTile(
                                track = t0,
                                shape = RoundedCornerShape(cardCorner + 4.dp),
                                onClick = { onTrackClick(t0) },
                                modifier = Modifier
                                    .weight(1.15f)
                                    .fillMaxHeight()
                            )
                        }
                        Column(
                            verticalArrangement = Arrangement.spacedBy(10.dp),
                            modifier = Modifier
                                .weight(1f)
                                .fillMaxHeight()
                        ) {
                            Row(
                                horizontalArrangement = Arrangement.spacedBy(10.dp),
                                modifier = Modifier
                                    .weight(1f)
                                    .fillMaxWidth()
                            ) {
                                tracks.getOrNull(1)?.let { t1 ->
                                    CollageTile(
                                        track = t1,
                                        shape = softRoundedSquare,
                                        onClick = { onTrackClick(t1) },
                                        modifier = Modifier
                                            .weight(1f)
                                            .fillMaxHeight()
                                    )
                                }
                                tracks.getOrNull(2)?.let { t2 ->
                                    CollageTile(
                                        track = t2,
                                        shape = CircleShape,
                                        onClick = { onTrackClick(t2) },
                                        modifier = Modifier
                                            .weight(1f)
                                            .fillMaxHeight()
                                    )
                                }
                            }
                            Row(
                                horizontalArrangement = Arrangement.spacedBy(10.dp),
                                modifier = Modifier
                                    .weight(1f)
                                    .fillMaxWidth()
                            ) {
                                tracks.getOrNull(3)?.let { t3 ->
                                    CollageTile(
                                        track = t3,
                                        shape = squircleShape,
                                        onClick = { onTrackClick(t3) },
                                        modifier = Modifier
                                            .weight(1f)
                                            .fillMaxHeight()
                                    )
                                }
                                tracks.getOrNull(4)?.let { t4 ->
                                    CollageTile(
                                        track = t4,
                                        shape = softRoundedSquare,
                                        onClick = { onTrackClick(t4) },
                                        modifier = Modifier
                                            .weight(1f)
                                            .fillMaxHeight()
                                    )
                                }
                            }
                        }
                    }
                }

                else -> {
                    tracks.getOrNull(0)?.let { t0 ->
                        CollageTile(
                            track = t0,
                            shape = pillCapsuleShape,
                            onClick = { onTrackClick(t0) },
                            modifier = Modifier
                                .align(Alignment.TopCenter)
                                .padding(top = 6.dp)
                                .then(tileFloatMod(0))
                                .width(126.dp)
                                .height(176.dp)
                                .rotate(26f)
                        )
                    }
                    tracks.getOrNull(1)?.let { t1 ->
                        CollageTile(
                            track = t1,
                            shape = CircleShape,
                            onClick = { onTrackClick(t1) },
                            modifier = Modifier
                                .align(Alignment.TopStart)
                                .offset(x = 12.dp, y = 18.dp)
                                .then(tileFloatMod(1))
                                .size(54.dp)
                        )
                    }
                    tracks.getOrNull(2)?.let { t2 ->
                        CollageTile(
                            track = t2,
                            shape = CircleShape,
                            onClick = { onTrackClick(t2) },
                            modifier = Modifier
                                .align(Alignment.TopEnd)
                                .offset(x = (-10).dp, y = 52.dp)
                                .then(tileFloatMod(2))
                                .size(60.dp)
                        )
                    }
                    tracks.getOrNull(3)?.let { t3 ->
                        CollageTile(
                            track = t3,
                            shape = softRoundedSquare,
                            onClick = { onTrackClick(t3) },
                            modifier = Modifier
                                .align(Alignment.BottomStart)
                                .offset(x = 16.dp, y = (-12).dp)
                                .then(tileFloatMod(3))
                                .size(96.dp)
                                .rotate(-12f)
                        )
                    }
                    tracks.getOrNull(4)?.let { t4 ->
                        CollageTile(
                            track = t4,
                            shape = squircleShape,
                            onClick = { onTrackClick(t4) },
                            modifier = Modifier
                                .align(Alignment.BottomEnd)
                                .offset(x = (-16).dp, y = (-8).dp)
                                .then(tileFloatMod(4))
                                .size(90.dp)
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun CollageTile(
    track: Track,
    shape: androidx.compose.ui.graphics.Shape,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val interaction = remember { MutableInteractionSource() }
    Surface(
        onClick = onClick,
        interactionSource = interaction,
        shape = shape,
        color = Color.Transparent,
        modifier = modifier.expressivePressBounce(interaction, pressedScale = 1.045f)
    ) {
        TrackArtwork(
            artworkResName = track.artworkResName,
            artworkUrl = track.artworkUrl,
            contentDescription = track.title,
            shape = shape,
            maxDecodeSizePx = 360,
            modifier = Modifier.fillMaxSize()
        )
    }
}

@Composable
private fun QuickMixPlaylistTile(
    playlist: Playlist,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val strings = rememberAppStrings()
    val interactionSource = remember { MutableInteractionSource() }
    val squircleShape = remember { PolygonShape(ExpressivePolygons.Squircle) }
    val tileCorner = com.example.ui.components.rememberMorphCornerDp(
        interactionSource = interactionSource,
        idleCorner = 18.dp,
        pressedCorner = 11.dp,
        label = "quickMixTileCorner_${playlist.id}"
    )
    Surface(
        onClick = onClick,
        interactionSource = interactionSource,
        shape = RoundedCornerShape(tileCorner),
        color = MaterialTheme.colorScheme.surfaceContainerHigh,
        contentColor = MaterialTheme.colorScheme.onSurface,
        modifier = modifier
            .height(64.dp)
            .expressivePressBounce(interactionSource, pressedScale = 1.04f)
            .minimumInteractiveComponentSize()
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 8.dp)
        ) {
            Box {
                TrackArtwork(
                    artworkResName = playlist.artworkResName,
                    artworkUrl = playlist.artworkUrl,
                    contentDescription = playlist.name,
                    shape = squircleShape,
                    maxDecodeSizePx = 180,
                    modifier = Modifier.size(48.dp)
                )
                if (playlist.isSpotifySynced) {
                    Box(
                        modifier = Modifier
                            .align(Alignment.BottomEnd)
                            .size(14.dp)
                            .clip(CircleShape)
                            .background(MaterialTheme.colorScheme.surface)
                            .padding(2.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .fillMaxSize()
                                .clip(CircleShape)
                                .background(Color(0xFF1DB954))
                        )
                    }
                }
            }
            Spacer(modifier = Modifier.width(10.dp))
            Column(modifier = Modifier.padding(end = 6.dp)) {
                Text(
                    text = playlist.name,
                    style = MaterialTheme.typography.titleSmall,
                    color = MaterialTheme.colorScheme.onSurface,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    text = "${playlist.trackCount} ${strings.tracksCountSuffix}",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 1
                )
            }
        }
    }
}

@Composable
private fun SmartMixTile(
    title: String,
    subtitle: String,
    icon: ImageVector,
    gradientStart: Color,
    gradientEnd: Color,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val interactionSource = remember { MutableInteractionSource() }
    val cloverShape = remember { PolygonShape(ExpressivePolygons.Clover4, rotationDegrees = 14f) }
    val tileBrush = remember(gradientStart, gradientEnd) {
        Brush.linearGradient(listOf(gradientStart, gradientEnd))
    }
    Surface(
        onClick = onClick,
        interactionSource = interactionSource,
        shape = RoundedCornerShape(18.dp),
        color = MaterialTheme.colorScheme.surfaceContainerHigh,
        contentColor = MaterialTheme.colorScheme.onSurface,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.22f)),
        modifier = modifier
            .height(64.dp)
            .expressivePressBounce(interactionSource, pressedScale = 1.04f)
            .minimumInteractiveComponentSize()
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 8.dp)
        ) {
            Box(
                modifier = Modifier
                    .size(46.dp)
                    .clip(cloverShape)
                    .background(tileBrush),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = icon,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.onPrimary,
                    modifier = Modifier.size(21.dp)
                )
            }
            Spacer(modifier = Modifier.width(10.dp))
            Column(modifier = Modifier.padding(end = 6.dp)) {
                Text(
                    text = title,
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onSurface,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    text = subtitle,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 1
                )
            }
        }
    }
}

@Composable
private fun HomeLivingWaveRibbon(
    isPlaying: Boolean,
    animationsLevel: String,
    primaryColor: Color,
    secondaryColor: Color,
    modifier: Modifier = Modifier
) {
    val phase = if (animationsLevel != "minimal") {
        val infinite = rememberInfiniteTransition(label = "homeWaveRibbonInf")
        infinite.animateFloat(
            initialValue = 0f,
            targetValue = (2.0 * PI).toFloat(),
            animationSpec = infiniteRepeatable(
                animation = tween(
                    durationMillis = if (isPlaying) 2800 else 6400,
                    easing = LinearEasing
                ),
                repeatMode = RepeatMode.Restart
            ),
            label = "homeWaveRibbonPhase"
        ).value
    } else {
        0.35f
    }
    val ampFactor by animateFloatAsState(
        targetValue = if (isPlaying) 1f else 0.42f,
        animationSpec = tween(durationMillis = 520),
        label = "homeWaveRibbonAmp"
    )
    val primaryPath = remember { Path() }
    val secondaryPath = remember { Path() }

    Canvas(modifier = modifier) {
        val w = size.width
        val h = size.height
        if (w <= 2f || h <= 2f) return@Canvas
        val midY = h * 0.5f
        val step = 10f
        val ampPrimary = h * 0.28f * ampFactor
        val ampSecondary = h * 0.20f * ampFactor
        val twoPi = (2.0 * PI).toFloat()

        primaryPath.reset()
        secondaryPath.reset()

        var x = 0f
        var started = false
        while (x <= w) {
            val norm = (x / w).coerceIn(0f, 1f)
            val edgeTaper = sin(norm * PI.toFloat()).coerceIn(0f, 1f)
            val y1 = midY + sin(norm * twoPi * 2.2f - phase) * ampPrimary * edgeTaper
            val y2 = midY + cos(norm * twoPi * 1.6f + phase * 0.8f) * ampSecondary * edgeTaper
            if (!started) {
                primaryPath.moveTo(x, y1)
                secondaryPath.moveTo(x, y2)
                started = true
            } else {
                primaryPath.lineTo(x, y1)
                secondaryPath.lineTo(x, y2)
            }
            x += step
        }

        drawPath(
            path = secondaryPath,
            color = secondaryColor.copy(alpha = if (isPlaying) 0.34f else 0.18f),
            style = Stroke(width = 1.8.dp.toPx(), cap = StrokeCap.Round)
        )
        drawPath(
            path = primaryPath,
            color = primaryColor.copy(alpha = if (isPlaying) 0.20f else 0.10f),
            style = Stroke(width = 5.5.dp.toPx(), cap = StrokeCap.Round)
        )
        drawPath(
            path = primaryPath,
            brush = Brush.horizontalGradient(
                colors = listOf(
                    primaryColor.copy(alpha = 0.08f),
                    primaryColor.copy(alpha = if (isPlaying) 0.82f else 0.48f),
                    secondaryColor.copy(alpha = if (isPlaying) 0.78f else 0.44f),
                    secondaryColor.copy(alpha = 0.08f)
                )
            ),
            style = Stroke(width = 2.2.dp.toPx(), cap = StrokeCap.Round)
        )
    }
}

@Composable
private fun SculptedQuickAction(
    label: String,
    badge: String,
    icon: ImageVector,
    idlePolygon: RoundedPolygon,
    pressedPolygon: RoundedPolygon,
    containerColor: Color,
    iconTint: Color,
    ambientRotationDeg: Float,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val interactionSource = remember { MutableInteractionSource() }
    val isPressed by interactionSource.collectIsPressedAsState()
    val morph = remember(idlePolygon, pressedPolygon) { Morph(idlePolygon, pressedPolygon) }
    val pathBuffer = remember { MorphPathBuffer() }

    val morphProgress by animateFloatAsState(
        targetValue = if (isPressed) 1f else 0.16f,
        animationSpec = VolnaMotion.MorphShapeSpring,
        label = "sculptedQuickMorph"
    )
    val pressRotDeg by animateFloatAsState(
        targetValue = if (isPressed) 28f else 0f,
        animationSpec = VolnaMotion.IconTiltSpring,
        label = "sculptedQuickPressRot"
    )

    val isDark = MaterialTheme.colorScheme.surface.luminance() < 0.5f
    val polygonFill = if (isDark) {
        containerColor
    } else {
        lerp(MaterialTheme.colorScheme.surfaceContainerHigh, iconTint, 0.30f)
    }
    val polygonBorder = remember(iconTint, isDark) {
        iconTint.copy(alpha = if (isDark) 0.28f else 0.42f)
    }
    val effectiveIconTint = if (isDark) {
        iconTint
    } else {
        lerp(containerColor, Color(0xFF0E141B), 0.36f)
    }

    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        modifier = modifier
            .minimumInteractiveComponentSize()
            .expressivePressBounce(interactionSource, pressedScale = 1.06f)
            .clickable(
                interactionSource = interactionSource,
                indication = androidx.compose.material3.ripple(bounded = false, radius = 38.dp),
                onClick = onClick
            )
            .padding(vertical = 4.dp, horizontal = 2.dp)
    ) {
        Box(
            contentAlignment = Alignment.Center,
            modifier = Modifier.size(58.dp)
        ) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .graphicsLayer {
                        rotationZ = ambientRotationDeg + pressRotDeg
                    }
                    .drawBehind {
                        val path = pathBuffer.build(
                            morph = morph,
                            progress = morphProgress,
                            width = size.width,
                            height = size.height,
                            rotationDegrees = 0f
                        )
                        drawPath(path = path, color = polygonFill)
                        drawPath(
                            path = path,
                            color = polygonBorder,
                            style = Stroke(width = 1.dp.toPx())
                        )
                    }
            )
            Icon(
                imageVector = icon,
                contentDescription = label,
                tint = effectiveIconTint,
                modifier = Modifier.size(23.dp)
            )
        }
        Spacer(modifier = Modifier.height(6.dp))
        Text(
            text = label,
            style = MaterialTheme.typography.labelMedium,
            fontWeight = FontWeight.Medium,
            color = MaterialTheme.colorScheme.onSurface,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
            textAlign = TextAlign.Center
        )
        Text(
            text = badge,
            style = MaterialTheme.typography.labelSmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
            textAlign = TextAlign.Center
        )
    }
}
