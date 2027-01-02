package com.example.notifications

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import com.example.data.audio.AudioCatalog
import com.example.data.audio.IslamicAudioPlayer

class MediaPlaybackActionReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent) {
        val player = IslamicAudioPlayer.activeInstance

        when (intent.action) {
            MediaPlaybackNotificationManager.ACTION_PLAY_PAUSE -> {
                player?.togglePlayPause()
            }
            MediaPlaybackNotificationManager.ACTION_SKIP_NEXT -> {
                player?.skipNext()
            }
            MediaPlaybackNotificationManager.ACTION_SKIP_PREV -> {
                player?.skipPrevious()
            }
            MediaPlaybackNotificationManager.ACTION_STOP -> {
                player?.stop()
                MediaPlaybackNotificationManager.cancelNotification(context)
            }
            ACTION_PLAY_RADIO_STATION -> {
                val stationId = intent.getStringExtra(EXTRA_STATION_ID)
                val targetRadio = AudioCatalog.radioStations.firstOrNull { it.id == stationId }
                    ?: AudioCatalog.radioStations.firstOrNull()
                if (targetRadio != null && player != null) {
                    player.play(targetRadio, AudioCatalog.radioStations)
                }
            }
        }
    }

    companion object {
        const val ACTION_PLAY_RADIO_STATION = "com.example.action.PLAY_RADIO_STATION"
        const val EXTRA_STATION_ID = "extra_station_id"
    }
}
