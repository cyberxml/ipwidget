package org.cyberxml.ipwidget.data.repository

import kotlinx.coroutines.flow.Flow
import org.cyberxml.ipwidget.data.model.NetworkDetails

interface NetworkRepository {
    fun getNetworkDetails(): Flow<NetworkDetails>
    suspend fun refreshNetworkDetails(): NetworkDetails
    fun getRefreshInterval(): Flow<Int>
    suspend fun setRefreshInterval(minutes: Int)
}
