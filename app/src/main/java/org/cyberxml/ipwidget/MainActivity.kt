package org.cyberxml.ipwidget

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import org.cyberxml.ipwidget.data.datastore.AppPreferences
import org.cyberxml.ipwidget.data.network.NetworkInfoProvider
import org.cyberxml.ipwidget.data.repository.NetworkRepositoryImpl
import org.cyberxml.ipwidget.ui.navigation.IpNavHost
import org.cyberxml.ipwidget.ui.theme.IpwidgetTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        
        val networkInfoProvider = NetworkInfoProvider(this)
        val appPreferences = AppPreferences(this)
        val networkRepository = NetworkRepositoryImpl(networkInfoProvider, appPreferences)
        
        enableEdgeToEdge()
        setContent {
            IpwidgetTheme {
                IpNavHost(networkRepository = networkRepository)
            }
        }
    }
}
