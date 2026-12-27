package com.example.lumialertkh.presentation.navigation

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavHostController
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.navArgument
import com.example.lumialertkh.R
import com.example.lumialertkh.data.model.UserRole
import com.example.lumialertkh.domain.repository.AuthRepository
import com.example.lumialertkh.domain.repository.HazardRepository
import com.example.lumialertkh.presentation.screens.activity.ActivityScreen
import com.example.lumialertkh.presentation.screens.admin.AdminDashboardScreen
import com.example.lumialertkh.presentation.screens.auth.AccountVerificationScreen
import com.example.lumialertkh.presentation.screens.auth.ForgotPasswordScreen
import com.example.lumialertkh.presentation.screens.auth.LoginScreen
import com.example.lumialertkh.presentation.screens.auth.RegisterScreen
import com.example.lumialertkh.presentation.screens.chat.ChatScreen
import com.example.lumialertkh.presentation.screens.hazard.HazardDetailsScreen
import com.example.lumialertkh.presentation.screens.home.HomeScreen
import com.example.lumialertkh.presentation.screens.hotlines.EmergencyHotlinesScreen
import com.example.lumialertkh.presentation.screens.map.MapScreen
import com.example.lumialertkh.presentation.screens.moderator.ModeratorDashboardScreen
import com.example.lumialertkh.presentation.screens.notifications.NotificationsScreen
import com.example.lumialertkh.presentation.screens.profile.ProfileScreen
import com.example.lumialertkh.presentation.screens.profile.PublicProfileScreen
import com.example.lumialertkh.presentation.screens.report.ReportScreen
import com.example.lumialertkh.presentation.screens.savedlocations.SavedLocationsScreen
import com.example.lumialertkh.presentation.screens.splash.SplashScreen
import com.example.lumialertkh.presentation.screens.verification.CommunityVerificationScreen
import com.example.lumialertkh.presentation.screens.welcome.WelcomeScreen
import com.example.lumialertkh.ui.theme.DarkBlue
import com.example.lumialertkh.ui.theme.PrimaryBlue
import com.example.lumialertkh.ui.theme.TextSecondary

@Composable
fun RoadPulseNavGraph(
    navController: NavHostController,
    authRepository: AuthRepository,
    hazardRepository: HazardRepository,
    modifier: Modifier = Modifier
) {
    NavHost(
        navController = navController,
        startDestination = Screen.Splash.route,
        modifier = modifier
    ) {
        // Splash & Auth
        composable(Screen.Splash.route) {
            SplashScreen(navController = navController, authRepository = authRepository)
        }
        composable(Screen.Welcome.route) {
            WelcomeScreen(navController = navController)
        }
        composable(Screen.Login.route) {
            LoginScreen(navController = navController, authRepository = authRepository)
        }
        composable(Screen.Register.route) {
            RegisterScreen(navController = navController, authRepository = authRepository)
        }
        composable(Screen.ForgotPassword.route) {
            ForgotPasswordScreen(
                navController = navController,
                authRepository = authRepository
            )
        }

        // Main 5 Tabs
        composable(Screen.Home.route) {
            HomeScreen(navController = navController, authRepository = authRepository, hazardRepository = hazardRepository)
        }
        composable(Screen.Map.route) {
            MapScreen(navController = navController, hazardRepository = hazardRepository)
        }
        composable(Screen.Report.route) {
            ReportScreen(navController = navController, authRepository = authRepository, hazardRepository = hazardRepository)
        }
        composable(Screen.Activity.route) {
            ActivityScreen(
                navController = navController,
                authRepository = authRepository,
                hazardRepository = hazardRepository
            )
        }
        composable(Screen.Chat.route) {
            ChatScreen(navController = navController)
        }
        composable(Screen.Profile.route) {
            ProfileScreen(
                navController = navController,
                authRepository = authRepository,
                hazardRepository = hazardRepository
            )
        }

        // Detail & Feature Sub-screens
        composable(
            route = Screen.HazardDetails.route,
            arguments = listOf(navArgument("reportId") { type = NavType.StringType })
        ) { backStackEntry ->
            val reportId = backStackEntry.arguments?.getString("reportId") ?: ""
            HazardDetailsScreen(
                reportId = reportId,
                navController = navController,
                authRepository = authRepository,
                hazardRepository = hazardRepository
            )
        }

        composable(
            route = Screen.PublicProfile.route,
            arguments = listOf(navArgument("firebaseUid") { type = NavType.StringType })
        ) { backStackEntry ->
            val firebaseUid = backStackEntry.arguments?.getString("firebaseUid").orEmpty()
            val currentUser by authRepository.currentUser.collectAsState()
            PublicProfileScreen(
                firebaseUid = firebaseUid,
                currentUserId = currentUser?.id,
                navController = navController,
                hazardRepository = hazardRepository
            )
        }

        composable(
            route = Screen.CommunityVerification.route,
            arguments = listOf(navArgument("reportId") { type = NavType.StringType })
        ) { backStackEntry ->
            val reportId = backStackEntry.arguments?.getString("reportId") ?: ""
            CommunityVerificationScreen(
                reportId = reportId,
                navController = navController,
                authRepository = authRepository,
                hazardRepository = hazardRepository
            )
        }

        composable(Screen.SavedLocations.route) {
            SavedLocationsScreen(navController = navController, authRepository = authRepository)
        }

        composable(Screen.EmergencyHotlines.route) {
            EmergencyHotlinesScreen(navController = navController)
        }

        composable(Screen.Notifications.route) {
            NotificationsScreen(navController = navController)
        }

        composable(Screen.ModeratorDashboard.route) {
            val user by authRepository.currentUser.collectAsState()
            val allowed = user?.role == UserRole.MODERATOR || user?.role == UserRole.ADMIN
            if (allowed) {
                ModeratorDashboardScreen(navController = navController, hazardRepository = hazardRepository)
            } else {
                NoAccessScreen(onBack = { navController.popBackStack() })
            }
        }

        composable(Screen.AdminDashboard.route) {
            val user by authRepository.currentUser.collectAsState()
            if (user?.role == UserRole.ADMIN) {
                AdminDashboardScreen(
                    navController = navController,
                    authRepository = authRepository,
                    hazardRepository = hazardRepository
                )
            } else {
                NoAccessScreen(onBack = { navController.popBackStack() })
            }
        }

        composable(
            route = Screen.Verification.route,
            arguments = listOf(
                navArgument("email") { type = NavType.StringType },
                navArgument("phone") { type = NavType.StringType }
            )
        ) { backStackEntry ->
            val email = java.net.URLDecoder.decode(
                backStackEntry.arguments?.getString("email").orEmpty(), "UTF-8"
            )
            val phone = java.net.URLDecoder.decode(
                backStackEntry.arguments?.getString("phone").orEmpty(), "UTF-8"
            )
            AccountVerificationScreen(
                navController = navController,
                authRepository = authRepository,
                email = email,
                phone = phone
            )
        }
    }
}

@Composable
private fun NoAccessScreen(onBack: () -> Unit) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(24.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Text(
            text = stringResource(R.string.no_permission),
            fontSize = 20.sp,
            fontWeight = FontWeight.Bold,
            color = DarkBlue
        )
        Text(
            text = stringResource(R.string.no_permission_desc),
            fontSize = 13.sp,
            color = TextSecondary,
            textAlign = TextAlign.Center,
            modifier = Modifier.padding(top = 8.dp, bottom = 20.dp)
        )
        Button(
            onClick = onBack,
            colors = ButtonDefaults.buttonColors(containerColor = PrimaryBlue)
        ) {
            Text(text = stringResource(R.string.back_to_login), color = Color.White)
        }
    }
}