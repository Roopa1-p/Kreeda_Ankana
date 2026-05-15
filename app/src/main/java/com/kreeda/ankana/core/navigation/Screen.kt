package com.kreeda.ankana.core.navigation

sealed class Screen(val route: String) {
    object Splash : Screen("splash")
    object Auth : Screen("auth")
    object Home : Screen("home")
    object Booking : Screen("booking")
    object ChallengeBoard : Screen("challenge_board")
    object MatchDetails : Screen("match_details/{challengeId}") {
        fun createRoute(challengeId: String) = "match_details/$challengeId"
    }
    object ScoreWall : Screen("score_wall")
    object TeamProfile : Screen("team_profile")
    object Notifications : Screen("notifications")
    object CreateTeam : Screen("create_team")
}
