package com.nitin.musicwidget

import android.content.Intent
import android.net.Uri
import androidx.media3.common.MediaItem
import androidx.media3.common.Player
import androidx.media3.exoplayer.ExoPlayer
import androidx.media3.session.MediaSession
import androidx.media3.session.MediaSessionService

class PlaybackService : MediaSessionService() {
    private var player: ExoPlayer? = null
    private var session: MediaSession? = null

    override fun onCreate() {
        super.onCreate()
        player = ExoPlayer.Builder(this).build()
        session = MediaSession.Builder(this, player!!).build()
        player?.addListener(object : Player.Listener {
            override fun onIsPlayingChanged(isPlaying: Boolean) = MusicWidgetProvider.refresh(this@PlaybackService)
            override fun onMediaItemTransition(mediaItem: MediaItem?, reason: Int) = MusicWidgetProvider.refresh(this@PlaybackService)
        })
    }

    override fun onStartCommand(intent: Intent?, flags: Int, startId: Int): Int {
        when (intent?.action) {
            ACTION_LOAD -> {
                val items = intent.getStringArrayListExtra(EXTRA_URIS).orEmpty().map { MediaItem.fromUri(Uri.parse(it)) }
                player?.setMediaItems(items); player?.prepare(); player?.play()
            }
            ACTION_PLAY_PAUSE -> player?.let { if (it.isPlaying) it.pause() else it.play() }
            ACTION_NEXT -> player?.seekToNextMediaItem()
            ACTION_PREV -> player?.seekToPreviousMediaItem()
        }
        MusicWidgetProvider.refresh(this)
        return super.onStartCommand(intent, flags, startId)
    }

    override fun onGetSession(controllerInfo: MediaSession.ControllerInfo): MediaSession? = session

    override fun onDestroy() {
        session?.release(); player?.release(); session = null; player = null
        super.onDestroy()
    }

    companion object {
        const val ACTION_LOAD = "com.nitin.musicwidget.LOAD"
        const val ACTION_PLAY_PAUSE = "com.nitin.musicwidget.PLAY_PAUSE"
        const val ACTION_NEXT = "com.nitin.musicwidget.NEXT"
        const val ACTION_PREV = "com.nitin.musicwidget.PREV"
        const val EXTRA_URIS = "audio_uris"
    }
}
