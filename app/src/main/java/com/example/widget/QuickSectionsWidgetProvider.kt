package com.example.widget

import android.appwidget.AppWidgetManager
import android.appwidget.AppWidgetProvider
import android.content.Context

class QuickSectionsWidgetProvider : AppWidgetProvider() {
    override fun onUpdate(context: Context, appWidgetManager: AppWidgetManager, appWidgetIds: IntArray) {
        WidgetUpdateHelper.updateQuickSections(context)
    }

    override fun onEnabled(context: Context) {
        WidgetUpdateHelper.updateQuickSections(context)
    }
}
