package org.cyberxml.ipwidget.ui.dashboard

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import org.cyberxml.ipwidget.data.model.NetworkDetails
import org.cyberxml.ipwidget.data.repository.NetworkRepository

class DashboardViewModel(
    private val networkRepository: NetworkRepository
) : ViewModel() {

    val networkDetails: StateFlow<NetworkDetails> = networkRepository.getNetworkDetails()
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = NetworkDetails()
        )

    init {
        refresh()
    }

    fun refresh() {
        viewModelScope.launch {
            networkRepository.refreshNetworkDetails()
        }
    }
}
