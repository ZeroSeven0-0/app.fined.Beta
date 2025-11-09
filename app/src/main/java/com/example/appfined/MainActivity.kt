package com.example.appfined

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import com.example.appfined.ui.navigation.Screen
import com.example.appfined.ui.screens.*
import com.example.appfined.ui.theme.AppfinedTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            AppfinedTheme {
                FinedApp()
            }
        }
    }
}

@Composable
fun FinedApp() {
    val navController = rememberNavController()
    val navBackStackEntry by navController.currentBackStackEntryAsState()
    val currentRoute = navBackStackEntry?.destination?.route ?: Screen.Dashboard.route
    
    Scaffold(
        bottomBar = {
            NavigationBar {
                NavigationBarItem(
                    icon = { Icon(Icons.Default.Home, contentDescription = null) },
                    label = { Text("Dashboard") },
                    selected = currentRoute == Screen.Dashboard.route,
                    onClick = {
                        navController.navigate(Screen.Dashboard.route) {
                            popUpTo(Screen.Dashboard.route) { inclusive = true }
                        }
                    }
                )
                NavigationBarItem(
                    icon = { Icon(Icons.Default.ShoppingCart, contentDescription = null) },
                    label = { Text("Gastos") },
                    selected = currentRoute == Screen.Expenses.route,
                    onClick = {
                        navController.navigate(Screen.Expenses.route) {
                            popUpTo(Screen.Dashboard.route)
                        }
                    }
                )
                NavigationBarItem(
                    icon = { Icon(Icons.Default.TrackChanges, contentDescription = null) },
                    label = { Text("Metas") },
                    selected = currentRoute == Screen.Goals.route,
                    onClick = {
                        navController.navigate(Screen.Goals.route) {
                            popUpTo(Screen.Dashboard.route)
                        }
                    }
                )
                NavigationBarItem(
                    icon = { Icon(Icons.Default.CardGiftcard, contentDescription = null) },
                    label = { Text("Recompensas") },
                    selected = currentRoute == Screen.Rewards.route,
                    onClick = {
                        navController.navigate(Screen.Rewards.route) {
                            popUpTo(Screen.Dashboard.route)
                        }
                    }
                )
            }
        }
    ) { innerPadding ->
        NavHost(
            navController = navController,
            startDestination = Screen.Dashboard.route,
            modifier = Modifier.padding(innerPadding)
        ) {
            composable(Screen.Dashboard.route) {
                DashboardScreen(
                    onNavigateToExpenses = { navController.navigate(Screen.Expenses.route) },
                    onNavigateToGoals = { navController.navigate(Screen.Goals.route) },
                    onNavigateToRewards = { navController.navigate(Screen.Rewards.route) }
                )
            }
            composable(Screen.Expenses.route) {
                ExpensesScreen()
            }
            composable(Screen.Goals.route) {
                GoalsScreen()
            }
            composable(Screen.Rewards.route) {
                RewardsScreen()
            }
        }
    }
}