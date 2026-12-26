package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.automirrored.rounded.QueueMusic
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.Favorite
import androidx.compose.material.icons.rounded.History
import androidx.compose.material.icons.rounded.Schedule
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalInspectionMode
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import com.example.R
import com.example.data.model.PlaylistSummary
import com.example.data.model.VideoItem
import com.example.ui.components.CompactVideoRow

private enum class LibraryTab(val labelRes: Int) {
    WATCH_LATER(R.string.library_tab_watch_later),
    FAVORITES(R.string.library_tab_favorites),
    HISTORY(R.string.library_tab_history),
    PLAYLISTS(R.string.library_tab_playlists)
}

@Composable
fun LibraryScreen(
    watchLater: List<VideoItem>,
    favorites: List<VideoItem>,
    history: List<VideoItem>,
    playlists: List<PlaylistSummary>,
    selectedPlaylistId: Long?,
    selectedPlaylistVideos: List<VideoItem>,
    hdThumbnails: Boolean,
    onPlayVideo: (VideoItem) -> Unit,
    onRemoveWatchLater: (VideoItem) -> Unit,
    onRemoveFavorite: (VideoItem) -> Unit,
    onClearHistory: () -> Unit,
    onCreatePlaylist: (String) -> Unit,
    onDeletePlaylist: (Long) -> Unit,
    onSelectPlaylist: (Long?) -> Unit,
    onRemoveFromPlaylist: (Long, VideoItem) -> Unit,
    bottomPadding: Dp,
    modifier: Modifier = Modifier
) {
    var activeTab by remember { mutableStateOf(LibraryTab.WATCH_LATER) }
    var showCreateDialog by remember { mutableStateOf(false) }
    var showClearHistoryDialog by remember { mutableStateOf(false) }
    var playlistToDelete by remember { mutableStateOf<PlaylistSummary?>(null) }

    val openPlaylist = playlists.firstOrNull { it.id == selectedPlaylistId }
    if (openPlaylist != null) {
        BackHandler { onSelectPlaylist(null) }
    }

    Box(
        modifier = modifier.fillMaxSize(),
        contentAlignment = Alignment.TopCenter
    ) {
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .widthIn(max = 760.dp),
            contentPadding = PaddingValues(
                start = 16.dp,
                end = 16.dp,
                top = 12.dp,
                bottom = bottomPadding + 16.dp
            ),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    if (openPlaylist != null) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            IconButton(onClick = { onSelectPlaylist(null) }) {
                                Icon(
                                    imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
                                    contentDescription = stringResource(R.string.cd_back)
                                )
                            }
                            Text(
                                text = openPlaylist.name,
                                style = MaterialTheme.typography.headlineMedium,
                                color = MaterialTheme.colorScheme.onBackground
                            )
                        }
                    } else {
                        Text(
                            text = stringResource(R.string.library_title),
                            style = MaterialTheme.typography.displaySmall,
                            color = MaterialTheme.colorScheme.onBackground
                        )
                    }

                    if (openPlaylist == null && activeTab == LibraryTab.HISTORY && history.isNotEmpty()) {
                        TextButton(
                            onClick = { showClearHistoryDialog = true },
                            modifier = Modifier.testTag("clear_history_button")
                        ) {
                            Text(stringResource(R.string.library_clear_history))
                        }
                    } else if (openPlaylist == null && activeTab == LibraryTab.PLAYLISTS) {
                        Button(
                            onClick = { showCreateDialog = true },
                            shape = RoundedCornerShape(50.dp),
                            modifier = Modifier.testTag("new_playlist_button")
                        ) {
                            Icon(Icons.Rounded.Add, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(modifier = Modifier.width(4.dp))
                            Text(stringResource(R.string.library_new_playlist))
                        }
                    }
                }
            }

            if (openPlaylist != null) {
                if (selectedPlaylistVideos.isEmpty()) {
                    item {
                        EmptyLibraryCard(message = stringResource(R.string.library_playlist_empty_videos))
                    }
                } else {
                    items(selectedPlaylistVideos, key = { it.id }) { video ->
                        CompactVideoRow(
                            video = video,
                            hdThumbnails = hdThumbnails,
                            onPlay = onPlayVideo,
                            onTrailingClick = { onRemoveFromPlaylist(openPlaylist.id, video) },
                            trailingIcon = Icons.Rounded.DeleteOutline,
                            trailingContentDescription = stringResource(R.string.library_delete)
                        )
                    }
                }
            } else {
                // Tab selector chips
                item {
                    LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        items(LibraryTab.entries) { tab ->
                            val selected = tab == activeTab
                            val icon = when (tab) {
                                LibraryTab.WATCH_LATER -> Icons.Rounded.Schedule
                                LibraryTab.FAVORITES -> Icons.Rounded.Favorite
                                LibraryTab.HISTORY -> Icons.Rounded.History
                                LibraryTab.PLAYLISTS -> Icons.AutoMirrored.Rounded.QueueMusic
                            }
                            FilterChip(
                                selected = selected,
                                onClick = { activeTab = tab },
                                leadingIcon = {
                                    Icon(
                                        imageVector = icon,
                                        contentDescription = null,
                                        modifier = Modifier.size(16.dp)
                                    )
                                },
                                label = { Text(stringResource(tab.labelRes)) },
                                shape = RoundedCornerShape(50.dp),
                                colors = FilterChipDefaults.filterChipColors(
                                    selectedContainerColor = MaterialTheme.colorScheme.primary,
                                    selectedLabelColor = Color.White,
                                    selectedLeadingIconColor = Color.White,
                                    containerColor = MaterialTheme.colorScheme.surfaceContainerHigh
                                ),
                                border = FilterChipDefaults.filterChipBorder(
                                    enabled = true,
                                    selected = selected,
                                    borderColor = MaterialTheme.colorScheme.outlineVariant,
                                    selectedBorderColor = Color.Transparent
                                ),
                                modifier = Modifier.testTag("library_tab_${tab.name.lowercase()}")
                            )
                        }
                    }
                }

                when (activeTab) {
                    LibraryTab.WATCH_LATER -> {
                        if (watchLater.isEmpty()) {
                            item { EmptyLibraryCard(stringResource(R.string.library_empty_watch_later)) }
                        } else {
                            items(watchLater, key = { it.id }) { video ->
                                CompactVideoRow(
                                    video = video,
                                    hdThumbnails = hdThumbnails,
                                    onPlay = onPlayVideo,
                                    onTrailingClick = { onRemoveWatchLater(video) },
                                    trailingIcon = Icons.Rounded.DeleteOutline,
                                    trailingContentDescription = stringResource(R.string.library_delete)
                                )
                            }
                        }
                    }

                    LibraryTab.FAVORITES -> {
                        if (favorites.isEmpty()) {
                            item { EmptyLibraryCard(stringResource(R.string.library_empty_favorites)) }
                        } else {
                            items(favorites, key = { it.id }) { video ->
                                CompactVideoRow(
                                    video = video,
                                    hdThumbnails = hdThumbnails,
                                    onPlay = onPlayVideo,
                                    onTrailingClick = { onRemoveFavorite(video) },
                                    trailingIcon = Icons.Rounded.DeleteOutline,
                                    trailingContentDescription = stringResource(R.string.library_delete)
                                )
                            }
                        }
                    }

                    LibraryTab.HISTORY -> {
                        if (history.isEmpty()) {
                            item { EmptyLibraryCard(stringResource(R.string.library_empty_history)) }
                        } else {
                            items(history, key = { it.id }) { video ->
                                CompactVideoRow(
                                    video = video,
                                    hdThumbnails = hdThumbnails,
                                    onPlay = onPlayVideo
                                )
                            }
                        }
                    }

                    LibraryTab.PLAYLISTS -> {
                        if (playlists.isEmpty()) {
                            item { EmptyLibraryCard(stringResource(R.string.library_empty_playlists)) }
                        } else {
                            items(playlists, key = { it.id }) { playlist ->
                                Surface(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .clickable { onSelectPlaylist(playlist.id) },
                                    shape = RoundedCornerShape(16.dp),
                                    color = MaterialTheme.colorScheme.surfaceContainer,
                                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
                                ) {
                                    Row(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .padding(14.dp),
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Surface(
                                            shape = RoundedCornerShape(12.dp),
                                            color = MaterialTheme.colorScheme.primaryContainer,
                                            modifier = Modifier.size(48.dp)
                                        ) {
                                            Box(contentAlignment = Alignment.Center) {
                                                Icon(
                                                    imageVector = Icons.AutoMirrored.Rounded.QueueMusic,
                                                    contentDescription = null,
                                                    tint = MaterialTheme.colorScheme.primary
                                                )
                                            }
                                        }
                                        Spacer(modifier = Modifier.width(12.dp))
                                        Column(modifier = Modifier.weight(1f)) {
                                            Text(
                                                text = playlist.name,
                                                style = MaterialTheme.typography.titleMedium,
                                                color = MaterialTheme.colorScheme.onSurface
                                            )
                                            Text(
                                                text = stringResource(R.string.library_playlist_count, playlist.videoIds.size),
                                                style = MaterialTheme.typography.bodySmall,
                                                color = MaterialTheme.colorScheme.onSurfaceVariant
                                            )
                                        }
                                        IconButton(onClick = { playlistToDelete = playlist }) {
                                            Icon(
                                                imageVector = Icons.Rounded.DeleteOutline,
                                                contentDescription = stringResource(R.string.library_delete),
                                                tint = MaterialTheme.colorScheme.onSurfaceVariant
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

    if (showCreateDialog) {
        var name by remember { mutableStateOf("") }
        AlertDialog(
            onDismissRequest = { showCreateDialog = false },
            title = { Text(stringResource(R.string.library_new_playlist)) },
            text = {
                OutlinedTextField(
                    value = name,
                    onValueChange = { name = it },
                    placeholder = { Text(stringResource(R.string.library_playlist_name_hint)) },
                    singleLine = true,
                    shape = RoundedCornerShape(14.dp)
                )
            },
            confirmButton = {
                Button(
                    onClick = {
                        if (name.isNotBlank()) {
                            onCreatePlaylist(name)
                            showCreateDialog = false
                        }
                    }
                ) {
                    Text(stringResource(R.string.library_create))
                }
            },
            dismissButton = {
                TextButton(onClick = { showCreateDialog = false }) {
                    Text(stringResource(R.string.library_cancel))
                }
            }
        )
    }

    if (showClearHistoryDialog) {
        AlertDialog(
            onDismissRequest = { showClearHistoryDialog = false },
            title = { Text(stringResource(R.string.library_clear_history_title)) },
            text = { Text(stringResource(R.string.library_clear_history_body)) },
            confirmButton = {
                Button(
                    onClick = {
                        onClearHistory()
                        showClearHistoryDialog = false
                    }
                ) {
                    Text(stringResource(R.string.library_clear_history))
                }
            },
            dismissButton = {
                TextButton(onClick = { showClearHistoryDialog = false }) {
                    Text(stringResource(R.string.library_cancel))
                }
            }
        )
    }

    playlistToDelete?.let { target ->
        AlertDialog(
            onDismissRequest = { playlistToDelete = null },
            title = { Text(stringResource(R.string.library_delete_playlist_title)) },
            text = { Text(stringResource(R.string.library_delete_playlist_body, target.name)) },
            confirmButton = {
                Button(
                    onClick = {
                        onDeletePlaylist(target.id)
                        playlistToDelete = null
                    }
                ) {
                    Text(stringResource(R.string.library_delete))
                }
            },
            dismissButton = {
                TextButton(onClick = { playlistToDelete = null }) {
                    Text(stringResource(R.string.library_cancel))
                }
            }
        )
    }
}

@Composable
private fun EmptyLibraryCard(message: String) {
    val previewPainter = if (LocalInspectionMode.current) {
        painterResource(R.drawable.img_empty_library_1798309013377)
    } else {
        null
    }
    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(20.dp),
        color = MaterialTheme.colorScheme.surfaceContainer,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(20.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            AsyncImage(
                model = R.drawable.img_empty_library_1798309013377,
                contentDescription = stringResource(R.string.cd_empty_library),
                placeholder = previewPainter,
                error = previewPainter,
                contentScale = ContentScale.Crop,
                modifier = Modifier
                    .width(220.dp)
                    .aspectRatio(4f / 3f)
                    .clip(RoundedCornerShape(16.dp))
            )
            Text(
                text = message,
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                textAlign = TextAlign.Center
            )
            Spacer(modifier = Modifier.height(2.dp))
        }
    }
}
