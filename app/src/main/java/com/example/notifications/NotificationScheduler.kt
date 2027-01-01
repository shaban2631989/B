package com.example.notifications

import android.app.AlarmManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import com.example.data.content.AdhanSoundMode
import com.example.data.content.CustomAdhkarCatalog
import com.example.data.content.MuezzinCatalog
import com.example.data.content.NotificationDisplayStyle
import com.example.data.content.SalawatCatalog
import com.example.data.local.UserPreferences
import com.example.data.prayer.DailyPrayerSchedule
import com.example.data.prayer.PrayerType
import java.util.Calendar

object NotificationScheduler {

    private const val REQ_BASE_PRAYER = 2000
    private const val REQ_BASE_PRE_PRAYER = 2100
    private const val REQ_MORNING_ADHKAR = 3001
    private const val REQ_EVENING_ADHKAR = 3002
    private const val REQ_SLEEP_ADHKAR = 3003
    private const val REQ_SALAWAT = 4001
    private const val REQ_BASE_CUSTOM_DHIKR = 5000

    fun scheduleAll(context: Context, schedule: DailyPrayerSchedule, prefs: UserPreferences) {
        AdhanReminderReceiver.ensureChannel(context)
        val alarmManager = context.getSystemService(Context.ALARM_SERVICE) as AlarmManager

        // Cancel existing prayer, pre-prayer & adhkar alarms
        PrayerType.entries.forEachIndexed { idx, _ ->
            cancelAlarm(context, alarmManager, REQ_BASE_PRAYER + idx)
            cancelAlarm(context, alarmManager, REQ_BASE_PRE_PRAYER + idx)
        }
        cancelAlarm(context, alarmManager, REQ_MORNING_ADHKAR)
        cancelAlarm(context, alarmManager, REQ_EVENING_ADHKAR)
        cancelAlarm(context, alarmManager, REQ_SLEEP_ADHKAR)
        cancelAlarm(context, alarmManager, REQ_SALAWAT)
        for (i in 0 until 60) {
            cancelAlarm(context, alarmManager, REQ_BASE_CUSTOM_DHIKR + i)
        }

        val now = System.currentTimeMillis()
        val muezzin = MuezzinCatalog.byId(prefs.selectedMuezzinId, prefs.customMuezzinVoices)
        val postAdhanDua = if (prefs.showAdhanDuaInNotification) {
            "\nاللَّهُمَّ رَبَّ هَذِهِ الدَّعْوَةِ التَّامَّةِ وَالصَّلَاةِ الْقَائِمَةِ آتِ مُحَمَّدًا الْوَسِيلَةَ وَالْفَضِيلَةَ"
        } else ""

        if (prefs.prayerNotificationsEnabled) {
            schedule.entries.forEachIndexed { idx, entry ->
                if (entry.type == PrayerType.SUNRISE) return@forEachIndexed
                val enabled = when (entry.type) {
                    PrayerType.FAJR -> prefs.fajrNotify
                    PrayerType.DHUHR -> prefs.dhuhrNotify
                    PrayerType.ASR -> prefs.asrNotify
                    PrayerType.MAGHRIB -> prefs.maghribNotify
                    PrayerType.ISHA -> prefs.ishaNotify
                    PrayerType.SUNRISE -> false
                }
                if (!enabled) return@forEachIndexed

                val triggerAt = if (entry.timestampMillis > now) {
                    entry.timestampMillis
                } else {
                    entry.timestampMillis + 24L * 60L * 60L * 1000L
                }
                scheduleSingle(
                    context, alarmManager, REQ_BASE_PRAYER + idx, triggerAt,
                    title = "حان الآن موعد أذان ${entry.type.nameAr}",
                    body = "${schedule.city.nameAr} • ${entry.formattedArabic()} • بصوت ${muezzin.nameAr}$postAdhanDua",
                    soundMode = prefs.adhanSoundMode,
                    displayStyle = prefs.adhanDisplayStyle,
                    adhanRawResId = muezzin.rawResId ?: 0,
                    adhanLocalFilePath = muezzin.localFilePath
                )

                if (prefs.preAdhanMinutes > 0) {
                    val preTrigger = triggerAt - prefs.preAdhanMinutes * 60_000L
                    if (preTrigger > now) {
                        scheduleSingle(
                            context, alarmManager, REQ_BASE_PRE_PRAYER + idx, preTrigger,
                            title = "اقترب موعد صلاة ${entry.type.nameAr}",
                            body = "متبقي ${prefs.preAdhanMinutes} دقيقة على أذان ${entry.type.nameAr} (${entry.formattedArabic()})",
                            soundMode = AdhanSoundMode.VIBRATE_ONLY,
                            displayStyle = prefs.adhanDisplayStyle
                        )
                    }
                }
            }

            if (prefs.morningAdhkarNotify) {
                val cal = nextTimeOfDay(prefs.morningAdhkarHour, prefs.morningAdhkarMinute)
                scheduleSingle(
                    context, alarmManager, REQ_MORNING_ADHKAR, cal.timeInMillis,
                    title = "تذكير بأذكار الصباح",
                    body = "ابدأ يومك بذكر الله وطمأنينة القلب • افتح أذكار الصباح الآن",
                    soundMode = prefs.adhanSoundMode,
                    displayStyle = prefs.adhanDisplayStyle
                )
            }

            if (prefs.eveningAdhkarNotify) {
                val cal = nextTimeOfDay(prefs.eveningAdhkarHour, prefs.eveningAdhkarMinute)
                scheduleSingle(
                    context, alarmManager, REQ_EVENING_ADHKAR, cal.timeInMillis,
                    title = "تذكير بأذكار المساء",
                    body = "حصّن نفسك بأذكار المساء • ألا بذكر الله تطمئن القلوب",
                    soundMode = prefs.adhanSoundMode,
                    displayStyle = prefs.adhanDisplayStyle
                )
            }

            if (prefs.sleepAdhkarNotify) {
                val cal = nextTimeOfDay(prefs.sleepAdhkarHour, prefs.sleepAdhkarMinute)
                scheduleSingle(
                    context, alarmManager, REQ_SLEEP_ADHKAR, cal.timeInMillis,
                    title = "تذكير بأذكار النوم",
                    body = "باسمك ربي وضعت جنبي • اقرأ أذكار النوم قبل المنام",
                    soundMode = prefs.adhanSoundMode,
                    displayStyle = prefs.adhanDisplayStyle
                )
            }
        }

        // Schedule individual per-Dhikr timed notifications
        val scheduledItems = CustomAdhkarCatalog.allEffectiveItems(prefs.dhikrConfigs)
            .filter { it.enabled && it.notifyAtScheduledTime && it.scheduledHour != null }
            .take(60)
        scheduledItems.forEachIndexed { index, entry ->
            val h = entry.scheduledHour ?: return@forEachIndexed
            val m = entry.scheduledMinute ?: 0
            val cal = nextTimeOfDay(h, m)
            scheduleSingle(
                context, alarmManager, REQ_BASE_CUSTOM_DHIKR + index, cal.timeInMillis,
                title = "موعد ذكر: ${entry.item.category.titleAr}",
                body = "${entry.item.textAr}\n(${entry.item.referenceAr})",
                soundMode = prefs.adhanSoundMode,
                displayStyle = prefs.adhanDisplayStyle
            )
        }

        // Schedule Salawat ("صلِّ على النبي ﷺ") reminder respecting start time and custom formula
        if (prefs.salawatEnabled && prefs.salawatIntervalMinutes > 0) {
            val formula = SalawatCatalog.byId(prefs.salawatFormulaId, prefs.salawatOverrides)
            val intervalMs = prefs.salawatIntervalMinutes.coerceAtLeast(1) * 60_000L
            val firstTrigger = if (prefs.salawatStartMode != com.example.data.content.SalawatStartMode.ALWAYS) {
                val startToday = Calendar.getInstance().apply {
                    set(Calendar.HOUR_OF_DAY, prefs.salawatStartHour)
                    set(Calendar.MINUTE, prefs.salawatStartMinute)
                    set(Calendar.SECOND, 0)
                }.timeInMillis
                if (now < startToday) startToday else now + intervalMs
            } else {
                now + intervalMs
            }
            val intent = Intent(context, AdhanReminderReceiver::class.java).apply {
                putExtra(AdhanReminderReceiver.EXTRA_TITLE, "صلِّ على النبي ﷺ")
                putExtra(AdhanReminderReceiver.EXTRA_BODY, "${formula.textAr}\n${formula.virtueAr}")
                putExtra(AdhanReminderReceiver.EXTRA_NOTIF_ID, REQ_SALAWAT)
                putExtra(
                    AdhanReminderReceiver.EXTRA_SOUND_MODE,
                    if (prefs.salawatSoundEnabled) AdhanSoundMode.SHORT_TAKBIR.name
                    else AdhanSoundMode.SILENT.name
                )
                putExtra(AdhanReminderReceiver.EXTRA_DISPLAY_STYLE, prefs.adhanDisplayStyle.name)
            }
            val pi = PendingIntent.getBroadcast(
                context, REQ_SALAWAT, intent,
                PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
            )
            alarmManager.setInexactRepeating(
                AlarmManager.RTC_WAKEUP,
                firstTrigger,
                intervalMs,
                pi
            )
        }
    }

    private fun nextTimeOfDay(hour: Int, minute: Int): Calendar {
        return Calendar.getInstance().apply {
            set(Calendar.HOUR_OF_DAY, hour)
            set(Calendar.MINUTE, minute)
            set(Calendar.SECOND, 0)
            if (timeInMillis <= System.currentTimeMillis()) {
                add(Calendar.DAY_OF_YEAR, 1)
            }
        }
    }

    private fun scheduleSingle(
        context: Context,
        alarmManager: AlarmManager,
        requestCode: Int,
        triggerAtMillis: Long,
        title: String,
        body: String,
        soundMode: AdhanSoundMode,
        displayStyle: NotificationDisplayStyle,
        adhanRawResId: Int = 0,
        adhanLocalFilePath: String? = null
    ) {
        val intent = Intent(context, AdhanReminderReceiver::class.java).apply {
            putExtra(AdhanReminderReceiver.EXTRA_TITLE, title)
            putExtra(AdhanReminderReceiver.EXTRA_BODY, body)
            putExtra(AdhanReminderReceiver.EXTRA_NOTIF_ID, requestCode)
            putExtra(AdhanReminderReceiver.EXTRA_SOUND_MODE, soundMode.name)
            putExtra(AdhanReminderReceiver.EXTRA_DISPLAY_STYLE, displayStyle.name)
            if (adhanRawResId != 0) {
                putExtra(AdhanReminderReceiver.EXTRA_ADHAN_RAW_RES, adhanRawResId)
            }
            if (!adhanLocalFilePath.isNullOrBlank()) {
                putExtra(AdhanReminderReceiver.EXTRA_ADHAN_LOCAL_PATH, adhanLocalFilePath)
            }
        }
        val pi = PendingIntent.getBroadcast(
            context, requestCode, intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )
        val canExact = android.os.Build.VERSION.SDK_INT < android.os.Build.VERSION_CODES.S ||
            alarmManager.canScheduleExactAlarms()
        if (canExact) {
            runCatching {
                alarmManager.setExactAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, triggerAtMillis, pi)
            }.onFailure {
                alarmManager.setAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, triggerAtMillis, pi)
            }
        } else {
            alarmManager.setAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, triggerAtMillis, pi)
        }
    }

    private fun cancelAlarm(context: Context, alarmManager: AlarmManager, requestCode: Int) {
        val intent = Intent(context, AdhanReminderReceiver::class.java)
        val pi = PendingIntent.getBroadcast(
            context, requestCode, intent,
            PendingIntent.FLAG_NO_CREATE or PendingIntent.FLAG_IMMUTABLE
        )
        if (pi != null) alarmManager.cancel(pi)
    }
}
