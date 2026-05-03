package org.cyberxml.ipwidget.widget

import android.content.Context
import android.content.Intent
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.glance.*
import androidx.glance.action.clickable
import androidx.glance.appwidget.GlanceAppWidget
import androidx.glance.appwidget.GlanceAppWidgetReceiver
import androidx.glance.appwidget.action.actionRunCallback
import androidx.glance.appwidget.action.actionStartActivity
import androidx.glance.appwidget.provideContent
import androidx.glance.layout.*
import androidx.glance.text.FontWeight
import androidx.glance.text.Text
import androidx.glance.text.TextStyle
import androidx.glance.unit.ColorProvider
import org.cyberxml.ipwidget.MainActivity
import org.cyberxml.ipwidget.data.datastore.AppPreferences
import org.cyberxml.ipwidget.data.model.NetworkDetails
import org.cyberxml.ipwidget.data.network.NetworkInfoProvider
import org.cyberxml.ipwidget.data.repository.NetworkRepositoryImpl

class IpGlanceWidget : GlanceAppWidget() {

    override suspend fun provideGlance(context: Context, id: GlanceId) {
        val networkInfoProvider = NetworkInfoProvider(context)
        val appPreferences = AppPreferences(context)
        val repository = NetworkRepositoryImpl(networkInfoProvider, appPreferences)

        // Ensure we have some data
        repository.refreshNetworkDetails()

        provideContent {
            val networkDetails by repository.getNetworkDetails().collectAsState(initial = NetworkDetails())
            WidgetContent(networkDetails)
        }
    }

    @Composable
    private fun WidgetContent(details: NetworkDetails) {
        val context = LocalContext.current
        val wifiIp = details.wifiIp
        val ethernetIp = details.ethernetIp
        val publicIp = details.publicIp

        val showWifi = wifiIp != null
        val showEthernet = ethernetIp != null
        // Mode 3: Both local -> Hide public. Otherwise show public if available.
        val showPublic = !(showWifi && showEthernet) && publicIp != null

        // Outer container handles the "Open App" action on the background
        Box(
            modifier = GlanceModifier
                .fillMaxSize()
                .background(ColorProvider(Color(0xFF212121)))
                .clickable(actionStartActivity(Intent(context, MainActivity::class.java)))
        ) {
            Column(
                modifier = GlanceModifier
                    .fillMaxSize()
                    .padding(12.dp),
                horizontalAlignment = Alignment.Start
            ) {
                // Header (Title area)
                Row(
                    modifier = GlanceModifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "IP Widget",
                        modifier = GlanceModifier.defaultWeight(),
                        style = TextStyle(
                            color = ColorProvider(Color.White),
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Bold
                        )
                    )
                    
                    Text(
                        text = "Refresh",
                        modifier = GlanceModifier.clickable(actionRunCallback<RefreshAction>()),
                        style = TextStyle(
                            color = ColorProvider(Color(0xFF4DDADA)),
                            fontSize = 10.sp,
                            fontWeight = FontWeight.Bold
                        )
                    )
                }

                Spacer(modifier = GlanceModifier.height(4.dp))
                Box(modifier = GlanceModifier.fillMaxWidth().height(1.dp).background(Color(0x40FFFFFF))) {}
                Spacer(modifier = GlanceModifier.height(4.dp))

                // Info Area - Occupies the remaining space and handles the "Refresh" action
                Column(
                    modifier = GlanceModifier
                        .fillMaxWidth()
                        .defaultWeight()
                        .clickable(actionRunCallback<RefreshAction>()),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    if (showWifi) {
                        LabelAndValue(label = "Wi-Fi (wlan0)", value = wifiIp!!)
                    }
                    
                    if (showEthernet) {
                        if (showWifi) Spacer(modifier = GlanceModifier.height(4.dp))
                        LabelAndValue(label = "Ethernet (eth0)", value = ethernetIp!!)
                    }

                    if (showPublic) {
                        if (showWifi || showEthernet) Spacer(modifier = GlanceModifier.height(4.dp))
                        LabelAndValue(label = "Public IP", value = publicIp!!)
                    }

                    if (!showWifi && !showEthernet && !showPublic) {
                        LabelAndValue(label = "Status", value = "Offline")
                    }
                }
            }
        }
    }

    @Composable
    private fun LabelAndValue(label: String, value: String) {
        Column {
            Text(
                text = label,
                style = TextStyle(
                    color = ColorProvider(Color(0xB3FFFFFF)),
                    fontSize = 10.sp
                )
            )
            Text(
                text = value,
                style = TextStyle(
                    color = ColorProvider(Color.White),
                    fontSize = 14.sp,
                    fontWeight = FontWeight.Bold
                )
            )
        }
    }
}

class IpGlanceWidgetReceiver : GlanceAppWidgetReceiver() {
    override val glanceAppWidget: GlanceAppWidget = IpGlanceWidget()
}
