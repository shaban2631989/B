package com.example.widget

import android.appwidget.AppWidgetManager
import android.appwidget.AppWidgetProvider
import android.content.Context
import android.content.Intent

class DailyDhikrTasbihWidgetProvider : AppWidgetProvider() {

    override fun onReceive(context: Context, intent: Intent) {
        super.onReceive(context, intent)
        if (intent.action == ACTION_INCREMENT_TASBIH) {
            val sp = context.getSharedPreferences("tasbih_widget_prefs", Context.MODE_PRIVATE)
            val current = sp.getInt("tasbih_count", 0) + 1
            sp.edit().putInt("tasbih_count", current).apply()
            WidgetUpdateHelper.updateTasbih(context, current, null)
        }
    }

    override fun onUpdate(context: Context, appWidgetManager: AppWidgetManager, appWidgetIds: IntArray) {
        val sp = context.getSharedPreferences("tasbih_widget_prefs", Context.MODE_PRIVATE)
        val current = sp.getInt("tasbih_count", 0)
        WidgetUpdateHelper.updateTasbih(context, current, null)
    }

    override fun onEnabled(context: Context) {
        val sp = context.getSharedPreferences("tasbih_widget_prefs", Context.MODE_PRIVATE)
        val current = sp.getInt("tasbih_count", 0)
        WidgetUpdateHelper.updateTasbih(context, current, null)
    }

    companion object {
        const val ACTION_INCREMENT_TASBIH = "com.example.action.INCREMENT_TASBIH_WIDGET"
    }
}
