package com.example.notifications

import android.Manifest
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Build
import androidx.core.app.NotificationCompat
import androidx.core.app.NotificationManagerCompat
import androidx.core.content.ContextCompat
import com.example.MainActivity
import com.example.R
import com.example.data.audio.AudioPlayerState

object MediaPlaybackNotificationManager {

    const val CHANNEL_ID = "noor_playback_channel"
    const val NOTIFICATION_ID = 1099

    const val ACTION_PLAY_PAUSE = "com.example.action.MEDIA_PLAY_PAUSE"
    const val ACTION_SKIP_NEXT = "com.example.action.MEDIA_SKIP_NEXT"
    const val ACTION_SKIP_PREV = "com.example.action.MEDIA_SKIP_PREV"
    const val ACTION_STOP = "com.example.action.MEDIA_STOP"

    fun ensureChannel(context: Context) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val manager = context.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
            val channel = NotificationChannel(
                CHANNEL_ID,
                "مشغل الصوتيات والقرآن والراديو",
                NotificationManager.IMPORTANCE_LOW
            ).apply {
                description = "إشعارات التحكم في تشغيل القرآن الكريم والمحاضرات والراديو الإسلامي"
                enableVibration(false)
                setSound(null, null)
                setShowBadge(true)
            }
            manager.createNotificationChannel(channel)
        }
    }

    fun updateNotification(context: Context, state: AudioPlayerState) {
        val track = state.currentTrack
        if (track == null) {
            cancelNotification(context)
            return
        }

        ensureChannel(context)
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU &&
            ContextCompat.checkSelfPermission(context, Manifest.permission.POST_NOTIFICATIONS)
            != PackageManager.PERMISSION_GRANTED
        ) {
            return
        }

        val appCtx = context.applicationContext

        // Main content click intent: opens audio player tab in MainActivity
        val openIntent = Intent(appCtx, MainActivity::class.java).apply {
            flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP
            putExtra("target_tab", "AUDIO")
        }
        val contentPendingIntent = PendingIntent.getActivity(
            appCtx,
            201,
            openIntent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        // Previous Action
        val prevIntent = Intent(appCtx, MediaPlaybackActionReceiver::class.java).apply {
            action = ACTION_SKIP_PREV
        }
        val prevPendingIntent = PendingIntent.getBroadcast(
            appCtx,
            202,
            prevIntent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        // Play / Pause Action
        val playPauseIntent = Intent(appCtx, MediaPlaybackActionReceiver::class.java).apply {
            action = ACTION_PLAY_PAUSE
        }
        val playPausePendingIntent = PendingIntent.getBroadcast(
            appCtx,
            203,
            playPauseIntent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        // Next Action
        val nextIntent = Intent(appCtx, MediaPlaybackActionReceiver::class.java).apply {
            action = ACTION_SKIP_NEXT
        }
        val nextPendingIntent = PendingIntent.getBroadcast(
            appCtx,
            204,
            nextIntent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        // Stop Action
        val stopIntent = Intent(appCtx, MediaPlaybackActionReceiver::class.java).apply {
            action = ACTION_STOP
        }
        val stopPendingIntent = PendingIntent.getBroadcast(
            appCtx,
            205,
            stopIntent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        val isPlaying = state.isPlaying
        val playPauseIcon = if (isPlaying) android.R.drawable.ic_media_pause else android.R.drawable.ic_media_play
        val playPauseTitle = if (isPlaying) "إيقاف مؤقت" else "تشغيل"

        val subtitle = buildString {
            append(track.reciterOrSourceAr)
            if (track.subtitleAr.isNotBlank() && track.subtitleAr != track.reciterOrSourceAr) {
                append(" • ")
                append(track.subtitleAr)
            }
        }

        val builder = NotificationCompat.Builder(appCtx, CHANNEL_ID)
            .setSmallIcon(R.mipmap.ic_launcher)
            .setContentTitle(track.titleAr)
            .setContentText(subtitle)
            .setSubText(if (track.isLiveRadio) "راديو مباشر" else "تشغيل صوتي")
            .setContentIntent(contentPendingIntent)
            .setDeleteIntent(stopPendingIntent)
            .setOngoing(isPlaying)
            .setVisibility(NotificationCompat.VISIBILITY_PUBLIC)
            .setPriority(NotificationCompat.PRIORITY_LOW)
            .addAction(android.R.drawable.ic_media_previous, "السابق", prevPendingIntent)
            .addAction(playPauseIcon, playPauseTitle, playPausePendingIntent)
            .addAction(android.R.drawable.ic_media_next, "التالي", nextPendingIntent)
            .addAction(android.R.drawable.ic_menu_close_clear_cancel, "إغلاق", stopPendingIntent)

        runCatching {
            NotificationManagerCompat.from(appCtx).notify(NOTIFICATION_ID, builder.build())
        }
    }

    fun cancelNotification(context: Context) {
        runCatching {
            NotificationManagerCompat.from(context.applicationContext).cancel(NOTIFICATION_ID)
        }
    }
}
