package com.example.reclaimai.presentation.navigation

import androidx.compose.runtime.Composable
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.example.reclaimai.presentation.auth.LoginScreen
import com.example.reclaimai.presentation.auth.RegisterScreen
import com.example.reclaimai.presentation.details.ItemDetailsScreen

@Composable
fun NavGraph(
    navController: NavHostController = rememberNavController(),
    isDarkTheme: Boolean = false,
    onThemeChanged: (Boolean) -> Unit = {}
) {
    NavHost(
        navController = navController,
        startDestination = Screen.Login.route
    ) {
        composable(Screen.Login.route) {
            LoginScreen(
                onLoginSuccess = { navController.navigate(Screen.Main.route) { popUpTo(Screen.Login.route) { inclusive = true } } },
                onNavigateRegister = { navController.navigate(Screen.Register.route) }
            )
        }
        composable(Screen.Register.route) {
            RegisterScreen(
                onRegisterSuccess = { navController.navigate(Screen.Main.route) { popUpTo(Screen.Register.route) { inclusive = true } } },
                onNavigateLogin = { navController.popBackStack() }
            )
        }
        composable(Screen.Main.route) {
            MainScaffold(
                isDarkTheme = isDarkTheme,
                onThemeChanged = onThemeChanged,
                onLogout = { navController.navigate(Screen.Login.route) { popUpTo(0) { inclusive = true } } },
                onNavigateDetails = { itemId -> navController.navigate(Screen.Details.createRoute(itemId)) }
            )
        }
        composable(Screen.Details.route) { backStackEntry ->
            val itemId = backStackEntry.arguments?.getString("itemId") ?: ""
            ItemDetailsScreen(itemId = itemId, onBack = { navController.popBackStack() })
        }
    }
}
