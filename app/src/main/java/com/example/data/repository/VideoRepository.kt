package com.example.data.repository

import android.text.Html
import com.example.BuildConfig
import com.example.data.catalog.CuratedCatalog
import com.example.data.local.HistoryEntity
import com.example.data.local.PlaylistEntity
import com.example.data.local.PlaylistItemEntity
import com.example.data.local.SavedFlagsEntity
import com.example.data.local.VideoDao
import com.example.data.model.PlaylistSummary
import com.example.data.model.VideoCategory
import com.example.data.model.VideoItem
import com.example.data.model.VideoSource
import com.example.data.model.toDomain
import com.example.data.remote.YouTubeApiService
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.map

class VideoRepository(
    private val videoDao: VideoDao,
    private val apiService: YouTubeApiService
) {
    val isLiveApiConfigured: Boolean
        get() {
            val key = BuildConfig.YOUTUBE_API_KEY
            return key.isNotBlank() && key != "YOUR_YOUTUBE_API_KEY"
        }

    val curatedVideos: List<VideoItem> = CuratedCatalog.videos

    suspend fun seedCatalogIfNeeded() {
        videoDao.upsertVideos(curatedVideos.map { it.toEntity() })
    }

    fun observeWatchLater(): Flow<List<VideoItem>> =
        videoDao.observeWatchLater().map { list -> list.map { it.toDomain() } }

    fun observeFavorites(): Flow<List<VideoItem>> =
        videoDao.observeFavorites().map { list -> list.map { it.toDomain() } }

    fun observeHistory(): Flow<List<VideoItem>> =
        videoDao.observeHistory().map { list -> list.map { it.toDomain() } }

    fun observeFlags(videoId: String): Flow<SavedFlagsEntity?> =
        videoDao.observeFlags(videoId)

    fun observePlaylists(): Flow<List<PlaylistSummary>> =
        combine(
            videoDao.observePlaylists(),
            videoDao.observeAllPlaylistItems()
        ) { playlists, items ->
            val grouped = items.groupBy { it.playlistId }
            playlists.map { playlist ->
                PlaylistSummary(
                    id = playlist.id,
                    name = playlist.name,
                    videoIds = grouped[playlist.id]?.sortedByDescending { it.addedAt }?.map { it.videoId }.orEmpty()
                )
            }
        }

    fun observeVideosForPlaylist(playlistId: Long): Flow<List<VideoItem>> =
        videoDao.observeVideosForPlaylist(playlistId).map { list -> list.map { it.toDomain() } }

    suspend fun ensureVideoStored(video: VideoItem) {
        videoDao.upsertVideo(video.toEntity())
    }

    suspend fun getVideoById(id: String): VideoItem? {
        curatedVideos.firstOrNull { it.id == id }?.let { return it }
        return videoDao.getVideoById(id)?.toDomain()
    }

    suspend fun recordHistory(video: VideoItem) {
        videoDao.upsertVideo(video.toEntity())
        videoDao.upsertHistory(HistoryEntity(videoId = video.id, watchedAt = System.currentTimeMillis()))
    }

    suspend fun clearHistory() {
        videoDao.clearHistory()
    }

    suspend fun toggleLike(video: VideoItem) {
        videoDao.upsertVideo(video.toEntity())
        val current = videoDao.getFlags(video.id) ?: SavedFlagsEntity(videoId = video.id)
        videoDao.upsertFlags(
            current.copy(
                isLiked = !current.isLiked,
                updatedAt = System.currentTimeMillis()
            )
        )
    }

    suspend fun toggleWatchLater(video: VideoItem) {
        videoDao.upsertVideo(video.toEntity())
        val current = videoDao.getFlags(video.id) ?: SavedFlagsEntity(videoId = video.id)
        videoDao.upsertFlags(
            current.copy(
                isWatchLater = !current.isWatchLater,
                updatedAt = System.currentTimeMillis()
            )
        )
    }

    suspend fun createPlaylist(name: String): Long {
        val cleaned = name.trim()
        if (cleaned.isEmpty()) return -1L
        return videoDao.insertPlaylist(PlaylistEntity(name = cleaned))
    }

    suspend fun deletePlaylist(playlistId: Long) {
        videoDao.deleteItemsByPlaylistId(playlistId)
        videoDao.deletePlaylistById(playlistId)
    }

    suspend fun toggleVideoInPlaylist(playlistId: Long, video: VideoItem, isCurrentlyIn: Boolean) {
        videoDao.upsertVideo(video.toEntity())
        if (isCurrentlyIn) {
            videoDao.removePlaylistItem(playlistId, video.id)
        } else {
            videoDao.insertPlaylistItem(
                PlaylistItemEntity(
                    playlistId = playlistId,
                    videoId = video.id,
                    addedAt = System.currentTimeMillis()
                )
            )
        }
    }

    suspend fun searchVideos(query: String): Result<List<VideoItem>> {
        val trimmed = query.trim()
        if (trimmed.isEmpty()) return Result.success(curatedVideos)

        val localMatches = curatedVideos.filter {
            it.title.contains(trimmed, ignoreCase = true) ||
                it.channelName.contains(trimmed, ignoreCase = true) ||
                it.description.contains(trimmed, ignoreCase = true)
        }

        if (!isLiveApiConfigured) {
            return Result.success(localMatches)
        }

        return try {
            val response = apiService.searchVideos(
                query = trimmed,
                apiKey = BuildConfig.YOUTUBE_API_KEY
            )
            val remote = response.items.mapNotNull { item ->
                val videoId = item.id?.videoId ?: return@mapNotNull null
                val snippet = item.snippet ?: return@mapNotNull null
                VideoItem(
                    id = videoId,
                    title = decodeHtml(snippet.title.orEmpty()).ifBlank { "Video de YouTube" },
                    channelName = decodeHtml(snippet.channelTitle.orEmpty()).ifBlank { "Canal de YouTube" },
                    category = VideoCategory.ALL,
                    durationText = "YouTube",
                    viewsText = "API en vivo",
                    publishedText = snippet.publishedAt?.take(10).orEmpty(),
                    description = decodeHtml(snippet.description.orEmpty()),
                    source = VideoSource.API
                )
            }
            if (remote.isNotEmpty()) {
                videoDao.upsertVideos(remote.map { it.toEntity() })
            }
            val merged = (remote + localMatches).distinctBy { it.id }
            Result.success(merged)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    private fun decodeHtml(input: String): String {
        return Html.fromHtml(input, Html.FROM_HTML_MODE_LEGACY).toString()
    }
}
