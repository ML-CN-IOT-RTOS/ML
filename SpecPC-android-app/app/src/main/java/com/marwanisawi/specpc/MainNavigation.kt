package com.marwanisawi.specpc

import androidx.compose.animation.AnimatedContentTransitionScope
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.runtime.Composable
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.toRoute
import com.marwanisawi.specpc.chat.ChatScreen
import com.marwanisawi.specpc.history.HistoryScreen
import com.marwanisawi.specpc.home.HomeScreen
import com.marwanisawi.specpc.home.HomeViewModel
import com.marwanisawi.specpc.settings.AppThemeMode
import com.marwanisawi.specpc.settings.SettingsScreen
import kotlinx.serialization.Serializable

sealed interface Screen {
    @Serializable
    data object Home : Screen
    @Serializable
    data class Chat(val chatId: String? = null) : Screen
    @Serializable
    data object History : Screen
    @Serializable
    data object PcSpecs : Screen
    @Serializable
    data object Settings : Screen
}

@Composable
fun MainNavigation(
    onThemeChanged: (AppThemeMode) -> Unit,
    onPrivacyPolicyClick: () -> Unit = {}
) {
    val navController = rememberNavController()

    NavHost(
        navController = navController,
        startDestination = Screen.Home,
        enterTransition = {
            slideIntoContainer(
                towards = AnimatedContentTransitionScope.SlideDirection.Start,
                animationSpec = tween(durationMillis = 260)
            ) + fadeIn(animationSpec = tween(durationMillis = 260))
        },
        exitTransition = { fadeOut(animationSpec = tween(durationMillis = 200)) },
        popEnterTransition = { fadeIn(animationSpec = tween(durationMillis = 200)) },
        popExitTransition = {
            slideOutOfContainer(
                towards = AnimatedContentTransitionScope.SlideDirection.End,
                animationSpec = tween(durationMillis = 260)
            ) + fadeOut(animationSpec = tween(durationMillis = 260))
        }
    ) {
        composable<Screen.Home> {
            val homeViewModel: HomeViewModel = viewModel()
            HomeScreen(
                viewModel = homeViewModel,
                onStartChatClick = {
                    navController.navigate(route = Screen.Chat()) { launchSingleTop = true }
                },
                onViewHistoryClick = {
                    navController.navigate(route = Screen.History) { launchSingleTop = true }
                },
                onViewPcSpecsClick = {
                    navController.navigate(route = Screen.PcSpecs) { launchSingleTop = true }
                },
                onSettingsClick = {
                    navController.navigate(route = Screen.Settings) { launchSingleTop = true }
                }
            )
        }

        composable<Screen.Chat> { backStackEntry ->
            val route = backStackEntry.toRoute<Screen.Chat>()
            val chatId = route.chatId
            ChatScreen()
        }

        composable<Screen.History> {
            HistoryScreen(
                onBackClick = { navController.popBackStack() },
                onChatSelected = { chatId ->
                    navController.navigate(route = Screen.Chat(chatId = chatId)) {
                        launchSingleTop = true
                    }
                },
                onStartNewChatClick = {
                    navController.navigate(route = Screen.Chat()) { launchSingleTop = true }
                }
            )
        }

        composable<Screen.PcSpecs> {
            // PcSpecsScreen(onBackClick = { navController.popBackStack() })
        }

        composable<Screen.Settings> {
            SettingsScreen(
                onBackClick = { navController.popBackStack() },
                onPrivacyPolicyClick = onPrivacyPolicyClick,
                onThemeChanged = onThemeChanged,
            )
        }
    }
}