package com.kreeda.ankana.core.navigation

import androidx.compose.runtime.Composable
import androidx.navigation.NavHostController
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.kreeda.ankana.presentation.auth.AuthScreen
import com.kreeda.ankana.presentation.booking.BookingScreen
import com.kreeda.ankana.presentation.challenge.ChallengeBoardScreen
import com.kreeda.ankana.presentation.home.HomeScreen
import com.kreeda.ankana.presentation.match.MatchDetailsScreen
import com.kreeda.ankana.presentation.notification.NotificationsScreen
import com.kreeda.ankana.presentation.profile.TeamProfileScreen
import com.kreeda.ankana.presentation.score.ScoreWallScreen
import com.kreeda.ankana.presentation.splash.SplashScreen

@Composable
fun KreedaNavHost(
    navController: NavHostController = rememberNavController()
) {
    NavHost(
        navController = navController,
        startDestination = Screen.Splash.route
    ) {
        composable(Screen.Splash.route) {
            SplashScreen(
                onNavigateToAuth = {
                    navController.navigate(Screen.Auth.route) {
                        popUpTo(Screen.Splash.route) { inclusive = true }
                    }
                },
                onNavigateToHome = {
                    navController.navigate(Screen.Home.route) {
                        popUpTo(Screen.Splash.route) { inclusive = true }
                    }
                }
            )
        }

        composable(Screen.Auth.route) {
            AuthScreen(
                onAuthSuccess = {
                    navController.navigate(Screen.Home.route) {
                        popUpTo(Screen.Auth.route) { inclusive = true }
                    }
                }
            )
        }

        composable(Screen.Home.route) {
            HomeScreen(
                onNavigateToBooking = { navController.navigate(Screen.Booking.route) },
                onNavigateToChallengeBoard = { navController.navigate(Screen.ChallengeBoard.route) },
                onNavigateToScoreWall = { navController.navigate(Screen.ScoreWall.route) },
                onNavigateToProfile = { navController.navigate(Screen.TeamProfile.route) },
                onNavigateToNotifications = { navController.navigate(Screen.Notifications.route) }
            )
        }

        composable(Screen.Booking.route) {
            BookingScreen(onNavigateBack = { navController.popBackStack() })
        }

        composable(Screen.ChallengeBoard.route) {
            ChallengeBoardScreen(
                onNavigateBack = { navController.popBackStack() },
                onNavigateToMatchDetails = { challengeId ->
                    navController.navigate(Screen.MatchDetails.createRoute(challengeId))
                }
            )
        }

        composable(
            route = Screen.MatchDetails.route,
            arguments = listOf(navArgument("challengeId") { type = NavType.StringType })
        ) { backStackEntry ->
            val challengeId = backStackEntry.arguments?.getString("challengeId") ?: ""
            MatchDetailsScreen(
                challengeId = challengeId,
                onNavigateBack = { navController.popBackStack() }
            )
        }

        composable(Screen.ScoreWall.route) {
            ScoreWallScreen(onNavigateBack = { navController.popBackStack() })
        }

        composable(Screen.TeamProfile.route) {
            TeamProfileScreen(onNavigateBack = { navController.popBackStack() })
        }

        composable(Screen.Notifications.route) {
            NotificationsScreen(onNavigateBack = { navController.popBackStack() })
        }
    }
}
