package com.example.ui.screens

import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.net.Uri
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.asPaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.BarChart
import androidx.compose.material.icons.filled.Bookmark
import androidx.compose.material.icons.filled.BookmarkAdd
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.DeleteOutline
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Image
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Shuffle
import androidx.compose.material.icons.outlined.Circle
import androidx.compose.material3.Button
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import com.example.ui.components.VolnaPixelDialog
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.material.icons.automirrored.filled.PlaylistAdd
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.data.model.PlaybackProgress
import com.example.data.model.PlaybackUiState
import com.example.data.model.Track
import com.example.data.model.TrackBookmark
import com.example.ui.components.ExpressiveShapeIconButton
import com.example.ui.components.LocalSubScreenBottomPadding
import com.example.ui.components.TrackArtwork
import com.example.ui.components.TrackListRow
import com.example.ui.components.formatDuration
import com.example.ui.i18n.rememberAppStrings
import com.example.ui.theme.ExpressivePolygons
import androidx.compose.material.icons.filled.CloudDone
import androidx.compose.material.icons.filled.CloudSync
import androidx.compose.material.icons.filled.ContentCopy
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Key
import androidx.compose.material.icons.filled.Public
import androidx.compose.material.icons.filled.SwapHoriz
import androidx.compose.material.icons.automirrored.filled.Logout
import androidx.compose.material.icons.automirrored.filled.OpenInNew
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.LocalContext
import androidx.compose.runtime.LaunchedEffect
import com.example.data.model.SpotifyAuthState
import com.example.data.remote.SpotifyPkceHelper
import com.example.ui.components.PixelGroupCard
import com.example.ui.components.pixelGroupShape
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch

@Composable
fun CollectionTracksScreen(
    title: String,
    subtitle: String,
    tracks: List<Track>,
    playbackState: PlaybackUiState,
    onBack: () -> Unit,
    onPlayAll: (List<Track>, Boolean) -> Unit,
    onPlayTrack: (Track, List<Track>) -> Unit,
    onLikeTrack: (Track) -> Unit,
    onDownloadTrack: (Track) -> Unit,
    onOpenTrackActions: (Track) -> Unit,
    modifier: Modifier = Modifier,
    onAddToQueueNext: (Track) -> Unit = {}
) {
    val strings = rememberAppStrings()
    val bottomOverlayPadding = LocalSubScreenBottomPadding.current
    BackHandler { onBack() }

    val lead = tracks.firstOrNull()

    LazyColumn(
        contentPadding = PaddingValues(bottom = bottomOverlayPadding + 20.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        modifier = modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
    ) {
        item {
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                modifier = Modifier
                    .fillMaxWidth()
                    .widthIn(max = 640.dp)
                    .padding(16.dp)
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    ExpressiveShapeIconButton(
                        icon = Icons.AutoMirrored.Filled.ArrowBack,
                        contentDescription = strings.closeBtn,
                        restPolygon = ExpressivePolygons.SoftCircle,
                        activePolygon = ExpressivePolygons.Squircle,
                        onClick = onBack,
                        size = 46.dp
                    )
                    Spacer(modifier = Modifier.width(12.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = title,
                            style = MaterialTheme.typography.headlineSmall,
                            fontWeight = FontWeight.Bold,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        Text(
                            text = "$subtitle • ${tracks.size} ${strings.tracksCountSuffix}",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            maxLines = 1
                        )
                    }
                }

                if (lead != null) {
                    Spacer(modifier = Modifier.height(14.dp))
                    TrackArtwork(
                        artworkResName = lead.artworkResName,
                        artworkUrl = lead.artworkUrl,
                        contentDescription = title,
                        shape = RoundedCornerShape(22.dp),
                        maxDecodeSizePx = 360,
                        modifier = Modifier.size(132.dp)
                    )
                }

                Spacer(modifier = Modifier.height(16.dp))
                Row(
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Button(
                        onClick = { onPlayAll(tracks, false) },
                        enabled = tracks.isNotEmpty(),
                        shape = RoundedCornerShape(22.dp),
                        modifier = Modifier.weight(1f)
                    ) {
                        Icon(Icons.Filled.PlayArrow, contentDescription = null)
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(strings.listenBtn)
                    }
                    FilledTonalButton(
                        onClick = { onPlayAll(tracks, true) },
                        enabled = tracks.isNotEmpty(),
                        shape = RoundedCornerShape(18.dp),
                        modifier = Modifier.weight(1f)
                    ) {
                        Icon(Icons.Filled.Shuffle, contentDescription = null)
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(strings.actionMix)
                    }
                }
            }
        }

        itemsIndexed(tracks, key = { _, it -> it.id }, contentType = { _, _ -> "track_row" }) { idx, track ->
            val isCurrent = playbackState.currentTrack?.id == track.id
            Box(
                modifier = Modifier
                    .widthIn(max = 640.dp)
                    .animateItem()
            ) {
                TrackListRow(
                    track = track,
                    isCurrent = isCurrent,
                    isPlaying = isCurrent && playbackState.isPlaying,
                    shape = com.example.ui.components.pixelGroupShape(idx, tracks.size),
                    onPlayClick = { onPlayTrack(track, tracks) },
                    onLikeClick = { onLikeTrack(track) },
                    onDownloadClick = { onDownloadTrack(track) },
                    onOpenActions = { onOpenTrackActions(track) },
                    onAddToQueueNextClick = { onAddToQueueNext(track) }
                )
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AddTracksToPlaylistDialog(
    allTracks: List<Track>,
    existingIds: Set<String>,
    onDismiss: () -> Unit,
    onAddSelected: (List<String>) -> Unit
) {
    val strings = rememberAppStrings()
    var query by remember { mutableStateOf("") }
    var chosenIds by remember { mutableStateOf(emptySet<String>()) }
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    val candidates = remember(allTracks, existingIds, query) {
        val q = query.trim().lowercase()
        allTracks.filter {
            it.id !in existingIds &&
                (q.isBlank() || it.title.lowercase().contains(q) || it.artist.lowercase().contains(q))
        }
    }

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        sheetMaxWidth = 560.dp,
        containerColor = MaterialTheme.colorScheme.surfaceContainerLow,
        shape = RoundedCornerShape(topStart = 28.dp, topEnd = 28.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 18.dp)
                .padding(bottom = 18.dp)
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(12.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Surface(
                    shape = RoundedCornerShape(14.dp),
                    color = MaterialTheme.colorScheme.primaryContainer,
                    contentColor = MaterialTheme.colorScheme.onPrimaryContainer,
                    modifier = Modifier.size(42.dp)
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.PlaylistAdd,
                            contentDescription = null,
                            modifier = Modifier.size(22.dp)
                        )
                    }
                }
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = strings.playlistAddTracksTitle,
                        style = MaterialTheme.typography.titleLarge,
                        fontWeight = FontWeight.Bold,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Text(
                        text = "${candidates.size} ${strings.tracksCountSuffix}",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                if (chosenIds.isNotEmpty()) {
                    Surface(
                        shape = CircleShape,
                        color = MaterialTheme.colorScheme.primaryContainer
                    ) {
                        Text(
                            text = "${chosenIds.size}",
                            style = MaterialTheme.typography.labelLarge,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onPrimaryContainer,
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(14.dp))

            OutlinedTextField(
                value = query,
                onValueChange = { query = it },
                placeholder = { Text(strings.filterLibraryHint) },
                leadingIcon = { Icon(Icons.Filled.Search, contentDescription = null) },
                trailingIcon = {
                    if (query.isNotEmpty()) {
                        IconButton(onClick = { query = "" }) {
                            Icon(Icons.Filled.Close, contentDescription = strings.searchClear)
                        }
                    }
                },
                singleLine = true,
                shape = RoundedCornerShape(22.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("add_tracks_search_input")
            )

            Spacer(modifier = Modifier.height(12.dp))

            val itemClipShape = remember { RoundedCornerShape(18.dp) }
            val itemCoverShape = remember { RoundedCornerShape(12.dp) }

            if (candidates.isEmpty()) {
                Box(
                    contentAlignment = Alignment.Center,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(180.dp)
                ) {
                    Text(
                        text = strings.emptyTracksTitle,
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            } else {
                LazyColumn(
                    verticalArrangement = Arrangement.spacedBy(6.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(320.dp)
                ) {
                    items(candidates, key = { it.id }, contentType = { "playlist_candidate" }) { track ->
                        val picked = track.id in chosenIds
                        val rowColor by animateColorAsState(
                            targetValue = if (picked) {
                                MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.62f)
                            } else {
                                MaterialTheme.colorScheme.surfaceContainerHigh.copy(alpha = 0.72f)
                            },
                            animationSpec = tween(160),
                            label = "addTrackPickBg"
                        )
                        val borderColor by animateColorAsState(
                            targetValue = if (picked) {
                                MaterialTheme.colorScheme.primary.copy(alpha = 0.5f)
                            } else {
                                Color.Transparent
                            },
                            animationSpec = tween(160),
                            label = "addTrackPickBorder"
                        )
                        Surface(
                            onClick = {
                                chosenIds = if (picked) chosenIds - track.id else chosenIds + track.id
                            },
                            shape = itemClipShape,
                            color = rowColor,
                            border = BorderStroke(1.dp, borderColor),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = 10.dp, vertical = 8.dp)
                            ) {
                                TrackArtwork(
                                    artworkResName = track.artworkResName,
                                    artworkUrl = track.artworkUrl,
                                    contentDescription = track.title,
                                    shape = itemCoverShape,
                                    maxDecodeSizePx = 180,
                                    modifier = Modifier.size(46.dp)
                                )
                                Spacer(modifier = Modifier.width(12.dp))
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = track.title,
                                        style = MaterialTheme.typography.titleSmall,
                                        fontWeight = FontWeight.SemiBold,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                    Text(
                                        text = "${track.artist} • ${formatDuration(track.durationMs)}",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                }
                                Spacer(modifier = Modifier.width(10.dp))
                                Icon(
                                    imageVector = if (picked) Icons.Filled.CheckCircle else Icons.Outlined.Circle,
                                    contentDescription = null,
                                    tint = if (picked) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant,
                                    modifier = Modifier.size(22.dp)
                                )
                            }
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(14.dp))
            HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.3f))
            Spacer(modifier = Modifier.height(12.dp))

            Row(
                horizontalArrangement = Arrangement.spacedBy(10.dp),
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.fillMaxWidth()
            ) {
                OutlinedButton(
                    onClick = onDismiss,
                    shape = RoundedCornerShape(18.dp),
                    modifier = Modifier
                        .weight(1f)
                        .height(48.dp)
                ) {
                    Text(strings.cancelBtn, maxLines = 1)
                }
                Button(
                    onClick = { onAddSelected(chosenIds.toList()) },
                    enabled = chosenIds.isNotEmpty(),
                    shape = RoundedCornerShape(18.dp),
                    modifier = Modifier
                        .weight(1.35f)
                        .height(48.dp)
                        .testTag("add_tracks_confirm_button")
                ) {
                    Text(
                        text = if (chosenIds.isNotEmpty()) "${strings.addBtn} (${chosenIds.size})" else strings.addBtn,
                        maxLines = 1,
                        softWrap = false
                    )
                }
            }
        }
    }
}

@Composable
fun TrackEditorDialog(
    track: Track,
    onCopyCoverUri: suspend (Uri) -> String?,
    onDismiss: () -> Unit,
    onSave: (title: String, artist: String, album: String, genreTag: String, artworkUrl: String?) -> Unit
) {
    val strings = rememberAppStrings()
    val scope = rememberCoroutineScope()
    var title by remember(track.id) { mutableStateOf(track.title) }
    var artist by remember(track.id) { mutableStateOf(track.artist) }
    var album by remember(track.id) { mutableStateOf(track.album) }
    var genre by remember(track.id) { mutableStateOf(track.genreTag) }
    var artworkUrl by remember(track.id) { mutableStateOf(track.artworkUrl) }

    val photoPicker = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia()
    ) { uri ->
        if (uri != null) {
            scope.launch {
                val copied = onCopyCoverUri(uri)
                if (!copied.isNullOrBlank()) {
                    artworkUrl = copied
                }
            }
        }
    }

    VolnaPixelDialog(
        onDismissRequest = onDismiss,
        title = strings.editTrackTitle,
        badgeIcon = Icons.Filled.Edit,
        badgeColor = MaterialTheme.colorScheme.primaryContainer,
        badgeTint = MaterialTheme.colorScheme.primary,
        dismissButton = {
            FilledTonalButton(onClick = onDismiss, shape = CircleShape) {
                Text(strings.cancelBtn)
            }
        },
        confirmButton = {
            Button(
                onClick = { onSave(title, artist, album, genre, artworkUrl) },
                enabled = title.isNotBlank(),
                shape = CircleShape
            ) {
                Text(strings.lyricsSaveBtn, fontWeight = FontWeight.Bold)
            }
        }
    ) {
        Column(
            verticalArrangement = Arrangement.spacedBy(10.dp),
            modifier = Modifier.verticalScroll(rememberScrollState())
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                TrackArtwork(
                    artworkResName = track.artworkResName,
                    artworkUrl = artworkUrl,
                    contentDescription = title,
                    shape = RoundedCornerShape(16.dp),
                    maxDecodeSizePx = 180,
                    modifier = Modifier.size(72.dp)
                )
                OutlinedButton(
                    onClick = {
                        photoPicker.launch(PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly))
                    },
                    shape = CircleShape,
                    modifier = Modifier.weight(1f)
                ) {
                    Icon(Icons.Filled.Image, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(strings.editTrackPickCoverBtn, maxLines = 2)
                }
            }

            OutlinedTextField(
                value = title,
                onValueChange = { title = it },
                label = { Text(strings.editTrackTitleLabel) },
                singleLine = true,
                shape = RoundedCornerShape(16.dp),
                modifier = Modifier.fillMaxWidth()
            )
            OutlinedTextField(
                value = artist,
                onValueChange = { artist = it },
                label = { Text(strings.editTrackArtistLabel) },
                singleLine = true,
                shape = RoundedCornerShape(16.dp),
                modifier = Modifier.fillMaxWidth()
            )
            OutlinedTextField(
                value = album,
                onValueChange = { album = it },
                label = { Text(strings.editTrackAlbumLabel) },
                singleLine = true,
                shape = RoundedCornerShape(16.dp),
                modifier = Modifier.fillMaxWidth()
            )
            OutlinedTextField(
                value = genre,
                onValueChange = { genre = it },
                label = { Text(strings.editTrackGenreLabel) },
                singleLine = true,
                shape = RoundedCornerShape(16.dp),
                modifier = Modifier.fillMaxWidth()
            )
        }
    }
}

@Composable
fun BatchTrackEditorDialog(
    tracks: List<Track>,
    onCopyCoverUri: suspend (Uri) -> String?,
    onDismiss: () -> Unit,
    onSave: (artist: String?, album: String?, genreTag: String?, artworkUrl: String?) -> Unit
) {
    val strings = rememberAppStrings()
    val scope = rememberCoroutineScope()
    var artist by remember { mutableStateOf("") }
    var album by remember { mutableStateOf("") }
    var genre by remember { mutableStateOf("") }
    var artworkUrl by remember { mutableStateOf<String?>(null) }
    val previewTrack = tracks.firstOrNull()

    val photoPicker = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia()
    ) { uri ->
        if (uri != null) {
            scope.launch {
                val copied = onCopyCoverUri(uri)
                if (!copied.isNullOrBlank()) {
                    artworkUrl = copied
                }
            }
        }
    }

    val hasChanges = artist.isNotBlank() || album.isNotBlank() || genre.isNotBlank() || artworkUrl != null
    VolnaPixelDialog(
        onDismissRequest = onDismiss,
        title = "${strings.batchEditTagsTitle} (${tracks.size})",
        subtitle = strings.batchEditTagsSub,
        badgeIcon = Icons.Filled.Edit,
        badgeColor = MaterialTheme.colorScheme.secondaryContainer,
        badgeTint = MaterialTheme.colorScheme.onSecondaryContainer,
        dismissButton = {
            FilledTonalButton(onClick = onDismiss, shape = CircleShape) {
                Text(strings.cancelBtn)
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    onSave(
                        artist.trim().takeIf { it.isNotBlank() },
                        album.trim().takeIf { it.isNotBlank() },
                        genre.trim().takeIf { it.isNotBlank() },
                        artworkUrl
                    )
                },
                enabled = hasChanges,
                shape = CircleShape
            ) {
                Text(strings.batchEditApplyBtn, fontWeight = FontWeight.Bold)
            }
        }
    ) {
        Column(
            verticalArrangement = Arrangement.spacedBy(10.dp),
            modifier = Modifier.verticalScroll(rememberScrollState())
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                TrackArtwork(
                    artworkResName = previewTrack?.artworkResName,
                    artworkUrl = artworkUrl ?: previewTrack?.artworkUrl,
                    contentDescription = strings.batchEditTagsTitle,
                    shape = RoundedCornerShape(16.dp),
                    maxDecodeSizePx = 180,
                    modifier = Modifier.size(64.dp)
                )
                OutlinedButton(
                    onClick = {
                        photoPicker.launch(PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly))
                    },
                    shape = CircleShape,
                    modifier = Modifier.weight(1f)
                ) {
                    Icon(Icons.Filled.Image, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(strings.editTrackPickCoverBtn, maxLines = 2)
                }
            }

            OutlinedTextField(
                value = artist,
                onValueChange = { artist = it },
                label = { Text(strings.editTrackArtistLabel) },
                placeholder = { Text(strings.batchEditKeepHint) },
                singleLine = true,
                shape = RoundedCornerShape(16.dp),
                modifier = Modifier.fillMaxWidth()
            )
            OutlinedTextField(
                value = album,
                onValueChange = { album = it },
                label = { Text(strings.editTrackAlbumLabel) },
                placeholder = { Text(strings.batchEditKeepHint) },
                singleLine = true,
                shape = RoundedCornerShape(16.dp),
                modifier = Modifier.fillMaxWidth()
            )
            OutlinedTextField(
                value = genre,
                onValueChange = { genre = it },
                label = { Text(strings.editTrackGenreLabel) },
                placeholder = { Text(strings.batchEditKeepHint) },
                singleLine = true,
                shape = RoundedCornerShape(16.dp),
                modifier = Modifier.fillMaxWidth()
            )
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ListeningInsightsSheet(
    allTracks: List<Track>,
    totalListeningMs: Long,
    wrappedYear: Int = java.util.Calendar.getInstance().get(java.util.Calendar.YEAR),
    onOpenWrapped: (() -> Unit)? = null,
    onDismiss: () -> Unit
) {
    val strings = rememberAppStrings()
    val totalPlays = remember(allTracks) { allTracks.sumOf { it.playCount } }
    val losslessCount = remember(allTracks) {
        allTracks.count { it.audioFormat.uppercase() in setOf("FLAC", "WAV", "ALAC", "OPUS") || it.sampleRateHz >= 48000 }
    }
    val losslessPct = if (allTracks.isNotEmpty()) ((losslessCount * 100f) / allTracks.size).toInt() else 0

    val topArtists = remember(allTracks) {
        allTracks.groupBy { it.artist.ifBlank { "Unknown" } }
            .map { (artist, items) -> artist to (items.sumOf { it.playCount } + items.size) }
            .sortedByDescending { it.second }
            .take(5)
    }
    val maxArtistScore = (topArtists.maxOfOrNull { it.second } ?: 1).coerceAtLeast(1)

    val formatBreakdown = remember(allTracks) {
        allTracks.groupingBy { it.audioFormat.uppercase().ifBlank { "AUDIO" } }
            .eachCount()
            .entries
            .sortedByDescending { it.value }
            .take(6)
    }

    val timeStr = remember(totalListeningMs, strings.isEnglish) {
        val totalMin = (totalListeningMs / 60_000L).toInt()
        val hrs = totalMin / 60
        val mins = totalMin % 60
        if (hrs > 0) {
            if (strings.isEnglish) "${hrs}h ${mins}m" else "${hrs}ч ${mins}м"
        } else {
            "$totalMin ${strings.minUnitShort}"
        }
    }

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetMaxWidth = 560.dp,
        containerColor = MaterialTheme.colorScheme.surface
    ) {
        Column(
            verticalArrangement = Arrangement.spacedBy(10.dp),
            modifier = Modifier
                .fillMaxWidth()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 16.dp, vertical = 10.dp)
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Box(
                    contentAlignment = Alignment.Center,
                    modifier = Modifier
                        .size(42.dp)
                        .clip(CircleShape)
                        .background(MaterialTheme.colorScheme.primaryContainer)
                ) {
                    Icon(
                        imageVector = Icons.Filled.BarChart,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.onPrimaryContainer,
                        modifier = Modifier.size(22.dp)
                    )
                }
                Spacer(modifier = Modifier.width(12.dp))
                Column {
                    Text(strings.statsInsightsTitle, style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.Bold)
                    Text(strings.statsOverviewSub, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
            }

            if (onOpenWrapped != null) {
                com.example.ui.components.PixelGroupedNavRow(
                    icon = Icons.Filled.AutoAwesome,
                    title = "${strings.wrappedBannerTitle} $wrappedYear",
                    subtitle = strings.wrappedBannerSubtitle,
                    badgeColor = MaterialTheme.colorScheme.primary,
                    iconTint = MaterialTheme.colorScheme.onPrimary,
                    shape = RoundedCornerShape(20.dp),
                    containerColor = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.65f),
                    trailingBadge = strings.wrappedOpenBtn,
                    onClick = {
                        onDismiss()
                        onOpenWrapped()
                    }
                )
            }

            Row(
                horizontalArrangement = Arrangement.spacedBy(3.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                StatHighlightBox(
                    label = strings.accountStatsTime,
                    value = timeStr,
                    shape = RoundedCornerShape(topStart = 20.dp, bottomStart = 20.dp, topEnd = 6.dp, bottomEnd = 6.dp),
                    modifier = Modifier.weight(1f)
                )
                StatHighlightBox(
                    label = strings.accountStatsPlays,
                    value = totalPlays.toString(),
                    shape = RoundedCornerShape(6.dp),
                    modifier = Modifier.weight(1f)
                )
                StatHighlightBox(
                    label = strings.statsLosslessShare,
                    value = "$losslessPct%",
                    shape = RoundedCornerShape(topStart = 6.dp, bottomStart = 6.dp, topEnd = 20.dp, bottomEnd = 20.dp),
                    modifier = Modifier.weight(1f)
                )
            }

            if (topArtists.isNotEmpty()) {
                com.example.ui.components.PixelSectionHeader(strings.statsTopArtists)
                com.example.ui.components.PixelGroupCard(shape = RoundedCornerShape(20.dp)) {
                    topArtists.forEach { (artist, score) ->
                        Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                            Row(
                                horizontalArrangement = Arrangement.SpaceBetween,
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Text(artist, style = MaterialTheme.typography.bodyMedium, fontWeight = FontWeight.Medium, maxLines = 1, overflow = TextOverflow.Ellipsis, modifier = Modifier.weight(1f))
                                Text("$score", style = MaterialTheme.typography.labelMedium, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.primary)
                            }
                            LinearProgressIndicator(
                                progress = { (score.toFloat() / maxArtistScore).coerceIn(0.08f, 1f) },
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(7.dp)
                                    .clip(CircleShape)
                            )
                        }
                    }
                }
            }

            if (formatBreakdown.isNotEmpty()) {
                com.example.ui.components.PixelSectionHeader(strings.statsFormatsBreakdown)
                val topFormats = formatBreakdown.take(4)
                Row(
                    horizontalArrangement = Arrangement.spacedBy(3.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    topFormats.forEachIndexed { idx, (fmt, count) ->
                        val fmtShape = when {
                            topFormats.size <= 1 -> RoundedCornerShape(20.dp)
                            idx == 0 -> RoundedCornerShape(topStart = 20.dp, bottomStart = 20.dp, topEnd = 6.dp, bottomEnd = 6.dp)
                            idx == topFormats.lastIndex -> RoundedCornerShape(topStart = 6.dp, bottomStart = 6.dp, topEnd = 20.dp, bottomEnd = 20.dp)
                            else -> RoundedCornerShape(6.dp)
                        }
                        Surface(
                            shape = fmtShape,
                            color = MaterialTheme.colorScheme.surfaceContainerHigh,
                            modifier = Modifier.weight(1f)
                        ) {
                            Column(
                                horizontalAlignment = Alignment.CenterHorizontally,
                                modifier = Modifier.padding(vertical = 10.dp, horizontal = 4.dp)
                            ) {
                                Text(fmt, style = MaterialTheme.typography.labelMedium, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.primary)
                                Text("$count", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                            }
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(16.dp))
        }
    }
}

@Composable
private fun StatHighlightBox(
    label: String,
    value: String,
    modifier: Modifier = Modifier,
    shape: androidx.compose.ui.graphics.Shape = RoundedCornerShape(18.dp)
) {
    Surface(
        shape = shape,
        color = MaterialTheme.colorScheme.surfaceContainerHigh,
        modifier = modifier
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            modifier = Modifier.padding(vertical = 14.dp, horizontal = 8.dp)
        ) {
            Text(value, style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.ExtraBold, color = MaterialTheme.colorScheme.primary)
            Text(label, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant, maxLines = 1, overflow = TextOverflow.Ellipsis)
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun BookmarksBottomSheet(
    track: Track,
    bookmarks: List<TrackBookmark>,
    positionMs: Long = 0L,
    progressFlow: StateFlow<PlaybackProgress> = remember {
        MutableStateFlow(PlaybackProgress(positionMs, 0L))
    },
    onDismiss: () -> Unit,
    onAddBookmark: (String?) -> Unit,
    onSeekToBookmark: (Long) -> Unit,
    onDeleteBookmark: (String) -> Unit
) {
    val strings = rememberAppStrings()
    val trackBookmarks = remember(bookmarks, track.id) {
        bookmarks.filter { it.trackId == track.id }
    }

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetMaxWidth = 560.dp,
        containerColor = MaterialTheme.colorScheme.surface
    ) {
        Column(
            verticalArrangement = Arrangement.spacedBy(12.dp),
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 10.dp)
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
                        imageVector = Icons.Filled.Bookmark,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.onPrimaryContainer,
                        modifier = Modifier.size(20.dp)
                    )
                }
                Spacer(modifier = Modifier.width(12.dp))
                Text(strings.bookmarksTitle, style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.Bold)
            }

            BookmarkInputRow(
                progressFlow = progressFlow,
                onAddBookmark = onAddBookmark
            )

            if (trackBookmarks.isEmpty()) {
                Text(
                    text = strings.bookmarkEmptyHint,
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.padding(vertical = 8.dp)
                )
            } else {
                LazyColumn(
                    verticalArrangement = Arrangement.spacedBy(3.dp),
                    modifier = Modifier.height(240.dp)
                ) {
                    items(
                        count = trackBookmarks.size,
                        key = { idx -> trackBookmarks[idx].id },
                        contentType = { "bookmark_item" }
                    ) { idx ->
                        val bm = trackBookmarks[idx]
                        Surface(
                            onClick = {
                                onSeekToBookmark(bm.positionMs)
                                onDismiss()
                            },
                            shape = com.example.ui.components.pixelGroupShape(idx, trackBookmarks.size),
                            color = MaterialTheme.colorScheme.surfaceContainerHigh,
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp)
                            ) {
                                Surface(
                                    shape = CircleShape,
                                    color = MaterialTheme.colorScheme.primaryContainer
                                ) {
                                    Text(
                                        text = formatDuration(bm.positionMs),
                                        style = MaterialTheme.typography.labelMedium,
                                        fontWeight = FontWeight.Bold,
                                        color = MaterialTheme.colorScheme.onPrimaryContainer,
                                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                                    )
                                }
                                Spacer(modifier = Modifier.width(10.dp))
                                Text(
                                    text = bm.label,
                                    style = MaterialTheme.typography.titleSmall,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis,
                                    modifier = Modifier.weight(1f)
                                )
                                IconButton(onClick = { onDeleteBookmark(bm.id) }) {
                                    Icon(Icons.Filled.DeleteOutline, contentDescription = strings.deleteTrackMenu)
                                }
                            }
                        }
                    }
                }
            }
            Spacer(modifier = Modifier.height(14.dp))
        }
    }
}

@Composable
private fun BookmarkInputRow(
    progressFlow: StateFlow<PlaybackProgress>,
    onAddBookmark: (String?) -> Unit
) {
    val strings = rememberAppStrings()
    val prog by progressFlow.collectAsStateWithLifecycle()
    var customNote by remember { mutableStateOf("") }
    val formattedPos = formatDuration(prog.positionMs)

    Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        modifier = Modifier.fillMaxWidth()
    ) {
        OutlinedTextField(
            value = customNote,
            onValueChange = { customNote = it },
            placeholder = { Text("${strings.bookmarkLabelPrefix} $formattedPos") },
            singleLine = true,
            shape = RoundedCornerShape(16.dp),
            modifier = Modifier.weight(1f)
        )
        Button(
            onClick = {
                onAddBookmark(customNote.takeIf { it.isNotBlank() })
                customNote = ""
            }
        ) {
            Icon(Icons.Filled.BookmarkAdd, contentDescription = null, modifier = Modifier.size(18.dp))
            Spacer(modifier = Modifier.width(4.dp))
            Text(formattedPos)
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SpotifyHubSheet(
    authState: SpotifyAuthState,
    isSyncing: Boolean,
    customClientId: String,
    spotifyTracksCount: Int,
    catalogResults: List<Track>,
    isSearchingCatalog: Boolean,
    playbackState: PlaybackUiState,
    onConnectSpotify: (forceDialog: Boolean) -> Unit,
    onSaveClientIdAndConnect: (String) -> Unit,
    onSyncSpotify: () -> Unit,
    onDisconnectSpotify: () -> Unit,
    onOpenSpotifyWeb: () -> Unit,
    onOpenSpotifyDashboard: () -> Unit,
    onSearchCatalog: (String) -> Unit,
    onClearCatalogSearch: () -> Unit,
    onPlaySpotifyMix: () -> Unit,
    onPlayTrack: (Track, List<Track>) -> Unit,
    onLikeTrack: (Track) -> Unit,
    onDownloadTrack: (Track) -> Unit,
    onOpenTrackActions: (Track) -> Unit,
    onDismiss: () -> Unit
) {
    val strings = rememberAppStrings()
    val context = LocalContext.current
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    var clientIdInput by remember(customClientId) { mutableStateOf(customClientId) }
    var searchQuery by remember { mutableStateOf("") }
    var copiedUri by remember { mutableStateOf(false) }
    var showClientIdRequiredError by remember { mutableStateOf(false) }
    val clientIdFocusRequester = remember { FocusRequester() }

    LaunchedEffect(copiedUri) {
        if (copiedUri) {
            delay(2000L)
            copiedUri = false
        }
    }

    val spotifySurfaceBg = Color(0xFF13261E)
    val spotifyAccent = Color(0xFF6ADBA0)
    val spotifyBrightGreen = Color(0xFF1DB954)
    val spotifyMutedText = Color(0xFFB3D5C3)

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        sheetMaxWidth = 600.dp,
        containerColor = MaterialTheme.colorScheme.surfaceContainerLow,
        shape = RoundedCornerShape(topStart = 28.dp, topEnd = 28.dp),
        modifier = Modifier.testTag("spotify_hub_sheet")
    ) {
        LazyColumn(
            verticalArrangement = Arrangement.spacedBy(10.dp),
            contentPadding = PaddingValues(
                start = 16.dp,
                end = 16.dp,
                top = 4.dp,
                bottom = WindowInsets.navigationBars.asPaddingValues().calculateBottomPadding() + 22.dp
            ),
            modifier = Modifier.fillMaxWidth()
        ) {
            item(key = "spotify_hub_hero") {
                Surface(
                    shape = RoundedCornerShape(26.dp),
                    color = spotifySurfaceBg,
                    border = BorderStroke(
                        width = 1.dp,
                        color = if (authState.isConnected) {
                            spotifyBrightGreen.copy(alpha = 0.55f)
                        } else {
                            spotifyAccent.copy(alpha = 0.24f)
                        }
                    ),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        verticalArrangement = Arrangement.spacedBy(12.dp),
                        modifier = Modifier.padding(16.dp)
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(12.dp),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Box(
                                contentAlignment = Alignment.Center,
                                modifier = Modifier
                                    .size(48.dp)
                                    .clip(RoundedCornerShape(16.dp))
                                    .background(spotifyBrightGreen.copy(alpha = 0.2f))
                            ) {
                                Canvas(modifier = Modifier.size(24.dp)) {
                                    val w = size.width
                                    val h = size.height
                                    drawCircle(
                                        color = spotifyAccent,
                                        radius = size.minDimension * 0.47f,
                                        style = Stroke(width = 1.9.dp.toPx())
                                    )
                                    drawArc(
                                        color = spotifyAccent,
                                        startAngle = 212f,
                                        sweepAngle = 112f,
                                        useCenter = false,
                                        topLeft = Offset(w * 0.19f, h * 0.27f),
                                        size = Size(w * 0.62f, h * 0.36f),
                                        style = Stroke(width = 2.1.dp.toPx(), cap = StrokeCap.Round)
                                    )
                                    drawArc(
                                        color = spotifyAccent,
                                        startAngle = 214f,
                                        sweepAngle = 108f,
                                        useCenter = false,
                                        topLeft = Offset(w * 0.23f, h * 0.43f),
                                        size = Size(w * 0.54f, h * 0.28f),
                                        style = Stroke(width = 1.9.dp.toPx(), cap = StrokeCap.Round)
                                    )
                                }
                            }
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = if (authState.isConnected) {
                                        authState.userDisplayName ?: "Spotify"
                                    } else {
                                        if (strings.isEnglish) "Spotify Hub" else "Spotify Центр"
                                    },
                                    style = MaterialTheme.typography.titleLarge,
                                    fontWeight = FontWeight.Bold,
                                    color = Color.White,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                                Text(
                                    text = if (authState.isConnected) {
                                        val syncedLabel = if (strings.isEnglish) {
                                            "$spotifyTracksCount synced tracks"
                                        } else {
                                            "$spotifyTracksCount треков синхр."
                                        }
                                        "${authState.userEmail ?: "OAuth 2.0 PKCE"} • $syncedLabel"
                                    } else {
                                        if (strings.isEnglish) {
                                            "Browser OAuth 2.0 PKCE sign-in, library sync & live catalog"
                                        } else {
                                            "Вход через браузер OAuth 2.0 PKCE, синхронизация и живой поиск"
                                        }
                                    },
                                    style = MaterialTheme.typography.bodySmall,
                                    color = spotifyMutedText,
                                    maxLines = 2,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                            IconButton(
                                onClick = onDismiss,
                                modifier = Modifier.minimumInteractiveComponentSize()
                            ) {
                                Icon(
                                    imageVector = Icons.Filled.Close,
                                    contentDescription = strings.closeBtn,
                                    tint = spotifyMutedText
                                )
                            }
                        }

                        if (authState.isConnected) {
                            Row(
                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Button(
                                    onClick = onSyncSpotify,
                                    enabled = !isSyncing,
                                    colors = ButtonDefaults.buttonColors(
                                        containerColor = spotifyBrightGreen,
                                        contentColor = Color(0xFF071A0E)
                                    ),
                                    shape = RoundedCornerShape(16.dp),
                                    modifier = Modifier
                                        .weight(1f)
                                        .height(48.dp)
                                        .testTag("spotify_hub_sync_button")
                                ) {
                                    if (isSyncing) {
                                        CircularProgressIndicator(
                                            modifier = Modifier.size(16.dp),
                                            strokeWidth = 2.dp,
                                            color = Color(0xFF071A0E)
                                        )
                                        Spacer(modifier = Modifier.width(6.dp))
                                    } else {
                                        Icon(Icons.Filled.CloudSync, contentDescription = null, modifier = Modifier.size(18.dp))
                                        Spacer(modifier = Modifier.width(6.dp))
                                    }
                                    Text(
                                        text = if (isSyncing) strings.menuSpotifySyncing else strings.syncNowBtn,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                }
                                FilledTonalButton(
                                    onClick = onPlaySpotifyMix,
                                    shape = RoundedCornerShape(16.dp),
                                    modifier = Modifier
                                        .weight(1f)
                                        .height(48.dp)
                                        .testTag("spotify_hub_play_mix_button")
                                ) {
                                    Icon(Icons.Filled.PlayArrow, contentDescription = null, modifier = Modifier.size(18.dp))
                                    Spacer(modifier = Modifier.width(4.dp))
                                    Text(
                                        text = if (strings.isEnglish) "Play Mix" else "Микс",
                                        maxLines = 1
                                    )
                                }
                            }
                            Row(
                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                OutlinedButton(
                                    onClick = { onConnectSpotify(true) },
                                    border = BorderStroke(1.dp, spotifyAccent.copy(alpha = 0.38f)),
                                    colors = ButtonDefaults.outlinedButtonColors(contentColor = spotifyAccent),
                                    shape = RoundedCornerShape(14.dp),
                                    modifier = Modifier
                                        .weight(1f)
                                        .height(48.dp)
                                        .testTag("spotify_hub_switch_account_button")
                                ) {
                                    Icon(Icons.Filled.SwapHoriz, contentDescription = null, modifier = Modifier.size(17.dp))
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Text(
                                        text = if (strings.isEnglish) "Switch account" else "Сменить аккаунт",
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                }
                                OutlinedButton(
                                    onClick = onOpenSpotifyWeb,
                                    border = BorderStroke(1.dp, spotifyAccent.copy(alpha = 0.38f)),
                                    colors = ButtonDefaults.outlinedButtonColors(contentColor = spotifyAccent),
                                    shape = RoundedCornerShape(14.dp),
                                    modifier = Modifier
                                        .weight(1f)
                                        .height(48.dp)
                                        .testTag("spotify_hub_web_button")
                                ) {
                                    Icon(Icons.AutoMirrored.Filled.OpenInNew, contentDescription = null, modifier = Modifier.size(17.dp))
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Text(
                                        text = if (strings.isEnglish) "Spotify Web" else "Веб-плеер",
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                }
                            }
                            OutlinedButton(
                                onClick = onDisconnectSpotify,
                                border = BorderStroke(1.dp, MaterialTheme.colorScheme.error.copy(alpha = 0.55f)),
                                colors = ButtonDefaults.outlinedButtonColors(contentColor = MaterialTheme.colorScheme.error),
                                shape = RoundedCornerShape(14.dp),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(48.dp)
                                    .testTag("spotify_hub_disconnect_button")
                            ) {
                                Icon(Icons.AutoMirrored.Filled.Logout, contentDescription = null, modifier = Modifier.size(18.dp))
                                Spacer(modifier = Modifier.width(6.dp))
                                Text(strings.disconnectBtn)
                            }
                        } else {
                            Button(
                                onClick = {
                                    val trimmed = clientIdInput.trim()
                                    when {
                                        authState.isClientIdConfigured && trimmed.isBlank() -> onConnectSpotify(false)
                                        trimmed.isNotBlank() -> onSaveClientIdAndConnect(trimmed)
                                        else -> {
                                            showClientIdRequiredError = true
                                            clientIdFocusRequester.requestFocus()
                                        }
                                    }
                                },
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = spotifyBrightGreen,
                                    contentColor = Color(0xFF071A0E)
                                ),
                                shape = RoundedCornerShape(18.dp),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(50.dp)
                                    .testTag("spotify_hub_connect_button")
                            ) {
                                Icon(Icons.Filled.CloudDone, contentDescription = null, modifier = Modifier.size(20.dp))
                                Spacer(modifier = Modifier.width(8.dp))
                                Text(
                                    text = if (strings.isEnglish) "Connect with Spotify Browser" else "Войти через браузер Spotify",
                                    fontWeight = FontWeight.Bold
                                )
                            }
                            OutlinedButton(
                                onClick = onOpenSpotifyWeb,
                                border = BorderStroke(1.dp, spotifyAccent.copy(alpha = 0.42f)),
                                colors = ButtonDefaults.outlinedButtonColors(contentColor = spotifyAccent),
                                shape = RoundedCornerShape(16.dp),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(48.dp)
                                    .testTag("spotify_hub_web_button")
                            ) {
                                Icon(Icons.Filled.Public, contentDescription = null, modifier = Modifier.size(18.dp))
                                Spacer(modifier = Modifier.width(8.dp))
                                Text(
                                    text = if (strings.isEnglish) "Open Spotify Web (open.spotify.com)" else "Открыть Spotify Web в браузере",
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                        }
                    }
                }
            }

            if (!authState.isConnected) {
                item(key = "spotify_hub_setup") {
                    PixelGroupCard(shape = RoundedCornerShape(22.dp)) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Filled.Key,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.primary,
                                modifier = Modifier.size(20.dp)
                            )
                            Text(
                                text = strings.spotifyEnterClientIdTitle,
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold
                            )
                        }
                        Text(
                            text = if (strings.isEnglish) {
                                "Paste your Spotify App Client ID (PKCE, no secret needed) and add Redirect URI below."
                            } else {
                                "Вставьте Spotify Client ID (PKCE без секрета) и добавьте Redirect URI ниже в Spotify Dashboard."
                            },
                            style = MaterialTheme.typography.bodySmall,
                            color = if (showClientIdRequiredError) MaterialTheme.colorScheme.error else MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        OutlinedTextField(
                            value = clientIdInput,
                            onValueChange = {
                                clientIdInput = it
                                if (it.isNotBlank()) showClientIdRequiredError = false
                            },
                            label = { Text(strings.onboardingClientIdLabel) },
                            placeholder = { Text(strings.onboardingClientIdHint) },
                            isError = showClientIdRequiredError,
                            supportingText = if (showClientIdRequiredError) {
                                {
                                    Text(
                                        if (strings.isEnglish) "Enter Client ID first or open Developer Portal"
                                        else "Введите Client ID или откройте Developer Portal"
                                    )
                                }
                            } else null,
                            singleLine = true,
                            shape = RoundedCornerShape(16.dp),
                            modifier = Modifier
                                .fillMaxWidth()
                                .focusRequester(clientIdFocusRequester)
                                .testTag("spotify_hub_client_id_input")
                        )
                        Row(
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            FilledTonalButton(
                                onClick = {
                                    val cm = context.getSystemService(Context.CLIPBOARD_SERVICE) as? ClipboardManager
                                    cm?.setPrimaryClip(ClipData.newPlainText("Volna Redirect URI", SpotifyPkceHelper.REDIRECT_URI))
                                    copiedUri = true
                                },
                                shape = RoundedCornerShape(14.dp),
                                modifier = Modifier
                                    .weight(1f)
                                    .height(48.dp)
                                    .testTag("spotify_hub_copy_uri_button")
                            ) {
                                Icon(
                                    imageVector = if (copiedUri) Icons.Filled.Check else Icons.Filled.ContentCopy,
                                    contentDescription = null,
                                    modifier = Modifier.size(16.dp)
                                )
                                Spacer(modifier = Modifier.width(6.dp))
                                Text(
                                    text = if (copiedUri) strings.onboardingCopiedToast else strings.onboardingCopyRedirectBtn,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                            OutlinedButton(
                                onClick = onOpenSpotifyDashboard,
                                shape = RoundedCornerShape(14.dp),
                                modifier = Modifier
                                    .weight(1f)
                                    .height(48.dp)
                                    .testTag("spotify_hub_dashboard_button")
                            ) {
                                Icon(Icons.AutoMirrored.Filled.OpenInNew, contentDescription = null, modifier = Modifier.size(16.dp))
                                Spacer(modifier = Modifier.width(6.dp))
                                Text(
                                    text = if (strings.isEnglish) "Developer Portal" else "Портал Spotify",
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                        }
                    }
                }
            } else {
                item(key = "spotify_hub_search_box") {
                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Text(
                            text = if (strings.isEnglish) "Live Spotify Catalog" else "Живой каталог Spotify",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold
                        )
                        OutlinedTextField(
                            value = searchQuery,
                            onValueChange = {
                                searchQuery = it
                                if (it.isBlank()) onClearCatalogSearch() else onSearchCatalog(it)
                            },
                            placeholder = {
                                Text(
                                    if (strings.isEnglish) "Search Spotify tracks & artists..."
                                    else "Поиск треков и артистов в Spotify..."
                                )
                            },
                            leadingIcon = { Icon(Icons.Filled.Search, contentDescription = null) },
                            trailingIcon = {
                                if (searchQuery.isNotEmpty()) {
                                    IconButton(
                                        onClick = {
                                            searchQuery = ""
                                            onClearCatalogSearch()
                                        },
                                        modifier = Modifier.minimumInteractiveComponentSize()
                                    ) {
                                        Icon(Icons.Filled.Close, contentDescription = strings.searchClear)
                                    }
                                }
                            },
                            singleLine = true,
                            shape = RoundedCornerShape(18.dp),
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("spotify_hub_search_input")
                        )
                        AnimatedVisibility(visible = isSearchingCatalog) {
                            LinearProgressIndicator(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(4.dp)
                                    .clip(CircleShape)
                            )
                        }
                    }
                }

                if (catalogResults.isNotEmpty()) {
                    itemsIndexed(
                        items = catalogResults,
                        key = { _, it -> "sp_hub_${it.id}" },
                        contentType = { _, _ -> "spotify_hub_track" }
                    ) { idx, track ->
                        val isCurrent = playbackState.currentTrack?.id == track.id
                        TrackListRow(
                            track = track,
                            isCurrent = isCurrent,
                            isPlaying = isCurrent && playbackState.isPlaying,
                            shape = pixelGroupShape(idx, catalogResults.size),
                            onPlayClick = { onPlayTrack(track, catalogResults) },
                            onLikeClick = { onLikeTrack(track) },
                            onDownloadClick = { onDownloadTrack(track) },
                            onOpenActions = { onOpenTrackActions(track) }
                        )
                    }
                } else if (searchQuery.isNotBlank() && !isSearchingCatalog) {
                    item(key = "spotify_hub_empty_search") {
                        Surface(
                            shape = RoundedCornerShape(18.dp),
                            color = MaterialTheme.colorScheme.surfaceContainerHigh,
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Text(
                                text = strings.emptyTracksTitle,
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                modifier = Modifier.padding(16.dp)
                            )
                        }
                    }
                }
            }
        }
    }
}

