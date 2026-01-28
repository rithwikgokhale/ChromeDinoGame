package com.rithwik.dinorunner.ui.navigation

import androidx.compose.runtime.Composable
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import com.rithwik.dinorunner.ui.game.GameScreen
import com.rithwik.dinorunner.ui.settings.SettingsScreen

/**
 * Navigation routes for the app.
 */
object NavRoutes {
    const val GAME = "game"
    const val SETTINGS = "settings"
}

/**
 * Main navigation graph.
 */
@Composable
fun NavGraph(
    navController: NavHostController,
    darkTheme: Boolean,
) {
    NavHost(
        navController = navController,
        startDestination = NavRoutes.GAME
    ) {
        composable(NavRoutes.GAME) {
            GameScreen(
                onNavigateToSettings = {
                    navController.navigate(NavRoutes.SETTINGS)
                },
                darkTheme = darkTheme
            )
        }

        composable(NavRoutes.SETTINGS) {
            SettingsScreen(
                onNavigateBack = {
                    navController.popBackStack()
                }
            )
        }
    }
}
