package org.cyberxml.ipwidget.data.network

import android.content.Context
import android.net.ConnectivityManager
import android.net.LinkProperties
import android.net.NetworkCapabilities
import android.net.wifi.WifiInfo
import android.net.wifi.WifiManager
import android.os.Build
import org.cyberxml.ipwidget.data.model.ConnectionType
import org.cyberxml.ipwidget.data.model.InterfaceDetails
import org.cyberxml.ipwidget.data.model.NetworkDetails
import java.net.Inet4Address
import java.net.Inet6Address
import java.net.InetAddress
import java.net.NetworkInterface
import java.util.Collections

class NetworkInfoProvider(private val context: Context) {

    private val connectivityManager = context.getSystemService(Context.CONNECTIVITY_SERVICE) as ConnectivityManager
    private val wifiManager = context.applicationContext.getSystemService(Context.WIFI_SERVICE) as WifiManager

    fun getNetworkDetails(): NetworkDetails {
        val activeNetwork = connectivityManager.activeNetwork
        val capabilities = connectivityManager.getNetworkCapabilities(activeNetwork)
        val linkProperties = connectivityManager.getLinkProperties(activeNetwork)

        val connectionType = when {
            capabilities == null -> ConnectionType.NONE
            capabilities.hasTransport(NetworkCapabilities.TRANSPORT_WIFI) -> ConnectionType.WIFI
            capabilities.hasTransport(NetworkCapabilities.TRANSPORT_CELLULAR) -> ConnectionType.CELLULAR
            capabilities.hasTransport(NetworkCapabilities.TRANSPORT_ETHERNET) -> ConnectionType.ETHERNET
            else -> ConnectionType.NONE
        }

        val allInterfaces = getAllInterfaceDetails()
        
        // Populate specific fields for the 3-mode widget logic
        val wifiIp = allInterfaces.find { it.name == "wlan0" }?.ipv4
        val ethernetIp = allInterfaces.find { it.name == "eth0" }?.ipv4

        val ssid = if (connectionType == ConnectionType.WIFI && capabilities != null) getSsid(capabilities) else null
        val gateway = linkProperties?.routes?.firstOrNull { it.isDefaultRoute }?.gateway?.hostAddress
        val dns = linkProperties?.dnsServers?.map { it.hostAddress ?: "" }?.filter { it.isNotEmpty() } ?: emptyList()
        val subnetMask = getSubnetMask(linkProperties)

        return NetworkDetails(
            wifiIp = wifiIp,
            ethernetIp = ethernetIp,
            ssid = ssid,
            gateway = gateway,
            dns = dns,
            subnetMask = subnetMask,
            isConnected = wifiIp != null || ethernetIp != null || connectionType != ConnectionType.NONE,
            connectionType = connectionType,
            interfaces = allInterfaces
        )
    }

    private fun getAllInterfaceDetails(): List<InterfaceDetails> {
        val detailsList = mutableListOf<InterfaceDetails>()
        try {
            val interfaces = NetworkInterface.getNetworkInterfaces() ?: return detailsList
            
            // Map interface name to gateway for active networks
            val gateways = mutableMapOf<String, String>()
            connectivityManager.allNetworks.forEach { network ->
                val lp = connectivityManager.getLinkProperties(network)
                val interfaceName = lp?.interfaceName
                val gateway = lp?.routes?.firstOrNull { it.isDefaultRoute }?.gateway?.hostAddress
                if (interfaceName != null && gateway != null) {
                    gateways[interfaceName] = gateway
                }
            }

            for (intf in Collections.list(interfaces)) {
                if (intf.isLoopback || !intf.isUp) continue
                
                var ipv4: String? = null
                var ipv4Mask: String? = null
                var ipv6: String? = null
                
                for (addr in intf.interfaceAddresses) {
                    val inetAddr = addr.address
                    if (inetAddr is Inet4Address) {
                        ipv4 = inetAddr.hostAddress
                        ipv4Mask = calculateMask(addr.networkPrefixLength.toInt())
                    } else if (inetAddr is Inet6Address) {
                        // Strip interface name from IPv6 if present
                        ipv6 = inetAddr.hostAddress?.split("%")?.get(0)
                    }
                }

                val mac = try {
                    val hardwareAddress = intf.hardwareAddress
                    if (hardwareAddress != null) {
                        hardwareAddress.joinToString(":") { String.format("%02X", it) }
                    } else null
                } catch (e: Exception) {
                    null
                }

                detailsList.add(
                    InterfaceDetails(
                        name = intf.name,
                        ipv4 = ipv4,
                        ipv4Mask = ipv4Mask,
                        ipv4Gateway = gateways[intf.name],
                        ipv6 = ipv6,
                        macAddress = mac
                    )
                )
            }
        } catch (ex: Exception) {
            // Log error
        }
        return detailsList
    }

    private fun calculateMask(prefixLength: Int): String {
        val mask = 0xffffffff.toInt() shl (32 - prefixLength)
        val bytes = byteArrayOf(
            (mask ushr 24).toByte(),
            (mask ushr 16).toByte(),
            (mask ushr 8).toByte(),
            (mask and 0xff).toByte()
        )
        return try {
            InetAddress.getByAddress(bytes).hostAddress ?: ""
        } catch (e: Exception) {
            ""
        }
    }

    private fun getSsid(capabilities: NetworkCapabilities): String? {
        val wifiInfo = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
            capabilities.transportInfo as? WifiInfo
        } else {
            @Suppress("DEPRECATION")
            wifiManager.connectionInfo
        }

        val ssid = wifiInfo?.ssid
        return if (ssid == null || ssid == WifiManager.UNKNOWN_SSID) {
            "Unknown"
        } else {
            ssid.removeSurrounding("\"")
        }
    }

    private fun getSubnetMask(linkProperties: LinkProperties?): String? {
        val linkAddress = linkProperties?.linkAddresses?.firstOrNull { it.address is Inet4Address }
        val prefixLength = linkAddress?.prefixLength ?: return null
        return calculateMask(prefixLength)
    }
}
