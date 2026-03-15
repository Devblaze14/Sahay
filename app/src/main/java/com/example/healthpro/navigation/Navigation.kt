package com.example.healthpro.navigation

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Photo
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material3.Icon
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.unit.dp
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import com.example.healthpro.screens.*
import com.example.healthpro.ui.theme.BottomBarDark
import com.example.healthpro.ui.theme.DarkNavy
import com.example.healthpro.ui.theme.TealAccent
import com.example.healthpro.ui.theme.TextMuted

sealed class Screen(val route: String) {
    object Home : Screen("home")
    object Memories : Screen("memories")
    object Genie : Screen("genie")
    object FoodOrder : Screen("food_order")
    object CallFamily : Screen("call_family")
    object Emergency : Screen("emergency")
    object Inactivity : Screen("inactivity")
    object Settings : Screen("settings")
    object MedicineOrder : Screen("medicine_order")
}

data class BottomNavItem(
    val label: String,
    val icon: ImageVector,
    val route: String
)

val bottomNavItems = listOf(
    BottomNavItem("Home", Icons.Default.Home, Screen.Home.route),
    BottomNavItem("Photos", Icons.Default.Photo, Screen.Memories.route),
    BottomNavItem("Settings", Icons.Default.Settings, Screen.Settings.route)
)

@Composable
fun SahayNavGraph() {
    val navController = rememberNavController()
    val navBackStackEntry by navController.currentBackStackEntryAsState()
    val currentRoute = navBackStackEntry?.destination?.route

    val showBottomBar = currentRoute in listOf(
        Screen.Home.route,
        Screen.Memories.route,
        Screen.Settings.route
    )

    Scaffold(
        bottomBar = {
            if (showBottomBar) {
                SahayBottomBar(navController = navController, currentRoute = currentRoute)
            }
        },
        containerColor = DarkNavy
    ) { innerPadding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(DarkNavy)
                .padding(innerPadding)
        ) {
            NavHost(
                navController = navController,
                startDestination = Screen.Home.route
            ) {
                composable(Screen.Home.route) {
                    HomeScreen(navController = navController)
                }
                composable(Screen.Memories.route) {
                    MemoriesScreen(navController = navController)
                }
                composable(Screen.Genie.route) {
                    GenieScreen(navController = navController)
                }
                composable(Screen.FoodOrder.route) {
                    FoodOrderScreen(navController = navController)
                }
                composable(Screen.CallFamily.route) {
                    CallFamilyScreen(navController = navController)
                }
                composable(Screen.Emergency.route) {
                    EmergencyScreen(navController = navController)
                }
                composable(Screen.Inactivity.route) {
                    InactivityScreen(navController = navController)
                }
                composable(Screen.Settings.route) {
                    SettingsScreen()
                }
                composable(Screen.MedicineOrder.route) {
                    MedicineOrderScreen(navController = navController)
                }
            }
        }
    }
}

@Composable
fun SahayBottomBar(navController: NavHostController, currentRoute: String?) {
    NavigationBar(
        containerColor = BottomBarDark,
        contentColor = Color.White,
        tonalElevation = 0.dp
    ) {
        bottomNavItems.forEach { item ->
            val selected = currentRoute == item.route
            NavigationBarItem(
                selected = selected,
                onClick = {
                    if (currentRoute != item.route) {
                        navController.navigate(item.route) {
                            popUpTo(Screen.Home.route) { saveState = true }
                            launchSingleTop = true
                            restoreState = true
                        }
                    }
                },
                icon = {
                    Icon(
                        imageVector = item.icon,
                        contentDescription = item.label
                    )
                },
                label = { Text(item.label) },
                colors = NavigationBarItemDefaults.colors(
                    selectedIconColor = TealAccent,
                    selectedTextColor = TealAccent,
                    unselectedIconColor = TextMuted,
                    unselectedTextColor = TextMuted,
                    indicatorColor = Color.Transparent
                )
            )
        }
    }
}
