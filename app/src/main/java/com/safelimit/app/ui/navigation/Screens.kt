package com.safelimit.app.ui.navigation

sealed class Screen(val route: String) {
    object Splash : Screen("splash_screen")
    object Onboarding : Screen("onboarding_screen")
    object Setup : Screen("setup_screen") // Перевір, чи є цей рядок
    object Home : Screen("home_screen")

    object Expenses : Screen("expenses_screen")
    object Settings : Screen("settings_screen")
    object Payments : Screen("payments_screen")
    object Analytics : Screen("analytics_screen")

}