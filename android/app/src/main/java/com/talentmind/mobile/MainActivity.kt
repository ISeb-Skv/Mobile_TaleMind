package com.talentmind.mobile

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.ui.Modifier
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.talentmind.mobile.data.local.TokenManager
import com.talentmind.mobile.presentation.screens.home.HomeScreen
import com.talentmind.mobile.presentation.screens.login.LoginScreen
import com.talentmind.mobile.presentation.screens.upload.UploadScreen
import dagger.hilt.android.AndroidEntryPoint
import javax.inject.Inject

@AndroidEntryPoint
class MainActivity : ComponentActivity() {

    @Inject
    lateinit var tokenManager: TokenManager

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            MaterialTheme {
                Surface(
                    modifier = Modifier.fillMaxSize(),
                    color = MaterialTheme.colorScheme.background
                ) {
                    val startDestination = if (tokenManager.getToken() != null) "home" else "login"
                    AppNavigation(startDestination = startDestination)
                }
            }
        }
    }
}

@androidx.compose.runtime.Composable
fun AppNavigation(startDestination: String) {
    val navController = rememberNavController()

    NavHost(navController = navController, startDestination = startDestination) {
        composable("login") {
            LoginScreen(
                onLoginSuccess = {
                    navController.navigate("home") {
                        popUpTo("login") { inclusive = true }
                    }
                }
            )
        }
        composable("home") {
            HomeScreen(
                onLogout = {
                    navController.navigate("login") { popUpTo("home") { inclusive = true } }
                },
                onAddRecordClick = {
                    navController.navigate("upload") // Переход на экран загрузки
                }
            )
        }
        composable("upload") {
            UploadScreen(
                onUploadSuccess = {
                    // После успешной загрузки возвращаемся на главный экран
                    navController.navigate("home") {
                        popUpTo("home") { inclusive = true }
                    }
                }
            )
        }
    }
}