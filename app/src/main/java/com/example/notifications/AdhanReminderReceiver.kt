package com.example.notifications

import android.Manifest
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.media.AudioAttributes
import android.media.MediaPlayer
import android.media.RingtoneManager
import android.net.Uri
import android.os.Build
import androidx.core.app.NotificationCompat
import androidx.core.app.NotificationManagerCompat
import androidx.core.content.ContextCompat
import com.example.MainActivity
import com.example.R
import com.example.data.content.AdhanSoundMode
import com.example.data.content.NotificationDisplayStyle
import java.io.File

class AdhanReminderReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent) {
        if (intent.action == ACTION_STOP_ADHAN) {
            stopActiveAdhanAudio()
            val notifId = intent.getIntExtra(EXTRA_NOTIF_ID, -1)
            if (notifId > 0) {
                runCatching { NotificationManagerCompat.from(context).cancel(notifId) }
            }
            return
        }

        val title = intent.getStringExtra(EXTRA_TITLE) ?: "حان وقت الذكر والصلاة"
        val body = intent.getStringExtra(EXTRA_BODY) ?: "ألا بذكر الله تطمئن القلوب"
        val notifId = intent.getIntExtra(EXTRA_NOTIF_ID, 1001)
        val soundModeName = intent.getStringExtra(EXTRA_SOUND_MODE) ?: AdhanSoundMode.FULL_ADHAN.name
        val styleName = intent.getStringExtra(EXTRA_DISPLAY_STYLE) ?: NotificationDisplayStyle.EXPANDED_CARD.name
        val soundMode = AdhanSoundMode.entries.firstOrNull { it.name == soundModeName } ?: AdhanSoundMode.FULL_ADHAN
        val style = NotificationDisplayStyle.entries.firstOrNull { it.name == styleName } ?: NotificationDisplayStyle.EXPANDED_CARD
        val rawResId = intent.getIntExtra(EXTRA_ADHAN_RAW_RES, 0)
        val localFilePath = intent.getStringExtra(EXTRA_ADHAN_LOCAL_PATH)

        val playCustomAdhan = soundMode == AdhanSoundMode.FULL_ADHAN &&
            (rawResId != 0 || !localFilePath.isNullOrBlank())

        showNotification(
            context = context,
            title = title,
            body = body,
            notifId = notifId,
            soundMode = soundMode,
            displayStyle = style,
            includeStopAction = playCustomAdhan
        )

        if (playCustomAdhan) {
            playOfflineAdhanAudioInternal(context, rawResId, localFilePath)
            // Launch full screen adhan overlay activity
            runCatching {
                val fullScreenIntent = Intent(context, com.example.ui.AdhanFullScreenActivity::class.java).apply {
                    putExtra(EXTRA_TITLE, title)
                    putExtra(EXTRA_BODY, body)
                    putExtra(EXTRA_NOTIF_ID, notifId)
                    if (rawResId != 0) putExtra(EXTRA_ADHAN_RAW_RES, rawResId)
                    if (!localFilePath.isNullOrBlank()) putExtra(EXTRA_ADHAN_LOCAL_PATH, localFilePath)
                    flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP
                }
                context.startActivity(fullScreenIntent)
            }
        } else if (notifId == 4001) {
            // Salawat reminder: apply audio ducking
            runCatching {
                val audioManager = context.getSystemService(Context.AUDIO_SERVICE) as? android.media.AudioManager
                audioManager?.adjustStreamVolume(android.media.AudioManager.STREAM_MUSIC, android.media.AudioManager.ADJUST_LOWER, 0)
            }
        }
    }

    companion object {
        const val ACTION_STOP_ADHAN = "com.example.action.STOP_ADHAN"
        const val CHANNEL_ID = "noor_prayer_adhkar_channel"
        const val CHANNEL_ADHAN_SILENT_BASE = "noor_prayer_adhan_custom_audio_channel"
        const val CHANNEL_VIBRATE = "noor_prayer_vibrate_channel"
        const val CHANNEL_SILENT = "noor_prayer_silent_channel"
        const val EXTRA_TITLE = "extra_title"
        const val EXTRA_BODY = "extra_body"
        const val EXTRA_NOTIF_ID = "extra_notif_id"
        const val EXTRA_SOUND_MODE = "extra_sound_mode"
        const val EXTRA_DISPLAY_STYLE = "extra_display_style"
        const val EXTRA_ADHAN_RAW_RES = "extra_adhan_raw_res"
        const val EXTRA_ADHAN_LOCAL_PATH = "extra_adhan_local_path"

        @Volatile
        private var activeAdhanPlayer: MediaPlayer? = null

        fun stopActiveAdhanAudio() {
            runCatching {
                activeAdhanPlayer?.stop()
                activeAdhanPlayer?.release()
            }
            activeAdhanPlayer = null
        }

        fun playOfflineAdhanAudioInternal(
            context: Context,
            rawResId: Int,
            localFilePath: String?
        ) {
            stopActiveAdhanAudio()
            val appCtx = context.applicationContext
            val targetUri = when {
                !localFilePath.isNullOrBlank() && File(localFilePath).let { it.exists() && it.length() > 0L } ->
                    Uri.fromFile(File(localFilePath))
                rawResId != 0 ->
                    Uri.parse("android.resource://${appCtx.packageName}/$rawResId")
                else -> null
            } ?: return

            runCatching {
                val mp = MediaPlayer().apply {
                    setAudioAttributes(
                        AudioAttributes.Builder()
                            .setUsage(AudioAttributes.USAGE_ALARM)
                            .setContentType(AudioAttributes.CONTENT_TYPE_MUSIC)
                            .build()
                    )
                    setDataSource(appCtx, targetUri)
                    setOnPreparedListener { it.start() }
                    setOnCompletionListener {
                        it.release()
                        if (activeAdhanPlayer === it) activeAdhanPlayer = null
                    }
                    setOnErrorListener { player, _, _ ->
                        player.release()
                        if (activeAdhanPlayer === player) activeAdhanPlayer = null
                        true
                    }
                    prepareAsync()
                }
                activeAdhanPlayer = mp
            }
        }

        fun ensureChannel(context: Context) {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                val manager = context.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager

                val soundChannel = NotificationChannel(
                    CHANNEL_ID,
                    context.getString(R.string.notification_channel_prayer),
                    NotificationManager.IMPORTANCE_HIGH
                ).apply {
                    description = context.getString(R.string.notification_channel_prayer_desc)
                    enableVibration(true)
                    setSound(RingtoneManager.getDefaultUri(RingtoneManager.TYPE_NOTIFICATION), null)
                }

                val customAdhanChannel = NotificationChannel(
                    CHANNEL_ADHAN_SILENT_BASE,
                    "تشغيل الأذان الكامل بالصوت المختار",
                    NotificationManager.IMPORTANCE_HIGH
                ).apply {
                    description = "يعرض إشعار الأذان ويشغّل ملف المؤذن المختار بدون تكرار نغمة النظام"
                    enableVibration(true)
                    setSound(null, null)
                }

                val vibrateChannel = NotificationChannel(
                    CHANNEL_VIBRATE,
                    "تنبيهات بالاهتزاز فقط",
                    NotificationManager.IMPORTANCE_DEFAULT
                ).apply {
                    description = "إشعارات الصلاة والأذكار بالاهتزاز"
                    enableVibration(true)
                    setSound(null, null)
                }

                val silentChannel = NotificationChannel(
                    CHANNEL_SILENT,
                    "إشعارات هادئة صامتة",
                    NotificationManager.IMPORTANCE_LOW
                ).apply {
                    description = "إشعارات مرئية هادئة"
                    enableVibration(false)
                    setSound(null, null)
                }

                manager.createNotificationChannel(soundChannel)
                manager.createNotificationChannel(customAdhanChannel)
                manager.createNotificationChannel(vibrateChannel)
                manager.createNotificationChannel(silentChannel)
            }
        }

        fun showNotification(
            context: Context,
            title: String,
            body: String,
            notifId: Int,
            soundMode: AdhanSoundMode = AdhanSoundMode.FULL_ADHAN,
            displayStyle: NotificationDisplayStyle = NotificationDisplayStyle.EXPANDED_CARD,
            includeStopAction: Boolean = false
        ) {
            ensureChannel(context)
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU &&
                ContextCompat.checkSelfPermission(context, Manifest.permission.POST_NOTIFICATIONS)
                != PackageManager.PERMISSION_GRANTED
            ) {
                return
            }

            val channelId = when {
                includeStopAction -> CHANNEL_ADHAN_SILENT_BASE
                soundMode == AdhanSoundMode.FULL_ADHAN || soundMode == AdhanSoundMode.SHORT_TAKBIR -> CHANNEL_ID
                soundMode == AdhanSoundMode.VIBRATE_ONLY -> CHANNEL_VIBRATE
                else -> CHANNEL_SILENT
            }

            val priority = when {
                soundMode == AdhanSoundMode.SILENT || displayStyle == NotificationDisplayStyle.QUIET_BADGE ->
                    NotificationCompat.PRIORITY_LOW
                soundMode == AdhanSoundMode.VIBRATE_ONLY -> NotificationCompat.PRIORITY_DEFAULT
                else -> NotificationCompat.PRIORITY_HIGH
            }

            val openIntent = Intent(context, MainActivity::class.java).apply {
                flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP
            }
            val pendingIntent = PendingIntent.getActivity(
                context, notifId, openIntent,
                PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
            )

            val builder = NotificationCompat.Builder(context, channelId)
                .setSmallIcon(R.mipmap.ic_launcher)
                .setContentTitle(title)
                .setContentText(body)
                .setPriority(priority)
                .setAutoCancel(true)
                .setContentIntent(pendingIntent)

            if (includeStopAction) {
                val stopIntent = Intent(context, AdhanReminderReceiver::class.java).apply {
                    action = ACTION_STOP_ADHAN
                    putExtra(EXTRA_NOTIF_ID, notifId)
                }
                val stopPendingIntent = PendingIntent.getBroadcast(
                    context,
                    notifId + 7000,
                    stopIntent,
                    PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
                )
                builder.addAction(android.R.drawable.ic_media_pause, "إيقاف الأذان", stopPendingIntent)
                builder.setDeleteIntent(stopPendingIntent)
            }

            if (displayStyle == NotificationDisplayStyle.EXPANDED_CARD) {
                builder.setStyle(NotificationCompat.BigTextStyle().bigText(body))
            }

            NotificationManagerCompat.from(context).notify(notifId, builder.build())
        }
    }
}
