package org.cyberxml.ipwidget.data.repository

import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import org.cyberxml.ipwidget.data.datastore.AppPreferences
import org.cyberxml.ipwidget.data.model.NetworkDetails
import org.cyberxml.ipwidget.data.network.IpApiService
import org.cyberxml.ipwidget.data.network.NetworkInfoProvider
import org.cyberxml.ipwidget.data.network.RetrofitClient

class NetworkRepositoryImpl(
    private val networkInfoProvider: NetworkInfoProvider,
    private val appPreferences: AppPreferences,
    private val ipApiService: IpApiService = RetrofitClient.ipApiService
) : NetworkRepository {

    companion object {
        private val _networkDetails = MutableStateFlow(NetworkDetails())
    }
    
    override fun getNetworkDetails(): Flow<NetworkDetails> = _networkDetails.asStateFlow()

    override suspend fun refreshNetworkDetails(): NetworkDetails {
        val localDetails = networkInfoProvider.getNetworkDetails()
        var publicIp: String? = null
        
        if (localDetails.isConnected) {
            try {
                val response = ipApiService.getPublicIp()
                publicIp = response.ip
            } catch (e: Exception) {
                // Log error
            }
        }
        
        val finalDetails = localDetails.copy(publicIp = publicIp)
        _networkDetails.value = finalDetails
        return finalDetails
    }

    override fun getRefreshInterval(): Flow<Int> = appPreferences.refreshInterval

    override suspend fun setRefreshInterval(minutes: Int) {
        appPreferences.setRefreshInterval(minutes)
    }
}
