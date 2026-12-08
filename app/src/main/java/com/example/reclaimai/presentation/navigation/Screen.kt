package com.example.reclaimai.presentation.navigation

sealed class Screen(val route: String) {
    object Splash : Screen("splash")
    object Welcome : Screen("welcome")
    object Login : Screen("login")
    object Register : Screen("register")
    object Main : Screen("main")
    object Home : Screen("home")
    object Report : Screen("report")
    object Matches : Screen("matches")
    object Search : Screen("search")
    object Details : Screen("details/{itemId}") {
        fun createRoute(itemId: String) = "details/$itemId"
    }
    object Claims : Screen("claims")
    object Notifications : Screen("notifications")
    object Profile : Screen("profile")
    object MyReports : Screen("my_reports")
    object Admin : Screen("admin")
}
