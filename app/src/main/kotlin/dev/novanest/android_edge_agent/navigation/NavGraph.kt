package dev.novanest.android_edge_agent.navigation

import androidx.compose.runtime.Composable
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import dev.novanest.android_edge_agent.ui.screen.ChatScreen
import dev.novanest.android_edge_agent.ui.screen.MemoryViewerScreen
import dev.novanest.android_edge_agent.ui.screen.SettingsScreen

object Routes {
    const val CHAT = "chat"
    const val MEMORY = "memory"
    const val SETTINGS = "settings"
}

@Composable
fun EdgeAgentNavGraph(
    navController: NavHostController = rememberNavController(),
) {
    NavHost(
        navController = navController,
        startDestination = Routes.CHAT,
    ) {
        composable(Routes.CHAT) {
            ChatScreen(
                onNavigateToMemory = { navController.navigate(Routes.MEMORY) },
                onNavigateToSettings = { navController.navigate(Routes.SETTINGS) },
            )
        }
        composable(Routes.MEMORY) {
            MemoryViewerScreen(
                onNavigateBack = { navController.popBackStack() },
            )
        }
        composable(Routes.SETTINGS) {
            SettingsScreen(
                onNavigateBack = { navController.popBackStack() },
            )
        }
    }
}
