package com.example

import android.Manifest
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.content.res.Configuration
import android.hardware.Sensor
import android.hardware.SensorEvent
import android.hardware.SensorEventListener
import android.hardware.SensorManager
import android.os.Build
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.animation.slideOutVertically
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.asPaddingValues
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.material3.NavigationBarDefaults
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.LocalContentColor
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.SideEffect
import androidx.compose.runtime.Stable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCompositionContext
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.blur
import androidx.compose.ui.draw.clipToBounds
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.layout.boundsInWindow
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.layout.positionInWindow
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.core.content.ContextCompat
import androidx.core.net.toUri
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import androidx.navigation.toRoute
import coil.Coil
import coil.ImageLoader
import coil.disk.DiskCache
import coil.memory.MemoryCache
import coil.request.CachePolicy
import coil.request.ImageRequest
import com.example.data.StorageBreakdown
import com.example.data.local.DeviceEqProfile
import com.example.data.local.VolnaSettingsState
import com.example.data.model.AlbumGroup
import com.example.data.model.ArtistGroup
import com.example.data.model.FolderGroup
import com.example.data.model.LibraryFilter
import com.example.data.model.PlaybackUiState
import com.example.data.model.Playlist
import com.example.data.model.SmartMixType
import com.example.data.model.SpotifyAuthState
import com.example.data.model.Track
import com.example.data.model.TrackSource
import com.example.data.model.VolnaWrappedSummary
import com.example.player.AudioCapabilitiesReport
import com.example.player.AudioEffectsState
import com.example.player.AudioMeterSnapshot
import com.example.player.BluetoothAudioDeviceInfo
import com.example.ui.VolnaViewModel
import com.example.ui.components.AnimatedBottomNavIcon
import com.example.ui.components.FloatingPixelNavPill
import com.example.ui.components.LandscapeCoverFlowOverlay
import com.example.ui.components.LiveAnimatedWaveBadge
import com.example.ui.components.LocalBottomOverlayPadding
import com.example.ui.components.LocalHapticsEnabled
import com.example.ui.components.LocalSubScreenBottomPadding
import com.example.ui.components.NavTabItem
import com.example.ui.components.NavTabKind
import com.example.ui.components.PixelGroupedInfoRow
import com.example.ui.components.PixelNavigationRail
import com.example.ui.components.TabPerspectiveTurnContainer
import com.example.ui.components.TrackActionSheet
import com.example.ui.components.VolnaBackdropHostLayout
import com.example.ui.components.VolnaBottomToastHost
import com.example.ui.components.VolnaPixelDialog
import com.example.ui.components.VolnaToastEvent
import com.example.ui.components.expressivePressBounce
import com.example.ui.components.pixelGroupShape
import com.example.ui.components.rememberMorphCornerDp
import com.example.ui.components.shouldShowPhoneLandscapeCoverFlow
import com.example.ui.i18n.AppStrings
import com.example.ui.i18n.LocalAppStrings
import com.example.ui.i18n.rememberAppStrings
import com.example.ui.i18n.resolveAppStrings
import com.example.ui.screens.AccountProfileScreen
import com.example.ui.screens.AddToPlaylistSheet
import com.example.ui.screens.AppearanceSettingsActions
import com.example.ui.screens.ArtistProfileScreen
import com.example.ui.screens.BatchTrackEditorDialog
import com.example.ui.screens.BehaviorSettingsActions
import com.example.ui.screens.BookmarksBottomSheet
import com.example.ui.screens.CollectionTracksScreen
import com.example.ui.screens.EqualizerBottomSheet
import com.example.ui.screens.ExpressiveMiniPlayer
import com.example.ui.screens.FullScreenPlayerOverlay
import com.example.ui.screens.HomeScreen
import com.example.ui.screens.LibraryScreen
import com.example.ui.screens.LibraryTabMode
import com.example.ui.screens.MusicSettingsActions
import com.example.ui.screens.OnboardingScreen
import com.example.ui.screens.PlaybackSettingsActions
import com.example.ui.screens.PlayerOverlayActions
import com.example.ui.screens.PlaylistDetailScreen
import com.example.ui.screens.QueueBottomSheet
import com.example.ui.screens.SearchScreen
import com.example.ui.screens.SettingsActions
import com.example.ui.screens.SettingsScreen
import com.example.ui.screens.SleepTimerBottomSheet
import com.example.ui.screens.SplitScreenPlayerPane
import com.example.ui.screens.SpotifyHubSheet
import com.example.ui.screens.SystemSettingsActions
import com.example.ui.screens.TrackEditorDialog
import com.example.ui.screens.TrackInfoDialog
import com.example.ui.screens.WrappedStoryDialog
import com.example.ui.theme.VolnaMotion
import com.example.ui.theme.VolnaTheme
import com.example.ui.theme.computeUnifiedRouteDirection
import com.example.ui.theme.rememberTransitionMotionBlurPx
import com.example.ui.theme.volnaMotionBlur
import kotlin.math.abs
import kotlin.math.roundToInt
import kotlin.math.sqrt
import kotlinx.coroutines.delay
import kotlinx.serialization.Serializable

@Serializable
object HomeRoute

@Serializable
object SearchRoute

@Serializable
object LibraryRoute

@Serializable
object SettingsRoute

@Serializable
object ProfileRoute

@Serializable
data class PlaylistDetailRoute(val playlistId: String)

@Serializable
data class CollectionRoute(
    val kind: String,
    val key: String,
    val title: String,
    val subtitle: String
)

@Serializable
data class ArtistProfileRoute(val artistName: String)

internal fun tabIndexForRoute(route: String?): Int? = when (route) {
    HomeRoute::class.qualifiedName -> 0
    SearchRoute::class.qualifiedName -> 1
    LibraryRoute::class.qualifiedName -> 2
    else -> null
}

internal fun computeDirectionalSlideSign(fromTab: Int?, toTab: Int?): Int? =
    if (fromTab != null && toTab != null && fromTab != toTab) {
        if (toTab > fromTab) 1 else -1
    } else {
        null
    }

class MainActivity : ComponentActivity() {

    private lateinit var viewModel: VolnaViewModel
    private var configuredCoilMb: Int = -1

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        configureBoundedCoilCache(100)
        viewModel = ViewModelProvider(this)[VolnaViewModel::class.java]
        handleSpotifyRedirectIfPresent(intent)

        setContent {
            val settingsState by viewModel.settingsState.collectAsStateWithLifecycle()
            LaunchedEffect(settingsState.coverCacheLimitMb) {
                configureBoundedCoilCache(settingsState.coverCacheLimitMb)
            }
            val isDark = when (settingsState.darkThemePref) {
                "dark" -> true
                "light" -> false
                else -> isSystemInDarkTheme()
            }
            val appStrings = remember(settingsState.languagePref) {
                resolveAppStrings(settingsState.languagePref)
            }

            CompositionLocalProvider(LocalAppStrings provides appStrings) {
                VolnaTheme(
                    darkTheme = isDark,
                    dynamicColor = settingsState.dynamicColorPref,
                    accentPreset = settingsState.accentPalettePreset,
                    amoledMode = settingsState.amoledModeEnabled,
                    useCustomFont = settingsState.useCustomFontEnabled,
                    customAccentHex = settingsState.customAccentHex
                ) {
                    Surface(
                        modifier = Modifier.fillMaxSize(),
                        color = MaterialTheme.colorScheme.background,
                        contentColor = MaterialTheme.colorScheme.onBackground
                    ) {
                        VolnaAppRoot(
                            viewModel = viewModel,
                            settingsState = settingsState
                        )
                    }
                }
            }
        }
    }

    override fun onNewIntent(intent: Intent) {
        super.onNewIntent(intent)
        setIntent(intent)
        handleSpotifyRedirectIfPresent(intent)
    }

    private fun handleSpotifyRedirectIfPresent(intent: Intent?) {
        val openAudioUri = intent?.getStringExtra(AudioPreviewActivity.EXTRA_OPEN_AUDIO_URI)
        if (!openAudioUri.isNullOrBlank()) {
            intent.removeExtra(AudioPreviewActivity.EXTRA_OPEN_AUDIO_URI)
            runCatching { openAudioUri.toUri() }.getOrNull()?.let { uri ->
                viewModel.importLocalAudio(listOf(uri))
            }
        }
        val data = intent?.data ?: return
        if (data.scheme == "volna" && data.host == "spotify-callback") {
            viewModel.handleSpotifyCallback(data)
        }
    }

    internal fun configureBoundedCoilCache(maxMb: Int) {
        val clamped = maxMb.coerceIn(25, 300)
        if (configuredCoilMb == clamped) return
        configuredCoilMb = clamped
        val loader = ImageLoader.Builder(applicationContext)
            .memoryCache {
                MemoryCache.Builder(applicationContext)
                    .maxSizePercent(0.20)
                    .build()
            }
            .diskCache {
                DiskCache.Builder()
                    .directory(applicationContext.cacheDir.resolve("coil_cache"))
                    .maxSizeBytes(clamped.toLong() * 1024L * 1024L)
                    .build()
            }
            .crossfade(false)
            .build()
        Coil.setImageLoader(loader)
    }
}

@Stable
private class VolnaUiBridge(
    initialSettings: VolnaSettingsState,
    initialStrings: AppStrings
) {
    var settingsState by mutableStateOf(initialSettings)
    var appStrings by mutableStateOf(initialStrings)
    var navItems by mutableStateOf<List<NavTabItem>>(emptyList())
    var animDuration by mutableIntStateOf(280)
    var isLandscapeTablet by mutableStateOf(false)
    var useSideRail by mutableStateOf(false)
    var isTvMode by mutableStateOf(false)
    var supportsSplitPlayer by mutableStateOf(false)
    var showDockedSplitPlayer by mutableStateOf(false)
    var isSplitPlayerVisible by mutableStateOf(true)
    var hasMiniPlayer by mutableStateOf(false)
    var hasBottomNav by mutableStateOf(true)
    var hasMiniPlayerTrack by mutableStateOf(false)
    var showBottomNavSlot by mutableStateOf(true)
    var fullPlayerProgress by mutableFloatStateOf(0f)
    var rootWinLeft by mutableFloatStateOf(0f)
    var rootWinTop by mutableFloatStateOf(0f)
    var hasLiveBackdropBlur by mutableStateOf(false)
    var bottomOverlayPadding by mutableStateOf(98.dp)
    var subScreenBottomPadding by mutableStateOf(98.dp)
    var currentRoute by mutableStateOf<String?>(null)

    var homeFilter by mutableStateOf(LibraryFilter.ALL)
    var homeTracks by mutableStateOf<List<Track>>(emptyList())
    var allTracks by mutableStateOf<List<Track>>(emptyList())
    var sortedAllTracks by mutableStateOf<List<Track>>(emptyList())
    var downloadedTracks by mutableStateOf<List<Track>>(emptyList())
    var sortedDownloadedTracks by mutableStateOf<List<Track>>(emptyList())
    var likedTracks by mutableStateOf<List<Track>>(emptyList())
    var sortedLikedTracks by mutableStateOf<List<Track>>(emptyList())
    var recentTracks by mutableStateOf<List<Track>>(emptyList())
    var mostPlayedTracks by mutableStateOf<List<Track>>(emptyList())
    var playlists by mutableStateOf<List<Playlist>>(emptyList())
    var albumGroups by mutableStateOf<List<AlbumGroup>>(emptyList())
    var artistGroups by mutableStateOf<List<ArtistGroup>>(emptyList())
    var folderGroups by mutableStateOf<List<FolderGroup>>(emptyList())
    var searchQuery by mutableStateOf("")
    var searchFilter by mutableStateOf(LibraryFilter.ALL)
    var searchResults by mutableStateOf<List<Track>>(emptyList())
    var recentSearches by mutableStateOf<List<String>>(emptyList())
    var isSearchingSpotify by mutableStateOf(false)
    var isSyncingSpotify by mutableStateOf(false)
    var isScanningFolders by mutableStateOf(false)
    var offlineStorageBytes by mutableLongStateOf(0L)
    var storageBreakdown by mutableStateOf(StorageBreakdown())
    var playbackState by mutableStateOf(PlaybackUiState())
    var listPlaybackState by mutableStateOf(PlaybackUiState())
    var authState by mutableStateOf(SpotifyAuthState())
    var bluetoothInfo by mutableStateOf(BluetoothAudioDeviceInfo())
    var totalPlays by mutableIntStateOf(0)
    var topFormat by mutableStateOf("FLAC")

    var isPlayerExpanded by mutableStateOf(false)
    var playerOpenWithLyrics by mutableStateOf(false)
    var showQueueSheet by mutableStateOf(false)
    var showEqualizerSheet by mutableStateOf(false)
    var showBluetoothSheet by mutableStateOf(false)
    var showSleepTimerSheet by mutableStateOf(false)
    var showBookmarksSheet by mutableStateOf(false)
    var showWrappedSheet by mutableStateOf(false)
    var showSpotifyHubSheet by mutableStateOf(false)
    var showVersionDialog by mutableStateOf(false)
    var showOnboarding by mutableStateOf(false)
    var onboardingDismissedLocal by mutableStateOf(false)
    var manualOnboardingRequested by mutableStateOf(false)
    var deviceAutoScanChecked by mutableStateOf(false)
    var activeTrackActionSheet by mutableStateOf<Track?>(null)
    var tracksForPlaylistAdd by mutableStateOf<List<Track>>(emptyList())
    var tracksForBatchEditor by mutableStateOf<List<Track>>(emptyList())
    var trackForInfoDialog by mutableStateOf<Track?>(null)
    var trackForEditor by mutableStateOf<Track?>(null)
    var requestedLibraryTab by mutableStateOf<LibraryTabMode?>(null)

    var homeTapTick by mutableIntStateOf(0)
    var searchTapTick by mutableIntStateOf(0)
    var libraryTapTick by mutableIntStateOf(0)
    var activeTabIndex by mutableIntStateOf(0)
    var tabDirection by mutableIntStateOf(1)

    var miniLeft by mutableFloatStateOf(0f)
    var miniTop by mutableFloatStateOf(0f)
    var miniRight by mutableFloatStateOf(0f)
    var miniBottom by mutableFloatStateOf(0f)
    var lastMiniLeft by mutableFloatStateOf(0f)
    var lastMiniTop by mutableFloatStateOf(0f)
    var lastMiniRight by mutableFloatStateOf(0f)
    var lastMiniBottom by mutableFloatStateOf(0f)
    var navLeft by mutableFloatStateOf(0f)
    var navTop by mutableFloatStateOf(0f)
    var navRight by mutableFloatStateOf(0f)
    var navBottom by mutableFloatStateOf(0f)

    fun tapTickFor(kind: NavTabKind): Int = when (kind) {
        NavTabKind.HOME -> homeTapTick
        NavTabKind.SEARCH -> searchTapTick
        NavTabKind.LIBRARY -> libraryTapTick
    }
}

@Composable
private fun VolnaAppRoot(
    viewModel: VolnaViewModel,
    settingsState: VolnaSettingsState
) {
    val context = LocalContext.current
    val density = LocalDensity.current
    val haptics = LocalHapticFeedback.current
    val strings = rememberAppStrings()
    val navController = rememberNavController()
    var activeToast by remember { mutableStateOf<VolnaToastEvent?>(null) }
    val bridge = remember {
        VolnaUiBridge(settingsState, strings).apply {
            activeTabIndex = when (settingsState.defaultStartTab) {
                "search" -> 1
                "library" -> 2
                else -> 0
            }
        }
    }

    val allTracks by viewModel.allTracks.collectAsStateWithLifecycle()
    val sortedAllTracks by viewModel.sortedAllTracks.collectAsStateWithLifecycle()
    val downloadedTracks by viewModel.downloadedTracks.collectAsStateWithLifecycle()
    val sortedDownloadedTracks by viewModel.sortedDownloadedTracks.collectAsStateWithLifecycle()
    val likedTracks by viewModel.likedTracks.collectAsStateWithLifecycle()
    val sortedLikedTracks by viewModel.sortedLikedTracks.collectAsStateWithLifecycle()
    val recentTracks by viewModel.recentTracks.collectAsStateWithLifecycle()
    val mostPlayedTracks by viewModel.mostPlayedTracks.collectAsStateWithLifecycle()
    val playlists by viewModel.playlists.collectAsStateWithLifecycle()
    val albumGroups by viewModel.albumGroups.collectAsStateWithLifecycle()
    val artistGroups by viewModel.artistGroups.collectAsStateWithLifecycle()
    val folderGroups by viewModel.folderGroups.collectAsStateWithLifecycle()
    val isSyncingSpotify by viewModel.isSyncingSpotify.collectAsStateWithLifecycle()
    val isSearchingLyrics by viewModel.isSearchingLyrics.collectAsStateWithLifecycle()
    val isScanningFolders by viewModel.isScanningFolders.collectAsStateWithLifecycle()
    val offlineStorageBytes by viewModel.offlineStorageBytes.collectAsStateWithLifecycle()
    val storageBreakdown by viewModel.storageBreakdown.collectAsStateWithLifecycle()
    val playbackState by viewModel.playbackMetadataState.collectAsStateWithLifecycle()
    val authState by viewModel.authState.collectAsStateWithLifecycle()
    val bluetoothInfo by viewModel.bluetoothDeviceInfo.collectAsStateWithLifecycle()
    val loadedSettings by viewModel.loadedSettingsState.collectAsStateWithLifecycle()
    val onboardingJustCompleted by viewModel.onboardingJustCompleted.collectAsStateWithLifecycle()

    val currentLoadedSettings = loadedSettings
    if (currentLoadedSettings == null) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(MaterialTheme.colorScheme.background)
        )
        return
    }

    val shouldShowOnboarding = bridge.manualOnboardingRequested ||
        (!currentLoadedSettings.hasCompletedOnboarding && !onboardingJustCompleted && !bridge.onboardingDismissedLocal)

    SideEffect {
        bridge.showOnboarding = shouldShowOnboarding
    }

    LaunchedEffect(allTracks) {
        val urls = allTracks.asSequence()
            .mapNotNull { it.artworkUrl?.takeIf { url -> url.isNotBlank() } }
            .distinct()
            .take(20)
            .toList()
        if (urls.isNotEmpty()) {
            delay(900L)
            val loader = Coil.imageLoader(context)
            urls.forEach { url ->
                loader.enqueue(
                    ImageRequest.Builder(context)
                        .data(url)
                        .size(360)
                        .memoryCachePolicy(CachePolicy.ENABLED)
                        .diskCachePolicy(CachePolicy.ENABLED)
                        .build()
                )
                delay(25L)
            }
        }
    }

    DisposableEffect(Unit) {
        viewModel.connectMediaController()
        onDispose { viewModel.disconnectMediaController() }
    }

    DisposableEffect(settingsState.shakeToSkipEnabled, playbackState.isPlaying, settingsState.hapticsEnabled) {
        if (!settingsState.shakeToSkipEnabled || !playbackState.isPlaying) {
            onDispose { }
        } else {
            val sensorManager = context.getSystemService(Context.SENSOR_SERVICE) as? SensorManager
            val accel = sensorManager?.getDefaultSensor(Sensor.TYPE_ACCELEROMETER)
            if (sensorManager == null || accel == null) {
                onDispose { }
            } else {
                var lastShakeAt = 0L
                val listener = object : SensorEventListener {
                    override fun onSensorChanged(event: SensorEvent) {
                        val gX = event.values[0] / SensorManager.GRAVITY_EARTH
                        val gY = event.values[1] / SensorManager.GRAVITY_EARTH
                        val gZ = event.values[2] / SensorManager.GRAVITY_EARTH
                        val gForce = sqrt(gX * gX + gY * gY + gZ * gZ)
                        if (gForce > 2.35f) {
                            val now = android.os.SystemClock.elapsedRealtime()
                            if (now - lastShakeAt > 1400L) {
                                lastShakeAt = now
                                if (settingsState.hapticsEnabled) {
                                    haptics.performHapticFeedback(HapticFeedbackType.LongPress)
                                }
                                viewModel.skipNext()
                            }
                        }
                    }

                    override fun onAccuracyChanged(sensor: Sensor?, accuracy: Int) = Unit
                }
                sensorManager.registerListener(listener, accel, SensorManager.SENSOR_DELAY_UI)
                onDispose {
                    sensorManager.unregisterListener(listener)
                }
            }
        }
    }

    val audioReadPermission = remember {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            Manifest.permission.READ_MEDIA_AUDIO
        } else {
            Manifest.permission.READ_EXTERNAL_STORAGE
        }
    }

    val notificationPermLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { _ -> }

    val audioPermLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { granted ->
        if (granted) {
            viewModel.scanDeviceAudioLibrary(showMessageIfZero = false)
        }
    }

    val bluetoothPermLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { _ ->
        viewModel.refreshBluetoothState()
    }

    LaunchedEffect(Unit) {
        viewModel.refreshAudioCapabilities()
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            val granted = ContextCompat.checkSelfPermission(
                context,
                Manifest.permission.POST_NOTIFICATIONS
            ) == PackageManager.PERMISSION_GRANTED
            if (!granted) {
                notificationPermLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
            }
        }
    }

    LaunchedEffect(shouldShowOnboarding, loadedSettings?.hasCompletedOnboarding) {
        if (loadedSettings?.hasCompletedOnboarding == true && !shouldShowOnboarding && !bridge.deviceAutoScanChecked) {
            bridge.deviceAutoScanChecked = true
            val granted = ContextCompat.checkSelfPermission(
                context,
                audioReadPermission
            ) == PackageManager.PERMISSION_GRANTED
            if (granted && settingsState.autoScanEnabled) {
                viewModel.scanDeviceAudioLibrary(showMessageIfZero = false)
            }
        }
    }

    fun handleBluetoothChipClick() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
            val granted = ContextCompat.checkSelfPermission(
                context,
                Manifest.permission.BLUETOOTH_CONNECT
            ) == PackageManager.PERMISSION_GRANTED
            if (!granted) {
                bluetoothPermLauncher.launch(Manifest.permission.BLUETOOTH_CONNECT)
                return
            }
        }
        viewModel.refreshBluetoothState()
        bridge.showBluetoothSheet = true
    }

    val audioPickerLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.OpenMultipleDocuments()
    ) { uris ->
        if (uris.isNotEmpty()) {
            viewModel.importLocalAudio(uris)
        }
    }

    val folderPickerLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.OpenDocumentTree()
    ) { treeUri ->
        if (treeUri != null) {
            viewModel.importAudioFolder(treeUri)
        }
    }

    val backupExportLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.CreateDocument("application/json")
    ) { uri ->
        if (uri != null) viewModel.exportBackup(uri)
    }

    val backupImportLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.OpenDocument()
    ) { uri ->
        if (uri != null) viewModel.importBackup(uri)
    }

    val playlistFileImportLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.OpenDocument()
    ) { uri ->
        if (uri != null) viewModel.importPlaylistFromUri(uri)
    }

    val avatarPickerLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia()
    ) { uri ->
        if (uri != null) {
            viewModel.updateCustomAvatarFromUri(uri)
        }
    }

    val supportedAudioMimes = remember {
        arrayOf(
            "audio/*",
            "audio/flac",
            "audio/x-flac",
            "audio/mpeg",
            "audio/mp4",
            "audio/ogg",
            "audio/opus",
            "audio/wav",
            "audio/x-wav",
            "audio/aac",
            "application/ogg"
        )
    }

    LaunchedEffect(Unit) {
        viewModel.toastEvents.collect { event ->
            activeToast = event
        }
    }

    LaunchedEffect(activeToast?.id) {
        val current = activeToast ?: return@LaunchedEffect
        delay(if (current.actionLabel != null) 4500L else 3200L)
        if (activeToast?.id == current.id) {
            activeToast = null
        }
    }

    val startDestinationRoute: Any = remember {
        when (settingsState.defaultStartTab) {
            "search" -> SearchRoute
            "library" -> LibraryRoute
            else -> HomeRoute
        }
    }

    val navItems = remember(strings) {
        listOf(
            NavTabItem(
                routeObj = HomeRoute,
                qualifiedName = HomeRoute::class.qualifiedName.orEmpty(),
                label = strings.navHome,
                kind = NavTabKind.HOME,
                testTag = "nav_home",
                tabIndex = 0
            ),
            NavTabItem(
                routeObj = SearchRoute,
                qualifiedName = SearchRoute::class.qualifiedName.orEmpty(),
                label = strings.navSearch,
                kind = NavTabKind.SEARCH,
                testTag = "nav_search",
                tabIndex = 1
            ),
            NavTabItem(
                routeObj = LibraryRoute,
                qualifiedName = LibraryRoute::class.qualifiedName.orEmpty(),
                label = strings.navLibrary,
                kind = NavTabKind.LIBRARY,
                testTag = "nav_library",
                tabIndex = 2
            )
        )
    }

    val backStackEntry by navController.currentBackStackEntryAsState()
    val currentRoute = backStackEntry?.destination?.route
    val isSubScreenRoute = currentRoute != null && (
        currentRoute == SettingsRoute::class.qualifiedName ||
            currentRoute == ProfileRoute::class.qualifiedName ||
            currentRoute.startsWith(PlaylistDetailRoute::class.qualifiedName.orEmpty()) ||
            currentRoute.startsWith(CollectionRoute::class.qualifiedName.orEmpty()) ||
            currentRoute.startsWith(ArtistProfileRoute::class.qualifiedName.orEmpty())
        )
    val routeTabIdx = when (currentRoute) {
        HomeRoute::class.qualifiedName -> 0
        SearchRoute::class.qualifiedName -> 1
        LibraryRoute::class.qualifiedName -> 2
        else -> null
    }
    LaunchedEffect(routeTabIdx) {
        if (routeTabIdx != null && routeTabIdx != bridge.activeTabIndex) {
            bridge.tabDirection = if (routeTabIdx > bridge.activeTabIndex) 1 else -1
            bridge.activeTabIndex = routeTabIdx
        }
    }

    fun navigateToTab(routeObj: Any) {
        val targetIdx = when (routeObj) {
            is HomeRoute -> {
                bridge.homeTapTick += 1
                0
            }
            is SearchRoute -> {
                bridge.searchTapTick += 1
                1
            }
            is LibraryRoute -> {
                bridge.libraryTapTick += 1
                2
            }
            else -> bridge.activeTabIndex
        }
        if (targetIdx != bridge.activeTabIndex) {
            bridge.tabDirection = if (targetIdx > bridge.activeTabIndex) 1 else -1
            bridge.activeTabIndex = targetIdx
        }
        navController.navigate(routeObj) {
            popUpTo(navController.graph.findStartDestination().id) {
                saveState = true
            }
            launchSingleTop = true
            restoreState = true
        }
    }

    fun openSettingsScreen() {
        navController.navigate(SettingsRoute) {
            launchSingleTop = true
        }
    }

    fun openPlaylistFullScreen(playlistId: String) {
        navController.navigate(PlaylistDetailRoute(playlistId)) {
            launchSingleTop = true
        }
    }

    fun openCollectionFullScreen(kind: String, key: String, title: String, subtitle: String) {
        navController.navigate(CollectionRoute(kind, key, title, subtitle)) {
            launchSingleTop = true
        }
    }

    fun safePopBackStack() {
        if (navController.previousBackStackEntry != null) {
            navController.popBackStack()
        }
    }

    val animDuration = when (settingsState.animationsLevel) {
        "minimal" -> 110
        "standard" -> 260
        else -> 340
    }

    val totalPlays = remember(allTracks) { allTracks.sumOf { it.playCount } }
    val topFormat = remember(allTracks) {
        allTracks.groupingBy { it.audioFormat.uppercase() }
            .eachCount()
            .maxByOrNull { it.value }
            ?.key ?: "FLAC"
    }

    val playerActions = remember {
        PlayerOverlayActions(
            onBluetoothChipClick = { handleBluetoothChipClick() },
            onCollapse = {
                bridge.isPlayerExpanded = false
                bridge.playerOpenWithLyrics = false
            },
            onTogglePlayPause = viewModel::togglePlayPause,
            onSeekTo = viewModel::seekTo,
            onSkipNext = viewModel::skipNext,
            onSkipPrevious = viewModel::skipPrevious,
            onToggleShuffle = viewModel::toggleShuffle,
            onCycleRepeat = viewModel::cycleRepeatMode,
            onCycleSpeed = viewModel::cyclePlaybackSpeed,
            onToggleLike = viewModel::toggleLike,
            onToggleAbLoop = viewModel::toggleAbLoopPoint,
            onClearAbLoop = viewModel::clearAbLoop,
            onSaveLyrics = viewModel::updateTrackLyrics,
            onFindLyricsOnline = viewModel::fetchOnlineLyrics,
            onOpenQueue = { bridge.showQueueSheet = true },
            onOpenEqualizer = { bridge.showEqualizerSheet = true },
            onOpenSleepTimer = { bridge.showSleepTimerSheet = true },
            onOpenTrackActions = { bridge.activeTrackActionSheet = it },
            onOpenArtist = { artistName ->
                bridge.isPlayerExpanded = false
                bridge.playerOpenWithLyrics = false
                viewModel.loadArtistWikipediaInfo(artistName)
                navController.navigate(ArtistProfileRoute(artistName)) {
                    launchSingleTop = true
                }
            }
        )
    }

    val settingsActions = remember {
        SettingsActions(
            music = MusicSettingsActions(
                onToggleAutoScan = viewModel::setAutoScanEnabled,
                onAddWatchedFolder = { folderPickerLauncher.launch(null) },
                onScanDeviceAudio = {
                    val granted = ContextCompat.checkSelfPermission(
                        context,
                        audioReadPermission
                    ) == PackageManager.PERMISSION_GRANTED
                    if (granted) {
                        viewModel.scanDeviceAudioLibrary(showMessageIfZero = true)
                    } else {
                        audioPermLauncher.launch(audioReadPermission)
                    }
                },
                onRescanFolders = { viewModel.rescanWatchedFolders(showMessageIfZero = true) },
                onRescanAllLrc = viewModel::rescanAllLrcAndMetadata,
                onRebuildDb = viewModel::rebuildDatabaseIndex,
                onRemoveWatchedFolder = viewModel::removeWatchedFolder,
                onAddExcludedHint = viewModel::addExcludedFolderHint,
                onRemoveExcludedHint = viewModel::removeExcludedFolderHint,
                onToggleHideShortTracks = viewModel::setHideShortTracksEnabled,
                onSelectMinTrackDurationSec = viewModel::setMinTrackDurationSec,
                onSelectMinTracksPerAlbum = viewModel::setMinTracksPerAlbum,
                onSelectCoverCacheLimitMb = viewModel::setCoverCacheLimitMb,
                onToggleAutoScanLrc = viewModel::setAutoScanLrcEnabled,
                onToggleHideBundledDemoTracks = viewModel::setHideBundledDemoTracks,
                onPurgeBundledDemoTracks = viewModel::purgeBundledDemoTracks,
                onTogglePodcasts = viewModel::setPodcastsEnabled,
                onToggleHomeSection = viewModel::toggleHomeSection,
                onClearExcludedTracks = viewModel::clearExcludedTracks,
                onImportPlaylistFile = {
                    playlistFileImportLauncher.launch(
                        arrayOf("text/*", "audio/x-mpegurl", "application/vnd.apple.mpegurl", "*/*")
                    )
                }
            ),
            appearance = AppearanceSettingsActions(
                onSelectTheme = viewModel::setDarkThemePref,
                onToggleDynamicColor = viewModel::setDynamicColorPref,
                onSelectAccentPalette = viewModel::setAccentPalettePreset,
                onSelectLanguage = viewModel::setLanguagePref,
                onCoverSizeChange = viewModel::setPlayerCoverSizeDp,
                onToggleBlurEnabled = viewModel::setBlurEnabled,
                onBlurRadiusChange = viewModel::setBlurRadiusDp,
                onGlassOpacityChange = viewModel::setGlassOpacity,
                onSelectWidgetBgPreset = viewModel::setWidgetBgPreset,
                onWidgetOpacityChange = viewModel::setWidgetOpacity,
                onSelectAnimationsLevel = viewModel::setAnimationsLevel,
                onSelectNavTransitionStyle = viewModel::setNavTransitionStyle,
                onSelectPlayerArtworkStyle = viewModel::setPlayerArtworkStyle,
                onSelectLyricsFontSizeScale = viewModel::setLyricsFontSizeScale,
                onToggleLyricsCentered = viewModel::setLyricsCentered,
                onToggleShowMiniPlayerProgress = viewModel::setShowMiniPlayerProgress,
                onToggleMiniLuminousGlow = viewModel::setMiniPlayerLuminousGlow,
                onToggleAdaptivePalette = viewModel::setAdaptivePaletteEnabled,
                onToggleFrostedPlayerBackdrop = viewModel::setFrostedPlayerBackdrop,
                onToggleSmoothCorners = viewModel::setSmoothCornersEnabled,
                onToggleShowScrollbar = viewModel::setShowScrollbar,
                onToggleShowPlayerFileInfo = viewModel::setShowPlayerFileInfo,
                onSelectCollageTemplate = viewModel::setCollageTemplate,
                onToggleAutoSwitchCollage = viewModel::setAutoSwitchCollage,
                onSelectNavBarStyle = viewModel::setNavBarStyle,
                onToggleNavBarCompact = viewModel::setNavBarCompact,
                onNavBarCornerRadiusChange = viewModel::setNavBarCornerRadiusDp,
                onToggleImmersiveLyricsMode = viewModel::setImmersiveLyricsMode,
                onSelectDefaultStartTab = viewModel::setDefaultStartTab,
                onToggleLibraryGridFolders = viewModel::setLibraryGridFolders,
                onTogglePlaylistCoverZoomOnPause = viewModel::setPlaylistCoverZoomOnPause,
                onTogglePlayerVisualizer = viewModel::setPlayerVisualizerEnabled,
                onSelectPlayerVisualizerStyle = viewModel::setPlayerVisualizerStyle,
                onToggleMotionBlur = viewModel::setMotionBlurEnabled,
                onToggleFullBleedArtwork = viewModel::setFullBleedPlayerArtwork,
                onToggleShowBetaBadgeOnHome = viewModel::setShowBetaBadgeOnHome,
                onToggleWavySeekbar = viewModel::setWavySeekbarEnabled,
                onToggleSeekbarGlow = viewModel::setSeekbarGlowEnabled,
                onToggleCoverFlow = viewModel::setCoverFlowEnabled,
                onToggleMiniWaveBadge = viewModel::setShowMiniPlayerWaveBadge,
                onToggleLiveNowPlayingBadge = viewModel::setShowLiveNowPlayingBadge,
                onToggleStaggeredListAnimations = viewModel::setStaggeredListAnimations,
                onToggleAmoledMode = viewModel::setAmoledModeEnabled,
                onToggleUseCustomFont = viewModel::setUseCustomFontEnabled,
                onToggleLiquidGlass = viewModel::setLiquidGlassEnabled,
                onToggleHideNavTabs = viewModel::setHideNavTabs,
                onSaveCustomAccentHex = viewModel::setCustomAccentHex,
                onToggleClassicTrackMenu = viewModel::setClassicTrackMenuEnabled,
                onSelectAnimationSpeedScale = viewModel::setAnimationSpeedScale,
                onToggleHomeAmbientSpin = viewModel::setHomeAmbientSpinEnabled,
                onTogglePlayPauseWave = viewModel::setPlayPauseWaveEnabled
            ),
            playback = PlaybackSettingsActions(
                onSelectAudioQuality = viewModel::setAudioQuality,
                onSelectCrossfadeSec = viewModel::setCrossfadeSec,
                onSelectCrossfadeCurve = viewModel::setCrossfadeCurve,
                onToggleSleepTimerFadeOut = viewModel::setSleepTimerFadeOut,
                onSelectSkipStepSec = viewModel::setSkipStepSec,
                onSelectDefaultPlaybackSpeed = viewModel::setDefaultPlaybackSpeed,
                onToggleKeepPlayingOnTaskRemove = viewModel::setKeepPlayingOnTaskRemove,
                onTogglePersistShuffle = viewModel::setPersistShuffleEnabled,
                onToggleShowQueueHistory = viewModel::setShowQueueHistory,
                onToggleOfflineOnly = viewModel::setOfflineOnlyMode,
                onToggleSkipSilence = viewModel::setSkipSilenceEnabled,
                onToggleNormalizeVolume = viewModel::setNormalizeVolumeEnabled,
                onToggleResumeOnHeadphonesReconnect = viewModel::setResumeOnHeadphonesReconnect,
                onToggleAutoPlaySimilar = viewModel::setAutoPlaySimilarEnabled,
                onToggleDownloadSyncedLyrics = viewModel::setDownloadSyncedLyricsEnabled,
                onToggleAutoDownloadLiked = viewModel::setAutoDownloadLikedEnabled,
                onToggleMasterClarity = viewModel::setMasterClarityEnabled,
                onToggleStopOnSwipeAway = viewModel::setStopOnSwipeAway,
                onToggleRestartOnPreviousAfter3s = viewModel::setRestartOnPreviousAfter3s
            ),
            behavior = BehaviorSettingsActions(
                onToggleMiniPlayerGestures = viewModel::setMiniPlayerGesturesEnabled,
                onToggleBackGestureFolders = viewModel::setBackGestureNavigatesFolders,
                onToggleTapBgDismissPlayer = viewModel::setTapBackgroundDismissesPlayer,
                onToggleHaptics = viewModel::setHapticsEnabled,
                onToggleAutoPlayBt = viewModel::setAutoPlayOnBluetooth,
                onToggleDrivingMode = viewModel::setDrivingModeEnabled,
                onToggleKeepScreenOn = viewModel::setKeepScreenOnInPlayer,
                onToggleShakeToSkip = viewModel::setShakeToSkipEnabled,
                onToggleSwipeCoverToSkip = viewModel::setSwipeCoverToSkipEnabled,
                onToggleMiniPlayerDoubleTapLike = viewModel::setMiniPlayerDoubleTapLike,
                onToggleTrackSwipeActions = viewModel::setTrackSwipeActionsEnabled
            ),
            system = SystemSettingsActions(
                onOpenEqualizerSheet = { bridge.showEqualizerSheet = true },
                onResetDsp = viewModel::resetDspToFlat,
                onRefreshCapabilities = viewModel::refreshAudioCapabilities,
                onClearCache = viewModel::clearDownloadedCache,
                onClearCoverCache = viewModel::clearCoverArtCache,
                onClearSearchHistory = viewModel::clearSearchHistory,
                onExportBackup = { backupExportLauncher.launch("volna_backup.json") },
                onImportBackup = { backupImportLauncher.launch(arrayOf("application/json", "*/*")) },
                onConnectSpotify = viewModel::startSpotifyLogin,
                onSyncSpotify = viewModel::syncSpotifyLibrary,
                onDisconnectSpotify = viewModel::disconnectSpotify,
                onSaveCustomSpotifyClientId = viewModel::setCustomSpotifyClientId,
                onSaveAndConnectSpotify = viewModel::saveClientIdAndConnectSpotify,
                onOpenWelcomeScreen = { bridge.manualOnboardingRequested = true }
            )
        )
    }

    BoxWithConstraints(
        modifier = Modifier
            .fillMaxSize()
            .onGloballyPositioned { coords ->
                if (coords.isAttached) {
                    val pos = coords.positionInWindow()
                    if (abs(bridge.rootWinLeft - pos.x) > 0.5f) bridge.rootWinLeft = pos.x
                    if (abs(bridge.rootWinTop - pos.y) > 0.5f) bridge.rootWinTop = pos.y
                }
            }
    ) {
        val config = LocalConfiguration.current
        val isTvMode = (config.uiMode and Configuration.UI_MODE_TYPE_MASK) == Configuration.UI_MODE_TYPE_TELEVISION
        val isLandscapeOrientation = maxWidth > maxHeight
        var coverFlowDismissedInLandscape by remember { mutableStateOf(false) }
        LaunchedEffect(isLandscapeOrientation) {
            if (!isLandscapeOrientation && coverFlowDismissedInLandscape) {
                coverFlowDismissedInLandscape = false
            }
        }
        val coverFlowTracks = remember(playbackState.queue, allTracks) {
            if (playbackState.queue.isNotEmpty()) playbackState.queue else allTracks
        }
        val showPhoneCoverFlow = shouldShowPhoneLandscapeCoverFlow(
            smallestScreenWidthDp = config.smallestScreenWidthDp,
            widthDp = maxWidth.value,
            heightDp = maxHeight.value,
            isTvMode = isTvMode,
            hasTracks = coverFlowTracks.isNotEmpty(),
            showOnboarding = shouldShowOnboarding,
            isDismissedForRotation = coverFlowDismissedInLandscape,
            coverFlowEnabled = settingsState.coverFlowEnabled
        )
        val isTabletOrLarger = config.smallestScreenWidthDp >= 600 || isTvMode
        val isLandscapeTablet = isTabletOrLarger && maxWidth >= 700.dp && maxWidth > maxHeight
        val useSideRail = (isTabletOrLarger && maxWidth >= 840.dp) || isTvMode
        val supportsSplitPlayer = isTabletOrLarger && maxWidth >= 840.dp && maxWidth > maxHeight
        val showDockedSplitPlayer = supportsSplitPlayer &&
            bridge.isSplitPlayerVisible &&
            playbackState.currentTrack != null &&
            !isSubScreenRoute &&
            !bridge.isPlayerExpanded
        val hasMiniPlayerTrack = playbackState.currentTrack != null && !showDockedSplitPlayer
        val showBottomNavSlot = !isSubScreenRoute
        val hasMiniPlayer = hasMiniPlayerTrack && !bridge.isPlayerExpanded
        val hasBottomNav = showBottomNavSlot && !bridge.isPlayerExpanded && !useSideRail
        val hasLiveBackdropBlur = settingsState.blurEnabled && Build.VERSION.SDK_INT >= Build.VERSION_CODES.S

        val listPlaybackState = remember(
            playbackState.currentTrack?.id,
            playbackState.currentTrack?.isLiked,
            playbackState.currentTrack?.downloadStatus,
            playbackState.currentTrack?.artworkUrl,
            playbackState.currentTrack?.title,
            playbackState.currentTrack?.artist,
            playbackState.isPlaying,
            playbackState.shuffleEnabled,
            playbackState.repeatMode,
            playbackState.playbackSpeed,
            playbackState.abLoopStartMs,
            playbackState.abLoopEndMs
        ) {
            playbackState.copy(positionMs = 0L)
        }

        LaunchedEffect(playbackState.currentTrack == null) {
            if (playbackState.currentTrack == null) {
                bridge.lastMiniLeft = 0f
                bridge.lastMiniTop = 0f
                bridge.lastMiniRight = 0f
                bridge.lastMiniBottom = 0f
            }
        }
        LaunchedEffect(hasBottomNav) {
            if (!hasBottomNav) {
                bridge.navLeft = 0f
                bridge.navTop = 0f
                bridge.navRight = 0f
                bridge.navBottom = 0f
            }
        }

        val sysNavBottomInset = WindowInsets.navigationBars.asPaddingValues().calculateBottomPadding()
        val subScreenBottomPadding = sysNavBottomInset + if (hasMiniPlayerTrack) 92.dp else 18.dp
        val bottomOverlayPadding = sysNavBottomInset + when {
            useSideRail -> when {
                hasMiniPlayerTrack -> 92.dp
                isTvMode -> 24.dp
                else -> 16.dp
            }
            isLandscapeTablet -> {
                if (showBottomNavSlot || hasMiniPlayerTrack) {
                    if (settingsState.navBarCompact) 76.dp else 88.dp
                } else {
                    16.dp
                }
            }
            showBottomNavSlot && hasMiniPlayerTrack -> {
                val navH = if (settingsState.navBarStyle == "pill") {
                    if (settingsState.navBarCompact) 66.dp else 78.dp
                } else {
                    if (settingsState.navBarCompact) 74.dp else 90.dp
                }
                navH + 84.dp
            }
            showBottomNavSlot -> if (settingsState.navBarCompact) 68.dp else 84.dp
            hasMiniPlayerTrack -> 92.dp
            else -> 16.dp
        }

        SideEffect {
            VolnaMotion.speedScale = settingsState.animationSpeedScale
            bridge.settingsState = settingsState
            bridge.appStrings = strings
            bridge.navItems = navItems
            bridge.animDuration = animDuration
            bridge.isLandscapeTablet = isLandscapeTablet
            bridge.useSideRail = useSideRail
            bridge.isTvMode = isTvMode
            bridge.supportsSplitPlayer = supportsSplitPlayer
            bridge.showDockedSplitPlayer = showDockedSplitPlayer
            bridge.hasMiniPlayer = hasMiniPlayer
            bridge.hasBottomNav = hasBottomNav
            bridge.hasMiniPlayerTrack = hasMiniPlayerTrack
            bridge.showBottomNavSlot = showBottomNavSlot
            bridge.hasLiveBackdropBlur = hasLiveBackdropBlur
            bridge.bottomOverlayPadding = bottomOverlayPadding
            bridge.subScreenBottomPadding = subScreenBottomPadding
            bridge.currentRoute = currentRoute
            bridge.allTracks = allTracks
            bridge.sortedAllTracks = sortedAllTracks
            bridge.downloadedTracks = downloadedTracks
            bridge.sortedDownloadedTracks = sortedDownloadedTracks
            bridge.likedTracks = likedTracks
            bridge.sortedLikedTracks = sortedLikedTracks
            bridge.recentTracks = recentTracks
            bridge.mostPlayedTracks = mostPlayedTracks
            bridge.playlists = playlists
            bridge.albumGroups = albumGroups
            bridge.artistGroups = artistGroups
            bridge.folderGroups = folderGroups
            bridge.isSyncingSpotify = isSyncingSpotify
            bridge.isScanningFolders = isScanningFolders
            bridge.offlineStorageBytes = offlineStorageBytes
            bridge.storageBreakdown = storageBreakdown
            bridge.playbackState = playbackState
            bridge.listPlaybackState = listPlaybackState
            bridge.authState = authState
            bridge.bluetoothInfo = bluetoothInfo
            bridge.totalPlays = totalPlays
            bridge.topFormat = topFormat
        }

        var backdropHost by remember { mutableStateOf<VolnaBackdropHostLayout?>(null) }

        LaunchedEffect(backdropHost) {
            backdropHost?.updateMiniPlayerBlurSpec(
                enabled = false,
                radiusPx = 0f,
                cornerRadiusPx = 0f,
                windowLeft = 0f,
                windowTop = 0f,
                windowRight = 0f,
                windowBottom = 0f
            )
            backdropHost?.updateNavBarBlurSpec(
                enabled = false,
                radiusPx = 0f,
                cornerRadiusPx = 0f,
                windowLeft = 0f,
                windowTop = 0f,
                windowRight = 0f,
                windowBottom = 0f
            )
        }

        val anyOverlayOrSheetOpen = bridge.showOnboarding ||
            bridge.showWrappedSheet ||
            bridge.showSpotifyHubSheet ||
            bridge.showQueueSheet ||
            bridge.showEqualizerSheet ||
            bridge.showBluetoothSheet ||
            bridge.showSleepTimerSheet ||
            bridge.showBookmarksSheet ||
            bridge.showVersionDialog ||
            bridge.activeTrackActionSheet != null ||
            bridge.tracksForPlaylistAdd.isNotEmpty() ||
            bridge.tracksForBatchEditor.isNotEmpty() ||
            bridge.trackForInfoDialog != null ||
            bridge.trackForEditor != null

        val overlayBlurFraction by animateFloatAsState(
            targetValue = if (anyOverlayOrSheetOpen && hasLiveBackdropBlur && !bridge.isPlayerExpanded) 1f else 0f,
            animationSpec = tween(
                durationMillis = if (settingsState.animationsLevel == "minimal") 110 else 240
            ),
            label = "overlayBackdropBlur"
        )

        val playerFlightBlurFraction = if (
            settingsState.motionBlurEnabled &&
            Build.VERSION.SDK_INT >= Build.VERSION_CODES.S &&
            settingsState.animationsLevel != "minimal" &&
            bridge.fullPlayerProgress in 0.02f..0.98f
        ) {
            (4f * bridge.fullPlayerProgress * (1f - bridge.fullPlayerProgress) * 0.82f).coerceIn(0f, 0.85f)
        } else {
            0f
        }

        LaunchedEffect(
            backdropHost,
            overlayBlurFraction,
            playerFlightBlurFraction,
            settingsState.blurRadiusDp,
            bridge.isPlayerExpanded,
            bridge.fullPlayerProgress
        ) {
            val effectiveFraction = if (bridge.fullPlayerProgress >= 0.98f) {
                0f
            } else {
                maxOf(overlayBlurFraction, playerFlightBlurFraction)
            }
            backdropHost?.setBackgroundBlurFraction(
                fraction = effectiveFraction,
                maxRadiusDp = settingsState.blurRadiusDp.coerceIn(10f, 26f),
                isOpaqueFullOverlay = bridge.fullPlayerProgress >= 0.98f
            )
        }

        CompositionLocalProvider(
            LocalHapticsEnabled provides settingsState.hapticsEnabled,
            com.example.ui.components.LocalTrackSwipeEnabled provides settingsState.trackSwipeActionsEnabled,
            com.example.ui.components.LocalHomeAmbientSpinEnabled provides settingsState.homeAmbientSpinEnabled,
            LocalBottomOverlayPadding provides bottomOverlayPadding,
            LocalSubScreenBottomPadding provides subScreenBottomPadding
        ) {
            val parentContext = rememberCompositionContext()

            Box(modifier = Modifier.fillMaxSize()) {
                AndroidView(
                    factory = { ctx ->
                        VolnaBackdropHostLayout(ctx).also { host ->
                            backdropHost = host
                            host.contentComposeView.setParentCompositionContext(parentContext)
                            host.contentComposeView.setContent {
                                CompositionLocalProvider(
                                    LocalAppStrings provides bridge.appStrings,
                                    LocalHapticsEnabled provides bridge.settingsState.hapticsEnabled,
                                    com.example.ui.components.LocalTrackSwipeEnabled provides bridge.settingsState.trackSwipeActionsEnabled,
                                    com.example.ui.components.LocalHomeAmbientSpinEnabled provides bridge.settingsState.homeAmbientSpinEnabled,
                                    LocalBottomOverlayPadding provides bridge.bottomOverlayPadding,
                                    LocalSubScreenBottomPadding provides bridge.subScreenBottomPadding
                                ) {
                                    val s = bridge.appStrings
                                    val dur = bridge.animDuration
                                    val animLv = bridge.settingsState.animationsLevel
                                    Row(
                                        modifier = Modifier
                                            .fillMaxSize()
                                            .then(
                                                if (bridge.isTvMode) {
                                                    Modifier.padding(horizontal = 24.dp, vertical = 14.dp)
                                                } else {
                                                    Modifier
                                                }
                                            )
                                    ) {
                                        AnimatedVisibility(
                                            visible = bridge.useSideRail && bridge.showBottomNavSlot && !bridge.isPlayerExpanded,
                                            enter = slideInHorizontally(tween(150, easing = VolnaMotion.FastDecelEase)) { -it / 2 } + fadeIn(tween(130)),
                                            exit = slideOutHorizontally(tween(125, easing = VolnaMotion.FastDecelEase)) { -it / 2 } + fadeOut(tween(110))
                                        ) {
                                            Box(
                                                contentAlignment = Alignment.Center,
                                                modifier = Modifier
                                                    .fillMaxHeight()
                                                    .statusBarsPadding()
                                                    .navigationBarsPadding()
                                                    .padding(start = 14.dp, end = 6.dp, top = 10.dp, bottom = 10.dp)
                                            ) {
                                                PixelNavigationRail(
                                                    items = bridge.navItems,
                                                    currentRoute = bridge.currentRoute,
                                                    animationsLevel = animLv,
                                                    tapTickFor = bridge::tapTickFor,
                                                    onNavigate = ::navigateToTab
                                                )
                                            }
                                        }
                                        Box(
                                            modifier = Modifier
                                                .weight(1f)
                                                .fillMaxHeight()
                                        ) {
                                            Box(
                                                modifier = Modifier
                                                    .align(Alignment.TopCenter)
                                                    .widthIn(max = if (bridge.showDockedSplitPlayer) 860.dp else 1120.dp)
                                                    .fillMaxSize()
                                            ) {
                                                val routeMotionBlurPx by rememberTransitionMotionBlurPx(
                                                    triggerKey = bridge.currentRoute,
                                                    enabled = bridge.settingsState.motionBlurEnabled,
                                                    animationsLevel = animLv,
                                                    peakDp = 6.0.dp,
                                                    durationMs = 245
                                                )
                                                NavHost(
                                                    navController = navController,
                                                    startDestination = startDestinationRoute,
                                                    enterTransition = {
                                                        val fromTab = tabIndexForRoute(initialState.destination.route)
                                                        val toTab = tabIndexForRoute(targetState.destination.route)
                                                        val dir = computeUnifiedRouteDirection(fromTab, toTab, isPop = false)
                                                        if (fromTab != null && toTab != null && fromTab != toTab) {
                                                            VolnaMotion.tabSlideEnter(dir, animLv)
                                                        } else {
                                                            VolnaMotion.unifiedEnter(
                                                                directionSign = dir,
                                                                transitionStyle = bridge.settingsState.navTransitionStyle,
                                                                animationsLevel = animLv
                                                            )
                                                        }
                                                    },
                                                    exitTransition = {
                                                        val fromTab = tabIndexForRoute(initialState.destination.route)
                                                        val toTab = tabIndexForRoute(targetState.destination.route)
                                                        val dir = computeUnifiedRouteDirection(fromTab, toTab, isPop = false)
                                                        if (fromTab != null && toTab != null && fromTab != toTab) {
                                                            VolnaMotion.tabSlideExit(dir, animLv)
                                                        } else {
                                                            VolnaMotion.unifiedExit(
                                                                directionSign = dir,
                                                                transitionStyle = bridge.settingsState.navTransitionStyle,
                                                                animationsLevel = animLv
                                                            )
                                                        }
                                                    },
                                                    popEnterTransition = {
                                                        val fromTab = tabIndexForRoute(initialState.destination.route)
                                                        val toTab = tabIndexForRoute(targetState.destination.route)
                                                        val dir = computeUnifiedRouteDirection(fromTab, toTab, isPop = true)
                                                        if (fromTab != null && toTab != null && fromTab != toTab) {
                                                            VolnaMotion.tabSlideEnter(dir, animLv)
                                                        } else {
                                                            VolnaMotion.unifiedEnter(
                                                                directionSign = dir,
                                                                transitionStyle = bridge.settingsState.navTransitionStyle,
                                                                animationsLevel = animLv
                                                            )
                                                        }
                                                    },
                                                    popExitTransition = {
                                                        val fromTab = tabIndexForRoute(initialState.destination.route)
                                                        val toTab = tabIndexForRoute(targetState.destination.route)
                                                        val dir = computeUnifiedRouteDirection(fromTab, toTab, isPop = true)
                                                        if (fromTab != null && toTab != null && fromTab != toTab) {
                                                            VolnaMotion.tabSlideExit(dir, animLv)
                                                        } else {
                                                            VolnaMotion.unifiedExit(
                                                                directionSign = dir,
                                                                transitionStyle = bridge.settingsState.navTransitionStyle,
                                                                animationsLevel = animLv
                                                            )
                                                        }
                                                    },
                                                    modifier = Modifier
                                                        .fillMaxSize()
                                                        .background(MaterialTheme.colorScheme.background)
                                                        .clipToBounds()
                                                        .volnaMotionBlur(routeMotionBlurPx, routeMotionBlurPx * 0.28f)
                                                        .statusBarsPadding()
                                                ) {
                                                    composable<HomeRoute> {
                                                        val liveHomeFilter by viewModel.homeFilter.collectAsStateWithLifecycle()
                                                        val liveHomeTracks by viewModel.filteredHomeTracks.collectAsStateWithLifecycle()
                                                        val liveDownloadedTracks by viewModel.downloadedTracks.collectAsStateWithLifecycle()
                                                        val liveLikedTracks by viewModel.likedTracks.collectAsStateWithLifecycle()
                                                        val liveRecentTracks by viewModel.recentTracks.collectAsStateWithLifecycle()
                                                        val liveMostPlayed by viewModel.mostPlayedTracks.collectAsStateWithLifecycle()
                                                        val livePlaylists by viewModel.playlists.collectAsStateWithLifecycle()
                                                        val liveAllTracks by viewModel.allTracks.collectAsStateWithLifecycle()
                                                        TabPerspectiveTurnContainer(
                                                            tabIndex = 0,
                                                            activeTabIndex = bridge.activeTabIndex,
                                                            tabDirection = bridge.tabDirection,
                                                            transitionStyle = bridge.settingsState.navTransitionStyle,
                                                            animationsLevel = animLv,
                                                            motionBlurEnabled = bridge.settingsState.motionBlurEnabled
                                                        ) {
                                                            HomeScreen(
                                                                tracks = liveHomeTracks,
                                                                downloadedTracks = liveDownloadedTracks,
                                                                likedTracks = liveLikedTracks,
                                                                recentTracks = liveRecentTracks,
                                                                mostPlayedTracks = liveMostPlayed,
                                                                playlists = livePlaylists,
                                                                selectedFilter = liveHomeFilter,
                                                                playbackState = bridge.listPlaybackState,
                                                                authState = bridge.authState,
                                                                offlineOnlyMode = bridge.settingsState.offlineOnlyMode,
                                                                blurEnabled = bridge.settingsState.blurEnabled,
                                                                isAmbientActive = bridge.activeTabIndex == 0 && bridge.showBottomNavSlot && !bridge.isPlayerExpanded && bridge.fullPlayerProgress < 0.98f,
                                                                bluetoothInfo = bridge.bluetoothInfo,
                                                                onBluetoothChipClick = { handleBluetoothChipClick() },
                                                                onSelectFilter = viewModel::setHomeFilter,
                                                                onPlayTrack = viewModel::playTrack,
                                                                onOpenPlaylist = { openPlaylistFullScreen(it.id) },
                                                                onOpenSmartMix = { mixType ->
                                                                    val mixTitle = when (mixType) {
                                                                        SmartMixType.RECENTLY_ADDED -> s.smartMixRecentAdded
                                                                        SmartMixType.FORGOTTEN_GEMS -> s.smartMixForgottenGems
                                                                        SmartMixType.HIRES_LOSSLESS -> s.smartMixLossless
                                                                        SmartMixType.LIKED_FAVORITES -> s.likedFullTitle
                                                                        SmartMixType.NIGHT_CHILL -> s.smartMixNightChill
                                                                    }
                                                                    openCollectionFullScreen(
                                                                        "smart_mix",
                                                                        mixType.name,
                                                                        mixTitle,
                                                                        s.sectionQuickMixes
                                                                    )
                                                                },
                                                                onOpenLikedCollection = {
                                                                    bridge.requestedLibraryTab = LibraryTabMode.LIKED
                                                                    navigateToTab(LibraryRoute)
                                                                },
                                                                onShuffleAll = { viewModel.playPlaylist(liveAllTracks, shuffled = true) },
                                                                onPlayOfflineCollection = viewModel::playOfflineCollection,
                                                                onLikeTrack = viewModel::toggleLike,
                                                                onDownloadTrack = viewModel::toggleOfflineDownload,
                                                                onOpenTrackActions = { bridge.activeTrackActionSheet = it },
                                                                onImportAudioClick = { audioPickerLauncher.launch(supportedAudioMimes) },
                                                                onOpenEqualizer = { bridge.showEqualizerSheet = true },
                                                                onOpenSettings = { openSettingsScreen() },
                                                                onOpenAccountMenu = {
                                                                    navController.navigate(ProfileRoute) {
                                                                        launchSingleTop = true
                                                                    }
                                                                },
                                                                onOpenVersionDialog = { bridge.showVersionDialog = true },
                                                                onAddToQueueNext = { track -> viewModel.addToQueue(track, true) },
                                                                collageTemplate = bridge.settingsState.collageTemplate,
                                                                autoSwitchCollage = bridge.settingsState.autoSwitchCollage,
                                                                smoothCornersEnabled = bridge.settingsState.smoothCornersEnabled,
                                                                animationsLevel = animLv,
                                                                showBetaBadge = bridge.settingsState.showBetaBadgeOnHome,
                                                                staggeredAnimations = bridge.settingsState.staggeredListAnimations,
                                                                customDisplayName = bridge.settingsState.userCustomName,
                                                                customAvatarUri = bridge.settingsState.userCustomAvatarUri,
                                                                visibleHomeSections = bridge.settingsState.visibleHomeSections,
                                                                onStartInfiniteRadio = viewModel::startInfiniteRadio,
                                                                onPlayMoodOrGenreRadio = viewModel::playMoodOrGenreRadio,
                                                                onRefreshFeed = { viewModel.rescanWatchedFolders(showMessageIfZero = false) },
                                                                onOpenSpotifyHub = { bridge.showSpotifyHubSheet = true }
                                                            )
                                                        }
                                                    }

                                                    composable<SearchRoute> {
                                                        val liveSearchQuery by viewModel.searchQuery.collectAsStateWithLifecycle()
                                                        val liveSearchFilter by viewModel.searchFilter.collectAsStateWithLifecycle()
                                                        val liveSearchResults by viewModel.searchResults.collectAsStateWithLifecycle()
                                                        val liveRecentSearches by viewModel.recentSearches.collectAsStateWithLifecycle()
                                                        val liveSearchingSpotify by viewModel.isSearchingSpotify.collectAsStateWithLifecycle()
                                                        TabPerspectiveTurnContainer(
                                                            tabIndex = 1,
                                                            activeTabIndex = bridge.activeTabIndex,
                                                            tabDirection = bridge.tabDirection,
                                                            transitionStyle = bridge.settingsState.navTransitionStyle,
                                                            animationsLevel = animLv,
                                                            motionBlurEnabled = bridge.settingsState.motionBlurEnabled
                                                        ) {
                                                            SearchScreen(
                                                                query = liveSearchQuery,
                                                                selectedFilter = liveSearchFilter,
                                                                results = liveSearchResults,
                                                                recentSearches = liveRecentSearches,
                                                                genres = viewModel.genres,
                                                                isSearchingSpotify = liveSearchingSpotify,
                                                                authState = bridge.authState,
                                                                playbackState = bridge.listPlaybackState,
                                                                blurEnabled = bridge.settingsState.blurEnabled,
                                                                animationsLevel = animLv,
                                                                isAmbientActive = bridge.activeTabIndex == 1 &&
                                                                    !bridge.isPlayerExpanded &&
                                                                    !bridge.showOnboarding &&
                                                                    !bridge.showWrappedSheet &&
                                                                    !bridge.showVersionDialog,
                                                                onQueryChange = viewModel::setSearchQuery,
                                                                onSelectFilter = viewModel::setSearchFilter,
                                                                onPlayTrack = viewModel::playTrack,
                                                                onLikeTrack = viewModel::toggleLike,
                                                                onDownloadTrack = viewModel::toggleOfflineDownload,
                                                                onOpenTrackActions = { bridge.activeTrackActionSheet = it },
                                                                onAddToQueueNext = { track -> viewModel.addToQueue(track, true) },
                                                                onSearchSubmit = viewModel::submitSearchQuery
                                                            )
                                                        }
                                                    }

                                                    composable<LibraryRoute> {
                                                        TabPerspectiveTurnContainer(
                                                            tabIndex = 2,
                                                            activeTabIndex = bridge.activeTabIndex,
                                                            tabDirection = bridge.tabDirection,
                                                            transitionStyle = bridge.settingsState.navTransitionStyle,
                                                            animationsLevel = animLv,
                                                            motionBlurEnabled = bridge.settingsState.motionBlurEnabled
                                                        ) {
                                                            LibraryScreen(
                                                                playlists = bridge.playlists,
                                                                allTracks = bridge.sortedAllTracks,
                                                                likedTracks = bridge.sortedLikedTracks,
                                                                downloadedTracks = bridge.sortedDownloadedTracks,
                                                                albums = bridge.albumGroups,
                                                                artists = bridge.artistGroups,
                                                                folders = bridge.folderGroups,
                                                                sortMode = bridge.settingsState.librarySortMode,
                                                                authState = bridge.authState,
                                                                isSyncingSpotify = bridge.isSyncingSpotify,
                                                                playbackState = bridge.listPlaybackState,
                                                                requestedTab = bridge.requestedLibraryTab,
                                                                onConsumedRequestedTab = { bridge.requestedLibraryTab = null },
                                                                onSelectSortMode = viewModel::setLibrarySortMode,
                                                                onImportAudioClick = { audioPickerLauncher.launch(supportedAudioMimes) },
                                                                onImportFolderClick = { folderPickerLauncher.launch(null) },
                                                                onCreatePlaylist = viewModel::createPlaylist,
                                                                onDeletePlaylist = viewModel::deletePlaylist,
                                                                onOpenPlaylist = { openPlaylistFullScreen(it.id) },
                                                                onOpenAlbum = { album ->
                                                                    openCollectionFullScreen("album", album.title, album.title, album.artist)
                                                                },
                                                                onOpenArtist = { artist ->
                                                                    viewModel.loadArtistWikipediaInfo(artist.name)
                                                                    navController.navigate(ArtistProfileRoute(artist.name)) {
                                                                        launchSingleTop = true
                                                                    }
                                                                },
                                                                onOpenFolder = { folder ->
                                                                    openCollectionFullScreen("folder", folder.name, folder.name, s.tabFolders)
                                                                },
                                                                onOpenAccountMenu = {
                                                                    navController.navigate(ProfileRoute) {
                                                                        launchSingleTop = true
                                                                    }
                                                                },
                                                                onOpenSettings = { openSettingsScreen() },
                                                                onSyncSpotify = viewModel::syncSpotifyLibrary,
                                                                onPlayTrack = viewModel::playTrack,
                                                                onLikeTrack = viewModel::toggleLike,
                                                                onDownloadTrack = viewModel::toggleOfflineDownload,
                                                                onOpenTrackActions = { bridge.activeTrackActionSheet = it },
                                                                onBatchLike = { ids -> viewModel.likeTracksBatch(ids, liked = true) },
                                                                onBatchAddToQueue = viewModel::addTracksToQueueBatch,
                                                                onBatchAddToPlaylist = { selected -> bridge.tracksForPlaylistAdd = selected },
                                                                onBatchEditTags = { selected -> bridge.tracksForBatchEditor = selected },
                                                                onBatchDeleteTracks = viewModel::deleteTracksBatch,
                                                                onAddToQueueNext = { track -> viewModel.addToQueue(track, true) },
                                                                libraryGridFolders = bridge.settingsState.libraryGridFolders,
                                                                backGestureNavigatesFolders = bridge.settingsState.backGestureNavigatesFolders,
                                                                smoothCornersEnabled = bridge.settingsState.smoothCornersEnabled,
                                                                showScrollbar = bridge.settingsState.showScrollbar,
                                                                motionBlurEnabled = bridge.settingsState.motionBlurEnabled,
                                                                animationsLevel = animLv,
                                                                onOpenSpotifyHub = { bridge.showSpotifyHubSheet = true }
                                                            )
                                                        }
                                                    }

                                                    composable<PlaylistDetailRoute> { backStack ->
                                                        val route = backStack.toRoute<PlaylistDetailRoute>()
                                                        val playlistFlow = remember(route.playlistId) {
                                                            viewModel.observePlaylistById(route.playlistId)
                                                        }
                                                        val tracksFlow = remember(route.playlistId) {
                                                            viewModel.observePlaylistTracks(route.playlistId)
                                                        }
                                                        val playlist by playlistFlow.collectAsStateWithLifecycle(
                                                            initialValue = bridge.playlists.find { it.id == route.playlistId }
                                                        )
                                                        val playlistTracks by tracksFlow.collectAsStateWithLifecycle(initialValue = emptyList())

                                                        PlaylistDetailScreen(
                                                            playlist = playlist,
                                                            playlistTracks = playlistTracks,
                                                            allCatalogTracks = bridge.allTracks,
                                                            playbackState = bridge.listPlaybackState,
                                                            blurEnabled = bridge.settingsState.blurEnabled,
                                                            blurRadiusDp = bridge.settingsState.blurRadiusDp,
                                                            adaptivePaletteEnabled = bridge.settingsState.adaptivePaletteEnabled,
                                                            onBack = ::safePopBackStack,
                                                            onPlayAll = { list, shuffled ->
                                                                viewModel.playPlaylist(list, shuffled)
                                                                bridge.isPlayerExpanded = true
                                                            },
                                                            onDownloadAll = viewModel::downloadPlaylistOffline,
                                                            onUpdatePlaylistDetails = viewModel::updatePlaylistDetails,
                                                            onDeletePlaylist = viewModel::deletePlaylist,
                                                            onAddTracksToPlaylist = viewModel::addTracksToPlaylist,
                                                            onReorderTracks = viewModel::reorderPlaylistTracks,
                                                            onRemoveTrackFromPlaylist = viewModel::removeTrackFromPlaylist,
                                                            onPlayTrack = viewModel::playTrack,
                                                            onLikeTrack = viewModel::toggleLike,
                                                            onDownloadTrack = viewModel::toggleOfflineDownload,
                                                            onOpenTrackActions = { bridge.activeTrackActionSheet = it },
                                                            onBatchLike = { ids -> viewModel.likeTracksBatch(ids, liked = true) },
                                                            onBatchAddToQueue = viewModel::addTracksToQueueBatch,
                                                            onBatchEditTags = { selected -> bridge.tracksForBatchEditor = selected },
                                                            onAddToQueueNext = { track -> viewModel.addToQueue(track, true) },
                                                            coverZoomOnPause = bridge.settingsState.playlistCoverZoomOnPause
                                                        )
                                                    }

                                                    composable<CollectionRoute> { backStack ->
                                                        val route = backStack.toRoute<CollectionRoute>()
                                                        val collectionTracks = remember(
                                                            route,
                                                            bridge.albumGroups,
                                                            bridge.artistGroups,
                                                            bridge.folderGroups,
                                                            bridge.allTracks
                                                        ) {
                                                            when (route.kind) {
                                                                "album" -> bridge.albumGroups.find { it.title == route.key }?.tracks.orEmpty()
                                                                "artist" -> bridge.artistGroups.find { it.name == route.key }?.tracks.orEmpty()
                                                                "folder" -> bridge.folderGroups.find { it.name == route.key }?.tracks.orEmpty()
                                                                "smart_mix" -> {
                                                                    val mixType = runCatching { SmartMixType.valueOf(route.key) }.getOrNull()
                                                                    if (mixType != null) viewModel.getSmartMixTracks(mixType) else emptyList()
                                                                }
                                                                else -> emptyList()
                                                            }
                                                        }
                                                        CollectionTracksScreen(
                                                            title = route.title,
                                                            subtitle = route.subtitle,
                                                            tracks = collectionTracks,
                                                            playbackState = bridge.listPlaybackState,
                                                            onBack = ::safePopBackStack,
                                                            onPlayAll = { list, shuffled ->
                                                                viewModel.playPlaylist(list, shuffled)
                                                                bridge.isPlayerExpanded = true
                                                            },
                                                            onPlayTrack = viewModel::playTrack,
                                                            onLikeTrack = viewModel::toggleLike,
                                                            onDownloadTrack = viewModel::toggleOfflineDownload,
                                                            onOpenTrackActions = { bridge.activeTrackActionSheet = it },
                                                            onAddToQueueNext = { track -> viewModel.addToQueue(track, true) }
                                                        )
                                                    }

                                                    composable<ArtistProfileRoute> { backStack ->
                                                        val route = backStack.toRoute<ArtistProfileRoute>()
                                                        val wikiInfo by viewModel.artistWikiInfo.collectAsStateWithLifecycle()
                                                        val loadingWiki by viewModel.isLoadingArtistWiki.collectAsStateWithLifecycle()
                                                        ArtistProfileScreen(
                                                            artistName = route.artistName,
                                                            allCatalogTracks = bridge.allTracks,
                                                            playbackState = bridge.listPlaybackState,
                                                            wikiInfo = wikiInfo,
                                                            isLoadingWiki = loadingWiki,
                                                            blurEnabled = bridge.settingsState.blurEnabled,
                                                            blurRadiusDp = bridge.settingsState.blurRadiusDp,
                                                            adaptivePaletteEnabled = bridge.settingsState.adaptivePaletteEnabled,
                                                            onBack = ::safePopBackStack,
                                                            onRefreshWiki = { viewModel.loadArtistWikipediaInfo(route.artistName) },
                                                            onPlayAll = { list, shuffled ->
                                                                viewModel.playPlaylist(list, shuffled)
                                                                bridge.isPlayerExpanded = true
                                                            },
                                                            onPlayTrack = viewModel::playTrack,
                                                            onLikeTrack = viewModel::toggleLike,
                                                            onDownloadTrack = viewModel::toggleOfflineDownload,
                                                            onOpenTrackActions = { bridge.activeTrackActionSheet = it },
                                                            onAddToQueueNext = { track -> viewModel.addToQueue(track, true) },
                                                            coverZoomOnPause = bridge.settingsState.playlistCoverZoomOnPause
                                                        )
                                                    }

                                                    composable<SettingsRoute> {
                                                        val caps by viewModel.audioCapabilities.collectAsStateWithLifecycle()
                                                        LaunchedEffect(Unit) {
                                                            delay(220L)
                                                            viewModel.refreshOfflineStorageSize()
                                                            if (viewModel.audioCapabilities.value.outputDevices.isEmpty()) {
                                                                viewModel.refreshAudioCapabilities()
                                                            }
                                                        }
                                                        SettingsScreen(
                                                            settings = bridge.settingsState,
                                                            authState = bridge.authState,
                                                            isSyncing = bridge.isSyncingSpotify,
                                                            isScanningFolders = bridge.isScanningFolders,
                                                            offlineStorageBytes = bridge.offlineStorageBytes,
                                                            storageBreakdown = bridge.storageBreakdown,
                                                            audioCapabilities = caps,
                                                            actions = settingsActions,
                                                            onBack = ::safePopBackStack
                                                        )
                                                    }

                                                    composable<ProfileRoute> {
                                                        val wrapped by viewModel.wrappedSummary.collectAsStateWithLifecycle()
                                                        AccountProfileScreen(
                                                            authState = bridge.authState,
                                                            isSyncing = bridge.isSyncingSpotify,
                                                            offlineOnlyMode = bridge.settingsState.offlineOnlyMode,
                                                            totalTracksCount = bridge.allTracks.size,
                                                            likedCount = bridge.likedTracks.size,
                                                            offlineCount = bridge.downloadedTracks.size,
                                                            totalListeningMs = bridge.settingsState.totalListeningMs,
                                                            totalPlays = bridge.totalPlays,
                                                            topFormat = bridge.topFormat,
                                                            onBack = ::safePopBackStack,
                                                            onOpenSettings = { openSettingsScreen() },
                                                            onOpenEqualizer = { bridge.showEqualizerSheet = true },
                                                            wrappedYear = wrapped.year,
                                                            isDecemberSeason = wrapped.isDecemberSeason,
                                                            customSpotifyClientId = bridge.settingsState.customSpotifyClientId,
                                                            customDisplayName = bridge.settingsState.userCustomName,
                                                            customAvatarUri = bridge.settingsState.userCustomAvatarUri,
                                                            onOpenWrapped = { bridge.showWrappedSheet = true },
                                                            onSaveClientIdAndConnect = viewModel::saveClientIdAndConnectSpotify,
                                                            onSaveProfileName = viewModel::setCustomProfileName,
                                                            onPickProfileAvatar = {
                                                                avatarPickerLauncher.launch(
                                                                    PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
                                                                )
                                                            },
                                                            onClearProfileAvatar = viewModel::clearCustomAvatar,
                                                            onToggleOfflineOnly = viewModel::setOfflineOnlyMode,
                                                            onConnectSpotify = viewModel::startSpotifyLogin,
                                                            onSyncSpotify = viewModel::syncSpotifyLibrary,
                                                            onDisconnectSpotify = viewModel::disconnectSpotify,
                                                            onImportFiles = { audioPickerLauncher.launch(supportedAudioMimes) },
                                                            onImportFolder = { folderPickerLauncher.launch(null) },
                                                            hideBundledDemoTracks = bridge.settingsState.hideBundledDemoTracks,
                                                            onToggleHideDemoTracks = viewModel::setHideBundledDemoTracks,
                                                            animationsLevel = animLv,
                                                            staggeredAnimations = bridge.settingsState.staggeredListAnimations
                                                        )
                                                    }
                                                }
                                            }
                                        }

                                        AnimatedVisibility(
                                            visible = bridge.showDockedSplitPlayer,
                                            enter = slideInHorizontally(tween(240)) { it / 2 } + fadeIn(tween(220)),
                                            exit = slideOutHorizontally(tween(190)) { it / 2 } + fadeOut(tween(160))
                                        ) {
                                            val splitWidthDp = if (LocalConfiguration.current.screenWidthDp >= 1080) 416.dp else 368.dp
                                            SplitScreenPlayerPane(
                                                playbackState = bridge.playbackState,
                                                settings = bridge.settingsState,
                                                bluetoothInfo = bridge.bluetoothInfo,
                                                actions = playerActions,
                                                audioMeterFlow = viewModel.audioMeter,
                                                progressFlow = viewModel.playbackProgress,
                                                onExpandFullscreen = { openLyrics ->
                                                    bridge.playerOpenWithLyrics = openLyrics
                                                    bridge.isPlayerExpanded = true
                                                },
                                                onHideSplitPane = { bridge.isSplitPlayerVisible = false },
                                                modifier = Modifier
                                                    .width(splitWidthDp)
                                                    .fillMaxHeight()
                                                    .statusBarsPadding()
                                                    .navigationBarsPadding()
                                                    .padding(top = 10.dp, end = 14.dp, bottom = 12.dp)
                                            )
                                        }
                                    }
                                }
                            }

                            host.bottomOverlayComposeView.setParentCompositionContext(parentContext)
                            host.bottomOverlayComposeView.setContent {
                                CompositionLocalProvider(
                                    LocalAppStrings provides bridge.appStrings,
                                    LocalHapticsEnabled provides bridge.settingsState.hapticsEnabled,
                                    LocalBottomOverlayPadding provides bridge.bottomOverlayPadding
                                ) {
                                    val cornerDp = bridge.settingsState.navBarCornerRadiusDp.coerceIn(12f, 34f).dp
                                    if (bridge.useSideRail) {
                                        Box(
                                            contentAlignment = Alignment.BottomEnd,
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .navigationBarsPadding()
                                                .padding(
                                                    end = if (bridge.isTvMode) 28.dp else 18.dp,
                                                    bottom = if (bridge.isTvMode) 18.dp else 12.dp
                                                )
                                        ) {
                                            AnimatedVisibility(
                                                visible = bridge.hasMiniPlayerTrack,
                                                enter = slideInVertically(
                                                    initialOffsetY = { it },
                                                    animationSpec = spring(dampingRatio = 0.78f, stiffness = Spring.StiffnessMediumLow)
                                                ) + fadeIn(tween(200)),
                                                exit = slideOutVertically(
                                                    targetOffsetY = { it },
                                                    animationSpec = tween(160)
                                                ) + fadeOut(tween(150)),
                                                modifier = Modifier.graphicsLayer {
                                                    val mpVis = 1f - ((bridge.fullPlayerProgress - 0.02f) / 0.14f).coerceIn(0f, 1f)
                                                    alpha = mpVis
                                                }
                                            ) {
                                                ExpressiveMiniPlayer(
                                                    playbackState = bridge.playbackState,
                                                    horizontalPadding = 0.dp,
                                                    progressFlow = viewModel.playbackProgress,
                                                    gesturesEnabled = bridge.settingsState.miniPlayerGesturesEnabled,
                                                    animationsLevel = bridge.settingsState.animationsLevel,
                                                    luminousGlow = bridge.settingsState.miniPlayerLuminousGlow,
                                                    hasLiveBackdropBlur = bridge.hasLiveBackdropBlur,
                                                    glassOpacity = bridge.settingsState.glassOpacity,
                                                    adaptivePaletteEnabled = bridge.settingsState.adaptivePaletteEnabled,
                                                    showProgressBar = bridge.settingsState.showMiniPlayerProgress,
                                                    showWaveBadge = bridge.settingsState.showMiniPlayerWaveBadge,
                                                    doubleTapLikeEnabled = bridge.settingsState.miniPlayerDoubleTapLike,
                                                    onToggleLike = viewModel::toggleLike,
                                                    onPillBoundsInWindow = { l, t, r, b ->
                                                        if (bridge.fullPlayerProgress < 0.05f) {
                                                            if (abs(bridge.miniLeft - l) > 0.5f) bridge.miniLeft = l
                                                            if (abs(bridge.miniTop - t) > 0.5f) bridge.miniTop = t
                                                            if (abs(bridge.miniRight - r) > 0.5f) bridge.miniRight = r
                                                            if (abs(bridge.miniBottom - b) > 0.5f) bridge.miniBottom = b
                                                            if ((r - l) > 1f && (b - t) > 1f) {
                                                                if (abs(bridge.lastMiniLeft - l) > 0.5f) bridge.lastMiniLeft = l
                                                                if (abs(bridge.lastMiniTop - t) > 0.5f) bridge.lastMiniTop = t
                                                                if (abs(bridge.lastMiniRight - r) > 0.5f) bridge.lastMiniRight = r
                                                                if (abs(bridge.lastMiniBottom - b) > 0.5f) bridge.lastMiniBottom = b
                                                            }
                                                        }
                                                    },
                                                    onExpand = {
                                                        if (!bridge.isPlayerExpanded && bridge.fullPlayerProgress < 0.15f) {
                                                            if (bridge.supportsSplitPlayer) {
                                                                bridge.isSplitPlayerVisible = true
                                                            } else {
                                                                bridge.playerOpenWithLyrics = false
                                                                bridge.isPlayerExpanded = true
                                                            }
                                                        }
                                                    },
                                                    onDismissMiniPlayer = viewModel::dismissMiniPlayer,
                                                    onTogglePlayPause = viewModel::togglePlayPause,
                                                    onSkipNext = viewModel::skipNext,
                                                    onSkipPrevious = viewModel::skipPrevious,
                                                    modifier = Modifier.widthIn(min = 340.dp, max = 460.dp)
                                                )
                                            }
                                        }
                                    } else if (bridge.isLandscapeTablet) {
                                        BoxWithConstraints(
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .navigationBarsPadding()
                                                .padding(horizontal = 16.dp, vertical = 12.dp)
                                        ) {
                                            val navMaxWidth = if (bridge.hasMiniPlayerTrack) {
                                                (maxWidth * 0.44f).coerceIn(220.dp, 360.dp)
                                            } else {
                                                maxWidth
                                            }
                                            val miniMaxWidth = if (bridge.showBottomNavSlot) {
                                                (maxWidth - navMaxWidth - 14.dp).coerceIn(320.dp, 460.dp)
                                            } else {
                                                minOf(maxWidth, 460.dp)
                                            }
                                            Row(
                                                verticalAlignment = Alignment.Bottom,
                                                horizontalArrangement = Arrangement.SpaceBetween,
                                                modifier = Modifier.fillMaxWidth()
                                            ) {
                                                Box(
                                                    modifier = Modifier
                                                        .widthIn(max = navMaxWidth)
                                                        .graphicsLayer {
                                                            val navVis = 1f - (bridge.fullPlayerProgress / 0.34f).coerceIn(0f, 1f)
                                                            alpha = navVis
                                                            translationY = (1f - navVis) * 20.dp.toPx()
                                                        }
                                                ) {
                                                    androidx.compose.animation.AnimatedVisibility(
                                                        visible = bridge.showBottomNavSlot,
                                                        enter = slideInVertically(tween(220)) { it } + fadeIn(tween(200)),
                                                        exit = slideOutVertically(tween(180)) { it } + fadeOut(tween(150))
                                                    ) {
                                                        FloatingPixelNavPill(
                                                            items = bridge.navItems,
                                                            currentRoute = bridge.currentRoute,
                                                            compact = bridge.settingsState.navBarCompact,
                                                            cornerRadius = cornerDp,
                                                            animationsLevel = bridge.settingsState.animationsLevel,
                                                            tapTickFor = bridge::tapTickFor,
                                                            onNavigate = ::navigateToTab,
                                                            hasLiveBackdropBlur = bridge.hasLiveBackdropBlur,
                                                            glassOpacity = bridge.settingsState.glassOpacity,
                                                            onPillBoundsInWindow = { l, t, r, b ->
                                                                if (abs(bridge.navLeft - l) > 0.5f) bridge.navLeft = l
                                                                if (abs(bridge.navTop - t) > 0.5f) bridge.navTop = t
                                                                if (abs(bridge.navRight - r) > 0.5f) bridge.navRight = r
                                                                if (abs(bridge.navBottom - b) > 0.5f) bridge.navBottom = b
                                                            }
                                                        )
                                                    }
                                                }

                                                AnimatedVisibility(
                                                    visible = bridge.hasMiniPlayerTrack,
                                                    enter = slideInVertically(
                                                        initialOffsetY = { it },
                                                        animationSpec = spring(dampingRatio = 0.78f, stiffness = Spring.StiffnessMediumLow)
                                                    ) + fadeIn(tween(200)),
                                                    exit = slideOutVertically(
                                                        targetOffsetY = { it },
                                                        animationSpec = tween(160)
                                                    ) + fadeOut(tween(150)),
                                                    modifier = Modifier.graphicsLayer {
                                                        val mpVis = 1f - ((bridge.fullPlayerProgress - 0.02f) / 0.14f).coerceIn(0f, 1f)
                                                        alpha = mpVis
                                                    }
                                                ) {
                                                    ExpressiveMiniPlayer(
                                                        playbackState = bridge.playbackState,
                                                        horizontalPadding = 0.dp,
                                                        progressFlow = viewModel.playbackProgress,
                                                        gesturesEnabled = bridge.settingsState.miniPlayerGesturesEnabled,
                                                        animationsLevel = bridge.settingsState.animationsLevel,
                                                        luminousGlow = bridge.settingsState.miniPlayerLuminousGlow,
                                                        hasLiveBackdropBlur = bridge.hasLiveBackdropBlur,
                                                        glassOpacity = bridge.settingsState.glassOpacity,
                                                        adaptivePaletteEnabled = bridge.settingsState.adaptivePaletteEnabled,
                                                        showProgressBar = bridge.settingsState.showMiniPlayerProgress,
                                                        showWaveBadge = bridge.settingsState.showMiniPlayerWaveBadge,
                                                        doubleTapLikeEnabled = bridge.settingsState.miniPlayerDoubleTapLike,
                                                        onToggleLike = viewModel::toggleLike,
                                                        onPillBoundsInWindow = { l, t, r, b ->
                                                            if (bridge.fullPlayerProgress < 0.05f) {
                                                                if (abs(bridge.miniLeft - l) > 0.5f) bridge.miniLeft = l
                                                                if (abs(bridge.miniTop - t) > 0.5f) bridge.miniTop = t
                                                                if (abs(bridge.miniRight - r) > 0.5f) bridge.miniRight = r
                                                                if (abs(bridge.miniBottom - b) > 0.5f) bridge.miniBottom = b
                                                                if ((r - l) > 1f && (b - t) > 1f) {
                                                                    if (abs(bridge.lastMiniLeft - l) > 0.5f) bridge.lastMiniLeft = l
                                                                    if (abs(bridge.lastMiniTop - t) > 0.5f) bridge.lastMiniTop = t
                                                                    if (abs(bridge.lastMiniRight - r) > 0.5f) bridge.lastMiniRight = r
                                                                    if (abs(bridge.lastMiniBottom - b) > 0.5f) bridge.lastMiniBottom = b
                                                                }
                                                            }
                                                        },
                                                        onExpand = {
                                                            if (!bridge.isPlayerExpanded && bridge.fullPlayerProgress < 0.15f) {
                                                                if (bridge.supportsSplitPlayer) {
                                                                    bridge.isSplitPlayerVisible = true
                                                                } else {
                                                                    bridge.playerOpenWithLyrics = false
                                                                    bridge.isPlayerExpanded = true
                                                                }
                                                            }
                                                        },
                                                        onDismissMiniPlayer = viewModel::dismissMiniPlayer,
                                                        onTogglePlayPause = viewModel::togglePlayPause,
                                                        onSkipNext = viewModel::skipNext,
                                                        onSkipPrevious = viewModel::skipPrevious,
                                                        modifier = Modifier.widthIn(min = 320.dp, max = miniMaxWidth)
                                                    )
                                                }
                                            }
                                        }
                                    } else {
                                        val isMinimalAnim = bridge.settingsState.animationsLevel == "minimal"
                                        val barAnimDur = if (isMinimalAnim) 95 else 270
                                        val sysBottomPad = WindowInsets.navigationBars.asPaddingValues().calculateBottomPadding()
                                        val miniBottomGap by animateDpAsState(
                                            targetValue = if (bridge.showBottomNavSlot) 6.dp else sysBottomPad + 10.dp,
                                            animationSpec = tween(barAnimDur, easing = VolnaMotion.FastDecelEase),
                                            label = "portraitMiniBottomGap"
                                        )

                                        Column(
                                            horizontalAlignment = Alignment.CenterHorizontally,
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .background(
                                                    Brush.verticalGradient(
                                                        0.0f to Color.Transparent,
                                                        0.36f to MaterialTheme.colorScheme.background.copy(alpha = 0.84f),
                                                        0.62f to MaterialTheme.colorScheme.background.copy(alpha = 0.96f),
                                                        1.0f to MaterialTheme.colorScheme.background
                                                    )
                                                )
                                        ) {
                                            AnimatedVisibility(
                                                visible = bridge.hasMiniPlayerTrack,
                                                enter = slideInVertically(
                                                    initialOffsetY = { it },
                                                    animationSpec = if (isMinimalAnim) {
                                                        tween(85)
                                                    } else {
                                                        spring(dampingRatio = 0.80f, stiffness = 460f)
                                                    }
                                                ) + expandVertically(
                                                    expandFrom = Alignment.Bottom,
                                                    animationSpec = tween(barAnimDur + 40, easing = VolnaMotion.FastDecelEase)
                                                ) + fadeIn(tween(barAnimDur + 30)),
                                                exit = slideOutVertically(
                                                    targetOffsetY = { it },
                                                    animationSpec = tween(barAnimDur, easing = VolnaMotion.FastDecelEase)
                                                ) + shrinkVertically(
                                                    shrinkTowards = Alignment.Bottom,
                                                    animationSpec = tween(barAnimDur, easing = VolnaMotion.FastDecelEase)
                                                ) + fadeOut(tween((barAnimDur * 0.85f).toInt())),
                                                modifier = Modifier.graphicsLayer {
                                                    val mpVis = 1f - ((bridge.fullPlayerProgress - 0.02f) / 0.14f).coerceIn(0f, 1f)
                                                    alpha = mpVis
                                                }
                                            ) {
                                                ExpressiveMiniPlayer(
                                                    playbackState = bridge.playbackState,
                                                    progressFlow = viewModel.playbackProgress,
                                                    gesturesEnabled = bridge.settingsState.miniPlayerGesturesEnabled,
                                                    animationsLevel = bridge.settingsState.animationsLevel,
                                                    luminousGlow = bridge.settingsState.miniPlayerLuminousGlow,
                                                    hasLiveBackdropBlur = bridge.hasLiveBackdropBlur,
                                                    glassOpacity = bridge.settingsState.glassOpacity,
                                                    adaptivePaletteEnabled = bridge.settingsState.adaptivePaletteEnabled,
                                                    showProgressBar = bridge.settingsState.showMiniPlayerProgress,
                                                    showWaveBadge = bridge.settingsState.showMiniPlayerWaveBadge,
                                                    doubleTapLikeEnabled = bridge.settingsState.miniPlayerDoubleTapLike,
                                                    onToggleLike = viewModel::toggleLike,
                                                    onPillBoundsInWindow = { l, t, r, b ->
                                                        if (bridge.fullPlayerProgress < 0.05f) {
                                                            if (abs(bridge.miniLeft - l) > 0.5f) bridge.miniLeft = l
                                                            if (abs(bridge.miniTop - t) > 0.5f) bridge.miniTop = t
                                                            if (abs(bridge.miniRight - r) > 0.5f) bridge.miniRight = r
                                                            if (abs(bridge.miniBottom - b) > 0.5f) bridge.miniBottom = b
                                                            if ((r - l) > 1f && (b - t) > 1f) {
                                                                if (abs(bridge.lastMiniLeft - l) > 0.5f) bridge.lastMiniLeft = l
                                                                if (abs(bridge.lastMiniTop - t) > 0.5f) bridge.lastMiniTop = t
                                                                if (abs(bridge.lastMiniRight - r) > 0.5f) bridge.lastMiniRight = r
                                                                if (abs(bridge.lastMiniBottom - b) > 0.5f) bridge.lastMiniBottom = b
                                                            }
                                                        }
                                                    },
                                                    onExpand = {
                                                        if (!bridge.isPlayerExpanded && bridge.fullPlayerProgress < 0.15f) {
                                                            bridge.playerOpenWithLyrics = false
                                                            bridge.isPlayerExpanded = true
                                                        }
                                                    },
                                                    onDismissMiniPlayer = viewModel::dismissMiniPlayer,
                                                    onTogglePlayPause = viewModel::togglePlayPause,
                                                    onSkipNext = viewModel::skipNext,
                                                    onSkipPrevious = viewModel::skipPrevious,
                                                    modifier = Modifier.padding(bottom = miniBottomGap)
                                                )
                                            }

                                            AnimatedVisibility(
                                                visible = bridge.showBottomNavSlot,
                                                enter = slideInVertically(
                                                    initialOffsetY = { it + 48 },
                                                    animationSpec = tween(barAnimDur + 30, easing = VolnaMotion.FastDecelEase)
                                                ) + expandVertically(
                                                    expandFrom = Alignment.Bottom,
                                                    animationSpec = tween(barAnimDur + 30, easing = VolnaMotion.FastDecelEase)
                                                ) + fadeIn(tween(barAnimDur)),
                                                exit = slideOutVertically(
                                                    targetOffsetY = { it + 56 },
                                                    animationSpec = tween(barAnimDur, easing = VolnaMotion.EmphasizedAccelEase)
                                                ) + shrinkVertically(
                                                    shrinkTowards = Alignment.Bottom,
                                                    animationSpec = tween(barAnimDur, easing = VolnaMotion.EmphasizedAccelEase)
                                                ) + fadeOut(tween((barAnimDur * 0.78f).toInt()))
                                            ) {
                                                Box(
                                                    modifier = Modifier
                                                        .fillMaxWidth()
                                                        .graphicsLayer {
                                                            val navVis = 1f - (bridge.fullPlayerProgress / 0.32f).coerceIn(0f, 1f)
                                                            alpha = navVis
                                                            translationY = (1f - navVis) * 24.dp.toPx()
                                                        },
                                                    contentAlignment = Alignment.BottomCenter
                                                ) {
                                                    if (bridge.settingsState.navBarStyle == "pill") {
                                                        FloatingPixelNavPill(
                                                            items = bridge.navItems,
                                                            currentRoute = bridge.currentRoute,
                                                            compact = bridge.settingsState.navBarCompact,
                                                            cornerRadius = cornerDp,
                                                            animationsLevel = bridge.settingsState.animationsLevel,
                                                            tapTickFor = bridge::tapTickFor,
                                                            onNavigate = ::navigateToTab,
                                                            hasLiveBackdropBlur = bridge.hasLiveBackdropBlur,
                                                            glassOpacity = bridge.settingsState.glassOpacity,
                                                            onPillBoundsInWindow = { l, t, r, b ->
                                                                if (abs(bridge.navLeft - l) > 0.5f) bridge.navLeft = l
                                                                if (abs(bridge.navTop - t) > 0.5f) bridge.navTop = t
                                                                if (abs(bridge.navRight - r) > 0.5f) bridge.navRight = r
                                                                if (abs(bridge.navBottom - b) > 0.5f) bridge.navBottom = b
                                                            },
                                                            modifier = Modifier
                                                                .navigationBarsPadding()
                                                                .padding(start = 16.dp, end = 16.dp, top = 2.dp, bottom = 6.dp)
                                                        )
                                                    } else {
                                                        DisposableEffect(Unit) {
                                                            onDispose {
                                                                bridge.navLeft = 0f
                                                                bridge.navTop = 0f
                                                                bridge.navRight = 0f
                                                                bridge.navBottom = 0f
                                                            }
                                                        }
                                                        Surface(
                                                            color = MaterialTheme.colorScheme.surfaceContainerLow,
                                                            contentColor = MaterialTheme.colorScheme.onSurface,
                                                            tonalElevation = 0.dp,
                                                            shadowElevation = 0.dp,
                                                            modifier = Modifier.fillMaxWidth()
                                                        ) {
                                                            Column(modifier = Modifier.fillMaxWidth()) {
                                                                Box(
                                                                    modifier = Modifier
                                                                        .fillMaxWidth()
                                                                        .height(0.6.dp)
                                                                        .background(MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.28f))
                                                                )
                                                                NavigationBar(
                                                                    containerColor = Color.Transparent,
                                                                    tonalElevation = 0.dp,
                                                                    windowInsets = NavigationBarDefaults.windowInsets,
                                                                    modifier = if (bridge.settingsState.navBarCompact) {
                                                                        Modifier.height(68.dp)
                                                                    } else {
                                                                        Modifier
                                                                    }
                                                                ) {
                                                                    bridge.navItems.forEach { item ->
                                                                        val selected = bridge.currentRoute == item.qualifiedName
                                                                        NavigationBarItem(
                                                                            selected = selected,
                                                                            onClick = { navigateToTab(item.routeObj) },
                                                                            icon = {
                                                                                AnimatedBottomNavIcon(
                                                                                    kind = item.kind,
                                                                                    selected = selected,
                                                                                    tapTick = bridge.tapTickFor(item.kind),
                                                                                    tint = LocalContentColor.current,
                                                                                    animationsLevel = bridge.settingsState.animationsLevel
                                                                                )
                                                                            },
                                                                            label = if (bridge.settingsState.navBarCompact || bridge.settingsState.hideNavTabs) null else {
                                                                                { Text(item.label) }
                                                                            },
                                                                            modifier = Modifier.testTag(item.testTag)
                                                                        )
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
                        }
                    },
                    modifier = Modifier.fillMaxSize()
                )
            }
        }

        val hasAnchoredMini = (bridge.lastMiniRight - bridge.lastMiniLeft) > 48f &&
            (bridge.lastMiniBottom - bridge.lastMiniTop) > 24f
        FullScreenPlayerOverlay(
            visible = bridge.isPlayerExpanded,
            playbackState = playbackState,
            settings = settingsState,
            bluetoothInfo = bluetoothInfo,
            actions = playerActions,
            audioMeterFlow = viewModel.audioMeter,
            progressFlow = viewModel.playbackProgress,
            initialShowLyrics = bridge.playerOpenWithLyrics,
            miniLeft = if (hasAnchoredMini) bridge.lastMiniLeft - bridge.rootWinLeft else 0f,
            miniTop = if (hasAnchoredMini) bridge.lastMiniTop - bridge.rootWinTop else 0f,
            miniRight = if (hasAnchoredMini) bridge.lastMiniRight - bridge.rootWinLeft else 0f,
            miniBottom = if (hasAnchoredMini) bridge.lastMiniBottom - bridge.rootWinTop else 0f,
            isSearchingOnlineLyrics = isSearchingLyrics,
            onExpandProgressChanged = { next ->
                if (abs(bridge.fullPlayerProgress - next) > 0.002f ||
                    (next == 0f && bridge.fullPlayerProgress != 0f) ||
                    (next == 1f && bridge.fullPlayerProgress != 1f)
                ) {
                    bridge.fullPlayerProgress = next
                }
            }
        )

        BackHandler(enabled = showPhoneCoverFlow) {
            coverFlowDismissedInLandscape = true
        }
        AnimatedVisibility(
            visible = showPhoneCoverFlow,
            enter = fadeIn(tween(240)) + scaleIn(initialScale = 0.96f),
            exit = fadeOut(tween(170))
        ) {
            LandscapeCoverFlowOverlay(
                tracks = coverFlowTracks,
                playbackState = playbackState,
                progressFlow = viewModel.playbackProgress,
                settings = settingsState,
                onSelectTrack = viewModel::playTrack,
                onTogglePlayPause = viewModel::togglePlayPause,
                onSkipNext = viewModel::skipNext,
                onSkipPrevious = viewModel::skipPrevious,
                onSeekTo = viewModel::seekTo,
                onToggleLike = viewModel::toggleLike,
                onOpenFullPlayer = {
                    coverFlowDismissedInLandscape = true
                    bridge.isPlayerExpanded = true
                },
                onDismissToList = {
                    coverFlowDismissedInLandscape = true
                }
            )
        }

        VolnaBottomToastHost(
            toast = activeToast,
            onDismiss = { activeToast = null },
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .padding(horizontal = 16.dp)
                .padding(
                    bottom = if (bridge.isPlayerExpanded || showPhoneCoverFlow) sysNavBottomInset + 16.dp
                    else bottomOverlayPadding + 8.dp
                )
        )

        BackHandler(enabled = shouldShowOnboarding) {
            viewModel.setHasCompletedOnboarding(true)
            bridge.onboardingDismissedLocal = true
            bridge.manualOnboardingRequested = false
        }
        val hasAudioPerm = ContextCompat.checkSelfPermission(
            context,
            audioReadPermission
        ) == PackageManager.PERMISSION_GRANTED
        AnimatedVisibility(
            visible = shouldShowOnboarding,
            enter = fadeIn(tween(240)) + scaleIn(initialScale = 0.96f),
            exit = fadeOut(tween(180)) + scaleOut(targetScale = 0.96f)
        ) {
            OnboardingScreen(
                localTrackCount = allTracks.count { it.sourceType == TrackSource.LOCAL_FILE },
                customSpotifyClientId = settingsState.customSpotifyClientId,
                authState = authState,
                onImportFolder = { folderPickerLauncher.launch(null) },
                onImportFiles = { audioPickerLauncher.launch(supportedAudioMimes) },
                onSaveCustomClientId = viewModel::setCustomSpotifyClientId,
                onConnectSpotify = viewModel::startSpotifyLogin,
                onComplete = {
                    viewModel.setHasCompletedOnboarding(true)
                    bridge.onboardingDismissedLocal = true
                    bridge.manualOnboardingRequested = false
                },
                hasAudioPermission = hasAudioPerm,
                onRequestAudioPermission = { audioPermLauncher.launch(audioReadPermission) },
                onScanDeviceAudio = { viewModel.scanDeviceAudioLibrary(showMessageIfZero = true) }
            )
        }
    }

    bridge.activeTrackActionSheet?.let { track ->
        val liveTrack = remember(track.id, allTracks, playbackState.currentTrack) {
            allTracks.find { it.id == track.id }
                ?: playbackState.currentTrack?.takeIf { it.id == track.id }
                ?: track
        }
        TrackActionSheet(
            track = liveTrack,
            onDismiss = { bridge.activeTrackActionSheet = null },
            onPlayNow = { selected ->
                val list = allTracks.ifEmpty { listOf(selected) }
                viewModel.playTrack(selected, list)
            },
            onToggleLike = viewModel::toggleLike,
            onAddToQueueEnd = { selected -> viewModel.addToQueue(selected, playNext = false) },
            onPlayNext = { selected -> viewModel.addToQueue(selected, playNext = true) },
            onAddToPlaylist = { selected -> bridge.tracksForPlaylistAdd = listOf(selected) },
            onDeleteTrack = viewModel::deleteTrack,
            onToggleOfflineDownload = viewModel::toggleOfflineDownload,
            onOpenEqualizer = { bridge.showEqualizerSheet = true },
            onOpenInfo = { selected -> bridge.trackForInfoDialog = selected },
            onEditTrack = { selected -> bridge.trackForEditor = selected },
            onStartMix = viewModel::startTrackMix,
            onOpenSleepTimer = { bridge.showSleepTimerSheet = true },
            onOpenArtist = { artistName ->
                viewModel.loadArtistWikipediaInfo(artistName)
                navController.navigate(ArtistProfileRoute(artistName)) {
                    launchSingleTop = true
                }
            }
        )
    }

    if (bridge.tracksForPlaylistAdd.isNotEmpty()) {
        AddToPlaylistSheet(
            tracksToAdd = bridge.tracksForPlaylistAdd,
            playlists = playlists,
            onDismiss = { bridge.tracksForPlaylistAdd = emptyList() },
            onSelectPlaylist = { pl ->
                viewModel.addTracksToPlaylist(pl.id, bridge.tracksForPlaylistAdd.map { it.id })
                bridge.tracksForPlaylistAdd = emptyList()
            }
        )
    }

    bridge.trackForInfoDialog?.let { track ->
        val trackWikiInfo by viewModel.trackWikiInfo.collectAsStateWithLifecycle()
        val isLoadingTrackWiki by viewModel.isLoadingTrackWiki.collectAsStateWithLifecycle()
        LaunchedEffect(track.id) {
            viewModel.loadTrackWikipediaInfo(track)
        }
        TrackInfoDialog(
            track = track,
            wikiInfo = trackWikiInfo,
            isLoadingWiki = isLoadingTrackWiki,
            onLoadWiki = { viewModel.loadTrackWikipediaInfo(track) },
            onOpenArtist = { artistName ->
                bridge.trackForInfoDialog = null
                viewModel.loadArtistWikipediaInfo(artistName)
                navController.navigate(ArtistProfileRoute(artistName)) {
                    launchSingleTop = true
                }
            },
            onDismiss = { bridge.trackForInfoDialog = null }
        )
    }

    bridge.trackForEditor?.let { track ->
        TrackEditorDialog(
            track = track,
            onCopyCoverUri = viewModel::copyCoverArtFromUri,
            onDismiss = { bridge.trackForEditor = null },
            onSave = { title, artist, album, genreTag, artworkUrl ->
                viewModel.updateTrackMetadata(
                    trackId = track.id,
                    title = title,
                    artist = artist,
                    album = album,
                    genreTag = genreTag,
                    artworkUrl = artworkUrl
                )
                bridge.trackForEditor = null
            }
        )
    }

    if (bridge.tracksForBatchEditor.isNotEmpty()) {
        BatchTrackEditorDialog(
            tracks = bridge.tracksForBatchEditor,
            onCopyCoverUri = viewModel::copyCoverArtFromUri,
            onDismiss = { bridge.tracksForBatchEditor = emptyList() },
            onSave = { artist, album, genreTag, artworkUrl ->
                viewModel.updateTracksBatchMetadata(
                    trackIds = bridge.tracksForBatchEditor.map { it.id },
                    artist = artist,
                    album = album,
                    genreTag = genreTag,
                    artworkUrl = artworkUrl
                )
                bridge.tracksForBatchEditor = emptyList()
            }
        )
    }

    if (bridge.showEqualizerSheet) {
        val eqState by viewModel.audioEffectsState.collectAsStateWithLifecycle()
        val savedDeviceProfiles by viewModel.savedDeviceProfiles.collectAsStateWithLifecycle()
        EqualizerBottomSheet(
            eqState = eqState,
            btDeviceName = bluetoothInfo.deviceName,
            savedDeviceProfiles = savedDeviceProfiles,
            onSaveProfileForDevice = viewModel::saveCurrentEqProfileForDevice,
            onApplyDeviceProfile = viewModel::applyEqProfileForDevice,
            onDeleteDeviceProfile = viewModel::deleteDeviceEqProfile,
            onDismiss = { bridge.showEqualizerSheet = false },
            onToggleEnabled = viewModel::toggleEqEnabled,
            onSelectPreset = viewModel::selectEqPreset,
            onBandChange = viewModel::setEqBandLevel,
            onToggleBassBoost = viewModel::setBassBoostEnabled,
            onBassBoostChange = viewModel::setBassBoost,
            onToggleLoudness = viewModel::setLoudnessEnabled,
            onLoudnessGainChange = viewModel::setLoudnessGain,
            onToggleVirtualizer = viewModel::setVirtualizerEnabled,
            onVirtualizerStrengthChange = viewModel::setVirtualizerStrength,
            onStereoBalanceChange = viewModel::setStereoBalance,
            onToggleMonoAudio = viewModel::setMonoAudioEnabled,
            onToggleNormalizeVolume = viewModel::setNormalizeVolumeEnabled,
            onToggleSkipSilence = viewModel::setSkipSilenceEnabled,
            onAudioPitchChange = viewModel::setAudioPitch,
            onResetDsp = viewModel::resetDspToFlat
        )
    }

    if (bridge.showBluetoothSheet) {
        val audioCaps by viewModel.audioCapabilities.collectAsStateWithLifecycle()
        val savedDeviceProfiles by viewModel.savedDeviceProfiles.collectAsStateWithLifecycle()
        com.example.ui.screens.BluetoothAudioDeviceSheet(
            btInfo = bluetoothInfo,
            audioCapabilities = audioCaps,
            savedDeviceProfiles = savedDeviceProfiles,
            autoPlayOnBluetooth = settingsState.autoPlayOnBluetooth,
            onToggleAutoPlay = viewModel::setAutoPlayOnBluetooth,
            onApplyDeviceProfile = viewModel::applyEqProfileForDevice,
            onSaveProfileForDevice = viewModel::saveCurrentEqProfileForDevice,
            onDeleteDeviceProfile = viewModel::deleteDeviceEqProfile,
            onRefreshBattery = {
                viewModel.refreshBluetoothState()
                viewModel.refreshAudioCapabilities()
            },
            onOpenEqualizer = { bridge.showEqualizerSheet = true },
            onOpenBluetoothSettings = {
                runCatching {
                    context.startActivity(
                        Intent(android.provider.Settings.ACTION_BLUETOOTH_SETTINGS)
                            .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                    )
                }
            },
            onDismiss = { bridge.showBluetoothSheet = false }
        )
    }

    if (bridge.showSleepTimerSheet) {
        SleepTimerBottomSheet(
            remainingSec = playbackState.sleepTimerRemainingSec,
            fadeOutEnabled = settingsState.sleepTimerFadeOut,
            onToggleFadeOut = viewModel::setSleepTimerFadeOut,
            onDismiss = { bridge.showSleepTimerSheet = false },
            onSelectMinutes = viewModel::setSleepTimer
        )
    }

    if (bridge.showQueueSheet) {
        QueueBottomSheet(
            playbackState = playbackState,
            showQueueHistory = settingsState.showQueueHistory,
            onDismiss = { bridge.showQueueSheet = false },
            onSelectIndex = viewModel::jumpToQueueIndex,
            onMoveItem = viewModel::moveQueueItem,
            onRemoveIndex = viewModel::removeFromQueue,
            onShuffleUpcoming = viewModel::shuffleUpcomingQueue,
            onClearUpcoming = viewModel::clearQueueExceptCurrent,
            onSaveAsPlaylist = viewModel::saveQueueAsPlaylist
        )
    }

    if (bridge.showWrappedSheet) {
        val wrappedSummary by viewModel.wrappedSummary.collectAsStateWithLifecycle()
        WrappedStoryDialog(
            summary = wrappedSummary,
            onDismiss = { bridge.showWrappedSheet = false },
            onPlayTrackById = { trackId ->
                val target = allTracks.find { it.id == trackId }
                if (target != null) {
                    viewModel.playTrack(target, allTracks)
                }
            }
        )
    }

    val currentTrack = playbackState.currentTrack
    if (bridge.showBookmarksSheet && currentTrack != null) {
        val bookmarks by viewModel.bookmarks.collectAsStateWithLifecycle()
        BookmarksBottomSheet(
            track = currentTrack,
            bookmarks = bookmarks,
            progressFlow = viewModel.playbackProgress,
            onDismiss = { bridge.showBookmarksSheet = false },
            onAddBookmark = { label -> viewModel.addBookmarkForCurrentTrack(label) },
            onSeekToBookmark = { pos -> viewModel.seekTo(pos) },
            onDeleteBookmark = viewModel::removeBookmark
        )
    }

    if (bridge.showSpotifyHubSheet) {
        val hubResults by viewModel.spotifyHubResults.collectAsStateWithLifecycle()
        val isSearchingHub by viewModel.isSearchingSpotifyHub.collectAsStateWithLifecycle()
        val spotifyCount = remember(allTracks) {
            allTracks.count { it.sourceType == TrackSource.SPOTIFY }
        }
        SpotifyHubSheet(
            authState = authState,
            isSyncing = isSyncingSpotify,
            customClientId = settingsState.customSpotifyClientId,
            spotifyTracksCount = spotifyCount,
            catalogResults = hubResults,
            isSearchingCatalog = isSearchingHub,
            playbackState = playbackState,
            onConnectSpotify = { forceDialog -> viewModel.startSpotifyLogin(forceDialog = forceDialog) },
            onSaveClientIdAndConnect = { cid -> viewModel.saveClientIdAndConnectSpotify(cid, forceDialog = false) },
            onSyncSpotify = viewModel::syncSpotifyLibrary,
            onDisconnectSpotify = viewModel::disconnectSpotify,
            onOpenSpotifyWeb = viewModel::openSpotifyWebBrowser,
            onOpenSpotifyDashboard = viewModel::openSpotifyDashboard,
            onSearchCatalog = viewModel::searchSpotifyHub,
            onClearCatalogSearch = viewModel::clearSpotifyHubSearch,
            onPlaySpotifyMix = {
                val spotifyPool = allTracks.filter { it.sourceType == TrackSource.SPOTIFY }.ifEmpty { allTracks }
                if (spotifyPool.isNotEmpty()) {
                    viewModel.playPlaylist(spotifyPool, shuffled = true)
                    bridge.showSpotifyHubSheet = false
                }
            },
            onPlayTrack = viewModel::playTrack,
            onLikeTrack = viewModel::toggleLike,
            onDownloadTrack = viewModel::toggleOfflineDownload,
            onOpenTrackActions = { bridge.activeTrackActionSheet = it },
            onDismiss = { bridge.showSpotifyHubSheet = false }
        )
    }

    if (bridge.showVersionDialog) {
        VolnaVersionDialog(
            onDismiss = { bridge.showVersionDialog = false }
        )
    }
}

@Composable
private fun VolnaVersionDialog(
    onDismiss: () -> Unit
) {
    val strings = rememberAppStrings()
    VolnaPixelDialog(
        onDismissRequest = onDismiss,
        title = strings.versionDialogTitle,
        subtitle = "${strings.appName} v${BuildConfig.VERSION_NAME} • ${strings.versionBetaBadge}",
        centerHeader = true,
        customBadge = {
            LiveAnimatedWaveBadge(
                badgeSize = 58.dp,
                isAnimated = true
            )
        },
        confirmButton = {
            Button(
                onClick = onDismiss,
                shape = CircleShape,
                modifier = Modifier.testTag("version_dialog_ok_button")
            ) {
                Text(strings.versionOkBtn, fontWeight = FontWeight.Bold)
            }
        }
    ) {
        Column(verticalArrangement = Arrangement.spacedBy(3.dp)) {
            PixelGroupedInfoRow(
                label = strings.versionBuildLabel,
                value = "#${BuildConfig.VERSION_CODE} (${strings.versionBetaBadge})",
                shape = pixelGroupShape(0, 2)
            )
            PixelGroupedInfoRow(
                label = strings.aboutEngineTitle,
                value = "Media3 ExoPlayer • 64-bit DSP",
                shape = pixelGroupShape(1, 2)
            )
        }
    }
}
