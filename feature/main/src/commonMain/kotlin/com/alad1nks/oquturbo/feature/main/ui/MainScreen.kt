package com.alad1nks.oquturbo.feature.main.ui

import androidx.compose.animation.EnterTransition
import androidx.compose.animation.ExitTransition
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.consumeWindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.recalculateWindowInsets
import androidx.compose.material3.Scaffold
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.navigation.NavGraphBuilder
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import com.alad1nks.oquturbo.core.designsystem.theme.OquTurboTheme
import com.alad1nks.oquturbo.core.ui.component.appBackground
import org.koin.compose.KoinApplication
import org.koin.compose.KoinIsolatedContext
import org.koin.compose.viewmodel.koinViewModel
import org.koin.core.module.Module
import org.koin.core.parameter.parametersOf
import org.koin.dsl.koinConfiguration

@Composable
fun MainScreen(
    commonModules: List<Module>,
    platformModules: List<Module>,
    startDestination: Any,
    navController: NavHostController,
    bottomBar: @Composable () -> Unit = {},
    suppliedApplication: org.koin.core.KoinApplication? = null,
    topBar: (@Composable () -> Unit)? = null,
    navGraphBuilder: NavGraphBuilder.() -> Unit,
) {
    val content: @Composable () -> Unit = {
        val viewModel =
            koinViewModel<MainViewModel>(
                parameters = { parametersOf() },
            )
        val darkTheme by viewModel.darkTheme.collectAsState(false)
        val language by viewModel.language.collectAsState(null)

        CompositionLocalProvider(LocalAppLocale provides language?.code) {
            OquTurboTheme(darkTheme = darkTheme, languageCode = language?.code) {
                key(language) {
                    Scaffold(
                        modifier = Modifier.fillMaxSize().appBackground(),
                        contentWindowInsets = WindowInsets(0, 0, 0, 0),
                        containerColor = Color.Transparent,
                        bottomBar = bottomBar,
                    ) { padding ->
                        // Scaffold places its top bar after content in keyboard traversal.
                        Column(Modifier.fillMaxSize().padding(padding).consumeWindowInsets(padding)) {
                            topBar?.invoke()
                            NavHost(
                                navController = navController,
                                startDestination = startDestination,
                                modifier =
                                    if (topBar == null) {
                                        Modifier.fillMaxSize()
                                    } else {
                                        Modifier.fillMaxSize().recalculateWindowInsets()
                                    },
                                enterTransition = { EnterTransition.None },
                                exitTransition = { ExitTransition.None },
                                popEnterTransition = { EnterTransition.None },
                                popExitTransition = { ExitTransition.None },
                                builder = navGraphBuilder,
                            )
                        }
                    }
                }
            }
        }
    }
    if (suppliedApplication != null) {
        KoinIsolatedContext(suppliedApplication, content)
    } else {
        KoinApplication(
            configuration = koinConfiguration { modules(commonModules + platformModules) },
            content = content,
        )
    }
}
