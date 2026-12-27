package com.example.lumialertkh.presentation.navigation

sealed class Screen(val route: String) {
    // Auth screens
    object Splash : Screen("splash")
    object Welcome : Screen("welcome")
    object Login : Screen("login")
    object Register : Screen("register")
    object ForgotPassword : Screen("forgot_password")

    // Main bottom nav tabs
    object Home : Screen("home")
    object Map : Screen("map")
    object Report : Screen("report")
    object Activity : Screen("activity")
    object Chat : Screen("chat")
    object Profile : Screen("profile")

    // Detail & feature screens
    object HazardDetails : Screen("hazard_details/{reportId}") {
        fun createRoute(reportId: String) = "hazard_details/$reportId"
    }
    object PublicProfile : Screen("public_profile/{firebaseUid}") {
        fun createRoute(firebaseUid: String) = "public_profile/$firebaseUid"
    }
    object CommunityVerification : Screen("verification/{reportId}") {
        fun createRoute(reportId: String) = "verification/$reportId"
    }
    object SavedLocations : Screen("saved_locations")
    object Notifications : Screen("notifications")
    object EmergencyHotlines : Screen("emergency_hotlines")
    object ModeratorDashboard : Screen("moderator_dashboard")
    object AdminDashboard : Screen("admin_dashboard")
    object Verification : Screen("verification_account/{email}/{phone}") {
        fun createRoute(email: String, phone: String): String {
            val encodedEmail = java.net.URLEncoder.encode(email, "UTF-8")
            val encodedPhone = java.net.URLEncoder.encode(phone, "UTF-8")
            return "verification_account/$encodedEmail/$encodedPhone"
        }
    }
}