package org.cyberxml.ipwidget.data.model

data class NetworkDetails(
    val wifiIp: String? = null,
    val ethernetIp: String? = null,
    val publicIp: String? = null,
    val ssid: String? = null,
    val gateway: String? = null,
    val subnetMask: String? = null,
    val dns: List<String> = emptyList(),
    val isConnected: Boolean = false,
    val connectionType: ConnectionType = ConnectionType.NONE,
    val interfaces: List<InterfaceDetails> = emptyList()
)

data class InterfaceDetails(
    val name: String,
    val ipv4: String? = null,
    val ipv4Mask: String? = null,
    val ipv4Gateway: String? = null,
    val ipv6: String? = null,
    val macAddress: String? = null
)

enum class ConnectionType {
    WIFI, CELLULAR, ETHERNET, NONE
}
