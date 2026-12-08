package com.example.reclaimai.presentation.navigation

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AddCircle
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import com.example.reclaimai.presentation.home.HomeScreen
import com.example.reclaimai.presentation.report.ReportScreen
import com.example.reclaimai.presentation.matches.MatchesScreen
import com.example.reclaimai.presentation.search.SearchScreen
import com.example.reclaimai.presentation.profile.ProfileScreen
import com.example.reclaimai.presentation.profile.MyReportsScreen

sealed class BottomNavTab(val route: String, val title: String, val icon: androidx.compose.ui.graphics.vector.ImageVector) {
    object Home : BottomNavTab("home_tab", "Home", Icons.Default.Home)
    object Explore : BottomNavTab("explore_tab", "Explore", Icons.Default.Search)
    object Report : BottomNavTab("report_tab", "Report", Icons.Default.AddCircle)
    object Matches : BottomNavTab("matches_tab", "AI Matches", Icons.Default.AutoAwesome)
    object Profile : BottomNavTab("profile_tab", "Profile", Icons.Default.Person)
}

@Composable
fun MainScaffold(
    isDarkTheme: Boolean = false,
    onThemeChanged: (Boolean) -> Unit = {},
    onLogout: () -> Unit,
    onNavigateDetails: (String) -> Unit
) {
    val navController = rememberNavController()
    val items = listOf(
        BottomNavTab.Home,
        BottomNavTab.Explore,
        BottomNavTab.Report,
        BottomNavTab.Matches,
        BottomNavTab.Profile
    )

    Scaffold(
        bottomBar = {
            NavigationBar(
                containerColor = MaterialTheme.colorScheme.surface,
                tonalElevation = 8.dp
            ) {
                val navBackStackEntry by navController.currentBackStackEntryAsState()
                val currentRoute = navBackStackEntry?.destination?.route

                items.forEach { tab ->
                    val selected = currentRoute == tab.route
                    NavigationBarItem(
                        icon = {
                            Icon(
                                imageVector = tab.icon,
                                contentDescription = tab.title,
                                tint = if (tab == BottomNavTab.Report) MaterialTheme.colorScheme.secondary else if (selected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        },
                        label = {
                            Text(
                                text = tab.title,
                                style = MaterialTheme.typography.labelSmall,
                                color = if (selected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        },
                        selected = selected,
                        onClick = {
                            if (currentRoute != tab.route) {
                                navController.navigate(tab.route) {
                                    popUpTo(navController.graph.findStartDestination().id) {
                                        saveState = true
                                    }
                                    launchSingleTop = true
                                    restoreState = true
                                }
                            }
                        }
                    )
                }
            }
        }
    ) { innerPadding ->
        Box(modifier = Modifier.padding(innerPadding)) {
            NavHost(
                navController = navController,
                startDestination = BottomNavTab.Home.route
            ) {
                composable(BottomNavTab.Home.route) {
                    HomeScreen(
                        onReportLost = { navController.navigate(BottomNavTab.Report.route) },
                        onReportFound = { navController.navigate(BottomNavTab.Report.route) },
                        onNavigateMatches = { navController.navigate(BottomNavTab.Matches.route) },
                        onNavigateSearch = { navController.navigate(BottomNavTab.Explore.route) },
                        onNavigateProfile = { navController.navigate(BottomNavTab.Profile.route) },
                        onNavigateNotifications = { },
                        onItemClick = { itemId -> onNavigateDetails(itemId) }
                    )
                }
                composable(BottomNavTab.Explore.route) {
                    SearchScreen(
                        onBack = { navController.navigate(BottomNavTab.Home.route) },
                        onItemClick = { itemId -> onNavigateDetails(itemId) }
                    )
                }
                composable(BottomNavTab.Report.route) {
                    ReportScreen(onBack = { navController.popBackStack() })
                }
                composable(BottomNavTab.Matches.route) {
                    MatchesScreen(
                        onBack = { navController.popBackStack() },
                        onItemClick = { itemId -> onNavigateDetails(itemId) }
                    )
                }
                composable(BottomNavTab.Profile.route) {
                    ProfileScreen(
                        isDarkTheme = isDarkTheme,
                        onThemeChanged = onThemeChanged,
                        onNavigateMyReports = { navController.navigate(Screen.MyReports.route) },
                        onBack = { navController.popBackStack() },
                        onLogout = onLogout
                    )
                }
                composable(Screen.MyReports.route) {
                    MyReportsScreen(
                        onBack = { navController.popBackStack() },
                        onItemClick = { itemId -> onNavigateDetails(itemId) }
                    )
                }
            }
        }
    }
}
