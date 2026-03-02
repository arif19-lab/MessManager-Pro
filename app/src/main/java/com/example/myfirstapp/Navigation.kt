package com.example.myfirstapp

import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.example.myfirstapp.screens.LoginScreen
import com.example.myfirstapp.screens.MainScreen
import com.example.myfirstapp.screens.ProfileScreen
import com.example.myfirstapp.viewmodel.FriedFineViewModel
import com.example.myfirstapp.viewmodel.MainViewModel
import com.example.myfirstapp.viewmodel.MessViewModel

@Composable
fun AppNavigation(
    mainViewModel: MainViewModel,
    messViewModel: MessViewModel,
    friedFineViewModel: FriedFineViewModel,
    appLanguage: String
) {
    val navController = rememberNavController()

    // Observe login state to decide start destination
    val uiState by mainViewModel.uiState.collectAsState()
    
    // Only auto-navigate to main if user is actively logged in or in skip mode
    // Don't auto-navigate if user just has stored credentials but hasn't actively chosen a mode
    val startDestination = if (uiState.isUserLoggedIn || uiState.isSkipMode) "main" else "login"

    NavHost(navController = navController, startDestination = startDestination) {
        composable("login") {
            LoginScreen(
                onLoginSuccess = {
                    navController.navigate("main") {
                        popUpTo("login") { inclusive = true }
                    }
                },
                onSkip = {
                    navController.navigate("main") {
                        popUpTo("login") { inclusive = true }
                    }
                }
            )
        }
        composable("main") {
            MainScreen(
                navController = navController,
                externalNavController = navController,
                messViewModel = messViewModel,
                friedFineViewModel = friedFineViewModel,
                mainViewModel = mainViewModel,
                appLanguage = appLanguage
            )
        }
        composable("profile") {
            ProfileScreen(navController = navController, mainViewModel = mainViewModel)
        }
    }
}
