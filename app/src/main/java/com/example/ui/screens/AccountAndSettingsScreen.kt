package com.example.ui.screens

import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import androidx.activity.compose.BackHandler
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.Logout
import androidx.compose.material.icons.automirrored.filled.OpenInNew
import androidx.compose.material.icons.filled.AudioFile
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.CloudDone
import androidx.compose.material.icons.filled.CloudOff
import androidx.compose.material.icons.filled.CloudSync
import androidx.compose.material.icons.filled.ContentCopy
import androidx.compose.material.icons.filled.DeleteOutline
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.FolderOpen
import androidx.compose.material.icons.filled.GraphicEq
import androidx.compose.material.icons.filled.Key
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.PhotoLibrary
import androidx.compose.material.icons.filled.Public
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.VisibilityOff
import androidx.compose.material3.Button
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.graphics.shapes.Morph
import coil.compose.AsyncImage
import coil.request.CachePolicy
import coil.request.ImageRequest
import com.example.data.model.SpotifyAuthState
import com.example.ui.components.ExpressiveLivingBackdropShapes
import com.example.ui.components.ExpressiveShapeIconButton
import com.example.ui.components.LocalSubScreenBottomPadding
import com.example.ui.components.PixelGroupCard
import com.example.ui.components.PixelGroupedNavRow
import com.example.ui.components.PixelGroupedSwitchRow
import com.example.ui.components.PixelSectionHeader
import com.example.ui.components.VolnaPixelDialog
import com.example.ui.components.expressivePressBounce
import com.example.ui.components.pixelGroupShape
import com.example.ui.components.rememberMorphCornerDp
import com.example.ui.i18n.rememberAppStrings
import com.example.ui.theme.ExpressivePolygons
import com.example.ui.theme.MorphPathBuffer
import com.example.ui.theme.VolnaMotion
import com.example.ui.theme.volnaStaggeredReveal
import kotlinx.coroutines.delay

@Composable
fun AccountProfileScreen(
    authState: SpotifyAuthState,
    isSyncing: Boolean,
    offlineOnlyMode: Boolean,
    totalTracksCount: Int,
    likedCount: Int,
    offlineCount: Int,
    onBack: () -> Unit,
    onOpenSettings: () -> Unit,
    onOpenEqualizer: () -> Unit,
    onToggleOfflineOnly: (Boolean) -> Unit,
    onConnectSpotify: () -> Unit,
    onSyncSpotify: () -> Unit,
    onDisconnectSpotify: () -> Unit,
    onImportFiles: () -> Unit,
    onImportFolder: () -> Unit,
    modifier: Modifier = Modifier,
    totalListeningMs: Long = 0L,
    totalPlays: Int = 0,
    topFormat: String = "FLAC",
    wrappedYear: Int = java.util.Calendar.getInstance().get(java.util.Calendar.YEAR),
    isDecemberSeason: Boolean = false,
    customSpotifyClientId: String = "",
    customDisplayName: String = "",
    customAvatarUri: String? = null,
    onOpenWrapped: () -> Unit = {},
    onSaveClientIdAndConnect: (String) -> Unit = {},
    onSaveProfileName: (String) -> Unit = {},
    onPickProfileAvatar: () -> Unit = {},
    onClearProfileAvatar: () -> Unit = {},
    hideBundledDemoTracks: Boolean = false,
    onToggleHideDemoTracks: (Boolean) -> Unit = {},
    animationsLevel: String = "expressive",
    staggeredAnimations: Boolean = true
) {
    val strings = rememberAppStrings()
    val bottomInsetPadding = LocalSubScreenBottomPadding.current
    var showClientIdDialog by remember { mutableStateOf(false) }
    var showEditProfileDialog by remember { mutableStateOf(false) }
    val isMinimalAnim = animationsLevel == "minimal"
    BackHandler { onBack() }

    val effectiveDisplayName = customDisplayName.ifBlank { authState.userDisplayName ?: strings.localAccountName }
    val effectiveAvatar = customAvatarUri?.takeIf { it.isNotBlank() } ?: authState.userAvatarUrl

    val formattedTime = remember(totalListeningMs, strings.isEnglish) {
        val totalMinutes = (totalListeningMs / 60_000L).toInt()
        val hours = totalMinutes / 60
        val mins = totalMinutes % 60
        if (hours > 0) {
            if (strings.isEnglish) "${hours}h ${mins}m" else "${hours}ч ${mins}м"
        } else {
            "$totalMinutes ${strings.minUnitShort}"
        }
    }

    val controlsHeader = remember(strings.isEnglish) {
        if (strings.isEnglish) "Sound & Preferences" else "Звук и настройки"
    }
    val sourcesHeader = remember(strings.isEnglish) {
        if (strings.isEnglish) "Library & Services" else "Медиатека и сервисы"
    }
    val importFilesSub = remember(strings.isEnglish) {
        if (strings.isEnglish) "Pick FLAC, MP3, WAV, or OGG files" else "Выбрать отдельные аудиофайлы"
    }
    val importFolderSub = remember(strings.isEnglish) {
        if (strings.isEnglish) "Scan a music directory on device" else "Сканировать папку с музыкой"
    }

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .testTag("profile_fullscreen_screen")
    ) {
    ExpressiveLivingBackdropShapes(
        isAnimated = !isMinimalAnim,
        modifier = Modifier.fillMaxSize()
    )
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        modifier = Modifier.fillMaxSize()
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier
                .fillMaxWidth()
                .widthIn(max = 760.dp)
                .padding(horizontal = 12.dp, vertical = 10.dp)
        ) {
            ExpressiveShapeIconButton(
                icon = Icons.AutoMirrored.Filled.ArrowBack,
                contentDescription = strings.closeBtn,
                restPolygon = ExpressivePolygons.SoftCircle,
                activePolygon = ExpressivePolygons.Squircle,
                onClick = onBack,
                size = 48.dp,
                modifier = Modifier.testTag("profile_back_button")
            )
            Spacer(modifier = Modifier.width(10.dp))
            Text(
                text = strings.accountMenuTitle,
                style = MaterialTheme.typography.headlineLarge,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.onBackground,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier.weight(1f)
            )
        }

        LazyColumn(
            verticalArrangement = Arrangement.spacedBy(3.dp),
            contentPadding = PaddingValues(
                start = 16.dp,
                end = 16.dp,
                top = 4.dp,
                bottom = bottomInsetPadding + 24.dp
            ),
            modifier = Modifier
                .weight(1f)
                .widthIn(max = 760.dp)
                .fillMaxWidth()
        ) {
            // Grouped Profile Header + Metrics Capsule (matching Pixel Settings stacked geometry)
            item(key = "profile_hero") {
                val avatarInteraction = remember { MutableInteractionSource() }
                val avatarPressed by avatarInteraction.collectIsPressedAsState()
                val avatarHaloMorph = remember { Morph(ExpressivePolygons.SoftCircle, ExpressivePolygons.Cookie8) }
                val avatarHaloBuffer = remember { MorphPathBuffer() }
                val avatarHaloProgress by animateFloatAsState(
                    targetValue = if (avatarPressed) 1f else 0.18f,
                    animationSpec = VolnaMotion.MorphShapeSpring,
                    label = "profileHeroAvatarMorph"
                )
                val cs = MaterialTheme.colorScheme
                val avatarHaloBrush = remember(cs.primaryContainer, cs.tertiaryContainer) {
                    Brush.linearGradient(listOf(cs.primaryContainer, cs.tertiaryContainer))
                }
                val avatarHaloStroke = remember(cs.primary) { cs.primary.copy(alpha = 0.55f) }
                val localContext = LocalContext.current

                PixelGroupCard(
                    shape = pixelGroupShape(0, 2)
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Box(
                            contentAlignment = Alignment.Center,
                            modifier = Modifier
                                .size(70.dp)
                                .expressivePressBounce(avatarInteraction, pressedScale = 1.09f)
                                .drawBehind {
                                    val path = avatarHaloBuffer.build(
                                        morph = avatarHaloMorph,
                                        progress = avatarHaloProgress,
                                        width = size.width,
                                        height = size.height
                                    )
                                    drawPath(path = path, brush = avatarHaloBrush)
                                    drawPath(
                                        path = path,
                                        color = avatarHaloStroke,
                                        style = Stroke(width = 1.8.dp.toPx(), cap = StrokeCap.Round, join = StrokeJoin.Round)
                                    )
                                }
                                .clickable(
                                    interactionSource = avatarInteraction,
                                    indication = null,
                                    onClick = { showEditProfileDialog = true }
                                )
                        ) {
                            if (!effectiveAvatar.isNullOrBlank()) {
                                val avatarRequest = remember(localContext, effectiveAvatar) {
                                    ImageRequest.Builder(localContext)
                                        .data(effectiveAvatar)
                                        .memoryCachePolicy(CachePolicy.ENABLED)
                                        .diskCachePolicy(CachePolicy.ENABLED)
                                        .build()
                                }
                                AsyncImage(
                                    model = avatarRequest,
                                    contentDescription = strings.accountMenuTitle,
                                    contentScale = ContentScale.Crop,
                                    modifier = Modifier
                                        .size(58.dp)
                                        .clip(CircleShape)
                                )
                            } else {
                                val initial = effectiveDisplayName.firstOrNull()?.uppercaseChar()
                                if (initial != null) {
                                    Text(
                                        text = initial.toString(),
                                        style = MaterialTheme.typography.headlineSmall,
                                        fontWeight = FontWeight.Bold,
                                        color = MaterialTheme.colorScheme.onPrimaryContainer
                                    )
                                } else {
                                    Icon(
                                        imageVector = Icons.Filled.Person,
                                        contentDescription = strings.accountMenuTitle,
                                        tint = MaterialTheme.colorScheme.onPrimaryContainer,
                                        modifier = Modifier.size(30.dp)
                                    )
                                }
                            }
                        }

                        Spacer(modifier = Modifier.width(14.dp))

                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = effectiveDisplayName,
                                style = MaterialTheme.typography.titleLarge,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.onSurface,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            Text(
                                text = authState.userEmail ?: strings.localAccountSubtitle,
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            Spacer(modifier = Modifier.height(6.dp))
                            Surface(
                                shape = CircleShape,
                                color = if (authState.isConnected) {
                                    MaterialTheme.colorScheme.primary.copy(alpha = 0.16f)
                                } else {
                                    MaterialTheme.colorScheme.secondaryContainer
                                }
                            ) {
                                Text(
                                    text = if (authState.isConnected) strings.spotifyConnectedBadge
                                    else if (offlineOnlyMode) strings.filterOffline
                                    else strings.filterLocal,
                                    style = MaterialTheme.typography.labelSmall,
                                    fontWeight = FontWeight.SemiBold,
                                    color = if (authState.isConnected) MaterialTheme.colorScheme.primary
                                    else MaterialTheme.colorScheme.onSecondaryContainer,
                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 3.dp)
                                )
                            }
                        }

                        ExpressiveShapeIconButton(
                            icon = Icons.Filled.Edit,
                            contentDescription = strings.profileEditBtn,
                            restPolygon = ExpressivePolygons.SoftCircle,
                            activePolygon = ExpressivePolygons.Cookie8,
                            size = 48.dp,
                            containerColor = MaterialTheme.colorScheme.secondaryContainer,
                            contentColor = MaterialTheme.colorScheme.onSecondaryContainer,
                            onClick = { showEditProfileDialog = true },
                            modifier = Modifier.testTag("profile_edit_button")
                        )
                    }
                }
            }

            item(key = "profile_stats") {
                PixelGroupCard(
                    shape = pixelGroupShape(1, 2)
                ) {
                    Row(
                        horizontalArrangement = Arrangement.SpaceEvenly,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        AccountStatItem(label = strings.accountStatsTracks, value = totalTracksCount.toString())
                        AccountStatItem(label = strings.accountStatsLiked, value = likedCount.toString())
                        AccountStatItem(label = strings.accountStatsOffline, value = offlineCount.toString())
                    }
                    Row(
                        horizontalArrangement = Arrangement.SpaceEvenly,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        AccountStatItem(label = strings.accountStatsPlays, value = totalPlays.toString())
                        AccountStatItem(label = strings.accountStatsTime, value = formattedTime)
                        AccountStatItem(label = strings.accountStatsFormat, value = topFormat)
                    }
                }
            }

            // Always-accessible Featured Volna Wrapped Card
            item(key = "profile_wrapped_spacer") {
                Spacer(modifier = Modifier.height(8.dp))
            }
            item(key = "profile_wrapped_row") {
                PixelGroupedNavRow(
                    icon = Icons.Filled.AutoAwesome,
                    title = "${strings.wrappedBannerTitle} $wrappedYear",
                    subtitle = strings.wrappedBannerSubtitle,
                    badgeColor = MaterialTheme.colorScheme.primary,
                    iconTint = MaterialTheme.colorScheme.onPrimary,
                    shape = RoundedCornerShape(22.dp),
                    containerColor = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.58f),
                    border = BorderStroke(
                        width = 1.dp,
                        color = MaterialTheme.colorScheme.primary.copy(alpha = if (isDecemberSeason) 0.45f else 0.25f)
                    ),
                    trailingBadge = if (isDecemberSeason) "$wrappedYear" else strings.wrappedOpenBtn,
                    onClick = onOpenWrapped,
                    modifier = Modifier.testTag("account_menu_wrapped_row")
                )
            }

            // Section 1: Sound & Preferences
            item(key = "sec_controls") { PixelSectionHeader(controlsHeader) }
            item(key = "row_settings") {
                PixelGroupedNavRow(
                    icon = Icons.Filled.Settings,
                    title = strings.menuSettings,
                    subtitle = strings.menuSettingsSub,
                    badgeColor = com.example.ui.theme.AccentBlueContainerDark,
                    iconTint = com.example.ui.theme.AccentBlueButtonDark,
                    shape = pixelGroupShape(0, 4),
                    onClick = onOpenSettings,
                    modifier = Modifier.testTag("account_menu_settings_row")
                )
            }
            item(key = "row_eq") {
                PixelGroupedNavRow(
                    icon = Icons.Filled.GraphicEq,
                    title = strings.menuEqualizer,
                    subtitle = strings.menuEqualizerSub,
                    badgeColor = MaterialTheme.colorScheme.tertiaryContainer,
                    iconTint = MaterialTheme.colorScheme.onTertiaryContainer,
                    shape = pixelGroupShape(1, 4),
                    onClick = onOpenEqualizer,
                    modifier = Modifier.testTag("account_menu_eq_row")
                )
            }
            item(key = "row_offline") {
                PixelGroupedSwitchRow(
                    icon = Icons.Filled.CloudOff,
                    title = strings.menuOfflineMode,
                    subtitle = strings.menuOfflineModeSub,
                    checked = offlineOnlyMode,
                    onCheckedChange = onToggleOfflineOnly,
                    badgeColor = MaterialTheme.colorScheme.secondaryContainer,
                    iconTint = MaterialTheme.colorScheme.onSecondaryContainer,
                    shape = pixelGroupShape(2, 4),
                    switchTestTag = "account_menu_offline_switch"
                )
            }
            item(key = "row_hide_demo") {
                PixelGroupedSwitchRow(
                    icon = Icons.Filled.VisibilityOff,
                    title = strings.settingsHideDemoTitle,
                    subtitle = strings.settingsHideDemoSub,
                    checked = hideBundledDemoTracks,
                    onCheckedChange = onToggleHideDemoTracks,
                    badgeColor = MaterialTheme.colorScheme.secondaryContainer,
                    iconTint = MaterialTheme.colorScheme.onSecondaryContainer,
                    shape = pixelGroupShape(3, 4),
                    switchTestTag = "profile_hide_demo_switch"
                )
            }

            // Section 2: Library & Services
            item(key = "sec_sources") { PixelSectionHeader(sourcesHeader) }
            val sourceRowCount = if (authState.isConnected) 4 else 3
            if (authState.isConnected) {
                item(key = "row_spotify_sync") {
                    PixelGroupedNavRow(
                        icon = Icons.Filled.CloudSync,
                        title = if (isSyncing) strings.menuSpotifySyncing else strings.menuSpotifySync,
                        subtitle = authState.userEmail ?: "OAuth 2.0 PKCE",
                        badgeColor = MaterialTheme.colorScheme.primaryContainer,
                        iconTint = MaterialTheme.colorScheme.primary,
                        shape = pixelGroupShape(0, sourceRowCount),
                        onClick = onSyncSpotify
                    )
                }
                item(key = "row_spotify_disconnect") {
                    PixelGroupedNavRow(
                        icon = Icons.AutoMirrored.Filled.Logout,
                        title = strings.menuSpotifyDisconnect,
                        subtitle = strings.spotifyConnectedBadge,
                        badgeColor = MaterialTheme.colorScheme.errorContainer,
                        iconTint = MaterialTheme.colorScheme.onErrorContainer,
                        shape = pixelGroupShape(1, sourceRowCount),
                        showChevron = false,
                        onClick = onDisconnectSpotify
                    )
                }
            } else {
                item(key = "row_spotify_connect") {
                    PixelGroupedNavRow(
                        icon = Icons.Filled.CloudDone,
                        title = strings.menuSpotifyConnect,
                        subtitle = if (authState.isClientIdConfigured) "OAuth 2.0 PKCE" else strings.settingsCustomClientIdSub,
                        badgeColor = com.example.ui.theme.AccentBlueContainerDark,
                        iconTint = com.example.ui.theme.AccentBlueButtonDark,
                        shape = pixelGroupShape(0, sourceRowCount),
                        onClick = {
                            if (authState.isClientIdConfigured) {
                                onConnectSpotify()
                            } else {
                                showClientIdDialog = true
                            }
                        },
                        modifier = Modifier.testTag("account_menu_spotify_connect_row")
                    )
                }
            }

            val importFilesIdx = if (authState.isConnected) 2 else 1
            val importFolderIdx = if (authState.isConnected) 3 else 2

            item(key = "row_import_files") {
                PixelGroupedNavRow(
                    icon = Icons.Filled.AudioFile,
                    title = strings.actionFiles,
                    subtitle = importFilesSub,
                    badgeColor = MaterialTheme.colorScheme.secondaryContainer,
                    iconTint = MaterialTheme.colorScheme.onSecondaryContainer,
                    shape = pixelGroupShape(importFilesIdx, sourceRowCount),
                    onClick = onImportFiles,
                    modifier = Modifier.testTag("account_menu_import_files_row")
                )
            }
            item(key = "row_import_folder") {
                PixelGroupedNavRow(
                    icon = Icons.Filled.FolderOpen,
                    title = strings.actionFolder,
                    subtitle = importFolderSub,
                    badgeColor = MaterialTheme.colorScheme.tertiaryContainer,
                    iconTint = MaterialTheme.colorScheme.onTertiaryContainer,
                    shape = pixelGroupShape(importFolderIdx, sourceRowCount),
                    onClick = onImportFolder,
                    modifier = Modifier.testTag("account_menu_import_folder_row")
                )
            }
        }
    }
    }

    if (showClientIdDialog) {
        val context = LocalContext.current
        var clientIdInput by remember(customSpotifyClientId) { mutableStateOf(customSpotifyClientId) }
        var copiedUri by remember { mutableStateOf(false) }
        LaunchedEffect(copiedUri) {
            if (copiedUri) {
                delay(2000L)
                copiedUri = false
            }
        }
        VolnaPixelDialog(
            onDismissRequest = { showClientIdDialog = false },
            title = strings.spotifyEnterClientIdTitle,
            subtitle = strings.spotifyNoClientIdInfo,
            badgeIcon = Icons.Filled.Key,
            badgeColor = MaterialTheme.colorScheme.primaryContainer,
            badgeTint = MaterialTheme.colorScheme.primary,
            dismissButton = {
                val dismissInteraction = remember { MutableInteractionSource() }
                val dismissCorner = rememberMorphCornerDp(dismissInteraction, 20.dp, 10.dp, label = "profileIdDismissCorner")
                FilledTonalButton(
                    onClick = { showClientIdDialog = false },
                    interactionSource = dismissInteraction,
                    shape = RoundedCornerShape(dismissCorner),
                    modifier = Modifier.expressivePressBounce(dismissInteraction)
                ) {
                    Text(strings.cancelBtn)
                }
            },
            confirmButton = {
                val confirmInteraction = remember { MutableInteractionSource() }
                val confirmCorner = rememberMorphCornerDp(confirmInteraction, 20.dp, 10.dp, label = "profileIdConfirmCorner")
                Button(
                    onClick = {
                        showClientIdDialog = false
                        onSaveClientIdAndConnect(clientIdInput.trim())
                    },
                    enabled = clientIdInput.trim().isNotBlank(),
                    interactionSource = confirmInteraction,
                    shape = RoundedCornerShape(confirmCorner),
                    modifier = Modifier
                        .expressivePressBounce(confirmInteraction)
                        .testTag("profile_spotify_save_connect_button")
                ) {
                    Text(strings.spotifySaveAndConnectBtn, fontWeight = FontWeight.Bold)
                }
            }
        ) {
            OutlinedTextField(
                value = clientIdInput,
                onValueChange = { clientIdInput = it },
                label = { Text(strings.onboardingClientIdLabel) },
                placeholder = { Text(strings.onboardingClientIdHint) },
                singleLine = true,
                shape = RoundedCornerShape(16.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("profile_spotify_client_id_input")
            )
            Text(
                text = strings.onboardingRedirectHint,
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.primary
            )
            Row(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                FilledTonalButton(
                    onClick = {
                        val cm = context.getSystemService(Context.CLIPBOARD_SERVICE) as? ClipboardManager
                        cm?.setPrimaryClip(ClipData.newPlainText("Volna Redirect URI", "volna://spotify-callback"))
                        copiedUri = true
                    },
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier.weight(1f)
                ) {
                    Icon(
                        imageVector = if (copiedUri) Icons.Filled.Check else Icons.Filled.ContentCopy,
                        contentDescription = null,
                        modifier = Modifier.size(16.dp)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = if (copiedUri) strings.onboardingCopiedToast else strings.onboardingCopyRedirectBtn,
                        style = MaterialTheme.typography.labelMedium,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
                OutlinedButton(
                    onClick = {
                        com.example.data.remote.SpotifyPkceHelper.openExternalUrl(
                            context,
                            com.example.data.remote.SpotifyPkceHelper.SPOTIFY_DASHBOARD_URL
                        )
                    },
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier.weight(1f)
                ) {
                    Icon(Icons.AutoMirrored.Filled.OpenInNew, contentDescription = null, modifier = Modifier.size(16.dp))
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = if (strings.isEnglish) "Developer Portal" else "Портал Spotify",
                        style = MaterialTheme.typography.labelMedium,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }
            OutlinedButton(
                onClick = {
                    com.example.data.remote.SpotifyPkceHelper.openExternalUrl(
                        context,
                        com.example.data.remote.SpotifyPkceHelper.SPOTIFY_WEB_URL
                    )
                },
                shape = RoundedCornerShape(14.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Icon(Icons.Filled.Public, contentDescription = null, modifier = Modifier.size(16.dp))
                Spacer(modifier = Modifier.width(6.dp))
                Text(
                    text = if (strings.isEnglish) "Open Spotify Web" else "Открыть Spotify Web",
                    style = MaterialTheme.typography.labelMedium,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }
    }

    if (showEditProfileDialog) {
        var nameInput by remember(customDisplayName) { mutableStateOf(customDisplayName) }
        VolnaPixelDialog(
            onDismissRequest = { showEditProfileDialog = false },
            title = strings.profileEditTitle,
            badgeIcon = Icons.Filled.Edit,
            badgeColor = MaterialTheme.colorScheme.primaryContainer,
            badgeTint = MaterialTheme.colorScheme.primary,
            dismissButton = {
                val dismissInteraction = remember { MutableInteractionSource() }
                val dismissCorner = rememberMorphCornerDp(dismissInteraction, 20.dp, 10.dp, label = "profileEditDismissCorner")
                FilledTonalButton(
                    onClick = { showEditProfileDialog = false },
                    interactionSource = dismissInteraction,
                    shape = RoundedCornerShape(dismissCorner),
                    modifier = Modifier.expressivePressBounce(dismissInteraction)
                ) {
                    Text(strings.cancelBtn)
                }
            },
            confirmButton = {
                val saveInteraction = remember { MutableInteractionSource() }
                val saveCorner = rememberMorphCornerDp(saveInteraction, 20.dp, 10.dp, label = "profileSaveCorner")
                Button(
                    onClick = {
                        onSaveProfileName(nameInput.trim())
                        showEditProfileDialog = false
                    },
                    interactionSource = saveInteraction,
                    shape = RoundedCornerShape(saveCorner),
                    modifier = Modifier
                        .expressivePressBounce(saveInteraction)
                        .testTag("profile_save_button")
                ) {
                    Text(strings.profileSaveBtn, fontWeight = FontWeight.Bold)
                }
            }
        ) {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Box(
                        contentAlignment = Alignment.Center,
                        modifier = Modifier
                            .size(56.dp)
                            .clip(CircleShape)
                            .background(MaterialTheme.colorScheme.primaryContainer)
                    ) {
                        if (!effectiveAvatar.isNullOrBlank()) {
                            val dialogAvatarReq = ImageRequest.Builder(LocalContext.current)
                                .data(effectiveAvatar)
                                .memoryCachePolicy(CachePolicy.ENABLED)
                                .diskCachePolicy(CachePolicy.ENABLED)
                                .build()
                            AsyncImage(
                                model = dialogAvatarReq,
                                contentDescription = strings.profileEditTitle,
                                contentScale = ContentScale.Crop,
                                modifier = Modifier.fillMaxSize()
                            )
                        } else {
                            Icon(
                                imageVector = Icons.Filled.Person,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.onPrimaryContainer,
                                modifier = Modifier.size(26.dp)
                            )
                        }
                    }
                    Column(
                        verticalArrangement = Arrangement.spacedBy(6.dp),
                        modifier = Modifier.weight(1f)
                    ) {
                        FilledTonalButton(
                            onClick = onPickProfileAvatar,
                            shape = RoundedCornerShape(14.dp),
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("profile_pick_photo_button")
                        ) {
                            Icon(
                                imageVector = Icons.Filled.PhotoLibrary,
                                contentDescription = null,
                                modifier = Modifier.size(16.dp)
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                text = strings.profilePickPhotoBtn,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                        if (!customAvatarUri.isNullOrBlank()) {
                            OutlinedButton(
                                onClick = onClearProfileAvatar,
                                shape = RoundedCornerShape(14.dp),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .testTag("profile_remove_photo_button")
                            ) {
                                Icon(
                                    imageVector = Icons.Filled.DeleteOutline,
                                    contentDescription = null,
                                    modifier = Modifier.size(16.dp)
                                )
                                Spacer(modifier = Modifier.width(6.dp))
                                Text(
                                    text = strings.profileRemovePhotoBtn,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                        }
                    }
                }

                OutlinedTextField(
                    value = nameInput,
                    onValueChange = { nameInput = it },
                    label = { Text(strings.profileNameLabel) },
                    placeholder = { Text(strings.profileNameHint) },
                    singleLine = true,
                    shape = RoundedCornerShape(16.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("profile_name_input")
                )
            }
        }
    }
}

@Composable
private fun AccountStatItem(label: String, value: String) {
    val interaction = remember { MutableInteractionSource() }
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        modifier = Modifier
            .clip(RoundedCornerShape(14.dp))
            .expressivePressBounce(interaction, pressedScale = 1.07f)
            .clickable(
                interactionSource = interaction,
                indication = null,
                onClick = {}
            )
            .padding(horizontal = 10.dp, vertical = 4.dp)
    ) {
        Text(
            text = value,
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.Bold,
            color = MaterialTheme.colorScheme.primary
        )
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
    }
}
