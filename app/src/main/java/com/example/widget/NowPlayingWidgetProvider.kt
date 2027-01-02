package com.example.widget

import android.appwidget.AppWidgetManager
import android.appwidget.AppWidgetProvider
import android.content.Context
import com.example.data.audio.IslamicAudioPlayer

class NowPlayingWidgetProvider : AppWidgetProvider() {
    override fun onUpdate(context: Context, appWidgetManager: AppWidgetManager, appWidgetIds: IntArray) {
        WidgetUpdateHelper.updateNowPlaying(context, IslamicAudioPlayer.activeInstance?.state?.value)
    }

    override fun onEnabled(context: Context) {
        WidgetUpdateHelper.updateNowPlaying(context, IslamicAudioPlayer.activeInstance?.state?.value)
    }
}
