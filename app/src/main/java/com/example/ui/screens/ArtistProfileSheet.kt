package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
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
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.OpenInNew
import androidx.compose.material.icons.filled.Album
import androidx.compose.material.icons.filled.AutoStories
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Shuffle
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.FilledTonalIconButton
import androidx.compose.material3.Icon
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
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalUriHandler
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import com.example.data.model.PlaybackUiState
import com.example.data.model.Track
import com.example.data.remote.WikipediaArtistInfo
import com.example.ui.components.BlurredArtworkBackdrop
import com.example.ui.components.ExpressiveShapeIconButton
import com.example.ui.components.LocalSubScreenBottomPadding
import com.example.ui.components.TrackArtwork
import com.example.ui.components.TrackListRow
import com.example.ui.components.expressivePressBounce
import com.example.ui.components.formatDuration
import com.example.ui.components.pixelGroupShape
import com.example.ui.components.rememberMorphCornerDp
import com.example.ui.i18n.rememberAppStrings
import com.example.ui.theme.ExpressivePolygons
import com.example.ui.theme.PolygonShape
import com.example.ui.theme.rememberArtworkPalette
import java.util.Locale

@Composable
fun ArtistProfileScreen(
    artistName: String,
    allCatalogTracks: List<Track>,
    playbackState: PlaybackUiState,
    wikiInfo: WikipediaArtistInfo?,
    isLoadingWiki: Boolean,
    blurEnabled: Boolean,
    blurRadiusDp: Float,
    adaptivePaletteEnabled: Boolean,
    onBack: () -> Unit,
    onRefreshWiki: () -> Unit,
    onPlayAll: (List<Track>, Boolean) -> Unit,
    onPlayTrack: (Track, List<Track>) -> Unit,
    onLikeTrack: (Track) -> Unit,
    onDownloadTrack: (Track) -> Unit,
    onOpenTrackActions: (Track) -> Unit,
    modifier: Modifier = Modifier,
    onAddToQueueNext: ((Track) -> Unit)? = null,
    coverZoomOnPause: Boolean = true
) {
    val strings = rememberAppStrings()
    val en = strings.isEnglish
    val bottomOverlayPadding = LocalSubScreenBottomPadding.current
    BackHandler { onBack() }

    LaunchedEffect(artistName) {
        onRefreshWiki()
    }

    val artistTracks = remember(allCatalogTracks, artistName) {
        val target = artistName.trim().lowercase(Locale.ROOT)
        val primary = target.split(",", ";", " feat.", " ft.").firstOrNull()?.trim().orEmpty()
        allCatalogTracks.filter { track ->
            val trackArtist = track.artist.trim().lowercase(Locale.ROOT)
            trackArtist == target ||
                (primary.length >= 2 && trackArtist.contains(primary))
        }.ifEmpty {
            allCatalogTracks.filter {
                it.artist.equals(artistName, ignoreCase = true)
            }
        }
    }

    val albums = remember(artistTracks) {
        artistTracks
            .groupBy { it.album.ifBlank { if (en) "Singles" else "Синглы" } }
            .entries
            .map { (albumTitle, tracks) ->
                ArtistAlbumEntry(
                    title = albumTitle,
                    tracks = tracks,
                    artworkResName = tracks.first().artworkResName ?: "img_cover_midnight_1796959185385",
                    artworkUrl = tracks.firstNotNullOfOrNull { it.artworkUrl }
                )
            }
    }

    var selectedAlbumFilter by remember(artistName) { mutableStateOf<String?>(null) }
    val visibleTracks = remember(artistTracks, selectedAlbumFilter) {
        val album = selectedAlbumFilter
        if (album == null) artistTracks
        else artistTracks.filter { it.album.ifBlank { if (en) "Singles" else "Синглы" } == album }
    }

    val leadTrack = artistTracks.firstOrNull()
    val fallbackRes = leadTrack?.artworkResName ?: "img_cover_midnight_1796959185385"
    val fallbackUrl = artistTracks.firstNotNullOfOrNull { it.artworkUrl?.takeIf { u -> u.isNotBlank() } }
        ?: wikiInfo?.thumbnailUrl?.takeIf { it.isNotBlank() }
    val totalDurationMs = remember(artistTracks) { artistTracks.sumOf { it.durationMs } }

    val palette = rememberArtworkPalette(
        artworkResName = fallbackRes,
        artworkUrl = fallbackUrl,
        enabled = adaptivePaletteEnabled,
        fallbackAccent = MaterialTheme.colorScheme.primary,
        fallbackTopTint = MaterialTheme.colorScheme.primaryContainer,
        fallbackBottomTint = MaterialTheme.colorScheme.background
    )

    val isArtistPlaying = remember(playbackState.isPlaying, playbackState.currentTrack?.id, artistTracks) {
        val curId = playbackState.currentTrack?.id
        playbackState.isPlaying && curId != null && artistTracks.any { it.id == curId }
    }
    val heroWaveProgress = remember { Animatable(1f) }
    var lastArtistPlaying by remember { mutableStateOf(isArtistPlaying) }
    LaunchedEffect(isArtistPlaying) {
        if (isArtistPlaying && !lastArtistPlaying && coverZoomOnPause && artistTracks.isNotEmpty()) {
            heroWaveProgress.snapTo(0f)
            heroWaveProgress.animateTo(1f, tween(680, easing = FastOutSlowInEasing))
        } else if (!isArtistPlaying && lastArtistPlaying) {
            heroWaveProgress.snapTo(1f)
        }
        lastArtistPlaying = isArtistPlaying
    }

    BoxWithConstraints(
        modifier = modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .testTag("artist_profile_screen")
    ) {
        val isWideTwoPane = maxWidth >= 820.dp && maxWidth > maxHeight

        if (isWideTwoPane) {
            Row(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(bottom = bottomOverlayPadding)
            ) {
                LazyColumn(
                    contentPadding = PaddingValues(horizontal = 24.dp, vertical = 20.dp),
                    verticalArrangement = Arrangement.spacedBy(16.dp),
                    modifier = Modifier
                        .weight(0.44f)
                        .fillMaxHeight()
                ) {
                    item {
                        ArtistHeroCard(
                            artistName = artistName,
                            trackCount = artistTracks.size,
                            albumCount = albums.size,
                            totalDurationMs = totalDurationMs,
                            artworkResName = fallbackRes,
                            artworkUrl = fallbackUrl,
                            wikiDescription = wikiInfo?.description,
                            waveProgress = heroWaveProgress.value,
                            blurEnabled = blurEnabled,
                            blurRadiusDp = blurRadiusDp,
                            surfaceTopTint = palette.surfaceTopTint,
                            accentTint = palette.vibrantAccent,
                            canPlay = visibleTracks.isNotEmpty(),
                            onBack = onBack,
                            onPlayAll = { onPlayAll(visibleTracks, false) },
                            onShuffleAll = { onPlayAll(visibleTracks, true) }
                        )
                    }
                    item {
                        ArtistWikipediaCard(
                            wikiInfo = wikiInfo,
                            isLoading = isLoadingWiki,
                            isEnglish = en,
                            onRetry = onRefreshWiki
                        )
                    }
                }

                LazyColumn(
                    contentPadding = PaddingValues(start = 12.dp, end = 24.dp, top = 20.dp, bottom = 24.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp),
                    modifier = Modifier
                        .weight(0.56f)
                        .fillMaxHeight()
                ) {
                    if (albums.size > 1) {
                        item {
                            ArtistAlbumsStrip(
                                albums = albums,
                                selectedAlbum = selectedAlbumFilter,
                                isEnglish = en,
                                onSelectAlbum = { title ->
                                    selectedAlbumFilter = if (selectedAlbumFilter == title) null else title
                                }
                            )
                            Spacer(modifier = Modifier.height(10.dp))
                        }
                    }
                    item {
                        Text(
                            text = if (en) "Tracks (${visibleTracks.size})" else "Треки (${visibleTracks.size})",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold,
                            modifier = Modifier.padding(horizontal = 4.dp, vertical = 4.dp)
                        )
                    }
                    itemsIndexed(visibleTracks, key = { _, t -> t.id }) { idx, track ->
                        TrackListRow(
                            track = track,
                            isCurrent = playbackState.currentTrack?.id == track.id,
                            isPlaying = playbackState.isPlaying,
                            shape = pixelGroupShape(idx, visibleTracks.size),
                            onPlayClick = { onPlayTrack(track, visibleTracks) },
                            onLikeClick = { onLikeTrack(track) },
                            onDownloadClick = { onDownloadTrack(track) },
                            onOpenActions = { onOpenTrackActions(track) },
                            onAddToQueueNextClick = onAddToQueueNext?.let { cb -> { cb(track) } }
                        )
                    }
                }
            }
        } else {
            LazyColumn(
                contentPadding = PaddingValues(bottom = bottomOverlayPadding + 28.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                modifier = Modifier.fillMaxSize()
            ) {
                item {
                    ArtistHeroCard(
                        artistName = artistName,
                        trackCount = artistTracks.size,
                        albumCount = albums.size,
                        totalDurationMs = totalDurationMs,
                        artworkResName = fallbackRes,
                        artworkUrl = fallbackUrl,
                        wikiDescription = wikiInfo?.description,
                        waveProgress = heroWaveProgress.value,
                        blurEnabled = blurEnabled,
                        blurRadiusDp = blurRadiusDp,
                        surfaceTopTint = palette.surfaceTopTint,
                        accentTint = palette.vibrantAccent,
                        canPlay = visibleTracks.isNotEmpty(),
                        onBack = onBack,
                        onPlayAll = { onPlayAll(visibleTracks, false) },
                        onShuffleAll = { onPlayAll(visibleTracks, true) }
                    )
                }

                item {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .widthIn(max = 640.dp)
                            .padding(horizontal = 16.dp, vertical = 8.dp)
                    ) {
                        ArtistWikipediaCard(
                            wikiInfo = wikiInfo,
                            isLoading = isLoadingWiki,
                            isEnglish = en,
                            onRetry = onRefreshWiki
                        )
                    }
                }

                if (albums.size > 1) {
                    item {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .widthIn(max = 640.dp)
                                .padding(horizontal = 16.dp, vertical = 8.dp)
                        ) {
                            ArtistAlbumsStrip(
                                albums = albums,
                                selectedAlbum = selectedAlbumFilter,
                                isEnglish = en,
                                onSelectAlbum = { title ->
                                    selectedAlbumFilter = if (selectedAlbumFilter == title) null else title
                                }
                            )
                        }
                    }
                }

                item {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween,
                        modifier = Modifier
                            .fillMaxWidth()
                            .widthIn(max = 640.dp)
                            .padding(horizontal = 20.dp, vertical = 8.dp)
                    ) {
                        Text(
                            text = if (en) "Discography in Library" else "Треки в медиатеке",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold
                        )
                        if (selectedAlbumFilter != null) {
                            FilledTonalButton(
                                onClick = { selectedAlbumFilter = null },
                                contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp),
                                shape = CircleShape
                            ) {
                                Text(
                                    text = if (en) "All albums" else "Все альбомы",
                                    style = MaterialTheme.typography.labelMedium
                                )
                            }
                        }
                    }
                }

                if (visibleTracks.isEmpty()) {
                    item {
                        Surface(
                            color = MaterialTheme.colorScheme.surfaceContainerHigh,
                            shape = RoundedCornerShape(24.dp),
                            modifier = Modifier
                                .fillMaxWidth()
                                .widthIn(max = 640.dp)
                                .padding(horizontal = 16.dp, vertical = 12.dp)
                        ) {
                            Text(
                                text = if (en) "No local tracks found for this artist." else "Треки этого исполнителя не найдены в медиатеке.",
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                textAlign = TextAlign.Center,
                                modifier = Modifier.padding(24.dp)
                            )
                        }
                    }
                } else {
                    itemsIndexed(visibleTracks, key = { _, t -> t.id }) { idx, track ->
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .widthIn(max = 640.dp)
                                .padding(horizontal = 16.dp, vertical = 2.dp)
                        ) {
                            TrackListRow(
                                track = track,
                                isCurrent = playbackState.currentTrack?.id == track.id,
                                isPlaying = playbackState.isPlaying,
                                shape = pixelGroupShape(idx, visibleTracks.size),
                                onPlayClick = { onPlayTrack(track, visibleTracks) },
                                onLikeClick = { onLikeTrack(track) },
                                onDownloadClick = { onDownloadTrack(track) },
                                onOpenActions = { onOpenTrackActions(track) },
                                onAddToQueueNextClick = onAddToQueueNext?.let { cb -> { cb(track) } }
                            )
                        }
                    }
                }
            }
        }
    }
}

private data class ArtistAlbumEntry(
    val title: String,
    val tracks: List<Track>,
    val artworkResName: String,
    val artworkUrl: String?
)

@Composable
private fun ArtistHeroCard(
    artistName: String,
    trackCount: Int,
    albumCount: Int,
    totalDurationMs: Long,
    artworkResName: String,
    artworkUrl: String?,
    wikiDescription: String?,
    waveProgress: Float,
    blurEnabled: Boolean,
    blurRadiusDp: Float,
    surfaceTopTint: androidx.compose.ui.graphics.Color,
    accentTint: androidx.compose.ui.graphics.Color,
    canPlay: Boolean,
    onBack: () -> Unit,
    onPlayAll: () -> Unit,
    onShuffleAll: () -> Unit
) {
    val strings = rememberAppStrings()
    val en = strings.isEnglish
    val playInteraction = remember { MutableInteractionSource() }
    val shuffleInteraction = remember { MutableInteractionSource() }
    val playCorner = rememberMorphCornerDp(playInteraction, idleCorner = 24.dp, pressedCorner = 12.dp)
    val shuffleCorner = rememberMorphCornerDp(shuffleInteraction, idleCorner = 24.dp, pressedCorner = 12.dp)

    Box(
        modifier = Modifier
            .fillMaxWidth()
            .background(
                Brush.verticalGradient(
                    colors = listOf(
                        surfaceTopTint.copy(alpha = 0.72f),
                        MaterialTheme.colorScheme.background
                    )
                )
            )
    ) {
        BlurredArtworkBackdrop(
            artworkResName = artworkResName,
            artworkUrl = artworkUrl,
            blurEnabled = blurEnabled,
            blurRadiusDp = blurRadiusDp,
            scrimAlphaTop = 0.50f,
            scrimAlphaBottom = 0.98f,
            surfaceTopTint = surfaceTopTint,
            accentTint = accentTint,
            modifier = Modifier.matchParentSize()
        )

        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            modifier = Modifier
                .fillMaxWidth()
                .widthIn(max = 640.dp)
                .align(Alignment.TopCenter)
                .padding(horizontal = 16.dp, vertical = 12.dp)
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
                modifier = Modifier.fillMaxWidth()
            ) {
                ExpressiveShapeIconButton(
                    icon = Icons.AutoMirrored.Filled.ArrowBack,
                    contentDescription = strings.closeBtn,
                    restPolygon = ExpressivePolygons.SoftCircle,
                    activePolygon = ExpressivePolygons.Squircle,
                    onClick = onBack,
                    size = 46.dp,
                    modifier = Modifier.testTag("artist_back_button")
                )

                Surface(
                    color = MaterialTheme.colorScheme.surfaceContainerHigh.copy(alpha = 0.76f),
                    shape = CircleShape,
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.35f))
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Filled.Person,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.size(16.dp)
                        )
                        Text(
                            text = if (en) "Artist" else "Исполнитель",
                            style = MaterialTheme.typography.labelMedium,
                            fontWeight = FontWeight.SemiBold
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(14.dp))

            val avatarShape = remember { PolygonShape(ExpressivePolygons.Cookie8) }
            Box(
                contentAlignment = Alignment.Center,
                modifier = Modifier.size(176.dp)
            ) {
                if (waveProgress in 0.005f..0.995f) {
                    Canvas(modifier = Modifier.fillMaxSize()) {
                        val fade = (1f - waveProgress) * (1f - waveProgress * 0.2f)
                        val r1 = size.minDimension * (0.40f + 0.18f * waveProgress)
                        drawCircle(
                            brush = Brush.radialGradient(
                                colors = listOf(
                                    Color.Transparent,
                                    accentTint.copy(alpha = fade * 0.26f),
                                    Color.Transparent
                                )
                            ),
                            radius = r1
                        )
                        drawCircle(
                            color = accentTint.copy(alpha = fade * 0.48f),
                            radius = r1 * 0.94f,
                            style = Stroke(width = (2.6f * (1f - waveProgress * 0.5f)).dp.toPx())
                        )
                    }
                }
                Box(
                    contentAlignment = Alignment.Center,
                    modifier = Modifier
                        .size(144.dp)
                        .clip(avatarShape)
                        .background(MaterialTheme.colorScheme.surfaceContainerHighest)
                ) {
                    TrackArtwork(
                        artworkResName = artworkResName,
                        artworkUrl = artworkUrl,
                        contentDescription = artistName,
                        shape = avatarShape,
                        maxDecodeSizePx = 420,
                        modifier = Modifier.fillMaxSize()
                    )
                }
            }

            Spacer(modifier = Modifier.height(14.dp))

            Text(
                text = artistName,
                style = MaterialTheme.typography.displaySmall,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.onBackground,
                textAlign = TextAlign.Center,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier.padding(horizontal = 12.dp)
            )

            if (!wikiDescription.isNullOrBlank()) {
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = wikiDescription.replaceFirstChar { it.titlecase(Locale.getDefault()) },
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.primary,
                    textAlign = TextAlign.Center,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )
            }

            Spacer(modifier = Modifier.height(6.dp))
            val statsLine = if (en) {
                "$trackCount tracks • $albumCount albums • ${formatDuration(totalDurationMs)}"
            } else {
                "$trackCount треков • $albumCount альб. • ${formatDuration(totalDurationMs)}"
            }
            Text(
                text = statsLine,
                style = MaterialTheme.typography.labelLarge,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )

            Spacer(modifier = Modifier.height(16.dp))

            Row(
                horizontalArrangement = Arrangement.spacedBy(10.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Button(
                    onClick = onPlayAll,
                    enabled = canPlay,
                    interactionSource = playInteraction,
                    shape = RoundedCornerShape(playCorner),
                    modifier = Modifier
                        .weight(1f)
                        .height(50.dp)
                        .expressivePressBounce(playInteraction)
                        .testTag("artist_play_all_button")
                ) {
                    Icon(Icons.Filled.PlayArrow, contentDescription = null)
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = if (en) "Play" else "Слушать",
                        fontWeight = FontWeight.SemiBold
                    )
                }

                FilledTonalButton(
                    onClick = onShuffleAll,
                    enabled = canPlay,
                    interactionSource = shuffleInteraction,
                    shape = RoundedCornerShape(shuffleCorner),
                    colors = ButtonDefaults.filledTonalButtonColors(
                        containerColor = MaterialTheme.colorScheme.secondaryContainer,
                        contentColor = MaterialTheme.colorScheme.onSecondaryContainer
                    ),
                    modifier = Modifier
                        .weight(1f)
                        .height(50.dp)
                        .expressivePressBounce(shuffleInteraction)
                        .testTag("artist_shuffle_button")
                ) {
                    Icon(Icons.Filled.Shuffle, contentDescription = null)
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = if (en) "Shuffle" else "Перемешать",
                        fontWeight = FontWeight.SemiBold
                    )
                }
            }
        }
    }
}

@Composable
private fun ArtistWikipediaCard(
    wikiInfo: WikipediaArtistInfo?,
    isLoading: Boolean,
    isEnglish: Boolean,
    onRetry: () -> Unit
) {
    val uriHandler = LocalUriHandler.current
    val linkInteraction = remember { MutableInteractionSource() }
    val linkCorner = rememberMorphCornerDp(linkInteraction, idleCorner = 20.dp, pressedCorner = 10.dp)

    Surface(
        color = MaterialTheme.colorScheme.surfaceContainerHigh,
        shape = RoundedCornerShape(24.dp),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.25f)),
        modifier = Modifier
            .fillMaxWidth()
            .testTag("artist_wikipedia_card")
    ) {
        Column(
            verticalArrangement = Arrangement.spacedBy(10.dp),
            modifier = Modifier.padding(16.dp)
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Surface(
                        color = MaterialTheme.colorScheme.primaryContainer,
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier.size(32.dp)
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Icon(
                                imageVector = Icons.Filled.AutoStories,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.onPrimaryContainer,
                                modifier = Modifier.size(18.dp)
                            )
                        }
                    }
                    Column {
                        Text(
                            text = if (isEnglish) "About Artist • Wikipedia" else "Об исполнителе • Википедия",
                            style = MaterialTheme.typography.titleSmall,
                            fontWeight = FontWeight.Bold
                        )
                        if (wikiInfo != null) {
                            Text(
                                text = wikiInfo.lang.uppercase(Locale.ROOT),
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.primary
                            )
                        }
                    }
                }

                if (!isLoading && wikiInfo == null) {
                    FilledTonalIconButton(
                        onClick = onRetry,
                        modifier = Modifier.minimumInteractiveComponentSize()
                    ) {
                        Icon(
                            imageVector = Icons.Filled.Refresh,
                            contentDescription = if (isEnglish) "Retry" else "Обновить",
                            modifier = Modifier.size(18.dp)
                        )
                    }
                }
            }

            AnimatedVisibility(
                visible = isLoading,
                enter = fadeIn(),
                exit = fadeOut()
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                    modifier = Modifier.padding(vertical = 8.dp)
                ) {
                    CircularProgressIndicator(
                        modifier = Modifier.size(20.dp),
                        strokeWidth = 2.5.dp
                    )
                    Text(
                        text = if (isEnglish) "Loading biography from Wikipedia…" else "Загружаем справку из Википедии…",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }

            if (!isLoading && wikiInfo != null) {
                Text(
                    text = wikiInfo.extract,
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurface
                )
                val pageUrl = wikiInfo.pageUrl
                if (!pageUrl.isNullOrBlank()) {
                    FilledTonalButton(
                        onClick = { runCatching { uriHandler.openUri(pageUrl) } },
                        interactionSource = linkInteraction,
                        shape = RoundedCornerShape(linkCorner),
                        modifier = Modifier.expressivePressBounce(linkInteraction)
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.OpenInNew,
                            contentDescription = null,
                            modifier = Modifier.size(16.dp)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = if (isEnglish) "Read full article" else "Открыть в Википедии",
                            style = MaterialTheme.typography.labelLarge
                        )
                    }
                }
            } else if (!isLoading && wikiInfo == null) {
                Text(
                    text = if (isEnglish) {
                        "No Wikipedia article found yet (or offline). Tap refresh when online."
                    } else {
                        "Статья в Википедии не найдена или нет сети. Можно обновить позже."
                    },
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
    }
}

@Composable
private fun ArtistAlbumsStrip(
    albums: List<ArtistAlbumEntry>,
    selectedAlbum: String?,
    isEnglish: Boolean,
    onSelectAlbum: (String) -> Unit
) {
    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        Text(
            text = if (isEnglish) "Albums (${albums.size})" else "Альбомы (${albums.size})",
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.Bold,
            modifier = Modifier.padding(horizontal = 4.dp)
        )
        LazyRow(
            horizontalArrangement = Arrangement.spacedBy(10.dp),
            contentPadding = PaddingValues(horizontal = 4.dp)
        ) {
            items(albums, key = { it.title }) { album ->
                val isSelected = selectedAlbum == album.title
                val interaction = remember { MutableInteractionSource() }
                val corner = rememberMorphCornerDp(
                    interactionSource = interaction,
                    idleCorner = if (isSelected) 16.dp else 22.dp,
                    pressedCorner = 12.dp
                )
                Surface(
                    onClick = { onSelectAlbum(album.title) },
                    interactionSource = interaction,
                    color = if (isSelected) MaterialTheme.colorScheme.primaryContainer
                    else MaterialTheme.colorScheme.surfaceContainerHigh,
                    shape = RoundedCornerShape(corner),
                    border = if (isSelected) BorderStroke(1.5.dp, MaterialTheme.colorScheme.primary) else null,
                    modifier = Modifier
                        .width(136.dp)
                        .expressivePressBounce(interaction)
                ) {
                    Column(
                        verticalArrangement = Arrangement.spacedBy(6.dp),
                        modifier = Modifier.padding(10.dp)
                    ) {
                        TrackArtwork(
                            artworkResName = album.artworkResName,
                            artworkUrl = album.artworkUrl,
                            contentDescription = album.title,
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(112.dp)
                                .clip(RoundedCornerShape(14.dp))
                        )
                        Text(
                            text = album.title,
                            style = MaterialTheme.typography.labelLarge,
                            fontWeight = FontWeight.SemiBold,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                            color = if (isSelected) MaterialTheme.colorScheme.onPrimaryContainer else MaterialTheme.colorScheme.onSurface
                        )
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Filled.Album,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.onSurfaceVariant,
                                modifier = Modifier.size(12.dp)
                            )
                            Text(
                                text = "${album.tracks.size}",
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                }
            }
        }
    }
}
