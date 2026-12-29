package com.example.lumialertkh

import android.content.Context
import android.content.Intent
import android.Manifest
import android.content.pm.PackageManager
import android.os.Build
import android.os.Bundle
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Scaffold
import androidx.compose.runtime.remember
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.ui.Modifier
import androidx.navigation.compose.rememberNavController
import com.example.lumialertkh.data.auth.FirebaseAuthRepository
import com.example.lumialertkh.data.auth.FacebookSignInConfig
import com.example.lumialertkh.data.remote.BackendHazardRepository
import com.example.lumialertkh.core.settings.AppLanguage
import com.example.lumialertkh.notifications.LumiNotificationChannels
import com.example.lumialertkh.presentation.components.BottomNavigationBar
import com.example.lumialertkh.presentation.navigation.RoadPulseNavGraph
import com.example.lumialertkh.presentation.navigation.Screen
import com.example.lumialertkh.ui.theme.RoadPulseKHTheme
import com.google.firebase.analytics.FirebaseAnalytics
import com.google.firebase.auth.FirebaseAuth

class MainActivity : ComponentActivity() {
    private lateinit var firebaseAnalytics: FirebaseAnalytics
    private val pendingNotificationReportId = mutableStateOf<String?>(null)

    override fun attachBaseContext(newBase: Context) {
        super.attachBaseContext(AppLanguage.applyTo(newBase))
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        pendingNotificationReportId.value = intent.getStringExtra("reportId")
        enableEdgeToEdge()
        LumiNotificationChannels.create(this)

        // Initialize Firebase Analytics
        firebaseAnalytics = FirebaseAnalytics.getInstance(this)
        val bundle = Bundle().apply {
            putString("app_name", "LumiAlert KH")
        }
        firebaseAnalytics.logEvent(FirebaseAnalytics.Event.APP_OPEN, bundle)

        setContent {
            val authRepository = remember { FirebaseAuthRepository(applicationContext) }
            val currentUser by authRepository.currentUser.collectAsState()
            val hazardRepository = remember { BackendHazardRepository() }
            val navController = rememberNavController()
            val notificationPermissionLauncher = rememberLauncherForActivityResult(
                ActivityResultContracts.RequestPermission()
            ) {}
            LaunchedEffect(currentUser) {
                if (
                    currentUser != null &&
                    FirebaseAuth.getInstance().currentUser != null &&
                    Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU &&
                    checkSelfPermission(Manifest.permission.POST_NOTIFICATIONS) != PackageManager.PERMISSION_GRANTED
                ) {
                    notificationPermissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
                }
            }
            LaunchedEffect(currentUser, pendingNotificationReportId.value) {
                val reportId = pendingNotificationReportId.value
                if (currentUser != null && !reportId.isNullOrBlank()) {
                    navController.navigate(Screen.HazardDetails.createRoute(reportId)) {
                        launchSingleTop = true
                    }
                    pendingNotificationReportId.value = null
                }
            }

            RoadPulseKHTheme {
                Scaffold(
                    modifier = Modifier.fillMaxSize(),
                    contentWindowInsets = WindowInsets(0, 0, 0, 0),
                    bottomBar = {
                        BottomNavigationBar(
                            navController = navController,
                            authRepository = authRepository,
                            hazardRepository = hazardRepository
                        )
                    }
                ) { innerPadding ->
                    RoadPulseNavGraph(
                        navController = navController,
                        authRepository = authRepository,
                        hazardRepository = hazardRepository,
                        modifier = Modifier.padding(innerPadding)
                    )
                }
            }
        }
    }

    override fun onNewIntent(intent: android.content.Intent) {
        super.onNewIntent(intent)
        setIntent(intent)
        pendingNotificationReportId.value = intent.getStringExtra("reportId")
    }

    @Suppress("DEPRECATION", "OVERRIDE_DEPRECATION")
    override fun onActivityResult(requestCode: Int, resultCode: Int, data: Intent?) {
        super.onActivityResult(requestCode, resultCode, data)
        if (FacebookSignInConfig.isConfigured()) {
            runCatching {
                FacebookSignInConfig.callbackManager.onActivityResult(requestCode, resultCode, data)
            }
        }
    }
}
