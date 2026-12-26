package com.example.ui.util

import android.content.ActivityNotFoundException
import android.content.Context
import android.content.Intent
import android.net.Uri

object IntentHelpers {
    fun openYouTubeVideo(context: Context, videoId: String) {
        val watchUri = Uri.parse("https://www.youtube.com/watch?v=$videoId")
        val intent = Intent(Intent.ACTION_VIEW, watchUri).apply {
            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        }
        try {
            context.startActivity(intent)
        } catch (_: ActivityNotFoundException) {
            // No handler installed; safe no-op
        }
    }

    fun openYouTubeSearch(context: Context, query: String) {
        val encoded = Uri.encode(query)
        val uri = Uri.parse("https://www.youtube.com/results?search_query=$encoded")
        val intent = Intent(Intent.ACTION_VIEW, uri).apply {
            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        }
        try {
            context.startActivity(intent)
        } catch (_: ActivityNotFoundException) {
            // Safe no-op
        }
    }

    fun openYouTubeHome(context: Context) {
        val uri = Uri.parse("https://www.youtube.com")
        val intent = Intent(Intent.ACTION_VIEW, uri).apply {
            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        }
        try {
            context.startActivity(intent)
        } catch (_: ActivityNotFoundException) {
            // Safe no-op
        }
    }

    fun shareVideo(context: Context, title: String, videoId: String) {
        val url = "https://www.youtube.com/watch?v=$videoId"
        val shareIntent = Intent(Intent.ACTION_SEND).apply {
            type = "text/plain"
            putExtra(Intent.EXTRA_SUBJECT, title)
            putExtra(Intent.EXTRA_TEXT, "$title\n$url")
        }
        val chooser = Intent.createChooser(shareIntent, title).apply {
            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        }
        try {
            context.startActivity(chooser)
        } catch (_: ActivityNotFoundException) {
            // Safe no-op
        }
    }
}
