package org.cyberxml.ipwidget.ui.navigation

import android.content.Context
import androidx.compose.runtime.Composable
import androidx.compose.ui.platform.LocalContext
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.lifecycle.viewmodel.navigation3.rememberViewModelStoreNavEntryDecorator
import androidx.navigation3.runtime.NavEntryDecorator
import androidx.navigation3.runtime.NavKey
import androidx.navigation3.runtime.entryProvider
import androidx.navigation3.runtime.rememberNavBackStack
import androidx.navigation3.runtime.rememberSaveableStateHolderNavEntryDecorator
import androidx.navigation3.ui.NavDisplay
import org.cyberxml.ipwidget.data.repository.NetworkRepository
import org.cyberxml.ipwidget.ui.dashboard.DashboardScreen
import org.cyberxml.ipwidget.ui.dashboard.DashboardViewModel
import org.cyberxml.ipwidget.ui.details.NetworkDetailsScreen
import org.cyberxml.ipwidget.ui.settings.SettingsScreen
import org.cyberxml.ipwidget.ui.settings.SettingsViewModel

@Composable
fun IpNavHost(
    networkRepository: NetworkRepository
) {
    val context = LocalContext.current
    val backStack = rememberNavBackStack(Route.Dashboard)

    NavDisplay(
        backStack = backStack,
        entryDecorators = listOf<NavEntryDecorator<NavKey>>(
            rememberSaveableStateHolderNavEntryDecorator(),
            rememberViewModelStoreNavEntryDecorator()
        ),
        onBack = {
            if (backStack.size > 1) {
                backStack.removeAt(backStack.size - 1)
            }
        },
        entryProvider = entryProvider {
            entry<Route.Dashboard> {
                val dashboardViewModel: DashboardViewModel = viewModel {
                    DashboardViewModel(networkRepository)
                }
                DashboardScreen(
                    viewModel = dashboardViewModel,
                    onNavigateToSettings = { backStack.add(Route.Settings) }
                )
            }
            entry<Route.NetworkDetails> {
                val dashboardViewModel: DashboardViewModel = viewModel {
                    DashboardViewModel(networkRepository)
                }
                NetworkDetailsScreen(
                    viewModel = dashboardViewModel,
                    onNavigateBack = { backStack.removeAt(backStack.size - 1) }
                )
            }
            entry<Route.Settings> {
                val settingsViewModel: SettingsViewModel = viewModel {
                    SettingsViewModel(networkRepository, context)
                }
                SettingsScreen(
                    viewModel = settingsViewModel,
                    onNavigateBack = { backStack.removeAt(backStack.size - 1) }
                )
            }
        }
    )
}
