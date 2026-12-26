package com.example.ui.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.catalog.CuratedCatalog
import com.example.data.local.AppDatabase
import com.example.data.model.PlaylistSummary
import com.example.data.model.VideoCategory
import com.example.data.model.VideoItem
import com.example.data.model.VideoSource
import com.example.data.model.YouTubeUrlParser
import com.example.data.preferences.UserPreferencesRepository
import com.example.data.preferences.UserSettings
import com.example.data.remote.YouTubeApiService
import com.example.data.repository.VideoRepository
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

data class ExploreUiState(
    val query: String = "",
    val detectedDirectVideoId: String? = null,
    val isSearching: Boolean = false,
    val apiError: Boolean = false,
    val results: List<VideoItem> = CuratedCatalog.videos
)

data class PlayerFlags(
    val isLiked: Boolean = false,
    val isWatchLater: Boolean = false
)

@OptIn(ExperimentalCoroutinesApi::class)
class VideoExtraViewModel(application: Application) : AndroidViewModel(application) {
    private val database = AppDatabase.getInstance(application)
    private val repository = VideoRepository(
        videoDao = database.videoDao(),
        apiService = YouTubeApiService.create()
    )
    private val preferences = UserPreferencesRepository(application)

    val isLiveApiConfigured: Boolean = repository.isLiveApiConfigured
    val allCuratedVideos: List<VideoItem> = repository.curatedVideos

    val userSettings: StateFlow<UserSettings> = preferences.settings
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = UserSettings()
        )

    private val _selectedCategory = MutableStateFlow(VideoCategory.ALL)
    val selectedCategory: StateFlow<VideoCategory> = _selectedCategory.asStateFlow()

    val filteredHomeVideos: StateFlow<List<VideoItem>> = _selectedCategory
        .map { category ->
            if (category == VideoCategory.ALL) {
                repository.curatedVideos
            } else {
                repository.curatedVideos.filter { it.category == category }
            }
        }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = repository.curatedVideos
        )

    val featuredVideo: VideoItem =
        repository.curatedVideos.firstOrNull { it.id == CuratedCatalog.featuredVideoId }
            ?: repository.curatedVideos.first()

    val watchLaterVideos: StateFlow<List<VideoItem>> = repository.observeWatchLater()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val favoriteVideos: StateFlow<List<VideoItem>> = repository.observeFavorites()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val historyVideos: StateFlow<List<VideoItem>> = repository.observeHistory()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val playlists: StateFlow<List<PlaylistSummary>> = repository.observePlaylists()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    private val _selectedPlaylistId = MutableStateFlow<Long?>(null)
    val selectedPlaylistId: StateFlow<Long?> = _selectedPlaylistId.asStateFlow()

    val selectedPlaylistVideos: StateFlow<List<VideoItem>> = _selectedPlaylistId
        .flatMapLatest { id ->
            if (id == null) flowOf(emptyList()) else repository.observeVideosForPlaylist(id)
        }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    private val _exploreState = MutableStateFlow(ExploreUiState())
    val exploreState: StateFlow<ExploreUiState> = _exploreState.asStateFlow()

    private val _activeVideo = MutableStateFlow<VideoItem?>(null)
    val activeVideo: StateFlow<VideoItem?> = _activeVideo.asStateFlow()

    private val _isPlayerExpanded = MutableStateFlow(false)
    val isPlayerExpanded: StateFlow<Boolean> = _isPlayerExpanded.asStateFlow()

    val activeVideoFlags: StateFlow<PlayerFlags> = _activeVideo
        .flatMapLatest { video ->
            if (video == null) {
                flowOf(PlayerFlags())
            } else {
                repository.observeFlags(video.id).map { flags ->
                    PlayerFlags(
                        isLiked = flags?.isLiked == true,
                        isWatchLater = flags?.isWatchLater == true
                    )
                }
            }
        }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), PlayerFlags())

    init {
        viewModelScope.launch {
            repository.seedCatalogIfNeeded()
        }
    }

    fun selectCategory(category: VideoCategory) {
        _selectedCategory.value = category
    }

    fun updateSearchQuery(query: String) {
        val detectedId = YouTubeUrlParser.extractVideoId(query)
        val localFiltered = if (query.isBlank()) {
            repository.curatedVideos
        } else {
            repository.curatedVideos.filter {
                it.title.contains(query, ignoreCase = true) ||
                    it.channelName.contains(query, ignoreCase = true) ||
                    it.description.contains(query, ignoreCase = true)
            }
        }
        _exploreState.value = _exploreState.value.copy(
            query = query,
            detectedDirectVideoId = detectedId,
            apiError = false,
            results = localFiltered
        )
    }

    fun submitSearch() {
        val query = _exploreState.value.query.trim()
        val detectedId = YouTubeUrlParser.extractVideoId(query)
        if (detectedId != null) {
            playDirectYouTubeId(detectedId)
            return
        }
        if (query.isEmpty()) {
            _exploreState.value = ExploreUiState()
            return
        }

        _exploreState.value = _exploreState.value.copy(isSearching = true, apiError = false)
        viewModelScope.launch {
            val result = repository.searchVideos(query)
            result.onSuccess { videos ->
                _exploreState.value = _exploreState.value.copy(
                    isSearching = false,
                    apiError = false,
                    results = videos
                )
            }.onFailure {
                val localMatches = repository.curatedVideos.filter {
                    it.title.contains(query, ignoreCase = true) ||
                        it.channelName.contains(query, ignoreCase = true)
                }
                _exploreState.value = _exploreState.value.copy(
                    isSearching = false,
                    apiError = true,
                    results = localMatches
                )
            }
        }
    }

    fun playVideo(video: VideoItem) {
        _activeVideo.value = video
        _isPlayerExpanded.value = true
        viewModelScope.launch {
            repository.recordHistory(video)
        }
    }

    fun playDirectYouTubeId(videoId: String) {
        viewModelScope.launch {
            val existing = repository.getVideoById(videoId)
            val target = existing ?: VideoItem(
                id = videoId,
                title = "Video de YouTube ($videoId)",
                channelName = "YouTube",
                category = VideoCategory.ALL,
                durationText = "Directo",
                viewsText = "Enlace directo",
                publishedText = "",
                description = "Reproducido mediante el reproductor oficial integrado de YouTube usando el enlace directo proporcionado.",
                source = VideoSource.DIRECT
            )
            playVideo(target)
        }
    }

    fun expandPlayer() {
        if (_activeVideo.value != null) {
            _isPlayerExpanded.value = true
        }
    }

    fun minimizePlayer() {
        _isPlayerExpanded.value = false
    }

    fun closePlayer() {
        _isPlayerExpanded.value = false
        _activeVideo.value = null
    }

    fun toggleLike(video: VideoItem) {
        viewModelScope.launch {
            repository.toggleLike(video)
        }
    }

    fun toggleWatchLater(video: VideoItem) {
        viewModelScope.launch {
            repository.toggleWatchLater(video)
        }
    }

    fun clearHistory() {
        viewModelScope.launch {
            repository.clearHistory()
        }
    }

    fun createPlaylist(name: String) {
        viewModelScope.launch {
            repository.createPlaylist(name)
        }
    }

    fun deletePlaylist(playlistId: Long) {
        if (_selectedPlaylistId.value == playlistId) {
            _selectedPlaylistId.value = null
        }
        viewModelScope.launch {
            repository.deletePlaylist(playlistId)
        }
    }

    fun selectPlaylist(playlistId: Long?) {
        _selectedPlaylistId.value = playlistId
    }

    fun toggleVideoInPlaylist(playlistId: Long, video: VideoItem, isCurrentlyIn: Boolean) {
        viewModelScope.launch {
            repository.toggleVideoInPlaylist(playlistId, video, isCurrentlyIn)
        }
    }

    fun relatedVideosFor(video: VideoItem): List<VideoItem> {
        val sameCategory = repository.curatedVideos.filter {
            it.id != video.id && it.category == video.category
        }
        val others = repository.curatedVideos.filter {
            it.id != video.id && it.category != video.category
        }
        return (sameCategory + others).take(8)
    }

    fun setDarkTheme(enabled: Boolean) {
        viewModelScope.launch { preferences.setDarkTheme(enabled) }
    }

    fun setAutoplay(enabled: Boolean) {
        viewModelScope.launch { preferences.setAutoplay(enabled) }
    }

    fun setHdThumbnails(enabled: Boolean) {
        viewModelScope.launch { preferences.setHdThumbnails(enabled) }
    }
}
