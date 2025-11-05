package com.example.mireproductor

import android.app.PendingIntent
import android.appwidget.AppWidgetManager
import android.appwidget.AppWidgetProvider
import android.content.ComponentName
import android.content.Context
import android.content.Intent
import android.widget.RemoteViews

class MusicWidgetProvider : AppWidgetProvider() {

    companion object {
        private const val ACTION_WIDGET_PLAY_PAUSE = "com.example.mireproductor.WIDGET_PLAY_PAUSE"
        private const val ACTION_WIDGET_STOP = "com.example.mireproductor.WIDGET_STOP"

        fun updateWidget(context: Context) {
            val mgr = AppWidgetManager.getInstance(context)
            val thisWidget = ComponentName(context, MusicWidgetProvider::class.java)
            val ids = mgr.getAppWidgetIds(thisWidget)
            if (ids.isEmpty()) return

            val rv = RemoteViews(context.packageName, R.layout.widget_player)

            rv.setTextViewText(R.id.widgetTitle, PlayerService.currentTitle ?: "Sin canción")

            val coverRes = when (PlayerService.currentTitle) {
                "Sky Fortress - Waterflame" -> R.drawable.cover1
                "Arrival To Earth - Steve Jablonsky" -> R.drawable.cover2
                else -> R.drawable.ic_music_note
            }

            rv.setImageViewResource(R.id.widgetCover, coverRes)
            AppWidgetManager.getInstance(context).partiallyUpdateAppWidget(ids, rv)

            val playIntent = Intent(context, MusicWidgetProvider::class.java).apply {
                action = ACTION_WIDGET_PLAY_PAUSE
            }
            val pPlay = PendingIntent.getBroadcast(
                context,
                1001,
                playIntent,
                PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
            )
            rv.setOnClickPendingIntent(R.id.btnWidgetPlay, pPlay)

            val stopIntent = Intent(context, MusicWidgetProvider::class.java).apply {
                action = ACTION_WIDGET_STOP
            }
            val pStop = PendingIntent.getBroadcast(
                context,
                1002,
                stopIntent,
                PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
            )
            rv.setOnClickPendingIntent(R.id.btnWidgetStop, pStop)

            val isPlaying = PlayerService.player?.isPlaying == true
            val playRes = if (isPlaying) R.drawable.ic_pause else R.drawable.ic_play
            rv.setImageViewResource(R.id.btnWidgetPlay, playRes)

            mgr.updateAppWidget(ids, rv)
        }
    }

    override fun onUpdate(context: Context, appWidgetManager: AppWidgetManager, appWidgetIds: IntArray) {
        updateWidget(context)
    }

    override fun onReceive(context: Context, intent: Intent) {
        super.onReceive(context, intent)
        when (intent.action) {
            ACTION_WIDGET_PLAY_PAUSE -> {
                val svc = Intent(context, PlayerService::class.java).apply {
                    putExtra("command", "toggle")
                }
                context.startService(svc)
            }
            ACTION_WIDGET_STOP -> {
                val svc = Intent(context, PlayerService::class.java).apply {
                    putExtra("command", "stop")
                }
                context.startService(svc)
            }
        }
        updateWidget(context)
    }
}
