package com.alad1nks.oquturbo.shared.ui

import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.NavHostController
import androidx.navigation.NavOptionsBuilder
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import com.alad1nks.oquturbo.feature.games.navigation.GamesRoute
import com.alad1nks.oquturbo.feature.games.navigation.navigateToGames
import com.alad1nks.oquturbo.feature.home.navigation.HomeRoute
import com.alad1nks.oquturbo.feature.home.navigation.navigateToHome
import com.alad1nks.oquturbo.feature.profile.navigation.ProfileRoute
import com.alad1nks.oquturbo.feature.profile.navigation.navigateToProfile
import com.alad1nks.oquturbo.feature.stats.navigation.StatsRoute
import com.alad1nks.oquturbo.feature.stats.navigation.navigateToStats
import com.alad1nks.oquturbo.shared.navigation.OquTurboTopLevelDestination
import com.alad1nks.oquturbo.shared.navigation.routeSerialName

@Composable
internal fun rememberOquTurboAppState(
    navController: NavHostController = rememberNavController(),
): OquTurboAppState = remember(navController) { OquTurboAppState(navController) }

internal class OquTurboAppState(
    val navController: NavHostController,
) {
    val currentTab: OquTurboTopLevelDestination? @Composable get() {
        val route = navController.currentBackStackEntryAsState().value?.destination?.route
        return OquTurboTopLevelDestination.entries.firstOrNull { it.routeSerialName() == route }
    }

    fun navigateToTopLevelDestination(destination: OquTurboTopLevelDestination) {
        if (navController.currentDestination?.route == destination.routeSerialName()) return

        val navOptions: NavOptionsBuilder.() -> Unit = {
            popUpTo(navController.graph.findStartDestination().id) {
                saveState = true
            }
            launchSingleTop = true
            restoreState = true
        }

        when (destination.route) {
            HomeRoute -> navController.navigateToHome(navOptions)
            GamesRoute -> navController.navigateToGames(navOptions)
            StatsRoute -> navController.navigateToStats(navOptions)
            ProfileRoute -> navController.navigateToProfile(navOptions)
        }
    }
}
