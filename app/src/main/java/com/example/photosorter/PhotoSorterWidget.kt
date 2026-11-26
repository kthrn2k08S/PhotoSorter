package com.example.photosorter

import android.app.PendingIntent
import android.appwidget.AppWidgetManager
import android.appwidget.AppWidgetProvider
import android.content.ComponentName
import android.content.Context
import android.content.Intent
import android.widget.RemoteViews

class PhotoSorterWidget : AppWidgetProvider() {
    override fun onUpdate(context: Context, appWidgetManager: AppWidgetManager, appWidgetIds: IntArray) {
        for (appWidgetId in appWidgetIds) {
            updateAppWidget(context, appWidgetManager, appWidgetId)
        }
    }

    companion object {
        fun updateAppWidget(context: Context, appWidgetManager: AppWidgetManager, appWidgetId: Int) {
            val prefs = context.getSharedPreferences("PhotoSorterMemory", Context.MODE_PRIVATE)
            val unsorted = prefs.getInt("unsorted_count", 0)
            val streak = prefs.getInt("daily_streak", 0)

            val views = RemoteViews(context.packageName, R.layout.widget_photosorter)
            views.setTextViewText(R.id.widget_unsorted_count, "$unsorted unsorted")
            views.setTextViewText(R.id.widget_streak, "Streak: ${streak}d 🔥")

            val intent = Intent(context, MainActivity::class.java)
            val pendingIntent = PendingIntent.getActivity(
                context,
                0,
                intent,
                PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
            )
            views.setOnClickPendingIntent(R.id.widget_root, pendingIntent)
            appWidgetManager.updateAppWidget(appWidgetId, views)
        }

        fun refreshAll(context: Context) {
            val manager = AppWidgetManager.getInstance(context)
            val ids = manager.getAppWidgetIds(ComponentName(context, PhotoSorterWidget::class.java))
            ids.forEach { updateAppWidget(context, manager, it) }
        }
    }
}