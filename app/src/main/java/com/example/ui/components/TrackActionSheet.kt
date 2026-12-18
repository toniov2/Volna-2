package com.example.ui.components

import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.content.Intent
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.automirrored.filled.PlaylistAdd
import androidx.compose.material.icons.automirrored.filled.PlaylistPlay
import androidx.compose.material.icons.automirrored.filled.QueueMusic
import androidx.compose.material.icons.filled.Album
import androidx.compose.material.icons.filled.Bedtime
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.CloudDownload
import androidx.compose.material.icons.filled.ContentCopy
import androidx.compose.material.icons.filled.DeleteOutline
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.GraphicEq
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Radio
import androidx.compose.material.icons.filled.Share
import androidx.compose.material.icons.filled.Tune
import androidx.compose.material.icons.outlined.FavoriteBorder
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.lerp
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.data.model.Track
import com.example.data.model.TrackSource
import com.example.ui.i18n.rememberAppStrings
import com.example.ui.theme.rememberArtworkPalette

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun TrackActionSheet(
    track: Track,
    onDismiss: () -> Unit,
    onPlayNow: (Track) -> Unit,
    onToggleLike: (Track) -> Unit,
    onAddToQueueEnd: (Track) -> Unit,
    onPlayNext: (Track) -> Unit,
    onAddToPlaylist: (Track) -> Unit,
    onDeleteTrack: (Track) -> Unit,
    onToggleOfflineDownload: (Track) -> Unit,
    onOpenEqualizer: () -> Unit,
    onOpenInfo: (Track) -> Unit,
    onEditTrack: (Track) -> Unit = {},
    onStartMix: ((Track) -> Unit)? = null,
    onOpenSleepTimer: (() -> Unit)? = null,
    onOpenArtist: ((String) -> Unit)? = null
) {
    val context = LocalContext.current
    val strings = rememberAppStrings()
    val haptics = LocalHapticFeedback.current
    val hapticsEnabled = LocalHapticsEnabled.current
    var showDeleteConfirm by remember { mutableStateOf(false) }

    val palette = rememberArtworkPalette(
        artworkResName = track.artworkResName,
        artworkUrl = track.artworkUrl,
        enabled = true,
        fallbackAccent = MaterialTheme.colorScheme.primary,
        fallbackTopTint = MaterialTheme.colorScheme.surfaceContainerHigh,
        fallbackBottomTint = MaterialTheme.colorScheme.surfaceContainerLowest
    )

    val mixPillColor = remember(palette.vibrantAccent) {
        lerp(Color.White, palette.vibrantAccent, 0.34f)
    }
    val onMixPillColor = if (mixPillColor.luminance() > 0.5f) Color(0xFF11161C) else Color.White

    fun triggerHaptic() {
        if (hapticsEnabled) haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
    }

    fun copyTrackText() {
        val cm = context.getSystemService(Context.CLIPBOARD_SERVICE) as? ClipboardManager
        cm?.setPrimaryClip(ClipData.newPlainText("track", "${track.artist} — ${track.title}"))
    }

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetMaxWidth = 560.dp,
        containerColor = lerp(Color(0xFF11161C), palette.surfaceBottomTint, 0.38f),
        contentColor = Color(0xFFEAF0F6),
        dragHandle = {
            Box(
                modifier = Modifier
                    .padding(top = 12.dp, bottom = 6.dp)
                    .size(width = 36.dp, height = 4.dp)
                    .clip(CircleShape)
                    .background(Color.White.copy(alpha = 0.24f))
            )
        }
    ) {
        Column(
            verticalArrangement = Arrangement.spacedBy(12.dp),
            modifier = Modifier
                .fillMaxWidth()
                .verticalScroll(rememberScrollState())
                .background(
                    Brush.verticalGradient(
                        listOf(
                            Color.Transparent,
                            Color.Black.copy(alpha = 0.22f)
                        )
                    )
                )
                .padding(start = 18.dp, end = 18.dp, top = 4.dp, bottom = 28.dp)
        ) {
            // Header: Rounded art + title/artist + album/genre chips + like button
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.fillMaxWidth()
            ) {
                TrackArtwork(
                    artworkResName = track.artworkResName,
                    artworkUrl = track.artworkUrl,
                    contentDescription = track.title,
                    shape = RoundedCornerShape(14.dp),
                    maxDecodeSizePx = 180,
                    modifier = Modifier.size(62.dp)
                )
                Spacer(modifier = Modifier.width(14.dp))
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = track.title,
                        style = MaterialTheme.typography.titleLarge,
                        fontWeight = FontWeight.SemiBold,
                        color = Color.White,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Text(
                        text = track.artist,
                        style = MaterialTheme.typography.bodyMedium,
                        color = Color.White.copy(alpha = 0.72f),
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Spacer(modifier = Modifier.height(5.dp))
                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        if (track.album.isNotBlank()) {
                            SheetMetaChip(text = track.album)
                        }
                        if (track.genreTag.isNotBlank()) {
                            SheetMetaChip(text = track.genreTag)
                        }
                    }
                }
                Spacer(modifier = Modifier.width(6.dp))
                Box(
                    contentAlignment = Alignment.Center,
                    modifier = Modifier
                        .size(48.dp)
                        .clip(CircleShape)
                        .background(
                            if (track.isLiked) palette.vibrantAccent.copy(alpha = 0.26f)
                            else Color.White.copy(alpha = 0.10f)
                        )
                        .clickable {
                            triggerHaptic()
                            onToggleLike(track)
                        }
                        .testTag("sheet_like_button")
                ) {
                    Icon(
                        imageVector = if (track.isLiked) Icons.Filled.Favorite else Icons.Outlined.FavoriteBorder,
                        contentDescription = strings.likeCd,
                        tint = if (track.isLiked) palette.vibrantAccent else Color.White,
                        modifier = Modifier.size(21.dp)
                    )
                }
            }

            // Hero CTA pill: "Начать микс ->" (LastWave style)
            val mixInt = remember { MutableInteractionSource() }
            Surface(
                onClick = {
                    triggerHaptic()
                    onDismiss()
                    if (onStartMix != null) onStartMix(track) else onPlayNow(track)
                },
                interactionSource = mixInt,
                shape = CircleShape,
                color = mixPillColor,
                contentColor = onMixPillColor,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(54.dp)
                    .expressivePressBounce(mixInt, pressedScale = 0.97f)
                    .testTag("sheet_play_button")
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.Center,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Icon(
                        imageVector = Icons.Filled.Radio,
                        contentDescription = null,
                        modifier = Modifier.size(20.dp)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = if (strings.isEnglish) "Start mix" else "Начать микс",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.SemiBold
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Icon(
                        imageVector = Icons.AutoMirrored.Filled.ArrowForward,
                        contentDescription = null,
                        modifier = Modifier.size(18.dp)
                    )
                }
            }

            // 3-tile quick row: Джем (Play) | Играть дальше | В плейлист
            Row(
                horizontalArrangement = Arrangement.spacedBy(10.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                LastWaveQuickTile(
                    label = if (strings.isEnglish) "Play" else "Слушать",
                    icon = Icons.Filled.PlayArrow,
                    onClick = {
                        triggerHaptic()
                        onDismiss()
                        onPlayNow(track)
                    },
                    modifier = Modifier.weight(1f)
                )
                LastWaveQuickTile(
                    label = strings.playNextMenu,
                    icon = Icons.AutoMirrored.Filled.PlaylistPlay,
                    onClick = {
                        triggerHaptic()
                        onPlayNext(track)
                        onDismiss()
                    },
                    modifier = Modifier
                        .weight(1f)
                        .testTag("sheet_play_next_button")
                )
                LastWaveQuickTile(
                    label = if (strings.isEnglish) "Playlist" else "В плейлист",
                    icon = Icons.AutoMirrored.Filled.PlaylistAdd,
                    onClick = {
                        triggerHaptic()
                        onDismiss()
                        onAddToPlaylist(track)
                    },
                    modifier = Modifier
                        .weight(1f)
                        .testTag("sheet_add_playlist_button")
                )
            }

            // 2-column action grid matching LastWave screenshot 2
            Row(horizontalArrangement = Arrangement.spacedBy(10.dp), modifier = Modifier.fillMaxWidth()) {
                LastWaveGridActionTile(
                    label = if (strings.isEnglish) "Sleep timer" else "Таймер сна",
                    icon = Icons.Filled.Bedtime,
                    onClick = {
                        triggerHaptic()
                        onDismiss()
                        onOpenSleepTimer?.invoke()
                    },
                    modifier = Modifier.weight(1f)
                )
                LastWaveGridActionTile(
                    label = strings.addToQueueMenu,
                    icon = Icons.AutoMirrored.Filled.QueueMusic,
                    onClick = {
                        triggerHaptic()
                        onAddToQueueEnd(track)
                        onDismiss()
                    },
                    modifier = Modifier
                        .weight(1f)
                        .testTag("sheet_add_queue_button")
                )
            }

            Row(horizontalArrangement = Arrangement.spacedBy(10.dp), modifier = Modifier.fillMaxWidth()) {
                LastWaveGridActionTile(
                    label = if (strings.isEnglish) "Copy song" else "Копировать песню",
                    icon = Icons.Filled.ContentCopy,
                    onClick = {
                        triggerHaptic()
                        copyTrackText()
                        onDismiss()
                    },
                    modifier = Modifier.weight(1f)
                )
                LastWaveGridActionTile(
                    label = if (strings.isEnglish) "Artist" else "Исполнитель",
                    icon = Icons.Filled.Person,
                    onClick = {
                        triggerHaptic()
                        onDismiss()
                        onOpenArtist?.invoke(track.artist)
                    },
                    modifier = Modifier.weight(1f)
                )
            }

            Row(horizontalArrangement = Arrangement.spacedBy(10.dp), modifier = Modifier.fillMaxWidth()) {
                LastWaveGridActionTile(
                    label = strings.toolEqualizer,
                    icon = Icons.Filled.Tune,
                    onClick = {
                        triggerHaptic()
                        onDismiss()
                        onOpenEqualizer()
                    },
                    modifier = Modifier.weight(1f)
                )
                LastWaveGridActionTile(
                    label = strings.shareMenu,
                    icon = Icons.Filled.Share,
                    onClick = {
                        triggerHaptic()
                        shareTrackIntent(context, track, strings.shareChooserTitle)
                    },
                    modifier = Modifier
                        .weight(1f)
                        .testTag("sheet_share_button")
                )
            }

            Row(horizontalArrangement = Arrangement.spacedBy(10.dp), modifier = Modifier.fillMaxWidth()) {
                LastWaveGridActionTile(
                    label = if (track.isPlayableOffline) {
                        if (strings.isEnglish) "Saved offline" else "Офлайн готов"
                    } else {
                        strings.sheetOfflineDownloadBtn
                    },
                    icon = if (track.isPlayableOffline) Icons.Filled.CheckCircle else Icons.Filled.CloudDownload,
                    onClick = {
                        triggerHaptic()
                        onToggleOfflineDownload(track)
                        onDismiss()
                    },
                    modifier = Modifier.weight(1f)
                )
                LastWaveGridActionTile(
                    label = if (strings.isEnglish) "Edit tags" else "Редактировать",
                    icon = Icons.Filled.Edit,
                    onClick = {
                        triggerHaptic()
                        onDismiss()
                        onEditTrack(track)
                    },
                    modifier = Modifier.weight(1f)
                )
            }

            // Bottom row: Audio Details + Delete
            Row(horizontalArrangement = Arrangement.spacedBy(10.dp), modifier = Modifier.fillMaxWidth()) {
                Surface(
                    onClick = {
                        triggerHaptic()
                        onDismiss()
                        onOpenInfo(track)
                    },
                    shape = RoundedCornerShape(18.dp),
                    color = Color.White.copy(alpha = 0.08f),
                    border = BorderStroke(0.6.dp, Color.White.copy(alpha = 0.10f)),
                    modifier = Modifier
                        .weight(1.45f)
                        .height(54.dp)
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier.padding(horizontal = 14.dp)
                    ) {
                        Box(
                            contentAlignment = Alignment.Center,
                            modifier = Modifier
                                .size(32.dp)
                                .clip(CircleShape)
                                .background(Color.White.copy(alpha = 0.12f))
                        ) {
                            Icon(
                                imageVector = Icons.Filled.GraphicEq,
                                contentDescription = null,
                                tint = Color.White,
                                modifier = Modifier.size(16.dp)
                            )
                        }
                        Spacer(modifier = Modifier.width(10.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = if (strings.isEnglish) "Audio details" else "Детали аудио",
                                style = MaterialTheme.typography.titleSmall,
                                fontWeight = FontWeight.Medium,
                                color = Color.White,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            Text(
                                text = track.formatLabel,
                                style = MaterialTheme.typography.labelSmall,
                                color = Color.White.copy(alpha = 0.60f),
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    }
                }

                if (track.sourceType != TrackSource.BUNDLED) {
                    Surface(
                        onClick = {
                            triggerHaptic()
                            showDeleteConfirm = true
                        },
                        shape = RoundedCornerShape(18.dp),
                        color = Color(0xFF45242B).copy(alpha = 0.72f),
                        border = BorderStroke(0.6.dp, Color(0xFFF1A3B0).copy(alpha = 0.24f)),
                        modifier = Modifier
                            .weight(0.55f)
                            .height(54.dp)
                            .testTag("sheet_delete_button")
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Icon(
                                imageVector = Icons.Filled.DeleteOutline,
                                contentDescription = strings.deleteTrackMenu,
                                tint = Color(0xFFF4B2BE),
                                modifier = Modifier.size(21.dp)
                            )
                        }
                    }
                }
            }
        }
    }

    if (showDeleteConfirm) {
        VolnaConfirmDialog(
            title = strings.deleteTrackConfirmTitle,
            message = strings.deleteTrackConfirmMsg,
            confirmLabel = strings.confirmDeleteBtn,
            cancelLabel = strings.cancelBtn,
            icon = Icons.Filled.DeleteOutline,
            isDestructive = true,
            onDismiss = { showDeleteConfirm = false },
            onConfirm = {
                showDeleteConfirm = false
                onDeleteTrack(track)
                onDismiss()
            }
        )
    }
}

@Composable
private fun SheetMetaChip(text: String) {
    Surface(
        shape = RoundedCornerShape(6.dp),
        color = Color.White.copy(alpha = 0.12f)
    ) {
        Text(
            text = text,
            style = MaterialTheme.typography.labelSmall,
            color = Color.White.copy(alpha = 0.80f),
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
            modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
        )
    }
}

@Composable
private fun LastWaveQuickTile(
    label: String,
    icon: ImageVector,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val intSrc = remember { MutableInteractionSource() }
    Surface(
        onClick = onClick,
        interactionSource = intSrc,
        shape = RoundedCornerShape(18.dp),
        color = Color.White.copy(alpha = 0.08f),
        border = BorderStroke(0.6.dp, Color.White.copy(alpha = 0.10f)),
        modifier = modifier
            .height(74.dp)
            .expressivePressBounce(intSrc, pressedScale = 0.96f)
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center,
            modifier = Modifier.padding(horizontal = 8.dp, vertical = 10.dp)
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = Color.White,
                modifier = Modifier.size(22.dp)
            )
            Spacer(modifier = Modifier.height(5.dp))
            Text(
                text = label,
                style = MaterialTheme.typography.labelMedium,
                color = Color.White.copy(alpha = 0.88f),
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                textAlign = TextAlign.Center
            )
        }
    }
}

@Composable
private fun LastWaveGridActionTile(
    label: String,
    icon: ImageVector,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val intSrc = remember { MutableInteractionSource() }
    Surface(
        onClick = onClick,
        interactionSource = intSrc,
        shape = RoundedCornerShape(18.dp),
        color = Color.White.copy(alpha = 0.08f),
        border = BorderStroke(0.6.dp, Color.White.copy(alpha = 0.10f)),
        modifier = modifier
            .height(54.dp)
            .expressivePressBounce(intSrc, pressedScale = 0.97f)
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier.padding(horizontal = 12.dp)
        ) {
            Box(
                contentAlignment = Alignment.Center,
                modifier = Modifier
                    .size(32.dp)
                    .clip(CircleShape)
                    .background(Color.White.copy(alpha = 0.12f))
            ) {
                Icon(
                    imageVector = icon,
                    contentDescription = null,
                    tint = Color.White,
                    modifier = Modifier.size(16.dp)
                )
            }
            Spacer(modifier = Modifier.width(10.dp))
            Text(
                text = label,
                style = MaterialTheme.typography.labelLarge,
                color = Color.White.copy(alpha = 0.92f),
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}

fun shareTrackIntent(context: Context, track: Track, chooserTitle: String) {
    val text = buildString {
        append("${track.title} — ${track.artist}")
        if (track.album.isNotBlank()) append(" (${track.album})")
        append(" • ${track.formatLabel}")
        if (!track.streamUri.isNullOrBlank() && track.streamUri.startsWith("http")) {
            append("\n${track.streamUri}")
        }
    }
    val intent = Intent(Intent.ACTION_SEND).apply {
        type = "text/plain"
        putExtra(Intent.EXTRA_TEXT, text)
    }
    runCatching {
        context.startActivity(Intent.createChooser(intent, chooserTitle))
    }
}
