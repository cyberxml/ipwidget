package org.cyberxml.ipwidget.widget

import android.content.Context
import androidx.work.ExistingPeriodicWorkPolicy
import androidx.work.PeriodicWorkRequestBuilder
import androidx.work.WorkManager
import java.util.concurrent.TimeUnit

object WidgetUpdateManager {
    fun scheduleUpdate(context: Context, intervalMinutes: Int) {
        val workRequest = PeriodicWorkRequestBuilder<IpWidgetUpdateWorker>(
            intervalMinutes.toLong().coerceAtLeast(15), TimeUnit.MINUTES
        ).build()

        WorkManager.getInstance(context).enqueueUniquePeriodicWork(
            "IpWidgetUpdate",
            ExistingPeriodicWorkPolicy.REPLACE, // Use REPLACE to apply new interval
            workRequest
        )
    }
}
