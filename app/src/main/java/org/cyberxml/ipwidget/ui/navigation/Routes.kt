package org.cyberxml.ipwidget.ui.navigation

import androidx.navigation3.runtime.NavKey
import kotlinx.serialization.Serializable

sealed interface Route : NavKey {
    @Serializable
    data object Dashboard : Route
    
    @Serializable
    data object NetworkDetails : Route

    @Serializable
    data object Settings : Route
}
