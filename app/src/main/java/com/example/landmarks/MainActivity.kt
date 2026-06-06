package com.example.landmarks

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.ui.Modifier
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.example.landmarks.presentation.Screen
import com.example.landmarks.presentation.theme.LandmarksTheme
import com.example.landmarks.presentation.camera.CameraScreen
import com.example.landmarks.presentation.history.HistoryScreen
import com.example.landmarks.presentation.result.ResultScreen
import com.example.landmarks.presentation.settings.SettingsScreen
import com.example.landmarks.presentation.SplashScreen
import dagger.hilt.android.AndroidEntryPoint

@AndroidEntryPoint
class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            LandmarksTheme {
                Surface(
                    modifier = Modifier.fillMaxSize(),
                    color = MaterialTheme.colorScheme.background
                ) {
                    val navController = rememberNavController()
                    NavHost(
                        navController = navController,
                        startDestination = Screen.Splash.route
                    ) {
                        composable(Screen.Splash.route) {
                            SplashScreen(navController)
                        }
                        composable(Screen.Camera.route) {
                            CameraScreen(navController)
                        }
                        composable(Screen.Result.route) { backStackEntry ->
                            val entryModeStr = backStackEntry.arguments?.getString("entryMode") ?: ""
                            ResultScreen(navController, entryModeStr)
                        }
                        composable(Screen.History.route) {
                            HistoryScreen(navController)
                        }
                        composable(Screen.Settings.route) {
                            SettingsScreen(navController)
                        }
                    }
                }
            }
        }
    }
}