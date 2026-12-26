package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import com.example.R
import com.example.data.model.VideoCategory
import com.example.data.model.VideoItem
import com.example.ui.components.FeaturedHeroCard
import com.example.ui.components.VideoExtraBrandHeader
import com.example.ui.components.VideoFeedCard

@Composable
fun HomeScreen(
    featuredVideo: VideoItem,
    selectedCategory: VideoCategory,
    videos: List<VideoItem>,
    historyVideos: List<VideoItem>,
    hdThumbnails: Boolean,
    isLiveApiConnected: Boolean,
    onSelectCategory: (VideoCategory) -> Unit,
    onPlayVideo: (VideoItem) -> Unit,
    onToggleWatchLater: (VideoItem) -> Unit,
    onNavigateToExplore: () -> Unit,
    bottomPadding: androidx.compose.ui.unit.Dp,
    modifier: Modifier = Modifier
) {
    Box(
        modifier = modifier.fillMaxSize(),
        contentAlignment = Alignment.TopCenter
    ) {
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .widthIn(max = 760.dp),
            contentPadding = PaddingValues(bottom = bottomPadding + 16.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            item {
                VideoExtraBrandHeader(
                    isLiveApiConnected = isLiveApiConnected,
                    onSearchClick = onNavigateToExplore
                )
            }

            // Category filter pills
            item {
                LazyRow(
                    contentPadding = PaddingValues(horizontal = 16.dp),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    items(VideoCategory.entries, key = { it.key }) { category ->
                        val selected = category == selectedCategory
                        FilterChip(
                            selected = selected,
                            onClick = { onSelectCategory(category) },
                            label = {
                                Text(
                                    text = stringResource(category.labelRes),
                                    style = MaterialTheme.typography.labelLarge
                                )
                            },
                            shape = RoundedCornerShape(50.dp),
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = MaterialTheme.colorScheme.primary,
                                selectedLabelColor = Color.White,
                                containerColor = MaterialTheme.colorScheme.surfaceContainerHigh,
                                labelColor = MaterialTheme.colorScheme.onSurfaceVariant
                            ),
                            border = FilterChipDefaults.filterChipBorder(
                                enabled = true,
                                selected = selected,
                                borderColor = MaterialTheme.colorScheme.outlineVariant,
                                selectedBorderColor = Color.Transparent
                            ),
                            modifier = Modifier.testTag("category_chip_${category.key}")
                        )
                    }
                }
            }

            // Featured Hero Banner on "Todos"
            if (selectedCategory == VideoCategory.ALL) {
                item {
                    FeaturedHeroCard(
                        video = featuredVideo,
                        hdThumbnails = hdThumbnails,
                        onPlay = onPlayVideo,
                        modifier = Modifier.padding(horizontal = 16.dp)
                    )
                }
            }

            // Continue Watching / History carousel
            if (selectedCategory == VideoCategory.ALL && historyVideos.isNotEmpty()) {
                item {
                    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        Text(
                            text = stringResource(R.string.home_continue_watching),
                            style = MaterialTheme.typography.titleLarge,
                            color = MaterialTheme.colorScheme.onBackground,
                            modifier = Modifier.padding(horizontal = 16.dp)
                        )
                        LazyRow(
                            contentPadding = PaddingValues(horizontal = 16.dp),
                            horizontalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            items(historyVideos.take(10), key = { "hist_${it.id}" }) { item ->
                                RecentMiniCard(
                                    video = item,
                                    hdThumbnails = hdThumbnails,
                                    onPlay = onPlayVideo
                                )
                            }
                        }
                    }
                }
            }

            item {
                Text(
                    text = if (selectedCategory == VideoCategory.ALL) {
                        stringResource(R.string.home_recommended)
                    } else {
                        stringResource(selectedCategory.labelRes)
                    },
                    style = MaterialTheme.typography.titleLarge,
                    color = MaterialTheme.colorScheme.onBackground,
                    modifier = Modifier.padding(horizontal = 16.dp)
                )
            }

            val displayList = if (selectedCategory == VideoCategory.ALL) {
                videos.filter { it.id != featuredVideo.id }
            } else {
                videos
            }

            if (displayList.isEmpty()) {
                item {
                    Text(
                        text = stringResource(R.string.home_no_videos_category),
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.padding(horizontal = 16.dp, vertical = 20.dp)
                    )
                }
            } else {
                items(displayList, key = { it.id }) { video ->
                    VideoFeedCard(
                        video = video,
                        hdThumbnails = hdThumbnails,
                        onPlay = onPlayVideo,
                        onSaveClick = onToggleWatchLater,
                        modifier = Modifier.padding(horizontal = 16.dp)
                    )
                }
            }
        }
    }
}

@Composable
private fun RecentMiniCard(
    video: VideoItem,
    hdThumbnails: Boolean,
    onPlay: (VideoItem) -> Unit
) {
    val fallbackPainter = painterResource(R.drawable.img_cinema_hero_1798309012729)
    Surface(
        modifier = Modifier
            .width(184.dp)
            .clickable { onPlay(video) },
        shape = RoundedCornerShape(14.dp),
        color = MaterialTheme.colorScheme.surfaceContainer,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
    ) {
        Column {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .aspectRatio(16f / 9f)
                    .clip(RoundedCornerShape(topStart = 14.dp, topEnd = 14.dp))
            ) {
                AsyncImage(
                    model = video.thumbnailUrl(hd = hdThumbnails),
                    contentDescription = stringResource(R.string.cd_play_video, video.title),
                    error = fallbackPainter,
                    contentScale = ContentScale.Crop,
                    modifier = Modifier.fillMaxSize()
                )
            }
            Column(
                modifier = Modifier.padding(10.dp),
                verticalArrangement = Arrangement.spacedBy(2.dp)
            ) {
                Text(
                    text = video.title,
                    style = MaterialTheme.typography.titleSmall,
                    color = MaterialTheme.colorScheme.onSurface,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    text = video.channelName,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }
    }
}
