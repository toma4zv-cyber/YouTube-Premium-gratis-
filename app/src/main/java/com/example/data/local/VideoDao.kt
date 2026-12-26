package com.example.data.local

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import kotlinx.coroutines.flow.Flow

@Dao
interface VideoDao {
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertVideo(video: VideoEntity)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertVideos(videos: List<VideoEntity>)

    @Query("SELECT * FROM videos WHERE id = :id LIMIT 1")
    suspend fun getVideoById(id: String): VideoEntity?

    @Query("SELECT * FROM saved_flags WHERE videoId = :videoId LIMIT 1")
    fun observeFlags(videoId: String): Flow<SavedFlagsEntity?>

    @Query("SELECT * FROM saved_flags WHERE videoId = :videoId LIMIT 1")
    suspend fun getFlags(videoId: String): SavedFlagsEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertFlags(flags: SavedFlagsEntity)

    @Query(
        """
        SELECT v.* FROM videos v
        INNER JOIN saved_flags f ON v.id = f.videoId
        WHERE f.isWatchLater = 1
        ORDER BY f.updatedAt DESC
        """
    )
    fun observeWatchLater(): Flow<List<VideoEntity>>

    @Query(
        """
        SELECT v.* FROM videos v
        INNER JOIN saved_flags f ON v.id = f.videoId
        WHERE f.isLiked = 1
        ORDER BY f.updatedAt DESC
        """
    )
    fun observeFavorites(): Flow<List<VideoEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertHistory(entry: HistoryEntity)

    @Query(
        """
        SELECT v.* FROM videos v
        INNER JOIN watch_history h ON v.id = h.videoId
        ORDER BY h.watchedAt DESC
        LIMIT 40
        """
    )
    fun observeHistory(): Flow<List<VideoEntity>>

    @Query("DELETE FROM watch_history")
    suspend fun clearHistory()

    @Insert(onConflict = OnConflictStrategy.ABORT)
    suspend fun insertPlaylist(playlist: PlaylistEntity): Long

    @Query("SELECT * FROM playlists ORDER BY createdAt DESC")
    fun observePlaylists(): Flow<List<PlaylistEntity>>

    @Query("DELETE FROM playlists WHERE id = :playlistId")
    suspend fun deletePlaylistById(playlistId: Long)

    @Query("DELETE FROM playlist_items WHERE playlistId = :playlistId")
    suspend fun deleteItemsByPlaylistId(playlistId: Long)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertPlaylistItem(item: PlaylistItemEntity)

    @Query("DELETE FROM playlist_items WHERE playlistId = :playlistId AND videoId = :videoId")
    suspend fun removePlaylistItem(playlistId: Long, videoId: String)

    @Query("SELECT * FROM playlist_items")
    fun observeAllPlaylistItems(): Flow<List<PlaylistItemEntity>>

    @Query(
        """
        SELECT v.* FROM videos v
        INNER JOIN playlist_items pi ON v.id = pi.videoId
        WHERE pi.playlistId = :playlistId
        ORDER BY pi.addedAt DESC
        """
    )
    fun observeVideosForPlaylist(playlistId: Long): Flow<List<VideoEntity>>
}
