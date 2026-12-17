package com.alad1nks.oquturbo.shared.navigation

import com.alad1nks.oquturbo.feature.games.navigation.GamesRoute
import com.alad1nks.oquturbo.feature.home.navigation.HomeRoute
import com.alad1nks.oquturbo.feature.profile.navigation.ProfileRoute
import com.alad1nks.oquturbo.feature.stats.navigation.StatsRoute
import com.alad1nks.oquturbo.resources.AppResource
import kotlinx.serialization.ExperimentalSerializationApi
import kotlinx.serialization.serializer
import org.jetbrains.compose.resources.StringResource

internal enum class OquTurboTopLevelDestination(
    val labelStringResource: StringResource,
    val route: Any,
) {
    HOME(
        labelStringResource = AppResource.String.stats_today,
        route = HomeRoute,
    ),
    GAMES(
        labelStringResource = AppResource.String.oquturbo_navigation_games,
        route = GamesRoute,
    ),
    STATS(
        labelStringResource = AppResource.String.oquturbo_navigation_progress,
        route = StatsRoute,
    ),
    PROFILE(
        labelStringResource = AppResource.String.oquturbo_navigation_profile,
        route = ProfileRoute,
    ),
}

@OptIn(ExperimentalSerializationApi::class)
internal fun OquTurboTopLevelDestination.routeSerialName(): String =
    when (route) {
        HomeRoute -> serializer<HomeRoute>().descriptor.serialName
        GamesRoute -> serializer<GamesRoute>().descriptor.serialName
        StatsRoute -> serializer<StatsRoute>().descriptor.serialName
        ProfileRoute -> serializer<ProfileRoute>().descriptor.serialName
        else -> error("Unsupported top-level route: $route")
    }
