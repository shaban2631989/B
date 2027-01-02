package com.example.widget

import android.app.PendingIntent
import android.appwidget.AppWidgetManager
import android.content.ComponentName
import android.content.Context
import android.content.Intent
import android.widget.RemoteViews
import com.example.MainActivity
import com.example.R
import com.example.data.audio.AudioPlayerState
import com.example.data.audio.IslamicAudioPlayer
import com.example.data.prayer.CalculationMethod
import com.example.data.prayer.IslamicCities
import com.example.data.prayer.PrayerTimeCalculator
import com.example.data.prayer.PrayerType

object WidgetUpdateHelper {

    fun updateAll(context: Context) {
        updatePrayerTimes(context)
        updateNowPlaying(context, IslamicAudioPlayer.activeInstance?.state?.value)
        updateTasbih(context, 0, null)
        updateQuickSections(context)
        updateRadioTuner(context)
    }

    fun updatePrayerTimes(context: Context) {
        val appWidgetManager = AppWidgetManager.getInstance(context) ?: return
        val componentName = ComponentName(context, PrayerTimesWidgetProvider::class.java)
        val appWidgetIds = appWidgetManager.getAppWidgetIds(componentName)
        if (appWidgetIds.isEmpty()) return

        val city = IslamicCities.all.firstOrNull { it.id == "makkah" } ?: IslamicCities.all.first()
        val schedule = PrayerTimeCalculator.calculateSchedule(
            city = city,
            method = CalculationMethod.UMM_AL_QURA,
            nowMillis = System.currentTimeMillis()
        )
        val nextEntry = schedule.nextPrayer

        val openIntent = Intent(context, MainActivity::class.java).apply {
            flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP
            putExtra("target_tab", "HOME")
        }
        val openPi = PendingIntent.getActivity(
            context,
            501,
            openIntent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        val refreshIntent = Intent(context, PrayerTimesWidgetProvider::class.java).apply {
            action = AppWidgetManager.ACTION_APPWIDGET_UPDATE
            putExtra(AppWidgetManager.EXTRA_APPWIDGET_IDS, appWidgetIds)
        }
        val refreshPi = PendingIntent.getBroadcast(
            context,
            502,
            refreshIntent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        for (appWidgetId in appWidgetIds) {
            val views = RemoteViews(context.packageName, R.layout.widget_prayer_times).apply {
                setTextViewText(R.id.tv_widget_city, city.nameAr)
                val nextLabel = "القادمة: ${nextEntry.type.nameAr} ${nextEntry.formattedArabic()}"
                setTextViewText(R.id.tv_widget_next_prayer, nextLabel)

                // Fill 6 prayers
                val fajr = schedule.entries.firstOrNull { it.type == PrayerType.FAJR }?.formattedArabic() ?: "05:12"
                val sunrise = schedule.entries.firstOrNull { it.type == PrayerType.SUNRISE }?.formattedArabic() ?: "06:30"
                val dhuhr = schedule.entries.firstOrNull { it.type == PrayerType.DHUHR }?.formattedArabic() ?: "12:20"
                val asr = schedule.entries.firstOrNull { it.type == PrayerType.ASR }?.formattedArabic() ?: "03:40"
                val maghrib = schedule.entries.firstOrNull { it.type == PrayerType.MAGHRIB }?.formattedArabic() ?: "06:05"
                val isha = schedule.entries.firstOrNull { it.type == PrayerType.ISHA }?.formattedArabic() ?: "07:35"

                setTextViewText(R.id.tv_time_fajr, fajr)
                setTextViewText(R.id.tv_time_sunrise, sunrise)
                setTextViewText(R.id.tv_time_dhuhr, dhuhr)
                setTextViewText(R.id.tv_time_asr, asr)
                setTextViewText(R.id.tv_time_maghrib, maghrib)
                setTextViewText(R.id.tv_time_isha, isha)

                setOnClickPendingIntent(R.id.widget_prayer_root, openPi)
                setOnClickPendingIntent(R.id.btn_widget_refresh_prayer, refreshPi)
            }
            appWidgetManager.updateAppWidget(appWidgetId, views)
        }
    }

    fun updateNowPlaying(context: Context, state: AudioPlayerState?) {
        val appWidgetManager = AppWidgetManager.getInstance(context) ?: return
        val componentName = ComponentName(context, NowPlayingWidgetProvider::class.java)
        val appWidgetIds = appWidgetManager.getAppWidgetIds(componentName)
        if (appWidgetIds.isEmpty()) return

        val track = state?.currentTrack
        val isPlaying = state?.isPlaying == true

        val openIntent = Intent(context, MainActivity::class.java).apply {
            flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP
            putExtra("target_tab", "AUDIO")
        }
        val openPi = PendingIntent.getActivity(
            context,
            511,
            openIntent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        val prevIntent = Intent(context, com.example.notifications.MediaPlaybackActionReceiver::class.java).apply {
            action = com.example.notifications.MediaPlaybackNotificationManager.ACTION_SKIP_PREV
        }
        val prevPi = PendingIntent.getBroadcast(
            context,
            512,
            prevIntent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        val playPauseIntent = Intent(context, com.example.notifications.MediaPlaybackActionReceiver::class.java).apply {
            action = com.example.notifications.MediaPlaybackNotificationManager.ACTION_PLAY_PAUSE
        }
        val playPausePi = PendingIntent.getBroadcast(
            context,
            513,
            playPauseIntent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        val nextIntent = Intent(context, com.example.notifications.MediaPlaybackActionReceiver::class.java).apply {
            action = com.example.notifications.MediaPlaybackNotificationManager.ACTION_SKIP_NEXT
        }
        val nextPi = PendingIntent.getBroadcast(
            context,
            514,
            nextIntent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        for (appWidgetId in appWidgetIds) {
            val views = RemoteViews(context.packageName, R.layout.widget_now_playing).apply {
                val title = track?.titleAr ?: "مشغل نور الإيمان"
                val subtitle = track?.reciterOrSourceAr ?: "اضغط للتشغيل أو الاستماع للبث"
                setTextViewText(R.id.tv_widget_media_title, title)
                setTextViewText(R.id.tv_widget_media_subtitle, subtitle)

                val iconRes = if (isPlaying) android.R.drawable.ic_media_pause else android.R.drawable.ic_media_play
                setImageViewResource(R.id.btn_widget_media_play_pause, iconRes)

                setOnClickPendingIntent(R.id.widget_media_info_layout, openPi)
                setOnClickPendingIntent(R.id.iv_widget_media_icon, openPi)
                setOnClickPendingIntent(R.id.btn_widget_media_prev, prevPi)
                setOnClickPendingIntent(R.id.btn_widget_media_play_pause, playPausePi)
                setOnClickPendingIntent(R.id.btn_widget_media_next, nextPi)
            }
            appWidgetManager.updateAppWidget(appWidgetId, views)
        }
    }

    fun updateNowPlayingWidgets(context: Context, state: AudioPlayerState) {
        updateNowPlaying(context, state)
    }

    fun updateTasbih(context: Context, count: Int, customDhikr: String?) {
        val appWidgetManager = AppWidgetManager.getInstance(context) ?: return
        val componentName = ComponentName(context, DailyDhikrTasbihWidgetProvider::class.java)
        val appWidgetIds = appWidgetManager.getAppWidgetIds(componentName)
        if (appWidgetIds.isEmpty()) return

        val text = customDhikr ?: "سُبْحَانَ اللَّهِ وَبِحَمْدِهِ • سُبْحَانَ اللَّهِ الْعَظِيمِ"

        val openIntent = Intent(context, MainActivity::class.java).apply {
            flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP
            putExtra("target_tab", "LIBRARY")
            putExtra("target_library", "ADHKAR")
        }
        val openPi = PendingIntent.getActivity(
            context,
            521,
            openIntent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        val incIntent = Intent(context, DailyDhikrTasbihWidgetProvider::class.java).apply {
            action = DailyDhikrTasbihWidgetProvider.ACTION_INCREMENT_TASBIH
        }
        val incPi = PendingIntent.getBroadcast(
            context,
            522,
            incIntent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        for (appWidgetId in appWidgetIds) {
            val views = RemoteViews(context.packageName, R.layout.widget_tasbih).apply {
                setTextViewText(R.id.tv_widget_dhikr_text, text)
                setTextViewText(R.id.tv_widget_tasbih_count, "$count")
                setOnClickPendingIntent(R.id.tv_widget_dhikr_text, openPi)
                setOnClickPendingIntent(R.id.btn_widget_tasbih_increment, incPi)
            }
            appWidgetManager.updateAppWidget(appWidgetId, views)
        }
    }

    fun updateQuickSections(context: Context) {
        val appWidgetManager = AppWidgetManager.getInstance(context) ?: return
        val componentName = ComponentName(context, QuickSectionsWidgetProvider::class.java)
        val appWidgetIds = appWidgetManager.getAppWidgetIds(componentName)
        if (appWidgetIds.isEmpty()) return

        fun makeIntent(tab: String, librarySub: String? = null, isQtv: Boolean = false): PendingIntent {
            val intent = Intent(context, MainActivity::class.java).apply {
                flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP
                putExtra("target_tab", tab)
                if (librarySub != null) putExtra("target_library", librarySub)
                if (isQtv) putExtra("target_qtv", true)
            }
            return PendingIntent.getActivity(
                context,
                tab.hashCode() + (librarySub?.hashCode() ?: 0),
                intent,
                PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
            )
        }

        val quranPi = makeIntent("QURAN")
        val radioPi = makeIntent("AUDIO")
        val adhkarPi = makeIntent("LIBRARY", "ADHKAR")
        val islamwebPi = makeIntent("LIBRARY", "ISLAMWEB")
        val qtvPi = makeIntent("QURAN", null, isQtv = true)

        for (appWidgetId in appWidgetIds) {
            val views = RemoteViews(context.packageName, R.layout.widget_quick_sections).apply {
                setOnClickPendingIntent(R.id.btn_sec_quran, quranPi)
                setOnClickPendingIntent(R.id.btn_sec_radio, radioPi)
                setOnClickPendingIntent(R.id.btn_sec_adhkar, adhkarPi)
                setOnClickPendingIntent(R.id.btn_sec_islamweb, islamwebPi)
                setOnClickPendingIntent(R.id.btn_sec_qtv, qtvPi)
            }
            appWidgetManager.updateAppWidget(appWidgetId, views)
        }
    }

    fun updateRadioTuner(context: Context) {
        val appWidgetManager = AppWidgetManager.getInstance(context) ?: return
        val componentName = ComponentName(context, QuranRadioTunerWidgetProvider::class.java)
        val appWidgetIds = appWidgetManager.getAppWidgetIds(componentName)
        if (appWidgetIds.isEmpty()) return

        fun makeRadioPi(stationId: String, reqCode: Int): PendingIntent {
            val intent = Intent(context, com.example.notifications.MediaPlaybackActionReceiver::class.java).apply {
                action = com.example.notifications.MediaPlaybackActionReceiver.ACTION_PLAY_RADIO_STATION
                putExtra(com.example.notifications.MediaPlaybackActionReceiver.EXTRA_STATION_ID, stationId)
            }
            return PendingIntent.getBroadcast(
                context,
                reqCode,
                intent,
                PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
            )
        }

        val cairoPi = makeRadioPi("radio_cairo", 541)
        val haramainPi = makeRadioPi("radio_makkah", 542)
        val tafsirPi = makeRadioPi("radio_tafsir", 543)

        for (appWidgetId in appWidgetIds) {
            val views = RemoteViews(context.packageName, R.layout.widget_radio_tuner).apply {
                setOnClickPendingIntent(R.id.btn_radio_cairo, cairoPi)
                setOnClickPendingIntent(R.id.btn_radio_haramain, haramainPi)
                setOnClickPendingIntent(R.id.btn_radio_tafsir, tafsirPi)
            }
            appWidgetManager.updateAppWidget(appWidgetId, views)
        }
    }
}
