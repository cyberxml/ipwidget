package org.cyberxml.ipwidget.widget

import android.appwidget.AppWidgetManager
import android.content.ComponentName
import android.content.Context
import android.widget.RemoteViews
import androidx.work.CoroutineWorker
import androidx.work.WorkerParameters
import androidx.glance.appwidget.updateAll
import org.cyberxml.ipwidget.data.datastore.AppPreferences
import org.cyberxml.ipwidget.data.network.NetworkInfoProvider
import org.cyberxml.ipwidget.data.repository.NetworkRepositoryImpl

class IpWidgetUpdateWorker(
    context: Context,
    params: WorkerParameters
) : CoroutineWorker(context, params) {

    override suspend fun doWork(): Result {
        val networkInfoProvider = NetworkInfoProvider(applicationContext)
        val appPreferences = AppPreferences(applicationContext)
        val repository = NetworkRepositoryImpl(networkInfoProvider, appPreferences)

        repository.refreshNetworkDetails()

        // Update all Glance widgets
        IpGlanceWidget().updateAll(applicationContext)

        return Result.success()
    }
}
