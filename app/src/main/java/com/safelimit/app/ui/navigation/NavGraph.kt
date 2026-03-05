package com.safelimit.app.ui.navigation

import androidx.compose.runtime.Composable
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import com.safelimit.app.ui.screens.expenses.ExpensesScreen
import com.safelimit.app.ui.screens.home.HomeScreen
import com.safelimit.app.ui.screens.onboarding.OnboardingScreen
import com.safelimit.app.ui.screens.onboarding.SetupScreen // Доданий імпорт
import com.safelimit.app.ui.screens.settings.SettingsScreen
import com.safelimit.app.ui.screens.splash.SplashScreen

// ui/navigation/SetupNavGraph.kt
@Composable
fun SetupNavGraph(navController: NavHostController) {
    NavHost(
        navController = navController,
        startDestination = Screen.Splash.route
    ) {
        // 1. Splash Screen
        composable(route = Screen.Splash.route) {
            SplashScreen(navController = navController)
        }

        // 2. Onboarding (пояснення функцій)
        composable(route = Screen.Onboarding.route) {
            OnboardingScreen(navController = navController)
        }

        // 3. Setup Screen (введення перших даних: баланс, дата доходу)
        composable(route = Screen.Setup.route) {
            SetupScreen(navController = navController)
        }

        // 4. Home Screen (основний дашборд)
        composable(route = Screen.Home.route) {
            HomeScreen(navController = navController)
        }
        composable(Screen.Expenses.route) {
            ExpensesScreen()
        }

        composable(Screen.Settings.route) {
            com.safelimit.app.ui.screens.settings.SettingsScreen(navController = navController)
        }
        composable(Screen.Payments.route) {
            com.safelimit.app.ui.screens.payments.PaymentsScreen()
        }

        composable(Screen.Analytics.route) {
            com.safelimit.app.ui.screens.analytics.AnalyticsScreen()
        }

    }
}