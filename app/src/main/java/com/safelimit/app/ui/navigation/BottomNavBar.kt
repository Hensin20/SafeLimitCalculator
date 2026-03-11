package com.safelimit.app.ui.navigation

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.sp
import androidx.navigation.NavController
import androidx.navigation.compose.currentBackStackEntryAsState
import com.safelimit.app.R
import com.safelimit.app.ui.theme.AppTheme

@Composable
fun BottomNavBar(navController: NavController) {
    val navBackStackEntry by navController.currentBackStackEntryAsState()
    val currentRoute = navBackStackEntry?.destination?.route

    NavigationBar(
        containerColor = AppTheme.colors.surface,
        contentColor = AppTheme.colors.primaryAccent
    ) {
        val items = listOf(
            Triple(Screen.Home.route, Icons.Default.Home, R.string.menu_home),
            Triple(Screen.Expenses.route, Icons.Default.List, R.string.menu_expenses),
            Triple(Screen.Payments.route, Icons.Default.ShoppingCart, R.string.menu_payments),
            Triple(Screen.Analytics.route, Icons.Default.Info, R.string.menu_analytics),
            Triple(Screen.Settings.route, Icons.Default.Settings, R.string.menu_settings)
        )

        items.forEach { (route, icon, labelRes) ->
            NavigationBarItem(
                selected = currentRoute == route,
                onClick = {
                    if (currentRoute != route) {
                        navController.navigate(route) {
                            popUpTo(Screen.Home.route) { saveState = true }
                            launchSingleTop = true
                            restoreState = true
                        }
                    }
                },
                icon = { Icon(icon, contentDescription = null) },
                label = {
                    Text(
                        text = stringResource(labelRes),
                        fontSize = 9.sp, // ВСТАНОВЛЕНО РОЗМІР 10
                        maxLines = 1,
                        softWrap = false,
                    )
                },
                // Залишаємо false, щоб на маленьких екранах текст не наповзав один на одного
                colors = NavigationBarItemDefaults.colors(
                    selectedIconColor = AppTheme.colors.primaryAccent,
                    unselectedIconColor = AppTheme.colors.iconInactive,
                    indicatorColor = AppTheme.colors.background,
                    selectedTextColor = AppTheme.colors.primaryAccent,
                    unselectedTextColor = AppTheme.colors.iconInactive
                )
            )
        }
    }
}