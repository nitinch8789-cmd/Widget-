package com.nitin.musicwidget

import android.app.PendingIntent
import android.appwidget.AppWidgetManager
import android.appwidget.AppWidgetProvider
import android.content.ComponentName
import android.content.Context
import android.content.Intent
import android.widget.RemoteViews

class MusicWidgetProvider : AppWidgetProvider() {
    override fun onUpdate(context: Context, manager: AppWidgetManager, ids: IntArray) {
        ids.forEach { manager.updateAppWidget(it, buildViews(context)) }
    }

    override fun onReceive(context: Context, intent: Intent) {
        super.onReceive(context, intent)
        val action = when (intent.action) {
            ACTION_PLAY_PAUSE -> PlaybackService.ACTION_PLAY_PAUSE
            ACTION_NEXT -> PlaybackService.ACTION_NEXT
            ACTION_PREV -> PlaybackService.ACTION_PREV
            else -> null
        }
        if (action != null) {
            val service = Intent(context, PlaybackService::class.java).setAction(action)
            androidx.core.content.ContextCompat.startForegroundService(context, service)
        }
        refresh(context)
    }

    companion object {
        const val ACTION_PLAY_PAUSE = "com.nitin.musicwidget.PLAY_PAUSE"
        const val ACTION_NEXT = "com.nitin.musicwidget.NEXT"
        const val ACTION_PREV = "com.nitin.musicwidget.PREV"

        fun refresh(context: Context) {
            val manager = AppWidgetManager.getInstance(context)
            val ids = manager.getAppWidgetIds(ComponentName(context, MusicWidgetProvider::class.java))
            ids.forEach { manager.updateAppWidget(it, buildViews(context)) }
        }

        private fun buildViews(context: Context): RemoteViews {
            val prefs = context.getSharedPreferences("music", Context.MODE_PRIVATE)
            val playlist = prefs.getString("playlist", null)
            val views = RemoteViews(context.packageName, R.layout.widget_music)
            views.setTextViewText(R.id.song_title, if (playlist.isNullOrBlank()) "Choose a song" else "Local MP3 playlist")
            views.setTextViewText(R.id.song_artist, if (playlist.isNullOrBlank()) "Open app to select audio" else "Ready to play")
            views.setOnClickPendingIntent(R.id.play_pause, pending(context, ACTION_PLAY_PAUSE, 1))
            views.setOnClickPendingIntent(R.id.next, pending(context, ACTION_NEXT, 2))
            views.setOnClickPendingIntent(R.id.previous, pending(context, ACTION_PREV, 3))
            views.setOnClickPendingIntent(R.id.song_title,
                PendingIntent.getActivity(context, 4, Intent(context, MainActivity::class.java),
                    PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE))
            return views
        }

        private fun pending(context: Context, action: String, request: Int): PendingIntent {
            val intent = Intent(context, MusicWidgetProvider::class.java).setAction(action)
            return PendingIntent.getBroadcast(context, request, intent,
                PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE)
        }
    }
}
