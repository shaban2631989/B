package com.example.widget

import android.appwidget.AppWidgetManager
import android.appwidget.AppWidgetProvider
import android.content.Context

class PrayerTimesWidgetProvider : AppWidgetProvider() {
    override fun onUpdate(context: Context, appWidgetManager: AppWidgetManager, appWidgetIds: IntArray) {
        WidgetUpdateHelper.updatePrayerTimes(context)
    }

    override fun onEnabled(context: Context) {
        WidgetUpdateHelper.updatePrayerTimes(context)
    }
}
