package com.example.data.model

import androidx.annotation.StringRes
import com.example.R
import com.example.data.local.VideoEntity

enum class VideoCategory(val key: String, @StringRes val labelRes: Int) {
    ALL("all", R.string.category_all),
    ANIMATION("animation", R.string.category_animation),
    CINEMA("cinema", R.string.category_cinema),
    SCIENCE("science", R.string.category_science),
    MUSIC("music", R.string.category_music),
    NATURE("nature", R.string.category_nature),
    TALKS("talks", R.string.category_talks);

    companion object {
        fun fromKey(key: String): VideoCategory =
            entries.firstOrNull { it.key == key } ?: ALL
    }
}

enum class VideoSource(val code: String) {
    CURATED("CURATED"),
    API("API"),
    DIRECT("DIRECT");

    companion object {
        fun fromCode(code: String): VideoSource =
            entries.firstOrNull { it.code == code } ?: CURATED
    }
}

data class VideoItem(
    val id: String,
    val title: String,
    val channelName: String,
    val category: VideoCategory,
    val durationText: String,
    val viewsText: String,
    val publishedText: String,
    val description: String,
    val source: VideoSource = VideoSource.CURATED
) {
    fun thumbnailUrl(hd: Boolean = true): String {
        val file = if (hd) "hqdefault.jpg" else "mqdefault.jpg"
        return "https://i.ytimg.com/vi/$id/$file"
    }

    val watchUrl: String
        get() = "https://www.youtube.com/watch?v=$id"

    fun embedUrl(autoplay: Boolean): String {
        val ap = if (autoplay) "1" else "0"
        return "https://www.youtube.com/embed/$id?playsinline=1&rel=0&modestbranding=1&autoplay=$ap"
    }

    fun toEntity(): VideoEntity = VideoEntity(
        id = id,
        title = title,
        channelName = channelName,
        category = category.key,
        durationText = durationText,
        viewsText = viewsText,
        publishedText = publishedText,
        description = description,
        source = source.code
    )
}

fun VideoEntity.toDomain(): VideoItem = VideoItem(
    id = id,
    title = title,
    channelName = channelName,
    category = VideoCategory.fromKey(category),
    durationText = durationText,
    viewsText = viewsText,
    publishedText = publishedText,
    description = description,
    source = VideoSource.fromCode(source)
)

data class PlaylistSummary(
    val id: Long,
    val name: String,
    val videoIds: List<String>
)

object YouTubeUrlParser {
    private val ID_REGEX = Regex("^[A-Za-z0-9_-]{11}$")
    private val WATCH_PARAM_REGEX = Regex("[?&]v=([A-Za-z0-9_-]{11})")
    private val PATH_PATTERNS = listOf(
        Regex("youtu\\.be/([A-Za-z0-9_-]{11})"),
        Regex("youtube\\.com/embed/([A-Za-z0-9_-]{11})"),
        Regex("youtube\\.com/shorts/([A-Za-z0-9_-]{11})"),
        Regex("youtube\\.com/live/([A-Za-z0-9_-]{11})")
    )

    fun extractVideoId(input: String): String? {
        val trimmed = input.trim()
        if (trimmed.isEmpty()) return null
        if (ID_REGEX.matches(trimmed)) return trimmed

        WATCH_PARAM_REGEX.find(trimmed)?.groupValues?.getOrNull(1)?.let { return it }
        for (pattern in PATH_PATTERNS) {
            pattern.find(trimmed)?.groupValues?.getOrNull(1)?.let { return it }
        }
        return null
    }
}
