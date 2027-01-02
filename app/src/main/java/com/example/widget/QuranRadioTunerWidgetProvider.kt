package com.example.widget

import android.appwidget.AppWidgetManager
import android.appwidget.AppWidgetProvider
import android.content.Context

class QuranRadioTunerWidgetProvider : AppWidgetProvider() {
    override fun onUpdate(context: Context, appWidgetManager: AppWidgetManager, appWidgetIds: IntArray) {
        WidgetUpdateHelper.updateRadioTuner(context)
    }

    override fun onEnabled(context: Context) {
        WidgetUpdateHelper.updateRadioTuner(context)
    }
}
