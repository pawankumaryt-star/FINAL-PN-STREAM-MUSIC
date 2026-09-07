package com.npnmusic.app.ui.home

import android.Manifest
import android.os.Build
import androidx.compose.animation.animateContentSize
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.background
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.runtime.snapshotFlow
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowForward
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.LibraryMusic
import androidx.compose.material.icons.filled.MoreVert
import androidx.compose.material.icons.filled.MusicNote
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.Subscriptions
import androidx.compose.material.icons.filled.VideoLibrary
import androidx.compose.material.icons.outlined.LibraryMusic
import androidx.compose.material.icons.outlined.VideoLibrary
import androidx.compose.material.icons.outlined.Search
import androidx.compose.material.icons.outlined.Subscriptions
import androidx.compose.material.icons.rounded.MusicNote
import androidx.compose.material.icons.rounded.People
import androidx.compose.material.icons.rounded.Home
import androidx.compose.material.icons.outlined.Home
import androidx.compose.material.icons.rounded.Download
import androidx.compose.material.icons.rounded.SystemUpdate
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.asPaddingValues
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.statusBars
import androidx.compose.material3.BottomSheetDefaults
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExperimentalMaterial3ExpressiveApi
import androidx.compose.material3.LoadingIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.FilledIconButton
import androidx.compose.material3.FilledTonalIconButton
import androidx.compose.material3.IconButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.Scaffold
import androidx.compose.material.icons.rounded.VisibilityOff
import androidx.compose.material3.Surface
import androidx.compose.material3.carousel.HorizontalMultiBrowseCarousel
import androidx.compose.material3.carousel.rememberCarouselState
import androidx.compose.material3.carousel.CarouselState
import androidx.compose.material3.HorizontalFloatingToolbar
import androidx.compose.material3.FloatingToolbarDefaults
import androidx.compose.material3.FloatingToolbarExitDirection
import androidx.compose.material3.IconToggleButton
import com.npnmusic.app.ui.components.ExpressivePullToRefresh
import androidx.activity.compose.BackHandler
import androidx.compose.material3.carousel.CarouselDefaults
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Brush
import androidx.compose.foundation.lazy.LazyListState
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.input.nestedscroll.nestedScroll
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import coil.compose.AsyncImage
import com.npnmusic.app.data.Song
import com.npnmusic.app.ui.library.songRowClick
import com.npnmusic.app.data.PlayerStyle
import com.npnmusic.app.ui.components.MusicVideoToggle
import com.npnmusic.app.ui.components.MusicVideoToggleState
import com.npnmusic.app.ui.components.rememberMusicVideoToggleState
import com.npnmusic.app.ui.components.rememberPermissionState
import com.npnmusic.app.ui.components.scrollToTop
import com.npnmusic.app.ui.player.PlayerViewModel
import com.npnmusic.app.ui.player.ExpandablePlayer
import com.npnmusic.app.ui.player.PlayerSheetContent
import androidx.compose.ui.graphics.Outline
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.asComposePath
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.LayoutDirection
import androidx.graphics.shapes.RoundedPolygon
import androidx.graphics.shapes.toPath
import androidx.compose.material3.MaterialShapes
import androidx.compose.animation.with
import kotlinx.coroutines.launch
import kotlinx.coroutines.delay
import com.npnmusic.app.data.VideoItem
import com.npnmusic.app.ui.video.VideoHomeContent
import com.npnmusic.app.data.VideoHomeConfiguration
import com.npnmusic.app.ui.components.hiddenFraction
import com.npnmusic.app.data.VideoHomeDestination
import com.npnmusic.app.ui.library.LibraryContent
import androidx.compose.animation.ExperimentalAnimationApi
import com.npnmusic.app.R
import androidx.compose.ui.res.stringResource

/**
 * Height of the video top bar when the shell draws it: a 44dp control row with
 * 16dp above and below. Kept beside the padding that reserves room for it, so
 * the two cannot drift apart.
 */
private val VIDEO_SHELL_TOP_BAR_HEIGHT = 76.dp

/** Gap the mini player keeps above the system navigation bar once the floating toolbar is gone. */
private val MINI_PLAYER_RESTING_GAP = 16.dp

/**
 * What the Home shell is currently showing. The mode rides along with the tab
 * because switching mode replaces the content behind the same tab index, and
 * the transition between the two is not the one a tab move deserves.
 */
private data class HomeTabKey(val tab: Int, val videoMode: Boolean)

@OptIn(ExperimentalMaterial3ExpressiveApi::class, ExperimentalMaterial3Api::class, ExperimentalAnimationApi::class)
@Composable
fun HomeScreen(
    onSongClick: (Song) -> Unit,
    playerViewModel: PlayerViewModel,
    viewModel: HomeViewModel = viewModel(),
    isDarkMode: Boolean = true,
    onThemeToggle: (Boolean) -> Unit = {},
    onNavigateToSettings: () -> Unit = {},
    onNavigateToDownloads: () -> Unit = {},
    onNavigateToStats: () -> Unit = {},
    onNavigateToSubscriptions: () -> Unit = {},
    onNavigateToUpdate: () -> Unit = {},
    onNavigateToVideoPlayer: (VideoItem) -> Unit = {},
    /** Play completed video downloads as a local queue, without URL resolution. */
    onPlayDownloadedVideos: (
        List<com.npnmusic.app.data.DownloadedVideo>,
        com.npnmusic.app.data.DownloadedVideo
    ) -> Unit = { _, _ -> },
    /** The same, for the device's own video files from the Library tab. */
    onPlayDeviceVideos: (
        List<com.npnmusic.app.data.LocalVideo>,
        com.npnmusic.app.data.LocalVideo
    ) -> Unit = { _, _ -> },
    /**
     * Open the video player on a whole playlist rather than one video, so the
     * rest of it plays after this one and is browsable from the player.
     *
     * Nullable rather than defaulting to `{}`: the playlist screens fall back to
     * [onNavigateToVideoPlayer] when this is absent, and a do-nothing default
     * would make a tap on a playlist row silently do nothing at all.
     */
    /**
     * Queue a video from a long press, either next or at the end. Routed to the
     * video player's ViewModel, which owns the queue.
     */
    onEnqueueVideo: ((com.npnmusic.app.data.VideoItem, Boolean) -> Unit)? = null,
    onPlayVideoQueue: ((com.npnmusic.app.data.VideoQueue) -> Unit)? = null,
    onOpenShorts: (List<com.npnmusic.app.data.ShortsItem>, Int) -> Unit = { _, _ -> },
    /**
     * Open a creator's channel page. Threaded down to every surface that shows
     * a channel name, so tapping one means the same thing everywhere.
     */
    onOpenChannel: (String) -> Unit = {},
    shortsEnabled: Boolean = false,
    loadLocalSongs: Boolean = false,
    excludedFolders: Set<String> = emptySet(),
    ambientBackground: Boolean = true,
    playerArtworkColors: Boolean = true,
    videoMode: Boolean = false,
    onVideoModeToggle: (Boolean) -> Unit = {},
    showModeToggle: Boolean = true,
    playerStyle: PlayerStyle = PlayerStyle.EDITORIAL,
    onPlayerStyleChange: (PlayerStyle) -> Unit = {},
    manualScan: Boolean = false,
    localOnly: Boolean = false,
    hasVideoMiniPlayer: Boolean = false,
    /** Prevent a rebuilt Search tab from focusing behind the full video player. */
    hasExpandedVideoPlayer: Boolean = false,
    /** Spotlight: the alternative music Home. Off by default. */
    spotlightHome: Boolean = false,
    /** Use Material 3's compact bar instead of the default floating toolbar. */
    nonExpressiveNavigationBar: Boolean = false,
    /** Visibility, order and recommendation policy for Video mode. */
    videoHomeConfiguration: VideoHomeConfiguration = VideoHomeConfiguration(),
    /**
     * Hoisted so the video mini player - an overlay above the NavHost, outside
     * this composable - can follow the same toolbar this shell hides on scroll.
     */
    floatingToolbarState: androidx.compose.material3.FloatingToolbarState =
        androidx.compose.material3.rememberFloatingToolbarState(),
) {
    val context = androidx.compose.ui.platform.LocalContext.current
    val homePreferences = remember(context) { com.npnmusic.app.data.ThemePreferences(context) }
    val localSongs by viewModel.songs.collectAsState()
    val youtubeSongs by viewModel.youtubeSongs.collectAsState()
    val isYouTubeConnected by viewModel.isYouTubeConnected.collectAsState()
    
    // Use local songs or YouTube songs (which includes fallback search results if not logged in)
    val songs = if (loadLocalSongs) localSongs else youtubeSongs

    // Local play history, for the "Jump back in" rail. Free (a file read, no
    // network), and refreshed whenever the Home tab comes back into view so a
    // song played since the last look shows up.
    val recentlyPlayed by viewModel.recentlyPlayed.collectAsState()

    val currentSong by playerViewModel.currentSong.collectAsState()
    val isPlaying by playerViewModel.isPlaying.collectAsState()
    val isBuffering by playerViewModel.isBuffering.collectAsState()
    val playWhenReady by playerViewModel.playWhenReady.collectAsState()
    val progress by playerViewModel.progress.collectAsState()
    val duration by playerViewModel.duration.collectAsState()
    
    val progressFraction = if (duration > 0) progress.toFloat() / duration.toFloat() else 0f
    
    // Bottom sheet state for player - skip partial expand for direct full-screen
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    var showPlayerSheet by remember { mutableStateOf(false) }
    val scope = rememberCoroutineScope()
    
    val permissionState = rememberPermissionState(
        permission = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            Manifest.permission.READ_MEDIA_AUDIO
        } else {
            Manifest.permission.READ_EXTERNAL_STORAGE
        }
    )

    // Load songs based on setting
    LaunchedEffect(Unit, loadLocalSongs, excludedFolders, manualScan) {
        viewModel.checkYouTubeConnection()
        if (loadLocalSongs) {
            if (!permissionState.isGranted) {
                permissionState.launchPermissionRequest()
            } else {
                viewModel.loadSongs(excludedFolders, manualScan)
            }
        } else {
            // Load YouTube recommendations when not using local songs
            viewModel.loadYouTubeRecommendations()
        }
    }

    LaunchedEffect(permissionState.isGranted, loadLocalSongs, excludedFolders, manualScan) {
        if (permissionState.isGranted && loadLocalSongs) {
            viewModel.loadSongs(excludedFolders, manualScan)
        }
    }
    
    // Video mode state
    val trendingVideos by viewModel.trendingVideos.collectAsState()
    val isVideoLoading by viewModel.isVideoLoading.collectAsState()
    val isVideoHomeOffline by viewModel.isVideoHomeOffline.collectAsState()
    val downloadedVideos by viewModel.downloadedVideos.collectAsState()
    val shortsFeed by viewModel.shortsFeed.collectAsState()
    
    // Load videos when video mode is enabled. Hiding the Home destination
    // takes the only surface these feeds are drawn on with it, so neither the
    // recommendations nor the Shorts shelf are worth a request in that state.
    val videoHomeVisible =
        VideoHomeDestination.HOME in videoHomeConfiguration.visibleDestinations
    // The account avatar, downloads and Settings live in video Home's top bar,
    // and Home can be hidden - which used to strand the viewer, since the
    // switch that brings Home back is itself inside Settings. Hiding Home
    // moves that bar onto the shell instead, where every destination has it.
    val videoShellTopBar = videoMode && !videoHomeVisible
    LaunchedEffect(
        videoMode,
        videoHomeVisible,
        videoHomeConfiguration.recommendationsEnabled,
    ) {
        if (videoMode && videoHomeVisible) {
            viewModel.applyVideoRecommendationsPreference(
                videoHomeConfiguration.recommendationsEnabled
            )
        }
    }

    // Fetch the Home-only Shorts shelf when the user opts in mid-session (the
    // load itself also gates on the preference).
    LaunchedEffect(videoMode, shortsEnabled) {
        if (videoMode && shortsEnabled) {
            viewModel.loadShortsFeed()
        }
    }

    // Saveable, not just remembered. Opening a channel page is a real
    // navigation, so this composable is disposed and restored on the way back,
    // and a plainly-remembered tab index would drop the user on Home every time
    // they looked at a creator from the Subscriptions feed. The scroll states
    // below already survive it, because rememberLazyListState is saveable.
    val videoRootTab = videoHomeConfiguration.orderedVisibleDestinations
        .firstOrNull()?.tabId ?: VideoHomeDestination.HOME.tabId

    // The remembered tab may name a destination that has since been hidden, so
    // it is clamped as the state is created rather than only corrected by the
    // effect below - otherwise a cold entry composes the hidden tab's content
    // once before the correction lands.
    var selectedTab by androidx.compose.runtime.saveable.rememberSaveable(videoMode) {
        val stored = homePreferences.getLastHomeTab(videoMode)
        val reachable = stored == 11 || !videoMode ||
            videoHomeConfiguration.orderedVisibleDestinations.any { it.tabId == stored }
        mutableIntStateOf(if (reachable) stored else videoRootTab)
    }

    val rootTab = if (videoMode) videoRootTab else 0
    val visualTabOrder = if (videoMode) {
        videoHomeConfiguration.destinationOrder.map(VideoHomeDestination::tabId) + 11
    } else {
        listOf(0, 1, 2, 4, 11)
    }

    // A destination can be hidden while it is selected (including from the
    // Settings screen on top of Home). Land on the first configured page when
    // Home becomes visible again rather than rendering an unreachable tab.
    LaunchedEffect(videoMode, videoHomeConfiguration) {
        if (videoMode && videoHomeConfiguration.orderedVisibleDestinations.none {
                it.tabId == selectedTab
            }
        ) {
            selectedTab = videoRootTab
        }
    }

    LaunchedEffect(selectedTab, videoMode) {
        homePreferences.setLastHomeTab(videoMode, selectedTab)
    }

    // Every tab's scroll position, remembered HERE rather than inside the tab
    // content, for two reasons.
    //
    // Anything remembered inside the AnimatedContent below is scoped to that
    // target's own composition and disposed once the transition settles, so a
    // state living down there is discarded on every tab switch - leave Home
    // halfway down, glance at Search, come back, and you are at the top. Above
    // the AnimatedContent the position survives.
    //
    // It also has to be reachable from the nav bar, so re-tapping the current
    // tab can send its list back to the top.
    //
    // One per tab AND per mode where the mode swaps the content: video Home and
    // music Home are different lists, and sharing a state between them would
    // restore one list's index into the other.
    val videoHomeScrollState = rememberLazyListState()
    val musicHomeScrollState = rememberLazyListState()
    val searchScrollState = rememberLazyListState()
    val subscriptionsScrollState = rememberLazyListState()
    val musicLibraryScrollState = rememberLazyListState()
    val videoLibraryScrollState = rememberLazyListState()

    // Which of the above the visible tab is currently driving.
    val currentTabScrollState = when (selectedTab) {
        0 -> if (videoMode) videoHomeScrollState else musicHomeScrollState
        1 -> searchScrollState
        2 -> if (videoMode) subscriptionsScrollState else musicLibraryScrollState
        4 -> musicLibraryScrollState
        11 -> musicHomeScrollState
        else -> videoLibraryScrollState
    }

    // Music Home continuation: append another batch only after the user reaches
    // the end of the existing Home content. The current queue stays untouched.
    LaunchedEffect(videoMode, loadLocalSongs) {
        if (!videoMode && !loadLocalSongs) {
            snapshotFlow {
                val layout = musicHomeScrollState.layoutInfo
                val lastVisible = layout.visibleItemsInfo.lastOrNull()?.index ?: -1
                val total = layout.totalItemsCount
                total > 0 && lastVisible >= total - 3
            }.collect { nearEnd ->
                if (nearEnd) viewModel.loadMoreMusicRecommendations()
            }
        }
    }

    // Lives outside the mode-swapped content so the thumb keeps animating
    // while the music/video home content cross-fades underneath it
    val modeToggleState = rememberMusicVideoToggleState(videoMode)

    // Material owns both the offset range and the settle/fling behavior. The
    // toolbar is bottom-centred, so its exit direction is down and the Home
    // shell only needs to forward nested scroll from whichever tab is active.
    val floatingToolbarScrollBehavior = FloatingToolbarDefaults.exitAlwaysScrollBehavior(
        exitDirection = FloatingToolbarExitDirection.Bottom,
        state = floatingToolbarState
    )

    // Handle back button to return to Home tab if on Search or Library
    BackHandler(enabled = selectedTab != rootTab) {
        selectedTab = rootTab
    }

    // The Subscriptions/History tabs (2/3) only exist in video mode
    LaunchedEffect(videoMode) {
        if (!videoMode && selectedTab !in setOf(0, 1, 2, 4, 11)) selectedTab = 0
    }

    // Re-read the history when Home becomes the active tab. Playback writes an
    // entry only after 15s, so coming back from the player is exactly when the
    // rail has something new to show.
    LaunchedEffect(selectedTab, videoMode) {
        if (selectedTab == 0 && !videoMode) viewModel.refreshRecentlyPlayed()
    }

    // Auth Dialog State
    var showAuthDialog by remember { mutableStateOf(false) }
    var addAuthAsNewProfile by remember { mutableStateOf(false) }
    var showAccountSheet by remember { mutableStateOf(false) }

    // The avatar always opens the profile switcher now, signed in or not: with
    // device-only profiles there is always something to switch between, and
    // sending a signed-out user straight to a Google login was the app assuming
    // an account is the only way to have an identity.
    val onProfileClick: () -> Unit = { showAccountSheet = true }

    val backgroundColor = MaterialTheme.colorScheme.background
    
    // Loading state for playlist fetch
    var isPlaylistLoading by remember { mutableStateOf(false) }
    val isLoading by viewModel.isLoading.collectAsState()
    val isMusicLoadingMore by viewModel.isMusicLoadingMore.collectAsState()
    
    // Artist screen state (for navigation from player)
    var viewedArtistFromPlayer by remember { mutableStateOf<String?>(null) }

    // The album counterpart, from the player's overflow menu. A name rather
    // than a PlaylistDisplayItem, because a device album is identified by its
    // name and the Library builds the rest from the songs it already has.
    var viewedAlbumFromPlayer by remember { mutableStateOf<String?>(null) }

    // The same hand-off, asked for from outside this screen entirely: the
    // "Open music artist page" cross-link on a creator's channel page pops back
    // to home and leaves the request on the ViewModel, because a NavHost
    // destination cannot reach the tab state that lives in here.
    val pendingArtistPage by viewModel.pendingArtistPage.collectAsState()
    LaunchedEffect(pendingArtistPage) {
        pendingArtistPage?.let { artist ->
            // The artist page is the music-mode view of this creator, and tab 2
            // is video history while the video toggle is on. Asking for it is
            // therefore asking to be in music mode; leaving the toggle alone
            // would land on the wrong tab and look like the link did nothing.
            if (videoMode) onVideoModeToggle(false)
            viewedArtistFromPlayer = artist
            selectedTab = 2
            viewModel.consumeArtistPageRequest()
        }
    }
    // Set by Spotlight's shortcut grid and shelves; consumed by LibraryContent
    // as soon as the tab renders, so returning to Library later lands on the
    // list rather than re-opening the playlist.
    var viewedPlaylistFromHome by remember {
        mutableStateOf<com.npnmusic.app.data.PlaylistDisplayItem?>(null)
    }
    // The video-mode counterpart, handed to VideoLibraryContent the same way.
    var viewedVideoPlaylistFromHome by remember {
        mutableStateOf<com.npnmusic.app.data.VideoPlaylist?>(null)
    }

    // A playlist link shared or opened into the app, which lands at
    // MainActivity and cannot reach the tab state from there. Same hand-off as
    // pendingArtistPage, and it sets the mode for the same reason: the Library
    // that can show this playlist only exists on one side of the video toggle,
    // so leaving the toggle alone would land on the wrong tab and read as the
    // share having done nothing.
    val pendingPlaylistPage by viewModel.pendingPlaylistPage.collectAsState()
    LaunchedEffect(pendingPlaylistPage) {
        pendingPlaylistPage?.let { playlist ->
            if (videoMode) onVideoModeToggle(false)
            viewedPlaylistFromHome = playlist
            selectedTab = 2
            viewModel.consumePlaylistPageRequest()
        }
    }
    val pendingVideoPlaylistPage by viewModel.pendingVideoPlaylistPage.collectAsState()
    LaunchedEffect(pendingVideoPlaylistPage) {
        pendingVideoPlaylistPage?.let { playlist ->
            if (!videoMode) onVideoModeToggle(true)
            viewedVideoPlaylistFromHome = playlist
            // Video mode's Library is tab 3; music's is tab 2.
            selectedTab = 3
            viewModel.consumeVideoPlaylistPageRequest()
        }
    }
    // Long-pressed song, for the options sheet. Hosted here, once, rather than
    // per screen: the sheet acts on the PlayerViewModel, which lives at this
    // level, and the Library's sub-routes would each otherwise need their own.
    var songOptionsTarget by remember { mutableStateOf<Song?>(null) }

    // How much clearance bottom-anchored UI needs above the nav bar inset to
    // stay clear of the floating overlays: the nav pill always, the music
    // pill (top edge at 180dp) and/or the video mini player (top edge at
    // 188dp, stacked to 284dp when the music pill is also alive). Animated so
    // FABs glide instead of jumping when a mini player appears.
    val musicPillVisible = currentSong != null
    // The standard non-expressive NavigationBar is 80dp tall. The expressive
    // toolbar occupies 84dp including its bottom breathing room. Keep the same
    // clearance above either variant so overlaid controls do not jump or
    // collide when this preference changes.
    val navigationOverlayInset = if (nonExpressiveNavigationBar) 84.dp else 88.dp
    val miniPlayerCollapsedSpacing = if (nonExpressiveNavigationBar) 96.dp else 100.dp
    // Only the floating toolbar hides on scroll; the standard NavigationBar
    // stays pinned, so there is nothing for the pill to follow there.
    val miniPlayerFollowDistancePx = with(androidx.compose.ui.platform.LocalDensity.current) {
        if (nonExpressiveNavigationBar) 0f
        else (miniPlayerCollapsedSpacing - MINI_PLAYER_RESTING_GAP).toPx()
    }
    val miniPlayerFollowOffsetPx: () -> Float = {
        miniPlayerFollowDistancePx * floatingToolbarState.hiddenFraction()
    }
    val bottomOverlayInset by androidx.compose.animation.core.animateDpAsState(
        targetValue = when {
            musicPillVisible && hasVideoMiniPlayer -> navigationOverlayInset + 196.dp
            hasVideoMiniPlayer -> navigationOverlayInset + 108.dp
            musicPillVisible -> navigationOverlayInset + 100.dp
            else -> navigationOverlayInset
        },
        animationSpec = MaterialTheme.motionScheme.defaultSpatialSpec(),
        label = "bottomOverlayInset"
    )
    val navBarInset = WindowInsets.navigationBars.asPaddingValues().calculateBottomPadding()
    val statusBarInset = WindowInsets.statusBars.asPaddingValues().calculateTopPadding()
    // The one inset every tab list scrolls inside, top and bottom. It belongs
    // in each list's contentPadding and never on a parent modifier: padding a
    // scroll container shrinks its viewport, so content is clipped at the
    // status bar instead of passing under it, and the top of the screen reads
    // as a system title bar. The bottom already worked this way.
    val listContentPadding = PaddingValues(
        top = statusBarInset + if (videoShellTopBar) VIDEO_SHELL_TOP_BAR_HEIGHT else 0.dp,
        bottom = bottomOverlayInset + navBarInset + 16.dp
    )

    // Use Box overlay instead of Scaffold for truly floating navbar
    androidx.compose.runtime.CompositionLocalProvider(
        com.npnmusic.app.ui.components.LocalBottomOverlayInset provides bottomOverlayInset
    ) {
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(backgroundColor)
            .then(
                if (nonExpressiveNavigationBar) Modifier
                else Modifier.nestedScroll(floatingToolbarScrollBehavior)
            )
    ) {
        // Main content
        if (!loadLocalSongs || permissionState.isGranted) {
            androidx.compose.animation.AnimatedContent(
                // Keyed on the mode as well as the tab so the spec below can
                // tell a tab move from a mode switch. They deserve different
                // motion and used to share one.
                targetState = HomeTabKey(selectedTab, videoMode),
                label = "TabTransition",
                transitionSpec = {
                    // A mode switch cross-fades. Both Homes draw their header
                    // in the same place, so sliding the page sideways drags
                    // that header off with it and reads as the whole chrome
                    // leaving - when nothing about it was supposed to move.
                    // A fade leaves it apparently stationary.
                    if (initialState.videoMode != targetState.videoMode) {
                        return@AnimatedContent androidx.compose.animation.fadeIn(
                            androidx.compose.animation.core.tween(220)
                        ) togetherWith androidx.compose.animation.fadeOut(
                            androidx.compose.animation.core.tween(180)
                        )
                    }
                    val initialRank = visualTabOrder.indexOf(initialState.tab).takeIf { it >= 0 }
                        ?: initialState.tab
                    val targetRank = visualTabOrder.indexOf(targetState.tab).takeIf { it >= 0 }
                        ?: targetState.tab
                    val direction = if (targetRank > initialRank) 1 else -1
                    if (direction > 0) {
                        // Moving forward (Right): New enters from Right, Old leaves to Left
                        (androidx.compose.animation.slideInHorizontally { width -> width } + 
                                androidx.compose.animation.fadeIn()) togetherWith
                                (androidx.compose.animation.slideOutHorizontally { width -> -width / 3 } + 
                                        androidx.compose.animation.fadeOut())
                    } else {
                        // Moving backward (Left): New enters from Left, Old leaves to Right
                        (androidx.compose.animation.slideInHorizontally { width -> -width / 3 } + 
                                androidx.compose.animation.fadeIn()) togetherWith
                                (androidx.compose.animation.slideOutHorizontally { width -> width } + 
                                        androidx.compose.animation.fadeOut())
                    }
                }
            ) { tabKey ->
                val targetTab = tabKey.tab
                when (targetTab) {
                    11 -> {
                        // Dedicated Shorts destination: load directly from the
                        // existing YouTube repository, independent of the Video
                        // Home shelf. Once the first batch arrives, hand it to
                        // the existing Shorts player so playback remains exactly
                        // on the same working ExoPlayer/NewPipe path.
                        LaunchedEffect(shortsFeed) {
                            if (shortsFeed.isEmpty()) {
                                viewModel.loadShortsFeed()
                            } else {
                                onOpenShorts(shortsFeed, 0)
                            }
                        }
                        Box(
                            modifier = Modifier.fillMaxSize(),
                            contentAlignment = Alignment.Center
                        ) {
                            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                Icon(
                                    imageVector = Icons.Filled.VideoLibrary,
                                    contentDescription = null,
                                    modifier = Modifier.size(48.dp),
                                    tint = MaterialTheme.colorScheme.primary
                                )
                                Spacer(Modifier.height(12.dp))
                                Text(
                                    "Loading Shorts…",
                                    style = MaterialTheme.typography.titleMedium,
                                    fontWeight = FontWeight.SemiBold
                                )
                                Spacer(Modifier.height(8.dp))
                                Text(
                                    "Fresh vertical videos are being loaded",
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }
                    }
                    0 -> {
                        // Mode swap morphs the page while the hoisted toggle
                        // thumb keeps sliding above it. Spec is read here because
                        // motionScheme is composable and transitionSpec is not.
                        val modeScaleSpec = MaterialTheme.motionScheme.fastSpatialSpec<Float>()
                        androidx.compose.animation.AnimatedContent(
                            targetState = videoMode,
                            label = "ModeTransition",
                            transitionSpec = {
                                (androidx.compose.animation.fadeIn(
                                    androidx.compose.animation.core.tween(durationMillis = 260, delayMillis = 60)
                                ) + androidx.compose.animation.scaleIn(
                                    initialScale = 0.92f,
                                    animationSpec = modeScaleSpec
                                )) togetherWith (androidx.compose.animation.fadeOut(
                                    androidx.compose.animation.core.tween(durationMillis = 160)
                                ) + androidx.compose.animation.scaleOut(
                                    targetScale = 1.05f,
                                    animationSpec = androidx.compose.animation.core.tween(durationMillis = 220)
                                ))
                            }
                        ) { videoModeContent ->
                            // Video Mode: Show video content
                            if (videoModeContent && localOnly) {
                                com.npnmusic.app.ui.components.LocalOnlyNotice(
                                    subtitle = stringResource(R.string.local_only_video_mode_subtitle),
                                    onOpenSettings = onNavigateToSettings
                                )
                            } else if (videoModeContent) {
                                VideoHomeContent(
                                    videos = trendingVideos,
                                    isLoading = isVideoLoading,
                                    isOffline = isVideoHomeOffline,
                                    downloadedVideos = downloadedVideos,
                                    onVideoClick = { video ->
                                        // Navigate to video player screen
                                        onNavigateToVideoPlayer(video)
                                    },
                                    onDownloadedVideoClick = { video ->
                                        onPlayDownloadedVideos(downloadedVideos, video)
                                    },
                                    shorts = if (shortsEnabled) shortsFeed else emptyList(),
                                    onShortClick = { index -> onOpenShorts(shortsFeed, index) },
                                    // Without this the long-press sheet loses
                                    // its whole queue section, on the one feed
                                    // people spend the most time in.
                                    onEnqueueVideo = onEnqueueVideo,
                                    onOpenChannel = onOpenChannel,
                                    onProfileClick = onProfileClick,
                                    onSettingsClick = onNavigateToSettings,
                                    onDownloadsClick = onNavigateToDownloads,
                                    onRefresh = { viewModel.refreshVideos() },
                                    recommendationsEnabled =
                                        videoHomeConfiguration.recommendationsEnabled,
                                    isDarkMode = isDarkMode,
                                    contentPadding = listContentPadding,
                                    viewModel = viewModel,
                                    videoMode = videoMode,
                                    onVideoModeToggle = onVideoModeToggle,
                                    showModeToggle = showModeToggle,
                                    modeToggleState = modeToggleState,
                                    listState = videoHomeScrollState
                                )
                            }
                            // Music Mode, Spotlight: the shortcut-grid and
                            // shelves alternative. Same flows, same overlays,
                            // same tab system - only the composition of this one
                            // tab differs, which is the move the video toggle
                            // already established.
                            else if (spotlightHome) {
                                val spotlightPlaylists by viewModel.userPlaylists.collectAsState()
                                val spotlightLiked by viewModel.likedSongs.collectAsState()
                                SpotlightHomeContent(
                                    songs = songs,
                                    recentlyPlayed = recentlyPlayed,
                                    likedSongs = spotlightLiked,
                                    playlists = spotlightPlaylists,
                                    isInitialLoading = isLoading && songs.isEmpty(),
                                    onSongLongPress = { song -> songOptionsTarget = song },
                                    onSongClick = { song ->
                                        playerViewModel.playQueue(songs, song)
                                        showPlayerSheet = true
                                    },
                                    onPlaySongs = { queue, start ->
                                        playerViewModel.playQueue(queue, start)
                                        showPlayerSheet = true
                                    },
                                    onRecentClick = { song ->
                                        playerViewModel.playQueue(recentlyPlayed, song)
                                        showPlayerSheet = true
                                    },
                                    // Playlist detail lives in LibraryContent, so
                                    // Spotlight hands the playlist over and
                                    // switches tab: the Library opens straight
                                    // onto it, the same deep-link shape the
                                    // player already uses for artists.
                                    onPlaylistClick = { playlist ->
                                        viewedPlaylistFromHome = playlist
                                        selectedTab = 2
                                    },
                                    onOpenLiked = { selectedTab = 2 },
                                    onShowAllInLibrary = { selectedTab = 2 },
                                    onProfileClick = onProfileClick,
                                    onSettingsClick = onNavigateToSettings,
                                    onDownloadsClick = onNavigateToDownloads,
                                    onSearchClick = { selectedTab = 1 },
                                    isDarkMode = isDarkMode,
                                    contentPadding = listContentPadding,
                                    viewModel = viewModel,
                                    excludedFolders = excludedFolders,
                                    manualScan = manualScan,
                                    videoMode = videoMode,
                                    onVideoModeToggle = onVideoModeToggle,
                                    showModeToggle = showModeToggle,
                                    modeToggleState = modeToggleState,
                                    listState = musicHomeScrollState
                                )
                            }
                            // Music Mode: Show original content. The first load
                            // renders the real screen with placeholders in the
                            // data-backed sections rather than a full-screen
                            // spinner - the top bar, titles and nav have
                            // nothing to wait for.
                            else {
                                YourMixContent(
                                    songs = songs,
                                    isInitialLoading = isLoading && songs.isEmpty(),
                                    recentlyPlayed = recentlyPlayed,
                                    onRecentClick = { song ->
                                        // Resume from the history rail: the
                                        // recents are the queue, not the mix.
                                        playerViewModel.playQueue(recentlyPlayed, song)
                                        showPlayerSheet = true
                                    },
                                    onShowAllInLibrary = { selectedTab = 2 },
                                    onSongLongPress = { song -> songOptionsTarget = song },
                                    onSongClick = { song ->
                                        playerViewModel.playQueue(songs, song)
                                        showPlayerSheet = true
                                    },
                                    onPlayClick = {
                                        if (songs.isNotEmpty()) {
                                            playerViewModel.playQueue(songs)
                                            showPlayerSheet = true
                                        }
                                    },
                                    onProfileClick = onProfileClick,
                                    onSettingsClick = onNavigateToSettings,
                                    onDownloadsClick = onNavigateToDownloads,
                                    isDarkMode = isDarkMode,
                                    contentPadding = listContentPadding,
                                    viewModel = viewModel,
                                    excludedFolders = excludedFolders,
                                    manualScan = manualScan,
                                    videoMode = videoMode,
                                    onVideoModeToggle = onVideoModeToggle,
                                    showModeToggle = showModeToggle,
                                    modeToggleState = modeToggleState,
                                    listState = musicHomeScrollState
                                )
                            }
                        }
                    }
                    1 -> if (videoMode && localOnly) {
                        com.npnmusic.app.ui.components.LocalOnlyNotice(
                            subtitle = stringResource(R.string.local_only_video_search_subtitle),
                            onOpenSettings = onNavigateToSettings
                        )
                    } else SearchContent(
                        songs = songs,
                        onSongClick = { song ->
                            // Fallback: Pass all songs to enable Next/Previous navigation
                            playerViewModel.playQueue(songs, song)
                            showPlayerSheet = true
                        },
                        onPlayQueue = { songList, song ->
                            // Use the visible song list (YouTube results or filtered local songs)
                            playerViewModel.playQueue(songList, song)
                            showPlayerSheet = true
                        },
                        onPlayRadio = { song ->
                            playerViewModel.playSongRadio(song)
                            showPlayerSheet = true
                        },
                        onVideoClick = { video ->
                            // Navigate to video player screen
                            onNavigateToVideoPlayer(video)
                        },
                        onPlayVideoQueue = onPlayVideoQueue,
                        onEnqueueVideo = onEnqueueVideo,
                        onProfileClick = onProfileClick,
                        onOpenChannel = onOpenChannel,
                        onSongLongPress = { song -> songOptionsTarget = song },
                        contentPadding = listContentPadding,
                        viewModel = viewModel,
                        isDarkMode = isDarkMode,
                        videoMode = videoMode,
                        localOnly = localOnly,
                        requestInitialFocus = !hasExpandedVideoPlayer,
                        listState = searchScrollState
                    )
                    2 -> {
                        if (videoMode && localOnly) {
                            com.npnmusic.app.ui.components.LocalOnlyNotice(
                                subtitle = stringResource(R.string.local_only_subscriptions_subtitle),
                                onOpenSettings = onNavigateToSettings
                            )
                        } else if (videoMode) {
                            com.npnmusic.app.ui.video.SubscriptionsContent(
                                viewModel = viewModel,
                                onEnqueueVideo = onEnqueueVideo,
                                onVideoClick = { video ->
                                    onNavigateToVideoPlayer(video)
                                },
                                onLoginClick = { showAuthDialog = true },
                                onOpenChannel = onOpenChannel,
                                onManageSubscriptions = onNavigateToSubscriptions,
                                contentPadding = listContentPadding,
                                feedListState = subscriptionsScrollState
                            )
                        } else {
                            LibraryContent(
                                songs = songs,
                                isLocalLibrary = loadLocalSongs,
                                onDownloadsClick = onNavigateToDownloads,
                                onSongClick = { song: Song ->
                                    // Pass all songs to enable Next/Previous navigation
                                    playerViewModel.playQueue(songs, song)
                                    showPlayerSheet = true
                                },
                                onPlaylistClick = { playlist: com.npnmusic.app.data.PlaylistDisplayItem ->
                                    // Optional: navigate to playlist detail or handled by parent
                                },
                                onPlayQueue = { songs: List<Song>, selectedSong: Song? ->
                                    playerViewModel.playQueue(songs, selectedSong)
                                    showPlayerSheet = true
                                },
                                contentPadding = listContentPadding,
                                viewModel = viewModel,
                                isDarkMode = isDarkMode,
                                initialArtist = viewedArtistFromPlayer,
                                onInitialArtistConsumed = { viewedArtistFromPlayer = null },
                                initialPlaylist = viewedPlaylistFromHome,
                                onInitialPlaylistConsumed = { viewedPlaylistFromHome = null },
                                initialAlbum = viewedAlbumFromPlayer,
                                onInitialAlbumConsumed = { viewedAlbumFromPlayer = null },
                                onStatsClick = onNavigateToStats,
                                onOpenChannel = onOpenChannel,
                                onSongLongPress = { song -> songOptionsTarget = song },
                                allSongsListState = musicLibraryScrollState
                            )
                        }
                    }
                    4 -> {
                        if (!videoMode) {
                            com.npnmusic.app.ui.profile.ProfileScreen(
                                viewModel = viewModel,
                                onBack = { selectedTab = 0 },
                                onActivity = onNavigateToStats,
                                contentPadding = listContentPadding
                            )
                        }
                    }
                    3 -> {
                        // Video mode only: Library (playlists, Watch Later,
                        // liked videos, watch history)
                        if (videoMode && localOnly) {
                            // With YouTube switched off the video Library is
                            // the device's own videos: playlists, history and
                            // the pinned account feeds all need a network the
                            // user has turned off, and the notice that used to
                            // stand here explained that while offering nothing.
                            val deviceVideos by viewModel.deviceVideos.collectAsState()
                            val deviceFolders by viewModel.deviceVideoFolders.collectAsState()
                            val isDeviceLoading by viewModel.isDeviceVideosLoading.collectAsState()
                            val hasScanned by viewModel.hasScannedDeviceVideos.collectAsState()
                            val videoAccess =
                                com.npnmusic.app.ui.components.rememberVideoMediaAccessState()
                            var deviceSort by remember {
                                mutableStateOf(com.npnmusic.app.data.LocalVideoSort.RECENT)
                            }
                            LaunchedEffect(videoAccess.access) {
                                if (videoAccess.isReadable) viewModel.loadDeviceVideos()
                            }
                            com.npnmusic.app.ui.video.DeviceVideosScreen(
                                videos = deviceVideos,
                                folders = deviceFolders,
                                access = videoAccess.access,
                                isLoading = isDeviceLoading,
                                hasScanned = hasScanned,
                                sort = deviceSort,
                                onSortChange = { deviceSort = it },
                                onRequestAccess = { videoAccess.launchRequest() },
                                onRefresh = { viewModel.loadDeviceVideos() },
                                onPlay = onPlayDeviceVideos,
                                // The top inset is spent by the header below,
                                // so the list must not pay it a second time.
                                contentPadding = PaddingValues(
                                    bottom = listContentPadding.calculateBottomPadding()
                                ),
                                topBar = {
                                    Text(
                                        text = stringResource(R.string.dv_on_this_device),
                                        style = MaterialTheme.typography.headlineSmall,
                                        fontWeight = FontWeight.Bold,
                                        color = MaterialTheme.colorScheme.onBackground,
                                        modifier = Modifier.padding(
                                            start = 20.dp,
                                            end = 20.dp,
                                            top = listContentPadding.calculateTopPadding(),
                                            bottom = 8.dp
                                        )
                                    )
                                },
                                folderTopBar = { title, onBack ->
                                    com.npnmusic.app.ui.video.DeviceFolderTopBar(
                                        title = title,
                                        onBack = onBack,
                                        modifier = Modifier.padding(
                                            top = listContentPadding.calculateTopPadding()
                                        )
                                    )
                                }
                            )
                        } else if (videoMode) {
                            com.npnmusic.app.ui.video.VideoLibraryContent(
                                viewModel = viewModel,
                                onOpenChannel = onOpenChannel,
                                onVideoClick = { video ->
                                    onNavigateToVideoPlayer(video)
                                },
                                onPlayQueue = onPlayVideoQueue,
                                onPlayDeviceVideos = onPlayDeviceVideos,
                                onLoginClick = { showAuthDialog = true },
                                contentPadding = listContentPadding,
                                onEnqueueVideo = onEnqueueVideo,
                                initialPlaylist = viewedVideoPlaylistFromHome,
                                onInitialPlaylistConsumed = { viewedVideoPlaylistFromHome = null },
                                rootListState = videoLibraryScrollState
                            )
                        }
                    }
                }
            }
        } else {
            Box(
                modifier = Modifier.fillMaxSize(),
                contentAlignment = Alignment.Center
            ) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Text(stringResource(R.string.permission_required_title), color = MaterialTheme.colorScheme.onBackground)
                    Spacer(modifier = Modifier.height(16.dp))
                    Button(onClick = { permissionState.launchPermissionRequest() }) {
                        Text(stringResource(R.string.action_grant_permission))
                    }
                }
            }
        }
        
        if (!videoMode && isMusicLoadingMore) {
            Surface(
                modifier = Modifier
                    .align(Alignment.BottomCenter)
                    .padding(bottom = bottomOverlayInset + 10.dp),
                shape = RoundedCornerShape(50),
                color = MaterialTheme.colorScheme.surfaceContainerHigh,
                tonalElevation = 4.dp
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 14.dp, vertical = 8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    CircularProgressIndicator(modifier = Modifier.size(18.dp), strokeWidth = 2.dp)
                    Spacer(Modifier.width(8.dp))
                    Text("Loading more music…", style = MaterialTheme.typography.labelMedium)
                }
            }
        }

        // Playlist Loading Overlay
        if (isPlaylistLoading) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(Color.Black.copy(alpha = 0.5f))
                    .clickable(enabled = false) {}, // Block clicks
                contentAlignment = Alignment.Center
            ) {
                LoadingIndicator(
                    modifier = Modifier.size(48.dp),
                    color = Color.White
                )
            }
        }
        
        // Video Home carries the account avatar, downloads and Settings, so
        // hiding that destination took the only route to them - including the
        // switch that puts Home back. The bar becomes part of the shell in
        // that configuration, above every destination rather than inside one.
        // Opaque, because the lists underneath scroll beneath it.
        // Fades rather than popping, on the same curve the mode cross-fade
        // uses, so leaving video mode does not blink the chrome out a frame
        // before the content underneath it changes.
        androidx.compose.animation.AnimatedVisibility(
            visible = videoShellTopBar,
            enter = androidx.compose.animation.fadeIn(
                androidx.compose.animation.core.tween(220)
            ),
            exit = androidx.compose.animation.fadeOut(
                androidx.compose.animation.core.tween(180)
            ),
            modifier = Modifier.align(Alignment.TopCenter)
        ) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(backgroundColor)
                    .padding(top = statusBarInset)
            ) {
                com.npnmusic.app.ui.video.VideoTopBarSection(
                    onProfileClick = onProfileClick,
                    onSettingsClick = onNavigateToSettings,
                    onDownloadsClick = onNavigateToDownloads,
                    onSearchClick = { selectedTab = 1 },
                    // The bell reports on the Home feed and its sheet belongs
                    // to that screen, so the shell copy leaves it out.
                    onNotificationsClick = onProfileClick,
                    viewModel = viewModel,
                    videoMode = videoMode,
                    onVideoModeToggle = onVideoModeToggle,
                    showModeToggle = showModeToggle,
                    modeToggleState = modeToggleState,
                    showNotifications = false
                )
            }
        }

        // Both navigation variants use the same destinations and interaction
        // contract. Only their Material container and item presentation differ.
        val navBarHaptics = com.npnmusic.app.util.rememberNpnMusicHaptics()
        // NPN MUSIC keeps one consistent five-item navigation bar. Home and
        // Music intentionally point to the two existing feed modes, so the
        // stable Media3/NewPipe playback stack is untouched while the UI feels
        // like the reference app. Shorts opens the existing Shorts player.
        val navTabs = listOf(
            Triple(0, "Home", Pair(Icons.Rounded.Home, Icons.Outlined.Home)),
            Triple(10, "Music", Pair(Icons.Rounded.MusicNote, Icons.Rounded.MusicNote)),
            Triple(11, "Shorts", Pair(Icons.Filled.VideoLibrary, Icons.Outlined.VideoLibrary)),
            Triple(2, "My Files", Pair(Icons.Rounded.Download, Icons.Outlined.LibraryMusic)),
            Triple(4, "Me", Pair(Icons.Filled.Person, Icons.Filled.Person))
        )
        val activeNavId = when {
            selectedTab == 0 && videoMode -> 0
            selectedTab == 0 && !videoMode -> 10
            selectedTab == 2 && !videoMode -> 2
            selectedTab == 4 && !videoMode -> 4
            selectedTab == 11 -> 11
            else -> selectedTab
        }
        val selectNavTab: (Int) -> Unit = { id ->
            when (id) {
                0 -> {
                    if (!videoMode) onVideoModeToggle(true)
                    selectedTab = 0
                }
                10 -> {
                    if (videoMode) onVideoModeToggle(false)
                    selectedTab = 0
                }
                11 -> {
                    // Switch to the dedicated destination first. It owns its
                    // loading lifecycle and opens the player when ready.
                    selectedTab = 11
                    if (shortsFeed.isEmpty()) viewModel.loadShortsFeed()
                }
                2 -> {
                    if (videoMode) onVideoModeToggle(false)
                    selectedTab = 2
                }
                4 -> {
                    if (videoMode) onVideoModeToggle(false)
                    selectedTab = 4
                }
            }
        }

        if (nonExpressiveNavigationBar) {
            NavigationBar(
                modifier = Modifier
                    .align(Alignment.BottomCenter)
                    .fillMaxWidth()
            ) {
                navTabs.forEach { (index, label, icons) ->
                    val selected = activeNavId == index
                    val (filledIcon, outlinedIcon) = icons
                    NavigationBarItem(
                        modifier = Modifier.weight(1f),
                        selected = selected,
                        onClick = { selectNavTab(index) },
                        icon = {
                            Icon(
                                imageVector = if (selected) filledIcon else outlinedIcon,
                                contentDescription = label
                            )
                        },
                        label = { Text(label) }
                    )
                }
            }
        } else {
            HorizontalFloatingToolbar(
                expanded = true,
                scrollBehavior = floatingToolbarScrollBehavior,
                modifier = Modifier
                    .align(Alignment.BottomCenter)
                    .navigationBarsPadding()
                    .padding(bottom = 20.dp),
                content = {
                    navTabs.forEach { (index, label, icons) ->
                        val selected = activeNavId == index
                        val (filledIcon, outlinedIcon) = icons

                        // fastSpatialSpec: snappy expressive motion — StiffnessLow
                        // springs took ~1s to settle and felt sluggish here.
                        val animatedPadding by androidx.compose.animation.core.animateDpAsState(
                            targetValue = if (selected) 20.dp else 12.dp,
                            animationSpec = MaterialTheme.motionScheme.fastSpatialSpec(),
                            label = "padding"
                        )

                        val animatedContainerColor by androidx.compose.animation.animateColorAsState(
                            targetValue = if (selected) MaterialTheme.colorScheme.primaryContainer else Color.Transparent,
                            animationSpec = androidx.compose.animation.core.tween(durationMillis = 200),
                            label = "containerColor"
                        )

                        val animatedContentColor by androidx.compose.animation.animateColorAsState(
                            targetValue = if (selected) MaterialTheme.colorScheme.onPrimaryContainer else MaterialTheme.colorScheme.onSurfaceVariant,
                            animationSpec = androidx.compose.animation.core.tween(durationMillis = 200),
                            label = "contentColor"
                        )

                        Surface(
                            selected = selected,
                            onClick = { selectNavTab(index) },
                            shape = CircleShape,
                            color = animatedContainerColor,
                            contentColor = animatedContentColor,
                            modifier = Modifier.height(48.dp)
                        ) {
                            Row(
                                modifier = Modifier
                                    .padding(horizontal = animatedPadding)
                                    .animateContentSize(
                                        animationSpec = MaterialTheme.motionScheme.fastSpatialSpec()
                                    ),
                                horizontalArrangement = Arrangement.Center,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Icon(
                                    imageVector = if (selected) filledIcon else outlinedIcon,
                                    contentDescription = label,
                                    modifier = Modifier.size(24.dp)
                                )
                                androidx.compose.animation.AnimatedVisibility(
                                    visible = selected,
                                    enter = androidx.compose.animation.fadeIn() + androidx.compose.animation.expandHorizontally(
                                        animationSpec = MaterialTheme.motionScheme.fastSpatialSpec()
                                    ),
                                    exit = androidx.compose.animation.fadeOut() + androidx.compose.animation.shrinkHorizontally(
                                        animationSpec = MaterialTheme.motionScheme.fastSpatialSpec()
                                    )
                                ) {
                                    Row(verticalAlignment = Alignment.CenterVertically) {
                                        Spacer(modifier = Modifier.width(8.dp))
                                        Text(
                                            text = label,
                                            style = MaterialTheme.typography.labelLarge,
                                            fontWeight = FontWeight.Bold,
                                            maxLines = 1
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            )
        }

        // Expandable Player (Mini <-> Full Screen)
        ExpandablePlayer(
            isExpanded = showPlayerSheet,
            onExpandChange = { showPlayerSheet = it },
            currentSong = currentSong,
            isPlaying = isPlaying,
            isBuffering = isBuffering,
            playWhenReady = playWhenReady,
            progress = progressFraction,
            duration = playerViewModel.duration.collectAsState().value,
            onPlayPauseClick = { playerViewModel.togglePlayPause() },
            onNextClick = { playerViewModel.skipToNext() },
            viewModel = playerViewModel,
            ambientBackground = ambientBackground,
            artworkColors = playerArtworkColors,
            playerStyle = playerStyle,
            onPlayerStyleChange = onPlayerStyleChange,
            collapsedBottomSpacing = miniPlayerCollapsedSpacing,
            collapsedFollowOffsetPx = miniPlayerFollowOffsetPx,
            onArtistClick = { artistName ->
                // Collapse player and navigate to Library tab to show artist
                showPlayerSheet = false
                viewedArtistFromPlayer = artistName
                selectedTab = 2 // Library tab
            },
            onAlbumClick = { albumName ->
                showPlayerSheet = false
                viewedAlbumFromPlayer = albumName
                selectedTab = 2 // Library tab
            },
            modifier = Modifier.align(Alignment.BottomCenter)
        )
        
    }
    }
}

@OptIn(ExperimentalMaterial3ExpressiveApi::class)
@Composable
fun YourMixContent(
    songs: List<Song>,
    /**
     * First load with nothing to show yet. The screen still renders in full;
     * only the sections that are actually waiting on data are replaced by
     * placeholders of the same size.
     */
    isInitialLoading: Boolean = false,
    /** Local play history for the "Jump back in" rail. Empty for a new user. */
    recentlyPlayed: List<Song> = emptyList(),
    onRecentClick: (Song) -> Unit = {},
    /**
     * Carousels on a vertically-scrolling page need a way to reach every item
     * without scrolling sideways; this backs the arrow button in each header.
     * The Library tab is that page - it renders the same [songs] list
     * vertically, plus its own recently-played rail.
     */
    onShowAllInLibrary: () -> Unit = {},
    onSongClick: (Song) -> Unit,
    onSongLongPress: ((Song) -> Unit)? = null,
    onPlayClick: () -> Unit,
    onProfileClick: () -> Unit,
    onSettingsClick: () -> Unit,
    onDownloadsClick: () -> Unit = {},
    onSearchClick: () -> Unit = {},
    isDarkMode: Boolean,
    contentPadding: PaddingValues,
    viewModel: HomeViewModel,
    excludedFolders: Set<String> = emptySet(),
    manualScan: Boolean = false,
    videoMode: Boolean = false,
    onVideoModeToggle: (Boolean) -> Unit = {},
    showModeToggle: Boolean = true,
    modeToggleState: MusicVideoToggleState = rememberMusicVideoToggleState(videoMode),
    /** Hoisted by HomeScreen: survives tab switches, reachable by the nav bar. */
    listState: LazyListState = rememberLazyListState()
) {
    val backgroundColor = MaterialTheme.colorScheme.background
    val textColor = MaterialTheme.colorScheme.onBackground

    val isRefreshing by viewModel.isLoading.collectAsState()

    // Do not leave an infinite transition running behind the loaded Home.
    // Reading its value here invalidates this whole composition on every
    // animation frame, which made ordinary vertical scrolling compete with an
    // invisible skeleton pulse. One pulse is still shared while placeholders
    // are actually on screen.
    val skeletonAlpha = if (isInitialLoading) {
        com.npnmusic.app.ui.components.rememberSkeletonAlpha()
    } else {
        1f
    }

    ExpressivePullToRefresh(
        // The refresh spinner is for a refresh the user asked for. On first
        // load the placeholders already say "loading", and showing both reads
        // as two competing indicators.
        isRefreshing = isRefreshing && !isInitialLoading,
        onRefresh = { viewModel.refresh(excludedFolders, manualScan) },
        modifier = Modifier.fillMaxSize()
    ) {
        LazyColumn(
            state = listState,
            modifier = Modifier
                .fillMaxSize()
                .background(backgroundColor),
            contentPadding = contentPadding
        ) {
            item { 
                var visible by remember { mutableStateOf(false) }
                LaunchedEffect(Unit) { visible = true }
                Box(Modifier.graphicsLayer {
                    alpha = if (visible) 1f else 0f
                    translationY = if (visible) 0f else -20f
                }.animateContentSize()) {
                    TopBarSection(onProfileClick = onProfileClick, onSettingsClick = onSettingsClick, onDownloadsClick = onDownloadsClick, onSearchClick = onSearchClick, isDarkMode = isDarkMode, viewModel = viewModel, videoMode = videoMode, onVideoModeToggle = onVideoModeToggle, showModeToggle = showModeToggle, modeToggleState = modeToggleState)
                }
            }
            
            item {
                MusicCategoryChips(onSearchClick = onSearchClick)
            }

            item { 
                var visible by remember { mutableStateOf(false) }
                LaunchedEffect(Unit) { kotlinx.coroutines.delay(100); visible = true }
                Box(Modifier.graphicsLayer {
                    alpha = if (visible) 1f else 0f
                    translationY = if (visible) 0f else 40f
                }) {
                    HeroSection(
                        songs = songs,
                        onPlayClick = onPlayClick,
                        isDarkMode = isDarkMode,
                        isLoading = isInitialLoading,
                        skeletonAlpha = skeletonAlpha
                    )
                }
            }

            item {
                if (isInitialLoading) {
                    OrganicSongLayoutSkeleton(skeletonAlpha = skeletonAlpha)
                } else if (songs.isNotEmpty()) {
                    var visible by remember { mutableStateOf(false) }
                    LaunchedEffect(Unit) { kotlinx.coroutines.delay(200); visible = true }
                    Box(Modifier.graphicsLayer {
                        alpha = if (visible) 1f else 0f
                        scaleX = if (visible) 1f else 0.9f
                        scaleY = if (visible) 1f else 0.9f
                    }) {
                        OrganicSongLayout(
                            songs = songs,
                            onSongClick = onSongClick,
                            onSongLongPress = onSongLongPress
                        )
                    }
                }
            }
            
            item {
                var visible by remember { mutableStateOf(false) }
                LaunchedEffect(Unit) { kotlinx.coroutines.delay(300); visible = true }
                Column(Modifier.graphicsLayer {
                    alpha = if (visible) 1f else 0f
                    translationY = if (visible) 0f else 30f
                }) {
                    Spacer(modifier = Modifier.height(32.dp))
                    if (isInitialLoading) {
                        HomeCarouselSkeleton(
                            title = stringResource(R.string.home_section_recent_albums),
                            itemWidth = 200.dp,
                            itemHeight = 240.dp,
                            skeletonAlpha = skeletonAlpha
                        )
                    } else {
                        RecentAlbumsSection(
                            songs = songs,
                            onSongClick = onSongClick,
                            onSongLongPress = onSongLongPress,
                            isDarkMode = isDarkMode,
                            onShowAll = onShowAllInLibrary
                        )
                    }
                }
            }
            
            item {
                var visible by remember { mutableStateOf(false) }
                LaunchedEffect(Unit) { kotlinx.coroutines.delay(400); visible = true }
                Column(Modifier.graphicsLayer {
                    alpha = if (visible) 1f else 0f
                    translationY = if (visible) 0f else 30f
                }) {
                    if (isInitialLoading) {
                        Spacer(modifier = Modifier.height(24.dp))
                        HomeCarouselSkeleton(
                            title = stringResource(R.string.home_section_jump_back_in),
                            itemWidth = 140.dp,
                            itemHeight = 140.dp,
                            captionLines = true,
                            skeletonAlpha = skeletonAlpha
                        )
                    } else if (recentlyPlayed.isNotEmpty()) {
                        // Nothing to resume for a brand new user, and an empty
                        // "Jump back in" is worse than no section at all.
                        Spacer(modifier = Modifier.height(24.dp))
                        JumpBackInSection(
                            songs = recentlyPlayed,
                            onSongClick = onRecentClick,
                            onSongLongPress = onSongLongPress,
                            onShowAll = onShowAllInLibrary
                        )
                    }
                }
            }
            item { Spacer(modifier = Modifier.height(32.dp)) }
        }
    }
}

@OptIn(ExperimentalMaterial3ExpressiveApi::class)
@Composable
fun TopBarSection(
    onProfileClick: () -> Unit,
    onSettingsClick: () -> Unit,
    onDownloadsClick: () -> Unit = {},
    onSearchClick: () -> Unit = {},
    isDarkMode: Boolean,
    viewModel: HomeViewModel,
    videoMode: Boolean = false,
    onVideoModeToggle: (Boolean) -> Unit = {},
    showModeToggle: Boolean = true,
    modeToggleState: MusicVideoToggleState = rememberMusicVideoToggleState(videoMode)
) {
    var typedCount by remember { mutableIntStateOf(0) }
    var deleting by remember { mutableStateOf(false) }
    val brand = "NPN MUSIC"

    LaunchedEffect(Unit) {
        while (true) {
            if (!deleting) {
                if (typedCount < brand.length) {
                    typedCount++
                    delay(105)
                } else {
                    delay(1100)
                    deleting = true
                }
            } else {
                if (typedCount > 0) {
                    typedCount--
                    delay(65)
                } else {
                    deleting = false
                    delay(350)
                }
            }
        }
    }

    val brandText = brand.take(typedCount)
    val purpleGradient = Brush.linearGradient(
        colors = listOf(
            Color(0xFF7C3AED),
            Color(0xFF9333EA),
            Color(0xFFC026D3),
        )
    )

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 14.dp, vertical = 10.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Surface(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(30.dp),
            color = Color.Transparent,
            tonalElevation = 5.dp,
            shadowElevation = 5.dp,
        ) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(purpleGradient)
                    .padding(horizontal = 16.dp, vertical = 15.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(11.dp)
                ) {
                    Surface(
                        modifier = Modifier
                            .size(48.dp)
                            .clip(CircleShape)
                            .clickable(onClick = onProfileClick),
                        shape = CircleShape,
                        color = Color.White.copy(alpha = 0.16f),
                        border = androidx.compose.foundation.BorderStroke(1.dp, Color.White.copy(alpha = 0.25f)),
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Icon(
                                imageVector = Icons.Rounded.MusicNote,
                                contentDescription = "NPN MUSIC",
                                tint = Color.White,
                                modifier = Modifier.size(25.dp)
                            )
                        }
                    }

                    Column(modifier = Modifier.weight(1f)) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Text(
                                text = brandText,
                                color = Color.White,
                                style = MaterialTheme.typography.titleLarge.copy(
                                    fontWeight = FontWeight.ExtraBold,
                                    letterSpacing = (-0.65).sp
                                ),
                                maxLines = 1,
                            )
                            Box(
                                modifier = Modifier
                                    .padding(start = 2.dp)
                                    .width(2.dp)
                                    .height(20.dp)
                                    .background(Color.White.copy(alpha = 0.9f), RoundedCornerShape(2.dp))
                            )
                        }
                        Text(
                            text = if (videoMode) "Watch • Discover • Repeat" else "Feel the music • Your way",
                            color = Color.White.copy(alpha = 0.78f),
                            style = MaterialTheme.typography.labelMedium,
                            maxLines = 1,
                        )
                    }

                    if (showModeToggle) {
                        Surface(
                            shape = RoundedCornerShape(18.dp),
                            color = Color.White.copy(alpha = 0.13f),
                        ) {
                            MusicVideoToggle(
                                videoMode = videoMode,
                                onVideoModeChange = onVideoModeToggle,
                                state = modeToggleState
                            )
                        }
                    }

                    IconButton(
                        onClick = onSettingsClick,
                        modifier = Modifier
                            .size(44.dp)
                            .background(Color.White.copy(alpha = 0.12f), CircleShape)
                    ) {
                        Icon(
                            Icons.Rounded.Settings,
                            contentDescription = "Settings",
                            tint = Color.White
                        )
                    }
                }
            }
        }

        Surface(
            modifier = Modifier
                .fillMaxWidth()
                .height(56.dp)
                .clip(RoundedCornerShape(21.dp))
                .clickable(onClick = onSearchClick),
            shape = RoundedCornerShape(21.dp),
            color = MaterialTheme.colorScheme.surfaceContainerHigh,
            tonalElevation = 2.dp,
        ) {
            Row(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(horizontal = 15.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Surface(
                    modifier = Modifier.size(36.dp),
                    shape = CircleShape,
                    color = Color(0xFF8B5CF6).copy(alpha = if (isDarkMode) 0.20f else 0.13f),
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(
                            Icons.Outlined.Search,
                            contentDescription = null,
                            tint = Color(0xFF8B5CF6),
                            modifier = Modifier.size(19.dp)
                        )
                    }
                }
                Spacer(Modifier.width(11.dp))
                Text(
                    text = if (videoMode) "Search videos, channels or playlists" else "Search songs, artists, albums or mixes",
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.Medium),
                    maxLines = 1,
                    overflow = androidx.compose.ui.text.style.TextOverflow.Ellipsis,
                    modifier = Modifier.weight(1f),
                )
                Surface(
                    modifier = Modifier.size(34.dp),
                    shape = CircleShape,
                    color = Color(0xFF8B5CF6).copy(alpha = 0.12f),
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(
                            Icons.AutoMirrored.Rounded.ArrowForward,
                            contentDescription = null,
                            tint = Color(0xFF8B5CF6),
                            modifier = Modifier.size(18.dp),
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun MusicCategoryChips(onSearchClick: () -> Unit) {
    val labels = listOf("All", "Music", "Albums", "Mixes", "Jukebox")
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .horizontalScroll(rememberScrollState())
            .padding(horizontal = 20.dp, vertical = 4.dp),
        horizontalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        labels.forEachIndexed { index, label ->
            Surface(
                modifier = Modifier.clickable(onClick = if (index == 0) ({}) else onSearchClick),
                shape = RoundedCornerShape(22.dp),
                color = if (index == 0) MaterialTheme.colorScheme.onSurface else MaterialTheme.colorScheme.surface,
                border = if (index == 0) null else androidx.compose.foundation.BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                tonalElevation = if (index == 0) 0.dp else 1.dp
            ) {
                Text(
                    text = label,
                    color = if (index == 0) MaterialTheme.colorScheme.background else MaterialTheme.colorScheme.onSurface,
                    style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold),
                    modifier = Modifier.padding(horizontal = 18.dp, vertical = 10.dp)
                )
            }
        }
    }
}


@OptIn(ExperimentalMaterial3ExpressiveApi::class)
@Composable
fun HeroSection(
    songs: List<Song>,
    onPlayClick: () -> Unit,
    isDarkMode: Boolean = false,
    isLoading: Boolean = false,
    skeletonAlpha: Float = com.npnmusic.app.ui.components.rememberSkeletonAlpha()
) {
    val song = songs.firstOrNull()
    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 20.dp, vertical = 12.dp)
            .height(185.dp)
            .clip(RoundedCornerShape(22.dp))
            .clickable(enabled = song != null, onClick = onPlayClick),
        shape = RoundedCornerShape(22.dp),
        color = MaterialTheme.colorScheme.surfaceVariant,
        shadowElevation = 4.dp
    ) {
        Box {
            if (song != null) {
                AsyncImage(
                    model = song.highResThumbnailUrl ?: song.thumbnailUrl ?: song.albumArtUri,
                    contentDescription = song.title,
                    modifier = Modifier.fillMaxSize(),
                    contentScale = ContentScale.Crop
                )
                Box(Modifier.fillMaxSize().background(Color.Black.copy(alpha = 0.36f)))
                Column(
                    modifier = Modifier.fillMaxSize().padding(18.dp),
                    verticalArrangement = Arrangement.Bottom
                ) {
                    Text(
                        text = song.title,
                        color = Color.White,
                        style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.ExtraBold),
                        maxLines = 2,
                        overflow = androidx.compose.ui.text.style.TextOverflow.Ellipsis
                    )
                    Text(
                        text = song.artist,
                        color = Color.White.copy(alpha = 0.88f),
                        style = MaterialTheme.typography.bodyMedium,
                        maxLines = 1,
                        overflow = androidx.compose.ui.text.style.TextOverflow.Ellipsis
                    )
                }
                FilledIconButton(
                    onClick = onPlayClick,
                    modifier = Modifier.align(Alignment.BottomEnd).padding(14.dp),
                    colors = IconButtonDefaults.filledIconButtonColors(containerColor = MaterialTheme.colorScheme.primary)
                ) {
                    Icon(Icons.Default.PlayArrow, contentDescription = "Play")
                }
            } else {
                Box(Modifier.fillMaxSize().background(MaterialTheme.colorScheme.surfaceVariant))
            }
        }
    }
}


/**
 * [OrganicSongLayout] with the artwork not yet loaded: the same rotated pill
 * and two circles, at the same sizes and offsets, so the collage does not
 * rearrange itself when the songs arrive.
 */
@Composable
private fun OrganicSongLayoutSkeleton(
    skeletonAlpha: Float
) {
    BoxWithConstraints(
        modifier = Modifier
            .fillMaxWidth()
            .height(480.dp)
    ) {
        if (maxWidth <= 0.dp || maxHeight <= 0.dp) return@BoxWithConstraints

        val boxWidth = maxWidth
        val boxHeight = maxHeight

        com.npnmusic.app.ui.components.SkeletonBox(
            modifier = Modifier
                .width(260.dp)
                .height(500.dp)
                .align(Alignment.Center)
                .offset(x = 0.dp, y = 30.dp)
                .graphicsLayer { rotationZ = 30f },
            shape = RoundedCornerShape(50),
            alpha = skeletonAlpha
        )

        com.npnmusic.app.ui.components.SkeletonBox(
            modifier = Modifier
                .size(boxWidth * 0.29f)
                .align(Alignment.TopStart)
                .offset(x = boxWidth * 0.04f, y = boxHeight * 0.05f)
                .graphicsLayer { rotationZ = -10f },
            shape = CircleShape,
            alpha = skeletonAlpha
        )

        com.npnmusic.app.ui.components.SkeletonBox(
            modifier = Modifier
                .size(boxWidth * 0.26f)
                .align(Alignment.BottomEnd)
                .offset(x = boxWidth * (-0.05f), y = 0.dp)
                .graphicsLayer { rotationZ = 5f },
            shape = CircleShape,
            alpha = skeletonAlpha
        )
    }
}

/**
 * Stand-in for one of the home carousels. The section title is real - it never
 * depended on the data - and only the cards are placeholders.
 *
 * A plain Row rather than a carousel: the M3 carousels are driven by an item
 * count and a scroll state that would be thrown away a moment later, and the
 * user cannot meaningfully scroll placeholders anyway.
 */
@Composable
private fun HomeCarouselSkeleton(
    title: String,
    itemWidth: Dp,
    itemHeight: Dp,
    skeletonAlpha: Float,
    /** Quick Picks puts a title/artist under each card; Recent Albums does not. */
    captionLines: Boolean = false
) {
    Column(modifier = Modifier.fillMaxWidth()) {
        Text(
            text = title,
            style = MaterialTheme.typography.headlineSmall,
            color = MaterialTheme.colorScheme.onSurface,
            modifier = Modifier.padding(horizontal = 20.dp, vertical = 8.dp)
        )

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .horizontalScroll(rememberScrollState(), enabled = false)
                .padding(horizontal = 20.dp),
            horizontalArrangement = Arrangement.spacedBy(if (captionLines) 12.dp else 8.dp)
        ) {
            repeat(4) {
                Column(modifier = Modifier.width(itemWidth)) {
                    com.npnmusic.app.ui.components.SkeletonBox(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(itemHeight),
                        // Matches the M3 carousel item radius the real cards use
                        shape = RoundedCornerShape(28.dp),
                        alpha = skeletonAlpha
                    )
                    if (captionLines) {
                        Spacer(modifier = Modifier.height(10.dp))
                        com.npnmusic.app.ui.components.SkeletonTextLine(
                            width = itemWidth * 0.85f,
                            height = 12.dp,
                            alpha = skeletonAlpha
                        )
                        Spacer(modifier = Modifier.height(6.dp))
                        com.npnmusic.app.ui.components.SkeletonTextLine(
                            width = itemWidth * 0.55f,
                            height = 10.dp,
                            alpha = skeletonAlpha
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun OrganicSongLayout(
    songs: List<Song>,
    onSongClick: (Song) -> Unit,
    onSongLongPress: ((Song) -> Unit)? = null
) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 20.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth().padding(top = 8.dp, bottom = 8.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Text("Quick picks", style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.ExtraBold))
            TextButton(onClick = { songs.firstOrNull()?.let(onSongClick) }) { Text("See all") }
        }
        val pairs = songs.take(10).chunked(2)
        pairs.forEach { pair ->
            Row(
                modifier = Modifier.fillMaxWidth().padding(vertical = 5.dp),
                horizontalArrangement = Arrangement.spacedBy(18.dp)
            ) {
                pair.forEach { song ->
                    MusicQuickPickRow(
                        song = song,
                        onClick = { onSongClick(song) },
                        onLongPress = onSongLongPress?.let { callback -> { callback(song) } },
                        modifier = Modifier.weight(1f)
                    )
                }
                if (pair.size == 1) Spacer(Modifier.weight(1f))
            }
        }
    }
}

@Composable
private fun MusicQuickPickRow(
    song: Song,
    onClick: () -> Unit,
    onLongPress: (() -> Unit)?,
    modifier: Modifier = Modifier
) {
    Row(
        modifier = modifier
            .height(70.dp)
            .combinedClickable(onClick = onClick, onLongClick = onLongPress),
        verticalAlignment = Alignment.CenterVertically
    ) {
        AsyncImage(
            model = song.highResThumbnailUrl ?: song.thumbnailUrl ?: song.albumArtUri,
            contentDescription = song.title,
            modifier = Modifier.size(62.dp).clip(RoundedCornerShape(10.dp)),
            contentScale = ContentScale.Crop
        )
        Column(Modifier.weight(1f).padding(start = 10.dp)) {
            Text(song.title, style = MaterialTheme.typography.bodyLarge.copy(fontWeight = FontWeight.Bold), maxLines = 1, overflow = androidx.compose.ui.text.style.TextOverflow.Ellipsis)
            Text(song.artist, style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.SemiBold), color = MaterialTheme.colorScheme.onSurfaceVariant, maxLines = 1, overflow = androidx.compose.ui.text.style.TextOverflow.Ellipsis)
        }
        Icon(Icons.Rounded.Download, contentDescription = "Download", tint = MaterialTheme.colorScheme.onSurfaceVariant, modifier = Modifier.size(22.dp))
    }
}


@OptIn(ExperimentalMaterial3ExpressiveApi::class)
@Composable
fun SearchContent(
    songs: List<Song>,
    onSongClick: (Song) -> Unit,
    onPlayQueue: (List<Song>, Song?) -> Unit = { _, song -> song?.let { onSongClick(it) } },
    onPlayRadio: (Song) -> Unit = { song -> onPlayQueue(listOf(song), song) },
    onVideoClick: (VideoItem) -> Unit = {},
    /**
     * Play a playlist found through search as a queue. Null falls back to
     * [onVideoClick], which plays the tapped video alone.
     */
    onPlayVideoQueue: ((com.npnmusic.app.data.VideoQueue) -> Unit)? = null,
    onEnqueueVideo: ((com.npnmusic.app.data.VideoItem, Boolean) -> Unit)? = null,
    onProfileClick: () -> Unit = {},
    /** Open a creator's page, from a Channels result or the long-press sheet. */
    onOpenChannel: (String) -> Unit = {},
    contentPadding: PaddingValues,
    viewModel: HomeViewModel,
    isDarkMode: Boolean,
    videoMode: Boolean = false,
    localOnly: Boolean = false,
    onSongLongPress: ((Song) -> Unit)? = null,
    requestInitialFocus: Boolean = true,
    /** Hoisted by HomeScreen: survives tab switches, reachable by the nav bar. */
    listState: LazyListState = rememberLazyListState()
) {
    var viewedPlaylist by remember { mutableStateOf<com.npnmusic.app.data.PlaylistDisplayItem?>(null) }
    var viewedArtist by remember { mutableStateOf<com.npnmusic.app.data.ArtistItem?>(null) }
    var viewedVideoPlaylist by remember { mutableStateOf<com.npnmusic.app.data.VideoPlaylist?>(null) }

    val currentScreen = when {
        viewedVideoPlaylist != null -> "videoPlaylist"
        viewedPlaylist != null -> "playlist"
        viewedArtist != null -> "artist"
        else -> "search"
    }

    // Expressive motion physics for screen pushes/pops
    val searchNavSpatialSpec = MaterialTheme.motionScheme.defaultSpatialSpec<androidx.compose.ui.unit.IntOffset>()
    val searchNavEffectsSpec = MaterialTheme.motionScheme.defaultEffectsSpec<Float>()
    // Playlist/album is the deepest layer (search -> artist -> album), so it
    // pops first; backing out of an album returns to the artist page. Only the
    // last step out is previewed: popping an album back to the artist reveals
    // another child, not the search screen underneath.
    com.npnmusic.app.ui.components.PredictiveBackStack(
        childOpen = currentScreen != "search",
        onBack = {
            when {
                viewedVideoPlaylist != null -> viewedVideoPlaylist = null
                viewedPlaylist != null -> viewedPlaylist = null
                viewedArtist != null -> viewedArtist = null
            }
        },
        previewable = listOfNotNull(viewedVideoPlaylist, viewedPlaylist, viewedArtist).size == 1,
        background = {
            com.npnmusic.app.ui.search.SearchScreen(
                songs = songs,
                onSongClick = onSongClick,
                onPlayQueue = onPlayQueue,
                onPlayRadio = onPlayRadio,
                onVideoClick = onVideoClick,
                onArtistClick = { artistItem -> viewedArtist = artistItem },
                onAlbumClick = { albumItem -> viewedPlaylist = albumItem },
                onPlaylistClick = { playlistItem -> viewedPlaylist = playlistItem },
                onVideoPlaylistClick = { videoPlaylist ->
                    viewModel.loadPlaylistVideos(videoPlaylist.playlistId)
                    viewedVideoPlaylist = videoPlaylist
                },
                onProfileClick = onProfileClick,
                onEnqueueVideo = onEnqueueVideo,
                onOpenChannel = onOpenChannel,
                onSongLongPress = onSongLongPress,
                contentPadding = contentPadding,
                viewModel = viewModel,
                isDarkMode = isDarkMode,
                videoMode = videoMode,
                localOnly = localOnly,
                requestInitialFocus = requestInitialFocus,
                listState = listState
            )
        }
    ) { committedByGesture ->
    androidx.compose.animation.AnimatedContent(
        targetState = currentScreen,
        label = "SearchNav",
        transitionSpec = {
            val content = when {
                // The finger already performed this exit.
                committedByGesture ->
                    androidx.compose.animation.EnterTransition.None togetherWith
                        androidx.compose.animation.ExitTransition.None
                targetState != "search" ->
                    // Push (Going deeper)
                    (androidx.compose.animation.slideInHorizontally(animationSpec = searchNavSpatialSpec) { width -> width } +
                            androidx.compose.animation.fadeIn(animationSpec = searchNavEffectsSpec)) togetherWith
                            (androidx.compose.animation.slideOutHorizontally(animationSpec = searchNavSpatialSpec) { width -> -width / 3 } +
                                    androidx.compose.animation.fadeOut(animationSpec = searchNavEffectsSpec))
                else ->
                    // Pop (Going back). The search screen is underneath and
                    // staying put, so the child carries the whole movement.
                    androidx.compose.animation.fadeIn(animationSpec = searchNavEffectsSpec) togetherWith
                            (androidx.compose.animation.slideOutHorizontally(animationSpec = searchNavSpatialSpec) { width -> width } +
                                    androidx.compose.animation.fadeOut(animationSpec = searchNavEffectsSpec))
            }
            // The search state of this layer is empty, so the default
            // SizeTransform would animate the container between nothing and
            // full screen and clip the child to it on the way.
            content using androidx.compose.animation.SizeTransform(clip = false) { _, _ ->
                androidx.compose.animation.core.snap()
            }
        }
    ) { screen ->
        when (screen) {
            "artist" -> {
                 viewedArtist?.let { artistItem ->
                    com.npnmusic.app.ui.artist.ArtistScreen(
                        artistName = artistItem.name,
                        artistId = artistItem.id,
                        songs = emptyList(), // We let the screen fetch songs via viewModel
                        onBack = { viewedArtist = null },
                        onPlayQueue = onPlayQueue,
                        onSongClick = onSongClick,
                        onAlbumClick = { album, albumSongs ->
                             // Optional: Handle playing album from artist screen
                             onPlayQueue(albumSongs, null)
                        },
                        onOpenAlbum = { albumItem -> viewedPlaylist = albumItem },
                        viewModel = viewModel,
                        onSongLongPress = onSongLongPress,
                        onOpenChannel = onOpenChannel
                    )
                }
            }

            "playlist" -> {
                 viewedPlaylist?.let { playlist ->
                    com.npnmusic.app.ui.library.PlaylistDetailScreen(
                        playlist = playlist,
                        onBack = { viewedPlaylist = null },
                        onPlayQueue = onPlayQueue,
                        viewModel = viewModel,
                        onSongLongPress = onSongLongPress
                    )
                }
            }

            "videoPlaylist" -> {
                viewedVideoPlaylist?.let { playlist ->
                    com.npnmusic.app.ui.video.VideoPlaylistDetail(
                        playlist = playlist,
                        viewModel = viewModel,
                        onVideoClick = onVideoClick,
                        onBack = { viewedVideoPlaylist = null },
                        contentPadding = contentPadding,
                        // Search results aren't the user's own playlists
                        allowRemove = false,
                        onPlayQueue = onPlayVideoQueue,
                        onEnqueueVideo = onEnqueueVideo
                    )
                }
            }
            // Search lives underneath now; this layer is empty over it, and
            // full size so both states measure the same.
            else -> Spacer(Modifier.fillMaxSize())
        }
    }
    }
}

@OptIn(ExperimentalMaterial3ExpressiveApi::class)
@Composable
fun RecentAlbumsSection(
    songs: List<Song>,
    onSongClick: (Song) -> Unit,
    onSongLongPress: ((Song) -> Unit)? = null,
    isDarkMode: Boolean = true,
    onShowAll: (() -> Unit)? = null
) {
    if (songs.isEmpty()) return

    val cardBgColor = MaterialTheme.colorScheme.surfaceContainerHigh

    // We need at least one large, one medium, one small for full effect,
    // but the component handles fewer items gracefully.
    val state = rememberCarouselState { songs.size }

    Column(modifier = Modifier.fillMaxWidth()) {
        HomeSectionHeader(title = stringResource(R.string.home_section_recent_albums), onShowAll = onShowAll)

        HorizontalMultiBrowseCarousel(
            state = state,
            preferredItemWidth = 200.dp,
            itemSpacing = 8.dp,
            contentPadding = PaddingValues(horizontal = 20.dp),
            modifier = Modifier
                .fillMaxWidth()
                .height(240.dp)
        ) { index ->
            val song = songs[index]
            Box(
                modifier = Modifier
                    // 28dp is the M3 carousel item radius; shapes.medium (12dp)
                    // made these read as generic cards.
                    .maskClip(RoundedCornerShape(28.dp))
                    .background(cardBgColor)
                    .songRowClick(
                        onClick = { onSongClick(song) },
                        onLongClick = onSongLongPress?.let { press -> { press(song) } }
                    )
            ) {
                if (song.albumArtUri != null || song.thumbnailUrl != null) {
                    AsyncImage(
                        model = song.highResThumbnailUrl ?: song.albumArtUri ?: song.thumbnailUrl,
                        contentDescription = song.title,
                        modifier = Modifier.fillMaxSize(),
                        contentScale = ContentScale.Crop
                    )
                } else {
                    Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                         Icon(
                            imageVector = Icons.Rounded.MusicNote,
                            contentDescription = null,
                            tint = Color.Gray,
                            modifier = Modifier.size(32.dp)
                        )
                    }
                }
            }
        }
    }
}

/**
 * Section header for a horizontal shelf: the title, plus the arrow button
 * Material requires so every item is reachable without scrolling sideways.
 *
 * [onShowAll] is nullable because the arrow is only honest when there is
 * somewhere fuller to go.
 */
@OptIn(ExperimentalMaterial3ExpressiveApi::class)
@Composable
private fun HomeSectionHeader(
    title: String,
    onShowAll: (() -> Unit)? = null
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(start = 20.dp, end = 8.dp, top = 8.dp, bottom = 8.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            text = title,
            style = MaterialTheme.typography.headlineSmall,
            color = MaterialTheme.colorScheme.onSurface,
            modifier = Modifier.weight(1f)
        )
        if (onShowAll != null) {
            // Default size on purpose: M3's own 40dp container carries a 48dp
            // touch target, and pinning it smaller would break that.
            FilledTonalIconButton(
                onClick = onShowAll,
                shapes = IconButtonDefaults.shapes()
            ) {
                Icon(
                    imageVector = Icons.AutoMirrored.Rounded.ArrowForward,
                    contentDescription = stringResource(R.string.cd_show_all, title),
                    modifier = Modifier.size(20.dp)
                )
            }
        }
    }
}

/** Square artwork edge, and the rail's item width. */
private val ARTWORK_SIZE = 140.dp

/** Space between artwork and the first caption line. */
private val CAPTION_GAP = 8.dp

/**
 * The user's own play history, newest first - the "resume what you were doing"
 * rail. Distinct from the mix above it on purpose: this is the one section on
 * the screen that is not a recommendation.
 *
 * A LazyRow of cards, not a carousel. Both M3 carousel layouts mask their items
 * to a shrinking rect at the container edges, and that mask covers the whole
 * item - so captions under the artwork get sliced mid-word ("Let Down" renders
 * as "et Down"). Material's own guidance points here: if carousel items need
 * real text, use a series of cards instead. Recent Albums above keeps the
 * carousel because its items are pure artwork with nothing to clip.
 */
@Composable
fun JumpBackInSection(
    songs: List<Song>,
    onSongClick: (Song) -> Unit,
    onSongLongPress: ((Song) -> Unit)? = null,
    onShowAll: (() -> Unit)? = null
) {
    if (songs.isEmpty()) return

    val textColor = MaterialTheme.colorScheme.onSurface
    val secondaryTextColor = MaterialTheme.colorScheme.onSurfaceVariant
    val cardBgColor = MaterialTheme.colorScheme.surfaceContainerHigh

    Column(modifier = Modifier.fillMaxWidth()) {
        HomeSectionHeader(title = stringResource(R.string.home_section_jump_back_in), onShowAll = onShowAll)

        LazyRow(
            modifier = Modifier.fillMaxWidth(),
            contentPadding = PaddingValues(horizontal = 20.dp),
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            items(songs, key = { "recent_${it.id}" }) { song ->
                // No clip on this column: a rounded clip here is what rounds
                // the corners off the caption text underneath the artwork.
                // Only the artwork itself gets a shape.
                Column(
                    modifier = Modifier
                        .width(ARTWORK_SIZE)
                        .songRowClick(
                            onClick = { onSongClick(song) },
                            onLongClick = onSongLongPress?.let { press -> { press(song) } }
                        )
                ) {
                    Box(
                        modifier = Modifier
                            .size(ARTWORK_SIZE)
                            .clip(RoundedCornerShape(28.dp))
                            .background(cardBgColor)
                    ) {
                        if (song.albumArtUri != null || song.thumbnailUrl != null) {
                            AsyncImage(
                                model = song.highResThumbnailUrl ?: song.albumArtUri ?: song.thumbnailUrl,
                                contentDescription = song.title,
                                modifier = Modifier.fillMaxSize(),
                                contentScale = ContentScale.Crop
                            )
                        } else {
                            Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                                Icon(
                                    imageVector = Icons.Rounded.MusicNote,
                                    contentDescription = null,
                                    tint = MaterialTheme.colorScheme.onSurfaceVariant,
                                    modifier = Modifier.size(24.dp)
                                )
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(CAPTION_GAP))

                    // No fixed row height: the column wraps its content, so the
                    // captions grow with the user's font scale instead of being
                    // cut off by a hardcoded carousel height.
                    Text(
                        text = song.title.takeIf { it.isNotBlank() && !it.startsWith("Unknown", ignoreCase = true) } ?: stringResource(R.string.untitled_song),
                        maxLines = 1,
                        overflow = androidx.compose.ui.text.style.TextOverflow.Ellipsis,
                        style = MaterialTheme.typography.bodyLarge,
                        color = textColor
                    )
                    Text(
                        text = song.artist.takeIf { it.isNotBlank() && !it.startsWith("Unknown", ignoreCase = true) } ?: stringResource(R.string.unknown_artist),
                        maxLines = 1,
                        overflow = androidx.compose.ui.text.style.TextOverflow.Ellipsis,
                        style = MaterialTheme.typography.labelMedium,
                        color = secondaryTextColor
                    )
                }
            }
        }
    }
}
