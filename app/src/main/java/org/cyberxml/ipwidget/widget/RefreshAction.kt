package org.cyberxml.ipwidget.widget

import android.content.Context
import androidx.glance.GlanceId
import androidx.glance.action.ActionParameters
import androidx.glance.appwidget.action.ActionCallback
import androidx.glance.appwidget.updateAll
import org.cyberxml.ipwidget.data.datastore.AppPreferences
import org.cyberxml.ipwidget.data.network.NetworkInfoProvider
import org.cyberxml.ipwidget.data.repository.NetworkRepositoryImpl

class RefreshAction : ActionCallback {
    override suspend fun onAction(
        context: Context,
        glanceId: GlanceId,
        parameters: ActionParameters
    ) {
        val networkInfoProvider = NetworkInfoProvider(context)
        val appPreferences = AppPreferences(context)
        val repository = NetworkRepositoryImpl(networkInfoProvider, appPreferences)

        // Trigger refresh
        repository.refreshNetworkDetails()

        // Update all widgets
        IpGlanceWidget().updateAll(context)
    }
}
