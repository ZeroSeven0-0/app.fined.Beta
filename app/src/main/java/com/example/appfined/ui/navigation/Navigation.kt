package com.example.appfined.ui.navigation

sealed class Screen(val route: String) {
    object Dashboard : Screen("dashboard")
    object Expenses : Screen("expenses")
    object Goals : Screen("goals")
    object Rewards : Screen("rewards")
}

