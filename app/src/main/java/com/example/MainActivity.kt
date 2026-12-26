package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.BackHandler
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Explore
import androidx.compose.material.icons.outlined.Home
import androidx.compose.material.icons.outlined.Settings
import androidx.compose.material.icons.outlined.VideoLibrary
import androidx.compose.material.icons.rounded.Explore
import androidx.compose.material.icons.rounded.Home
import androidx.compose.material.icons.rounded.Settings
import androidx.compose.material.icons.rounded.VideoLibrary
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.NavigationRail
import androidx.compose.material3.NavigationRailItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.ui.components.MiniPlayerBar
import com.example.ui.screens.ExploreScreen
import com.example.ui.screens.HomeScreen
import com.example.ui.screens.LibraryScreen
import com.example.ui.screens.PlayerScreen
import com.example.ui.screens.SettingsScreen
import com.example.ui.theme.VideoExtraTheme
import com.example.ui.viewmodel.VideoExtraViewModel

private enum class MainTab(
    val labelRes: Int,
    val selectedIcon: ImageVector,
    val unselectedIcon: ImageVector,
    val testTag: String
) {
    HOME(R.string.nav_home, Icons.Rounded.Home, Icons.Outlined.Home, "nav_home"),
    EXPLORE(R.string.nav_explore, Icons.Rounded.Explore, Icons.Outlined.Explore, "nav_explore"),
    LIBRARY(R.string.nav_library, Icons.Rounded.VideoLibrary, Icons.Outlined.VideoLibrary, "nav_library"),
    SETTINGS(R.string.nav_settings, Icons.Rounded.Settings, Icons.Outlined.Settings, "nav_settings")
}

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            val viewModel: VideoExtraViewModel = viewModel()
            val settings by viewModel.userSettings.collectAsStateWithLifecycle()

            VideoExtraTheme(darkTheme = settings.darkThemeEnabled) {
                VideoExtraApp(viewModel = viewModel)
            }
        }
    }
}

@Composable
private fun VideoExtraApp(viewModel: VideoExtraViewModel) {
    var currentTab by rememberSaveable { mutableStateOf(MainTab.HOME) }

    val settings by viewModel.userSettings.collectAsStateWithLifecycle()
    val selectedCategory by viewModel.selectedCategory.collectAsStateWithLifecycle()
    val homeVideos by viewModel.filteredHomeVideos.collectAsStateWithLifecycle()
    val watchLater by viewModel.watchLaterVideos.collectAsStateWithLifecycle()
    val favorites by viewModel.favoriteVideos.collectAsStateWithLifecycle()
    val history by viewModel.historyVideos.collectAsStateWithLifecycle()
    val playlists by viewModel.playlists.collectAsStateWithLifecycle()
    val selectedPlaylistId by viewModel.selectedPlaylistId.collectAsStateWithLifecycle()
    val selectedPlaylistVideos by viewModel.selectedPlaylistVideos.collectAsStateWithLifecycle()
    val exploreState by viewModel.exploreState.collectAsStateWithLifecycle()
    val activeVideo by viewModel.activeVideo.collectAsStateWithLifecycle()
    val isPlayerExpanded by viewModel.isPlayerExpanded.collectAsStateWithLifecycle()
    val activeVideoFlags by viewModel.activeVideoFlags.collectAsStateWithLifecycle()

    if (currentTab != MainTab.HOME && !isPlayerExpanded) {
        BackHandler { currentTab = MainTab.HOME }
    }

    Box(modifier = Modifier.fillMaxSize()) {
        BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
            val useRail = maxWidth >= 600.dp

            if (useRail) {
                Scaffold(
                    contentWindowInsets = WindowInsets.safeDrawing,
                    containerColor = MaterialTheme.colorScheme.background
                ) { innerPadding ->
                    Row(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(innerPadding)
                    ) {
                        NavigationRail(
                            containerColor = MaterialTheme.colorScheme.surface
                        ) {
                            MainTab.entries.forEach { tab ->
                                val selected = currentTab == tab
                                NavigationRailItem(
                                    selected = selected,
                                    onClick = { currentTab = tab },
                                    icon = {
                                        Icon(
                                            imageVector = if (selected) tab.selectedIcon else tab.unselectedIcon,
                                            contentDescription = stringResource(tab.labelRes)
                                        )
                                    },
                                    label = { Text(stringResource(tab.labelRes)) },
                                    modifier = Modifier.testTag(tab.testTag)
                                )
                            }
                        }

                        Column(modifier = Modifier.weight(1f)) {
                            Box(modifier = Modifier.weight(1f)) {
                                TabContent(
                                    currentTab = currentTab,
                                    viewModel = viewModel,
                                    settings = settings,
                                    selectedCategory = selectedCategory,
                                    homeVideos = homeVideos,
                                    watchLater = watchLater,
                                    favorites = favorites,
                                    history = history,
                                    playlists = playlists,
                                    selectedPlaylistId = selectedPlaylistId,
                                    selectedPlaylistVideos = selectedPlaylistVideos,
                                    exploreState = exploreState,
                                    bottomPadding = if (activeVideo != null && !isPlayerExpanded) 76.dp else 12.dp,
                                    onSwitchTab = { currentTab = it }
                                )
                            }
                            if (activeVideo != null && !isPlayerExpanded) {
                                MiniPlayerBar(
                                    video = activeVideo!!,
                                    hdThumbnails = settings.hdThumbnailsEnabled,
                                    onExpand = viewModel::expandPlayer,
                                    onClose = viewModel::closePlayer
                                )
                            }
                        }
                    }
                }
            } else {
                Scaffold(
                    contentWindowInsets = WindowInsets.safeDrawing,
                    containerColor = MaterialTheme.colorScheme.background,
                    bottomBar = {
                        Column(modifier = Modifier.windowInsetsPadding(WindowInsets(0, 0, 0, 0))) {
                            AnimatedVisibility(
                                visible = activeVideo != null && !isPlayerExpanded,
                                enter = slideInVertically { it } + fadeIn(),
                                exit = slideOutVertically { it } + fadeOut()
                            ) {
                                activeVideo?.let { video ->
                                    MiniPlayerBar(
                                        video = video,
                                        hdThumbnails = settings.hdThumbnailsEnabled,
                                        onExpand = viewModel::expandPlayer,
                                        onClose = viewModel::closePlayer
                                    )
                                }
                            }
                            NavigationBar(
                                containerColor = MaterialTheme.colorScheme.surface
                            ) {
                                MainTab.entries.forEach { tab ->
                                    val selected = currentTab == tab
                                    NavigationBarItem(
                                        selected = selected,
                                        onClick = { currentTab = tab },
                                        icon = {
                                            Icon(
                                                imageVector = if (selected) tab.selectedIcon else tab.unselectedIcon,
                                                contentDescription = stringResource(tab.labelRes)
                                            )
                                        },
                                        label = { Text(stringResource(tab.labelRes)) },
                                        colors = NavigationBarItemDefaults.colors(
                                            selectedIconColor = MaterialTheme.colorScheme.primary,
                                            selectedTextColor = MaterialTheme.colorScheme.primary,
                                            indicatorColor = MaterialTheme.colorScheme.primaryContainer
                                        ),
                                        modifier = Modifier.testTag(tab.testTag)
                                    )
                                }
                            }
                        }
                    }
                ) { innerPadding ->
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(innerPadding)
                    ) {
                        TabContent(
                            currentTab = currentTab,
                            viewModel = viewModel,
                            settings = settings,
                            selectedCategory = selectedCategory,
                            homeVideos = homeVideos,
                            watchLater = watchLater,
                            favorites = favorites,
                            history = history,
                            playlists = playlists,
                            selectedPlaylistId = selectedPlaylistId,
                            selectedPlaylistVideos = selectedPlaylistVideos,
                            exploreState = exploreState,
                            bottomPadding = 12.dp,
                            onSwitchTab = { currentTab = it }
                        )
                    }
                }
            }
        }

        // Full-screen embedded player overlay
        AnimatedVisibility(
            visible = activeVideo != null && isPlayerExpanded,
            enter = slideInVertically { it / 2 } + fadeIn(),
            exit = slideOutVertically { it / 2 } + fadeOut()
        ) {
            activeVideo?.let { video ->
                PlayerScreen(
                    video = video,
                    flags = activeVideoFlags,
                    autoplay = settings.autoplayEnabled,
                    hdThumbnails = settings.hdThumbnailsEnabled,
                    playlists = playlists,
                    relatedVideos = viewModel.relatedVideosFor(video),
                    onMinimize = viewModel::minimizePlayer,
                    onClose = viewModel::closePlayer,
                    onToggleLike = viewModel::toggleLike,
                    onToggleWatchLater = viewModel::toggleWatchLater,
                    onCreatePlaylist = viewModel::createPlaylist,
                    onToggleVideoInPlaylist = viewModel::toggleVideoInPlaylist,
                    onSelectRelated = viewModel::playVideo
                )
            }
        }
    }
}

@Composable
private fun TabContent(
    currentTab: MainTab,
    viewModel: VideoExtraViewModel,
    settings: com.example.data.preferences.UserSettings,
    selectedCategory: com.example.data.model.VideoCategory,
    homeVideos: List<com.example.data.model.VideoItem>,
    watchLater: List<com.example.data.model.VideoItem>,
    favorites: List<com.example.data.model.VideoItem>,
    history: List<com.example.data.model.VideoItem>,
    playlists: List<com.example.data.model.PlaylistSummary>,
    selectedPlaylistId: Long?,
    selectedPlaylistVideos: List<com.example.data.model.VideoItem>,
    exploreState: com.example.ui.viewmodel.ExploreUiState,
    bottomPadding: androidx.compose.ui.unit.Dp,
    onSwitchTab: (MainTab) -> Unit
) {
    when (currentTab) {
        MainTab.HOME -> HomeScreen(
            featuredVideo = viewModel.featuredVideo,
            selectedCategory = selectedCategory,
            videos = homeVideos,
            historyVideos = history,
            hdThumbnails = settings.hdThumbnailsEnabled,
            isLiveApiConnected = viewModel.isLiveApiConfigured,
            onSelectCategory = viewModel::selectCategory,
            onPlayVideo = viewModel::playVideo,
            onToggleWatchLater = viewModel::toggleWatchLater,
            onNavigateToExplore = { onSwitchTab(MainTab.EXPLORE) },
            bottomPadding = bottomPadding
        )

        MainTab.EXPLORE -> ExploreScreen(
            state = exploreState,
            hdThumbnails = settings.hdThumbnailsEnabled,
            isLiveApiConnected = viewModel.isLiveApiConfigured,
            onQueryChange = viewModel::updateSearchQuery,
            onSubmitSearch = viewModel::submitSearch,
            onPlayDirectId = viewModel::playDirectYouTubeId,
            onPlayVideo = viewModel::playVideo,
            onSelectTopic = { category ->
                viewModel.selectCategory(category)
                onSwitchTab(MainTab.HOME)
            },
            bottomPadding = bottomPadding
        )

        MainTab.LIBRARY -> LibraryScreen(
            watchLater = watchLater,
            favorites = favorites,
            history = history,
            playlists = playlists,
            selectedPlaylistId = selectedPlaylistId,
            selectedPlaylistVideos = selectedPlaylistVideos,
            hdThumbnails = settings.hdThumbnailsEnabled,
            onPlayVideo = viewModel::playVideo,
            onRemoveWatchLater = viewModel::toggleWatchLater,
            onRemoveFavorite = viewModel::toggleLike,
            onClearHistory = viewModel::clearHistory,
            onCreatePlaylist = viewModel::createPlaylist,
            onDeletePlaylist = viewModel::deletePlaylist,
            onSelectPlaylist = viewModel::selectPlaylist,
            onRemoveFromPlaylist = { playlistId, video ->
                viewModel.toggleVideoInPlaylist(playlistId, video, isCurrentlyIn = true)
            },
            bottomPadding = bottomPadding
        )

        MainTab.SETTINGS -> SettingsScreen(
            settings = settings,
            isLiveApiConnected = viewModel.isLiveApiConfigured,
            onDarkThemeChange = viewModel::setDarkTheme,
            onAutoplayChange = viewModel::setAutoplay,
            onHdThumbnailsChange = viewModel::setHdThumbnails,
            bottomPadding = bottomPadding
        )
    }
}
