package com.example.mireproductor

import android.app.*
import android.content.Context
import android.content.Intent
import android.content.pm.ServiceInfo
import android.net.Uri
import android.os.Build
import android.os.IBinder
import androidx.core.app.NotificationCompat
import androidx.media3.common.MediaItem
import androidx.media3.exoplayer.ExoPlayer

class PlayerService : Service() {

    companion object {
        var player: ExoPlayer? = null
        var currentTitle: String? = null
        var currentUri: String? = null
    }

    private val CHANNEL_ID = "player_channel"
    private val NOTIFICATION_ID = 1

    override fun onBind(intent: Intent?): IBinder? = null

    override fun onCreate() {
        super.onCreate()
        if (player == null) {
            player = ExoPlayer.Builder(this).build()
        }
    }

    override fun onStartCommand(intent: Intent?, flags: Int, startId: Int): Int {
        val command = intent?.getStringExtra("command")

        if (command != null) {
            when (command) {
                "toggle" -> togglePlayPause()
                "stop" -> stopPlayback()
            }
            MusicWidgetProvider.updateWidget(this)
            return START_NOT_STICKY
        }

        val title = intent?.getStringExtra("title") ?: "Audio"
        val uriString = intent?.getStringExtra("uri") ?: ""

        if (uriString.isNotEmpty()) {
            if (uriString != currentUri) {
                currentTitle = title
                currentUri = uriString
                playNewAudio(uriString)
            }
        }

        startForegroundNotification(currentTitle ?: "Reproduciendo audio")
        MusicWidgetProvider.updateWidget(this)

        return START_NOT_STICKY
    }

    private fun playNewAudio(uriString: String) {
        try {
            val uri = Uri.parse(uriString)
            val mediaItem = MediaItem.fromUri(uri)
            player?.apply {
                stop()
                clearMediaItems()
                setMediaItem(mediaItem)
                prepare()
                play()
            }
        } catch (e: Exception) {
            e.printStackTrace()
        }
    }

    private fun togglePlayPause() {
        player?.let {
            if (it.isPlaying) it.pause() else it.play()
        }
    }

    private fun stopPlayback() {
        player?.stop()
        player?.clearMediaItems()
        stopForeground(STOP_FOREGROUND_REMOVE)
        stopSelf()
        currentTitle = null
        currentUri = null
        MusicWidgetProvider.updateWidget(this)
    }

    private fun startForegroundNotification(title: String) {
        createNotificationChannel()
        val notification = NotificationCompat.Builder(this, CHANNEL_ID)
            .setContentTitle(title)
            .setContentText("Reproduciendo con ExoPlayer")
            .setSmallIcon(R.drawable.ic_music_note)
            .setOngoing(true)
            .build()

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
            startForeground(
                NOTIFICATION_ID,
                notification,
                ServiceInfo.FOREGROUND_SERVICE_TYPE_MEDIA_PLAYBACK
            )
        } else {
            startForeground(NOTIFICATION_ID, notification)
        }
    }

    private fun createNotificationChannel() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val channel = NotificationChannel(
                CHANNEL_ID,
                "Music Player",
                NotificationManager.IMPORTANCE_LOW
            )
            val manager = getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
            manager.createNotificationChannel(channel)
        }
    }

    override fun onDestroy() {
        player?.release()
        player = null
        currentTitle = null
        currentUri = null
        super.onDestroy()
    }
}
