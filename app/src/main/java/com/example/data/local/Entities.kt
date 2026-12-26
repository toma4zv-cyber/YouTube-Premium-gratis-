package com.example.data.local

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "videos")
data class VideoEntity(
    @PrimaryKey val id: String,
    val title: String,
    val channelName: String,
    val category: String,
    val durationText: String,
    val viewsText: String,
    val publishedText: String,
    val description: String,
    val source: String // "CURATED", "API", "DIRECT"
)

@Entity(tableName = "saved_flags")
data class SavedFlagsEntity(
    @PrimaryKey val videoId: String,
    val isLiked: Boolean = false,
    val isWatchLater: Boolean = false,
    val updatedAt: Long = System.currentTimeMillis()
)

@Entity(tableName = "watch_history")
data class HistoryEntity(
    @PrimaryKey val videoId: String,
    val watchedAt: Long = System.currentTimeMillis()
)

@Entity(tableName = "playlists")
data class PlaylistEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val name: String,
    val createdAt: Long = System.currentTimeMillis()
)

@Entity(
    tableName = "playlist_items",
    primaryKeys = ["playlistId", "videoId"]
)
data class PlaylistItemEntity(
    val playlistId: Long,
    val videoId: String,
    val addedAt: Long = System.currentTimeMillis()
)
