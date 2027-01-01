package com.example.notifications

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import com.example.data.local.AppPreferences
import com.example.data.prayer.CalculationMethod
import com.example.data.prayer.IslamicCities
import com.example.data.prayer.PrayerTimeCalculator
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch

class BootCompletedReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent) {
        val action = intent.action ?: return
        if (action != Intent.ACTION_BOOT_COMPLETED && action != Intent.ACTION_MY_PACKAGE_REPLACED) {
            return
        }
        val pendingResult = goAsync()
        CoroutineScope(Dispatchers.IO).launch {
            try {
                val prefs = AppPreferences(context.applicationContext).preferencesFlow.first()
                val city = IslamicCities.resolveEffectiveCity(
                    selectedCityId = prefs.selectedCityId,
                    useCustomLocation = prefs.useCustomLocation,
                    customLat = prefs.customLatitude,
                    customLon = prefs.customLongitude,
                    customName = prefs.customLocationName,
                    customTimeZoneId = prefs.customTimeZoneId
                )
                val method = CalculationMethod.entries.firstOrNull { it.id == prefs.selectedMethodId }
                    ?: city.defaultMethod
                val schedule = PrayerTimeCalculator.calculateSchedule(city, method)
                NotificationScheduler.scheduleAll(context.applicationContext, schedule, prefs)
            } catch (_: Exception) {
                // Ignore transient errors during boot reschedule
            } finally {
                pendingResult.finish()
            }
        }
    }
}
