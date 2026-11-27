package com.example.lumialertkh.presentation.navigation

sealed class Screen(val route: String) {
    // Auth screens
    object Splash : Screen("splash")
    object Login : Screen("login")
    object Register : Screen("register")
    object ForgotPassword : Screen("forgot_password")

    // Main bottom nav tabs
    object Home : Screen("home")
    object Map : Screen("map")
    object Report : Screen("report")
    object Activity : Screen("activity")
    object Profile : Screen("profile")

    // Detail & feature screens
    object HazardDetails : Screen("hazard_details/{reportId}") {
        fun createRoute(reportId: String) = "hazard_details/$reportId"
    }
    object CommunityVerification : Screen("verification/{reportId}") {
        fun createRoute(reportId: String) = "verification/$reportId"
    }
    object SavedLocations : Screen("saved_locations")
    object Notifications : Screen("notifications")
    object ModeratorDashboard : Screen("moderator_dashboard")
    object AdminDashboard : Screen("admin_dashboard")
}
