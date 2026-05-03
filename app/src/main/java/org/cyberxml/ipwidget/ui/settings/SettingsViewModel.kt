package org.cyberxml.ipwidget.ui.settings

import android.content.Context
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import org.cyberxml.ipwidget.data.repository.NetworkRepository
import org.cyberxml.ipwidget.widget.WidgetUpdateManager

class SettingsViewModel(
    private val networkRepository: NetworkRepository,
    private val context: Context
) : ViewModel() {

    val refreshInterval: StateFlow<Int> = networkRepository.getRefreshInterval()
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = 15
        )

    fun setRefreshInterval(minutes: Int) {
        viewModelScope.launch {
            networkRepository.setRefreshInterval(minutes)
            WidgetUpdateManager.scheduleUpdate(context, minutes)
        }
    }
}
